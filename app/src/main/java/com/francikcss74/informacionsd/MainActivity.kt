package com.francikcss74.informacionsd

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.francikcss74.informacionsd.ui.InfoSdTheme
import com.francikcss74.informacionsd.ui.StorageScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            InfoSdTheme {
                StorageScreen()
            }
        }
    }
}
