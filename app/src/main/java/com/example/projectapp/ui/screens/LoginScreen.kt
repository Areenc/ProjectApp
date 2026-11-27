package com.example.projectapp.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectapp.auth.AuthRepository

private val LoginGreen = Color(0xFF238B75)
private val LoginBackground = Color(0xFFF4F8F6)
private val LoginDark = Color(0xFF243B35)

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit
) {
    val authRepository = remember { AuthRepository() }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LoginBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "✚",
            fontSize = 48.sp,
            color = LoginGreen,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "MediTrack",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = LoginGreen
        )

        Text(
            text = "Your health, organized.",
            color = Color(0xFF71817B),
            fontSize = 14.sp
        )

        Spacer(Modifier.height(36.dp))

        Text(
            text = if (isRegister) "Create Account" else "Welcome Back!",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = LoginDark
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = if (isRegister)
                "Create your MediTrack account."
            else
                "Sign in to manage your medication.",
            color = Color(0xFF71817B)
        )

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = ""
            },
            label = { Text("Email") },
            placeholder = { Text("example@email.com") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = ""
            },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        if (errorMessage.isNotBlank()) {
            Spacer(Modifier.height(12.dp))

            Text(
                text = errorMessage,
                color = Color(0xFFD96868),
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {

                when {
                    email.isBlank() ->
                        errorMessage = "Please enter your email."

                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email.trim()).matches() ->
                        errorMessage = "Enter a valid email address."

                    password.isBlank() ->
                        errorMessage = "Please enter your password."

                    password.length < 6 ->
                        errorMessage = "Password must be at least 6 characters."

                    else -> {
                        loading = true
                        errorMessage = ""

                        if (isRegister) {
                            authRepository.register(
                                email.trim(),
                                password
                            ) { success, error ->loading = false

                                if (success) {
                                    onLoginSuccess()
                                } else {
                                    errorMessage = error ?: "Registration failed."
                                }
                            }
                        } else {
                            authRepository.signIn(
                                email.trim(),
                                password
                            ) { success, error ->

                                loading = false

                                if (success) {
                                    onLoginSuccess()
                                } else {
                                    errorMessage = error ?: "Login failed."
                                }
                            }
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            enabled = !loading,
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = LoginGreen
            )
        ) {
            if (loading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(23.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    if (isRegister) "Create Account" else "Login",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        TextButton(
            onClick = {
                isRegister = !isRegister
                errorMessage = ""
            }
        ) {
            Text(
                if (isRegister)
                    "Already have an account? Login"
                else
                    "Don't have an account? Sign Up",
                color = LoginGreen
            )
        }
    }
}