package com.qdpay.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.qdpay.app.navigation.QdpayNavGraph
import com.qdpay.app.ui.theme.QDpayTheme
import dagger.hilt.android.AndroidEntryPoint

import androidx.fragment.app.FragmentActivity

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QDpayTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    QdpayNavGraph()
                }
            }
        }
    }
}
