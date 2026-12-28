package com.musiccontrol.embedding.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SetupScreen(
    hasNotificationAccess: Boolean,
    onRequestPermission: () -> Unit,
    onStartApp: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Tombol besar outline putih: MULAI APPS
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 3.dp,
                    color = if (hasNotificationAccess) Color.White else Color.DarkGray,
                    shape = RoundedCornerShape(24.dp)
                )
                .background(Color.Black)
                .clickable(enabled = hasNotificationAccess) { onStartApp() }
                .alpha(if (hasNotificationAccess) 1f else 0.45f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "MULAI APPS",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Teks kecil permission di bawah tombol
        Text(
            text = "Screen pinned permission acces",
            color = if (hasNotificationAccess) Color.LightGray else Color(0xFFFFB74D),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clickable { onRequestPermission() }
                .padding(vertical = 4.dp)
        )

        if (!hasNotificationAccess) {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, Color(0xFFFFB74D), RoundedCornerShape(12.dp))
                    .clickable { onRequestPermission() }
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Grant Notification Access",
                    color = Color(0xFFFFB74D),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
