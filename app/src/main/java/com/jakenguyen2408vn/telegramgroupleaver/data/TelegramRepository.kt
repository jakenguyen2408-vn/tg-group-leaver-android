package com.jakenguyen2408vn.telegramgroupleaver.data

import android.util.Log
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.drinkless.tdlib.TdApi
import kotlin.random.Random

data class TelegramGroup(
    val id: Long,
    val name: String,
    val type: GroupType,
    val memberCount: Int,
    val isMuted: Boolean,
)

enum class GroupType { GROUP, SUPERGROUP, CHANNEL }

sealed class LeaveEvent {
    data class Progress(
        val index: Int,
        val total: Int,
        val groupId: Long,
        val groupName: String,
        val status: LeaveStatus,
        val successCount: Int,
        val failCount: Int,
    ) : LeaveEvent()
    data class BatchPause(val waitSeconds: Int, val successCount: Int, val failCount: Int) : LeaveEvent()
    data class Done(val successCount: Int, val failCount: Int, val total: Int) : LeaveEvent()
}

enum class LeaveStatus { SUCCESS, FAILED, FLOOD_WAIT }

class TelegramRepository(private val tdlib: TdlibClient) {

    // ---- Auth ----

    suspend fun sendPhoneNumber(phone: String): Result<Unit> = runCatching {
        val result = tdlib.send(TdApi.SetAuthenticationPhoneNumber(phone, null))
        if (result is TdApi.Error) throw Exception(result.message)
    }

    suspend fun checkCode(code: String): Result<Unit> = runCatching {
        val result = tdlib.send(TdApi.CheckAuthenticationCode(code))
        if (result is TdApi.Error) throw Exception(result.message)
    }

    suspend fun checkPassword(password: String): Result<Unit> = runCatching {
        val result = tdlib.send(TdApi.CheckAuthenticationPassword(password))
        if (result is TdApi.Error) throw Exception(result.message)
    }

    suspend fun getMe(): Result<TdApi.User> = runCatching {
        val result = tdlib.send(TdApi.GetMe())
        result as? TdApi.User ?: throw Exception("Failed to get user info")
    }

    suspend fun logout(): Result<Unit> = runCatching {
        tdlib.send(TdApi.LogOut())
        tdlib.close()
    }

    // ---- Groups ----

    suspend fun getGroups(): Result<List<TelegramGroup>> = runCatching {
        val chatListResult = tdlib.send(TdApi.GetChats(TdApi.ChatListMain(), 500))
        val chatList = chatListResult as? TdApi.Chats ?: throw Exception("Failed to fetch chats")

        val groups = mutableListOf<TelegramGroup>()
        for (chatId in chatList.chatIds) {
            val chatResult = tdlib.send(TdApi.GetChat(chatId))
            val chat = chatResult as? TdApi.Chat ?: continue

            val (type, memberCount) = when (val t = chat.type) {
                is TdApi.ChatTypeBasicGroup -> {
                    val info = tdlib.send(TdApi.GetBasicGroup(t.basicGroupId)) as? TdApi.BasicGroup
                    Pair(GroupType.GROUP, info?.memberCount ?: 0)
                }
                is TdApi.ChatTypeSupergroup -> {
                    val info = tdlib.send(TdApi.GetSupergroup(t.supergroupId)) as? TdApi.Supergroup
                    val isChannel = info?.isChannel == true
                    Pair(if (isChannel) GroupType.CHANNEL else GroupType.SUPERGROUP, info?.memberCount ?: 0)
                }
                else -> continue  // skip private chats, secret chats
            }

            val isMuted = chat.notificationSettings.muteFor > 0

            groups.add(
                TelegramGroup(
                    id = chat.id,
                    name = chat.title.ifBlank { "Unknown" },
                    type = type,
                    memberCount = memberCount,
                    isMuted = isMuted,
                )
            )
        }
        groups
    }

    // ---- Leave ----

    fun leaveGroups(groups: List<TelegramGroup>): Flow<LeaveEvent> = flow {
        val total = groups.size
        var successCount = 0
        var failCount = 0

        for ((index, group) in groups.withIndex()) {
            var leftOk = false
            val maxRetries = 5

            for (attempt in 0 until maxRetries) {
                try {
                    val result = tdlib.send(TdApi.LeaveChat(group.id))
                    if (result is TdApi.Error) {
                        // Check for flood wait (error code 420)
                        if (result.code == 420) {
                            val waitSeconds = parseFloodWait(result.message) + 10
                            emit(LeaveEvent.Progress(
                                index + 1, total, group.id, group.name,
                                LeaveStatus.FLOOD_WAIT, successCount, failCount
                            ))
                            delay(waitSeconds * 1000L)
                            continue
                        }
                        throw Exception(result.message)
                    }
                    successCount++
                    leftOk = true
                    emit(LeaveEvent.Progress(
                        index + 1, total, group.id, group.name,
                        LeaveStatus.SUCCESS, successCount, failCount
                    ))
                    break
                } catch (e: Exception) {
                    Log.w("TelegramRepository", "Leave attempt $attempt failed for ${group.name}: ${e.message}")
                    if (attempt < maxRetries - 1) {
                        delay(5_000)
                    }
                }
            }

            if (!leftOk) {
                failCount++
                emit(LeaveEvent.Progress(
                    index + 1, total, group.id, group.name,
                    LeaveStatus.FAILED, successCount, failCount
                ))
            }

            if (index < total - 1) {
                if ((index + 1) % 5 == 0) {
                    val pause = Random.nextLong(55_000, 70_000)
                    emit(LeaveEvent.BatchPause((pause / 1000).toInt(), successCount, failCount))
                    delay(pause)
                } else {
                    delay(Random.nextLong(10_000, 18_000))
                }
            }
        }

        emit(LeaveEvent.Done(successCount, failCount, total))
    }

    private fun parseFloodWait(message: String): Long {
        return Regex("(\\d+)").find(message)?.value?.toLongOrNull() ?: 60L
    }
}
