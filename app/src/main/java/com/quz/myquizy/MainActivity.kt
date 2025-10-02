//package com.quz.myquizy
//
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Surface
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Modifier
//import androidx.navigation.compose.NavHost
//import androidx.navigation.compose.composable
//import androidx.navigation.compose.rememberNavController
//import com.quz.myquizy.auth.LoginScreen
//import com.quz.myquizy.auth.SignupScreen
//import com.quz.myquizy.screen.EmailOtpScreen
//import com.quz.myquizy.screen.HomeScreen
//import com.quz.myquizy.screen.SplashScreen
//import com.quz.myquizy.screen.UserDetails
//import com.quz.myquizy.screen.UserForm
//import com.quz.myquizy.services.FirebaseMessagingService
//import com.quz.myquizy.ui.theme.MyQuizyTheme
//
//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContent {
//            MyQuizyTheme {
//                Surface(
//                    modifier = Modifier.fillMaxSize(),
//                    color = MaterialTheme.colorScheme.background
//                ) {
//                    AppNavigation()
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun AppNavigation() {
//    val navController = rememberNavController()
//
//    NavHost(
//        navController = navController,
//        startDestination = "splash" // Pehle splash screen dikhega
//    ) {
//        // 1. Splash Screen (2 seconds)
//        composable("splash") {
//            SplashScreen(navController)
//        }
//
//        // 2. Account Creation Screen
//        composable("accountCreate") {
//            UserForm(navController)
//        }
//
//        // 3. Main App Screens
//        composable("userDetails") {
//            UserDetails(navController)
//        }
//        composable("signup") {
//            SignupScreen(navController)
//        }
//        composable("login") {
//            LoginScreen(navController)
//        }
//
//        composable("home") {
//            HomeScreen(navController)
//        }
//        composable("emailOtp") {
//            EmailOtpScreen(navController)
//        }
//
//        composable("notification"){
//            FirebaseMessagingService(navController)
//        }
//    }
//}












package com.quz.myquizy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.messaging.FirebaseMessaging
import com.quz.myquizy.auth.LoginScreen
import com.quz.myquizy.auth.SignupScreen
import com.quz.myquizy.screen.EmailOtpScreen
import com.quz.myquizy.screen.HomeScreen
import com.quz.myquizy.screen.NotificationScreen
import com.quz.myquizy.screen.SplashScreen
import com.quz.myquizy.screen.UserDetails
import com.quz.myquizy.screen.UserForm
import com.quz.myquizy.ui.theme.MyQuizyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Firebase initialize
        initializeFirebase()

        setContent {
            MyQuizyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }

    private fun initializeFirebase() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                println(" FCM Token: $token")
                // Yeh token backend pe bhej hai
            } else {
                println(" FCM Token failed: ${task.exception}")
            }
        }

        // Subscribe to topics (optional)
        FirebaseMessaging.getInstance().subscribeToTopic("all_users")
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    println(" Subscribed to topic")
                } else {
                    println("Topic subscription failed")
                }
            }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        // 1. Splash Screen
        composable("splash") {
            SplashScreen(navController)
        }

        // 2. Account Creation Screen
        composable("accountCreate") {
            UserForm(navController)
        }

        // 3. Main App Screens
        composable("userDetails") {
            UserDetails(navController)
        }
        composable("signup") {
            SignupScreen(navController)
        }
        composable("login") {
            LoginScreen(navController)
        }
        composable("home") {
            HomeScreen(navController)
        }
        composable("emailOtp") {
            EmailOtpScreen(navController)
        }

        composable("notification") {
            NotificationScreen(navController)
        }

    }
}