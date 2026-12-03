package com.example.flutterapp.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flutterapp.data.models.CallItemDto
import com.example.flutterapp.data.models.ListDetailsDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListDetailsScreen(
    listDetails: ListDetailsDto?,
    selectedFilter: String,
    searchQuery: String,
    onFilterSelect: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onItemClick: (CallItemDto) -> Unit,
    onBackClick: () -> Unit,
    showFeedbackDialog: Boolean,
    selectedItem: CallItemDto?,
    onDismissDialog: () -> Unit,
    onSaveFeedback: (CallItemDto, String, String, Int) -> Unit
) {
    val context = LocalContext.current

    val filteredCalls = remember(listDetails, selectedFilter, searchQuery) {
        val calls = listDetails?.calls ?: emptyList()
        calls.filter { item ->
            val matchesFilter = when (selectedFilter.uppercase()) {
                "PENDING" -> item.status.equals("pending", ignoreCase = true)
                "CALLED" -> item.status.equals("called", ignoreCase = true)
                "RESCHEDULED" -> item.status.equals("rescheduled", ignoreCase = true)
                else -> true
            }

            val matchesSearch = if (searchQuery.isBlank()) true else {
                val q = searchQuery.lowercase()
                (item.fullName.lowercase().contains(q)) ||
                        (item.displayPhone.contains(q)) ||
                        (item.email?.lowercase()?.contains(q) == true) ||
                        (item.company?.lowercase()?.contains(q) == true)
            }

            matchesFilter && matchesSearch
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Call List Leads (${filteredCalls.size})", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search by name, phone, company...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                } else null,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp)
            )

            // Filter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == "ALL",
                    onClick = { onFilterSelect("ALL") },
                    label = { Text("All (${listDetails?.calls?.size ?: 0})") }
                )
                FilterChip(
                    selected = selectedFilter == "PENDING",
                    onClick = { onFilterSelect("PENDING") },
                    label = { Text("Pending (${listDetails?.pending ?: 0})") }
                )
                FilterChip(
                    selected = selectedFilter == "CALLED",
                    onClick = { onFilterSelect("CALLED") },
                    label = { Text("Called (${listDetails?.called ?: 0})") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredCalls.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No contacts found",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredCalls) { item ->
                        CallLeadCard(
                            item = item,
                            onClick = { onItemClick(item) },
                            onCallClick = { dialPhone(context, item.displayPhone) }
                        )
                    }
                }
            }
        }
    }

    if (showFeedbackDialog && selectedItem != null) {
        FeedbackDialog(
            item = selectedItem,
            onDismiss = onDismissDialog,
            onSave = { status, feedback, duration ->
                onSaveFeedback(selectedItem, status, feedback, duration)
            }
        )
    }
}

@Composable
fun CallLeadCard(
    item: CallItemDto,
    onClick: () -> Unit,
    onCallClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.fullName.ifEmpty { "Unknown Name" },
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!item.company.isNullOrEmpty()) {
                        Text(
                            text = item.company,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                StatusBadge(status = item.status ?: "pending")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.Phone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = item.displayPhone.ifEmpty { "N/A" },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (!item.email.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Default.Email,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = item.email,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!item.notes.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Notes: ${item.notes}",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(8.dp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!item.feedback.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Feedback: ${item.feedback} (${item.duration ?: 0}s)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onCallClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = "Dial", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call Now")
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (bgColor, textColor) = when (status.lowercase()) {
        "called" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        "rescheduled" -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
        else -> Color(0xFFFFF3E0) to Color(0xFFE65100)
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = status.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun FeedbackDialog(
    item: CallItemDto,
    onDismiss: () -> Unit,
    onSave: (status: String, feedback: String, duration: Int) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(item.status ?: "called") }
    var feedbackText by remember { mutableStateOf(item.feedback ?: "Needs follow-up") }
    var durationText by remember { mutableStateOf((item.duration ?: 15).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Call Outcome - ${item.firstName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Select Status:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("called", "pending", "rescheduled").forEach { st ->
                        FilterChip(
                            selected = selectedStatus.equals(st, ignoreCase = true),
                            onClick = { selectedStatus = st },
                            label = { Text(st.capitalize()) }
                        )
                    }
                }

                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    label = { Text("Call Feedback / Remarks") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it },
                    label = { Text("Call Duration (seconds)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val dur = durationText.toIntOrNull() ?: 0
                    onSave(selectedStatus, feedbackText, dur)
                }
            ) {
                Text("Save Outcome")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

fun dialPhone(context: Context, phoneNumber: String) {
    if (phoneNumber.isBlank()) return
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
        context.startActivity(intent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
