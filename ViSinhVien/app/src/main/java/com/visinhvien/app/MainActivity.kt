package com.visinhvien.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.visinhvien.app.ui.navigation.ViSinhVienAppRoot
import com.visinhvien.app.ui.theme.ViSinhVienTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ViSinhVienApp
        setContent {
            ViSinhVienTheme {
                ViSinhVienAppRoot(
                    repository = app.repository,
                    receiptImageStorage = app.receiptImageStorage
                )
            }
        }
    }
}
