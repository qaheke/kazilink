package com.example.kazilink.ui.theme.screens.splash

import android.view.animation.OvershootInterpolator
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.kazilink.navigation.ROUTE_HOME
import com.example.kazilink.navigation.ROUTE_LOGIN
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    val scale = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }

    val colorScheme = MaterialTheme.colorScheme
    val darkBg = colorScheme.background
    val primaryColor = colorScheme.primary
    val secondaryColor = colorScheme.secondary

    LaunchedEffect(key1 = true) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 1000,
                easing = { OvershootInterpolator(3f).getInterpolation(it) }
            )
        )
        rotation.animateTo(
            targetValue = 360f,
            animationSpec = tween(1000, easing = LinearEasing)
        )
        delay(1500L)
        
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            navController.navigate(ROUTE_HOME) {
                popUpTo(0)
            }
        } else {
            navController.navigate(ROUTE_LOGIN) {
                popUpTo(0)
            }
        }
    }

    val gradient = Brush.verticalGradient(
        listOf(primaryColor.copy(alpha = 0.15f), darkBg)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon or Logo with Premium Glow
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .scale(scale.value)
                    .clip(CircleShape)
                    .border(4.dp, Brush.sweepGradient(listOf(primaryColor, secondaryColor, primaryColor)), CircleShape)
                    .background(darkBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Link,
                    contentDescription = "Logo",
                    modifier = Modifier.size(80.dp),
                    tint = primaryColor
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // App Name with Premium style
            Text(
                text = "KAZILINK",
                color = colorScheme.onBackground,
                fontSize = 48.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 6.sp,
                modifier = Modifier.scale(scale.value)
            )

            Text(
                text = "BRIDGE TO OPPORTUNITY",
                color = primaryColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                modifier = Modifier.scale(scale.value)
            )
        }
    }
}
