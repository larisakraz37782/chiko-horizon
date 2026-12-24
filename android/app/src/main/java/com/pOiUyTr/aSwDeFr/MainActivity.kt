package com.pOiUyTr.aSwDeFr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pOiUyTr.aSwDeFr.core.di.ServiceLocator
import com.pOiUyTr.aSwDeFr.core.theme.AppTheme
import com.pOiUyTr.aSwDeFr.presentation.app.AppRoot

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        ServiceLocator.init(applicationContext)
        setContent {
            AppTheme {
                AppRoot()
            }
        }
    }
}
