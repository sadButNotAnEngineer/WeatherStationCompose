package com.example.weatherstationcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

class LoginActivity: ComponentActivity() {
    lateinit var navCtl: NavHostController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            navCtl = rememberNavController()
            Content()
        }
    }

    @Composable
    fun Content() {

    }
}