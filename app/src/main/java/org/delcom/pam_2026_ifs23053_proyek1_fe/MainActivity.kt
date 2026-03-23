package org.delcom.pam_2026_ifs23053_proyek1_fe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dagger.hilt.android.AndroidEntryPoint
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.UIApp
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.theme.DelcomTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DelcomTheme {
                UIApp()   // ← tanpa parameter
            }
        }
    }
}