package com.example.kazilink.ui.theme.screens.signup

import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.kazilink.data.AuthViewModel
import com.example.kazilink.navigation.ROUTE_LOGIN
import com.example.kazilink.navigation.ROUTE_HOME
import com.example.kazilink.navigation.ROUTE_PROFILE

@Composable
fun RegisterScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel = viewModel()
) {
    // State variables
    var firstName by remember { mutableStateOf("") }
    var secondName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+254") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val context = LocalContext.current

    // Premium Palette - Using Theme colors
    val darkBg = MaterialTheme.colorScheme.background
    val cardBg = MaterialTheme.colorScheme.surface
    val accentYellow = MaterialTheme.colorScheme.primary
    val accentRed = MaterialTheme.colorScheme.secondary
    val accentMaroon = MaterialTheme.colorScheme.tertiary
    val textWhite = MaterialTheme.colorScheme.onBackground

    val gradientBrush = Brush.verticalGradient(
        colors = listOf(accentMaroon, darkBg)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBrush)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.animateContentSize(tween(300))
        ) {
            // --- Header ---
            Text(
                text = "KAZILINK",
                fontSize = 42.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp,
                style = androidx.compose.ui.text.TextStyle(
                    brush = Brush.horizontalGradient(listOf(accentYellow, accentRed, accentMaroon))
                )
            )

            Text(
                text = "JOIN THE PREMIUM NETWORK",
                color = accentRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // --- Input Fields Container ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(20.dp, shape = RoundedCornerShape(28.dp)),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "USER REGISTRATION",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = accentYellow,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    // First Name
                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it },
                        label = { Text("First Name", color = accentYellow) },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = accentRed) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = signUpTextFieldColors(accentYellow)
                    )

                    // Second Name
                    OutlinedTextField(
                        value = secondName,
                        onValueChange = { secondName = it },
                        label = { Text("Second Name", color = accentYellow) },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = accentRed) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = signUpTextFieldColors(accentYellow)
                    )

                    // Email
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email", color = accentMaroon) },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = accentYellow) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = signUpTextFieldColors(accentMaroon),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    // Phone
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { 
                            if (it.startsWith("+254")) {
                                phone = it 
                            } else if (it.isEmpty()) {
                                phone = "+254"
                            } else if (!it.startsWith("+")) {
                                phone = "+254$it"
                            }
                        },
                        label = { Text("Phone Number", color = accentYellow) },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = accentRed) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = signUpTextFieldColors(accentYellow),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )

                    // Password
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password", color = accentMaroon) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = accentRed) },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = signUpTextFieldColors(accentMaroon)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Sign Up Button ---
            Button(
                onClick = {
                    if (firstName.isBlank() || secondName.isBlank() || email.isBlank() || password.isBlank() || phone.length < 10) {
                        Toast.makeText(context, "Please fill all fields correctly", Toast.LENGTH_SHORT).show()
                    } else {
                        isLoading = true
                        authViewModel.register(email, password, firstName, secondName, phone) { error ->
                            isLoading = false
                            if (error == null) {
                                Toast.makeText(context, "Account Created Successfully", Toast.LENGTH_SHORT).show()
                                navController.navigate(ROUTE_PROFILE) {
                                    popUpTo(ROUTE_LOGIN) { inclusive = true }
                                }
                            } else {
                                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(12.dp, shape = RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(listOf(accentMaroon, accentRed, accentYellow))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            "CREATE PROFILE",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            // --- Footer ---
            Row(
                modifier = Modifier.padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Already registered?", color = Color.Gray)
                TextButton(onClick = { navController.popBackStack() }) {
                    Text("LOGIN HERE", color = accentYellow, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun signUpTextFieldColors(accentColor: Color) = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = accentColor,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    cursorColor = accentColor,
    focusedLabelColor = accentColor,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
)

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    RegisterScreen(navController = rememberNavController())
}
