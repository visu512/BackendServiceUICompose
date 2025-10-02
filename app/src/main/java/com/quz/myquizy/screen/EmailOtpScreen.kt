package com.quz.myquizy.screen

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.io.IOException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailOtpScreen(navController: NavController) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isOtpSent by remember { mutableStateOf(false) }
    var countdown by remember { mutableStateOf(0) }

    // Countdown timer
    LaunchedEffect(countdown) {
        if (countdown > 0) {
            kotlinx.coroutines.delay(1000)
            countdown--
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Email Verification",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (!isOtpSent) {
            // Email Input Section
            Text(
                text = "Enter your email to receive OTP",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (email.isBlank()) {
                        Toast.makeText(context, "Please enter email", Toast.LENGTH_SHORT).show()
                    } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        Toast.makeText(context, "Please enter valid email", Toast.LENGTH_SHORT).show()
                    } else {
                        isLoading = true
                        sendOtpToEmail(email, context) { success, errorMessage ->
                            isLoading = false
                            if (success) {
                                isOtpSent = true
                                countdown = 60
                                Toast.makeText(context, "OTP sent to your email", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && countdown == 0
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Send OTP")
                }
            }
        } else {
            // OTP Verification Section
            Text(
                text = "Enter OTP Sent to",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = email,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = otp,
                onValueChange = {
                    if (it.length <= 6 && it.all { char -> char.isDigit() }) {
                        otp = it
                    }
                },
                label = { Text("Enter 6-digit OTP") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Resend OTP option
            if (countdown > 0) {
                Text(
                    text = "Resend OTP in $countdown seconds",
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 14.sp
                )
            } else {
                TextButton(
                    onClick = {
                        sendOtpToEmail(email, context) { success, errorMessage ->
                            if (success) {
                                countdown = 60
                                Toast.makeText(context, "OTP resent", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                ) {
                    Text("Resend OTP")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (otp.length != 6) {
                        Toast.makeText(context, "Please enter 6-digit OTP", Toast.LENGTH_SHORT).show()
                    } else {
                        isLoading = true
                        verifyOtp(email, otp, context, navController) { success, errorMessage ->
                            isLoading = false
                            if (!success) {
                                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Verify OTP")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = {
                    isOtpSent = false
                    otp = ""
                }
            ) {
                Text("Change Email")
            }
        }
    }
}

// Send OTP Function with Detailed Error Handling
fun sendOtpToEmail(email: String, context: Context, onResult: (Boolean, String) -> Unit) {
    val client = OkHttpClient()

    val json = JSONObject().apply {
        put("email", email)
    }

    val requestBody = RequestBody.create(
        "application/json; charset=utf-8".toMediaTypeOrNull(),
        json.toString()
    )

    val request = Request.Builder()
        .url("http://192.168.162.157:3000/api/otp/send-otp")
        .post(requestBody)
        .build()

    println("🌐 Sending OTP request to: ${request.url}")
    println("📧 Email: $email")

    client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            println("❌ Network Failure: ${e.message}")
            CoroutineScope(Dispatchers.Main).launch {
                onResult(false, "Network error: ${e.message}")
            }
        }

        override fun onResponse(call: Call, response: Response) {
            val responseBody = response.body?.string()
            println("📥 Response Code: ${response.code}")
            println("📥 Response Body: $responseBody")

            CoroutineScope(Dispatchers.Main).launch {
                try {
                    if (responseBody == null) {
                        onResult(false, "Empty response from server")
                        return@launch
                    }

                    val jsonResponse = JSONObject(responseBody)

                    if (response.isSuccessful) {
                        if (jsonResponse.getBoolean("success")) {
                            val otpCode = jsonResponse.optString("otp", "")
                            if (otpCode.isNotEmpty()) {
                                println("✅ OTP for testing: $otpCode")
                            }
                            onResult(true, "OTP sent successfully")
                        } else {
                            val error = jsonResponse.optString("error", "Unknown error")
                            onResult(false, "Failed: $error")
                        }
                    } else {
                        // HTTP error (4xx, 5xx)
                        when (response.code) {
                            400 -> onResult(false, "Bad request - check email format")
                            404 -> onResult(false, "User not found - please sign up first")
                            500 -> onResult(false, "Server error - please try again")
                            else -> {
                                val error = jsonResponse.optString("error", "HTTP ${response.code} error")
                                onResult(false, error)
                            }
                        }
                    }
                } catch (e: Exception) {
                    println("❌ JSON Parse Error: ${e.message}")
                    onResult(false, "Failed to process response: ${e.message}")
                }
            }
        }
    })
}

// Verify OTP Function with Detailed Error Handling
fun verifyOtp(email: String, otp: String, context: Context, navController: NavController, onResult: (Boolean, String) -> Unit) {
    val client = OkHttpClient()

    val json = JSONObject().apply {
        put("email", email)
        put("otp", otp)
    }

    val requestBody = RequestBody.create(
        "application/json; charset=utf-8".toMediaTypeOrNull(),
        json.toString()
    )

    val request = Request.Builder()
        .url("http://192.168.162.157:3000/api/otp/verify-otp")
        .post(requestBody)
        .build()

    println("🌐 Verifying OTP for: $email")
    println("🔢 OTP: $otp")

    client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            println("❌ Network Failure: ${e.message}")
            CoroutineScope(Dispatchers.Main).launch {
                onResult(false, "Network error: ${e.message}")
            }
        }

        override fun onResponse(call: Call, response: Response) {
            val responseBody = response.body?.string()
            println("📥 Verify Response Code: ${response.code}")
            println("📥 Verify Response Body: $responseBody")

            CoroutineScope(Dispatchers.Main).launch {
                try {
                    if (responseBody == null) {
                        onResult(false, "Empty response from server")
                        return@launch
                    }

                    val jsonResponse = JSONObject(responseBody)

                    if (response.isSuccessful && jsonResponse.getBoolean("success")) {
                        Toast.makeText(context, "Email verified successfully!", Toast.LENGTH_SHORT).show()

                        // Redirect to home screen
                        navController.navigate("home") {   // after successful login jump to home screen
                            popUpTo("emailOtp") { inclusive = true }
                        }
                        onResult(true, "Success")
                    } else {
                        val error = jsonResponse.optString("error", "Verification failed")
                        onResult(false, "Verification failed: $error")
                    }
                } catch (e: Exception) {
                    println("❌ JSON Parse Error: ${e.message}")
                    onResult(false, "Failed to verify OTP: ${e.message}")
                }
            }
        }
    })
}