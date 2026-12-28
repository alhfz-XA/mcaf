package com.musiccontrol.embedding.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.musiccontrol.embedding.data.MediaAppInfo

@Composable
fun SetupScreen(
    mediaApps: List<MediaAppInfo>,
    selectedPackage: String?,
    hasNotificationAccess: Boolean,
    onSelectApp: (String) -> Unit,
    onRequestPermission: () -> Unit,
    onStartApp: () -> Unit
) {
    val canStart = selectedPackage != null && hasNotificationAccess
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Tombol besar outline putih: MULAI APPS
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 3.dp,
                    color = if (canStart) Color.White else Color.DarkGray,
                    shape = RoundedCornerShape(24.dp)
                )
                .background(Color.Black)
                .clickable(enabled = canStart) { onStartApp() }
                .alpha(if (canStart) 1f else 0.45f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "MULAI APPS",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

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
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, Color(0xFFFFB74D), RoundedCornerShape(12.dp))
                    .clickable { onRequestPermission() }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Grant Notification Access",
                    color = Color(0xFFFFB74D),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Panel outline putih: Select Music Player App
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, Color.White, RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Select Music Player App",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
            )

            if (mediaApps.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No media player apps detected.",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(end = 12.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            drawContent()
                            val layoutInfo = listState.layoutInfo
                            val totalItems = layoutInfo.totalItemsCount
                            val visibleItems = layoutInfo.visibleItemsInfo.size
                            if (totalItems > visibleItems && visibleItems > 0) {
                                val firstIndex = listState.firstVisibleItemIndex
                                val elementHeight = size.height / totalItems
                                val scrollbarHeight = (visibleItems * elementHeight).coerceAtLeast(36f)
                                val scrollbarOffsetY = firstIndex * elementHeight
                                val barWidth = 6f
                                drawRoundRect(
                                    color = Color(0xFF444444),
                                    topLeft = Offset(size.width - barWidth, 0f),
                                    size = Size(barWidth, size.height),
                                    cornerRadius = CornerRadius(3f, 3f)
                                )
                                drawRoundRect(
                                    color = Color.White,
                                    topLeft = Offset(size.width - barWidth, scrollbarOffsetY),
                                    size = Size(barWidth, scrollbarHeight),
                                    cornerRadius = CornerRadius(3f, 3f)
                                )
                            }
                        }
                ) {
                    items(mediaApps, key = { it.packageName }) { app ->
                        MediaAppCard(
                            app = app,
                            isSelected = app.packageName == selectedPackage,
                            onClick = { onSelectApp(app.packageName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaAppCard(
    app: MediaAppInfo,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val iconBitmap = remember(app.packageName) {
        try {
            app.icon?.toBitmap(width = 96, height = 96)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color.White else Color(0xFF3A3A3A),
                shape = RoundedCornerShape(16.dp)
            )
            .background(if (isSelected) Color(0xFF1A1A1A) else Color.Black)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Radio button lingkaran kiri
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = if (isSelected) Color.White else Color(0xFF555555),
                    shape = CircleShape
                )
                .background(if (isSelected) Color.White else Color.Transparent)
        )

        Spacer(modifier = Modifier.width(14.dp))

        // Ikon asli aplikasi Android
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap,
                contentDescription = app.label,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.DarkGray)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Nama aplikasi (maks 2 baris)
        Text(
            text = app.label,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}
