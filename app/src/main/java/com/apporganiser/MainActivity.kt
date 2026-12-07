package com.apporganiser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.apporganiser.ui.OrganiserApp
import com.apporganiser.ui.theme.OrganiserTheme

class MainActivity : ComponentActivity() {

    private val vm: OrganiserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OrganiserTheme {
                OrganiserApp(vm)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.refreshMine()
    }
}
