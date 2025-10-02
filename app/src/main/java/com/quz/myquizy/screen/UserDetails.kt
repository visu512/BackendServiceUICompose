package com.quz.myquizy.screen

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.lang.reflect.Modifier

@Composable
fun UserDetails(navController: NavController) {

    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var income by remember { mutableStateOf("") }
    var tax by remember { mutableStateOf("") }
    var zip by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var dob  by remember { mutableStateOf("") }


    Column(
        modifier = androidx.compose.ui.Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("UserDetails Form", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = androidx.compose.ui.Modifier.height(16.dp))

        OutlinedTextField(
            value = village,
            onValueChange = { village = it },
            label = { Text("Village") },
            modifier = androidx.compose.ui.Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = income,
            onValueChange = { income = it },
            label = { Text("Income") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = androidx.compose.ui.Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = tax,
            onValueChange = { tax = it },
            label = { Text("Tax") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = androidx.compose.ui.Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = zip,
            onValueChange = { zip = it },
            label = { Text("Zip") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier = androidx.compose.ui.Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = country,
            onValueChange = { country = it },
            label = { Text("Country") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier = androidx.compose.ui.Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = dob,
            onValueChange = { dob = it },
            label = { Text("DOB") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier = androidx.compose.ui.Modifier.fillMaxWidth()
        )

        Spacer(modifier = androidx.compose.ui.Modifier.height(24.dp))

        Button(
            onClick = {
                submitUserData(name, village, income,tax,country,zip,dob , context)
            },
            modifier = androidx.compose.ui.Modifier.fillMaxWidth()
        ) {
            Text("Submit")
        }

        Button(
            onClick = {
                navController.navigate("login")
            },
            modifier = androidx.compose.ui.Modifier.fillMaxWidth()
        ) {
            Text("Next")
        }
    }
}

fun submitUserData(
    name: String,
    village: String,
    income: String,
    tax: String,
    country: String,
    zip: String,
    dob: String,
    context: android.content.Context
) {
    val client = OkHttpClient.Builder()
        .callTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    val json = JSONObject().apply {
        put("name", name)
        put("village", village)
        put("income", income)
        put("tax", tax)
        put("country", country)
        put("zip", zip)
        put("dob", dob)
    }

    val requestBody = RequestBody.create(
        "application/json; charset=utf-8".toMediaTypeOrNull(),
        json.toString()
    )

    val request = Request.Builder()
        .url("http://192.168.162.157:3000/api/userdetails")
        .post(requestBody)
        .build()

    client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            e.printStackTrace()
            CoroutineScope(Dispatchers.Main).launch {
                Toast.makeText(context, "Failed to submit: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        override fun onResponse(call: Call, response: Response) {
            if (response.isSuccessful) {
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "User submitted!", Toast.LENGTH_SHORT).show()
                }
            } else {
                val errorBody = response.body?.string()
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "Error ${response.code}: $errorBody", Toast.LENGTH_LONG).show()
                }
            }
        }
    })
}
