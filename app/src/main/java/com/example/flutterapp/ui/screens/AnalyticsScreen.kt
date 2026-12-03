package com.example.flutterapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flutterapp.data.models.ListDetailsDto
import com.example.flutterapp.data.models.ListSummaryDto
import com.example.flutterapp.data.models.UserDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    user: UserDto?,
    listSummary: ListSummaryDto?,
    listDetails: ListDetailsDto?,
    onNavigateToListDetails: () -> Unit,
    onBackClick: () -> Unit,
    onOpenDrawer: () -> Unit,
    onRefresh: () -> Unit
) {
    val pendingCount = listDetails?.pending ?: 20
    val calledCount = listDetails?.called ?: 22
    val rescheduledCount = listDetails?.rescheduled ?: 8
    val totalCount = pendingCount + calledCount + rescheduledCount

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(listSummary?.name ?: "Test List", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Dashboard")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Profile Drawer")
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh Data")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // List Header Card (Screen 08)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF8FAFC),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = listSummary?.name ?: "Test List",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFE0E7FF)
                            ) {
                                Text(
                                    text = "$totalCount TOTALS",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E65FF),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF1E65FF),
                            modifier = Modifier
                                .size(46.dp)
                                .clickable { onNavigateToListDetails() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("S", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }

                // PIE / DONUT CHART UI CARD (Only shown on Test List page!)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "List Performance Analytics",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Custom Donut / Pie Chart Canvas
                        DonutChart(
                            pending = pendingCount,
                            called = calledCount,
                            rescheduled = rescheduledCount,
                            modifier = Modifier.size(180.dp)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Metric Badges (Pending: 20 Leads, Done: 22 Leads, Schedule: 08 Leads)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AnalyticsMetricTile(
                                modifier = Modifier.weight(1f),
                                label = "Pending",
                                count = pendingCount,
                                containerColor = Color(0xFFFFF7ED),
                                textColor = Color(0xFFF59E0B)
                            )
                            AnalyticsMetricTile(
                                modifier = Modifier.weight(1f),
                                label = "Done",
                                count = calledCount,
                                containerColor = Color(0xFFECFDF5),
                                textColor = Color(0xFF10B981)
                            )
                            AnalyticsMetricTile(
                                modifier = Modifier.weight(1f),
                                label = "Schedule",
                                count = rescheduledCount,
                                containerColor = Color(0xFFF3E8FF),
                                textColor = Color(0xFF8B5CF6)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Start Calling Button
                Button(
                    onClick = onNavigateToListDetails,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E65FF))
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Start Calling Now",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun DonutChart(
    pending: Int,
    called: Int,
    rescheduled: Int,
    modifier: Modifier = Modifier
) {
    val total = (pending + called + rescheduled).coerceAtLeast(1)
    val sweepPending = (pending.toFloat() / total) * 360f
    val sweepCalled = (called.toFloat() / total) * 360f
    val sweepRescheduled = (rescheduled.toFloat() / total) * 360f

    val colorPending = Color(0xFFF59E0B)    // Yellow/Orange
    val colorCalled = Color(0xFF10B981)     // Green
    val colorRescheduled = Color(0xFF8B5CF6) // Purple

    androidx.compose.foundation.Canvas(modifier = modifier) {
        val strokeWidth = 28.dp.toPx()
        var startAngle = -90f

        // Draw Pending Arc
        drawArc(
            color = colorPending,
            startAngle = startAngle,
            sweepAngle = sweepPending - 4f,
            useCenter = false,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
        startAngle += sweepPending

        // Draw Called Arc
        drawArc(
            color = colorCalled,
            startAngle = startAngle,
            sweepAngle = sweepCalled - 4f,
            useCenter = false,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
        startAngle += sweepCalled

        // Draw Rescheduled Arc
        drawArc(
            color = colorRescheduled,
            startAngle = startAngle,
            sweepAngle = sweepRescheduled - 4f,
            useCenter = false,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
    }
}

@Composable
fun AnalyticsMetricTile(
    modifier: Modifier = Modifier,
    label: String,
    count: Int,
    containerColor: Color,
    textColor: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = count.toString(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "Leads",
                    fontSize = 10.sp,
                    color = textColor.copy(alpha = 0.8f)
                )
            }
        }
    }
}
