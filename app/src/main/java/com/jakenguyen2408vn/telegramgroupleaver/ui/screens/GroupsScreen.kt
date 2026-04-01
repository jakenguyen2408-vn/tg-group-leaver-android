package com.jakenguyen2408vn.telegramgroupleaver.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jakenguyen2408vn.telegramgroupleaver.data.GroupType
import com.jakenguyen2408vn.telegramgroupleaver.data.TelegramGroup
import com.jakenguyen2408vn.telegramgroupleaver.viewmodel.GroupsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupsScreen(
    viewModel: GroupsViewModel,
    onLeaveSelected: () -> Unit,
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadGroups() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Groups") },
                actions = {
                    TextButton(onClick = {
                        if (state.selectedIds.size == state.groups.size) viewModel.clearSelection()
                        else viewModel.selectAll()
                    }) {
                        Text(if (state.selectedIds.size == state.groups.size) "Deselect All" else "Select All")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            if (state.selectedIds.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = onLeaveSelected,
                    icon = { Icon(Icons.Default.ExitToApp, contentDescription = null) },
                    text = { Text("Leave ${state.selectedIds.size} selected") },
                    containerColor = MaterialTheme.colorScheme.error,
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.setSearch(it) },
                placeholder = { Text("Search groups…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
            )

            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.error!!, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { viewModel.loadGroups() }) { Text("Retry") }
                    }
                }
                state.groups.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No groups found", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                else -> LazyColumn {
                    items(state.groups, key = { it.id }) { group ->
                        GroupItem(
                            group = group,
                            isSelected = state.selectedIds.contains(group.id),
                            onClick = { viewModel.toggleSelection(group.id) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun GroupItem(group: TelegramGroup, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                else MaterialTheme.colorScheme.background
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = isSelected, onCheckedChange = { onClick() })

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = group.name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                TypeChip(group.type)
                if (group.memberCount > 0) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${group.memberCount} members",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (group.isMuted) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.Default.NotificationsOff,
                        contentDescription = "Muted",
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun TypeChip(type: GroupType) {
    val (label, color) = when (type) {
        GroupType.GROUP -> "Group" to MaterialTheme.colorScheme.secondary
        GroupType.SUPERGROUP -> "Supergroup" to MaterialTheme.colorScheme.tertiary
        GroupType.CHANNEL -> "Channel" to MaterialTheme.colorScheme.primary
    }
    SuggestionChip(
        onClick = {},
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        colors = SuggestionChipDefaults.suggestionChipColors(labelColor = color),
        modifier = Modifier.height(24.dp)
    )
}
