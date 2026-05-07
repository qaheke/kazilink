package com.example.kazilink.ui.theme.screens.forgotpassword

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.kazilink.data.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel()
) {
    var email by remember { mutableStateOf("") }
    val context = LocalContext.current

    val colorScheme = MaterialTheme.colorScheme
    val darkBg = colorScheme.background
    val cardBg = colorScheme.surface
    val accentYellow = colorScheme.primary
    val accentRed = colorScheme.secondary
    val accentMaroon = colorScheme.tertiary
    val textWhite = colorScheme.onBackground

    val mainGradient = Brush.verticalGradient(
        colors = listOf(accentMaroon, darkBg)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("KAZILINK", fontWeight = FontWeight.Black, letterSpacing = 4.sp, color = textWhite) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = accentYellow)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().background(mainGradient).padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "PASSWORD RECOVERY",
                    color = accentRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth().shadow(20.dp, RoundedCornerShape(28.dp)),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "RESTORE ACCESS",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = accentYellow,
                            modifier = Modifier.align(Alignment.Start).padding(bottom = 16.dp)
                        )

                        Text(
                            "Enter your registered email to receive a secure password reset link.",
                            color = textWhite.copy(alpha = 0.7f),
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 24.dp)
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email", color = accentYellow) },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = accentRed) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = textWhite,
                                unfocusedTextColor = textWhite,
                                focusedBorderColor = accentYellow,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                cursorColor = accentYellow,
                                focusedLabelColor = accentYellow,
                                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = {
                                if (email.isBlank()) {
                                    Toast.makeText(context, "Email is required", Toast.LENGTH_SHORT).show()
                                } else {
                                    authViewModel.resetPassword(email) { error ->
                                        if (error == null) {
                                            Toast.makeText(context, "Recovery link sent!", Toast.LENGTH_LONG).show()
                                            navController.popBackStack()
                                        } else {
                                            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp).shadow(12.dp, RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues()
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(accentMaroon, accentRed, accentYellow))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("SEND RECOVERY LINK", color = Color.White, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
