package com.jakenguyen2408vn.telegramgroupleaver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jakenguyen2408vn.telegramgroupleaver.ui.navigation.AppNavigation
import com.jakenguyen2408vn.telegramgroupleaver.ui.theme.TelegramGroupLeaverTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TelegramGroupLeaverTheme {
                AppNavigation()
            }
        }
    }
}
