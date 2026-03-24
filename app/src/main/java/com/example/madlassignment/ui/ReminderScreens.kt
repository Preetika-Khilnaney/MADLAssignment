package com.example.madlassignment.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.madlassignment.data.Reminder
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.max
import kotlin.math.min

// Global Design System Colors
val BgGradientStart = Color(0xFF0B1120)
val BgGradientEnd = Color(0xFF19223F)
val ElectricViolet = Color(0xFF8B5CF6)
val SecondaryTeal = Color(0xFF14B8A6)
val SurfaceColor = Color(0xFF0F172A)
val TextGrey = Color(0xFF94A3B8)
val GlassWhite = Color(0x20FFFFFF)

@Composable
fun AppBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BgGradientStart, BgGradientEnd)
                )
            )
    ) {
        content()
    }
}

fun Modifier.drawVerticalScrollbar(
    state: ScrollState
): Modifier = drawWithContent {
    drawContent()
    if (state.maxValue > 0) {
        val thumbWidth = 4.dp.toPx()
        val thumbHeight = 32.dp.toPx() // Fixed small height
        
        val scrollbarYOffset = (state.value.toFloat() / state.maxValue) * (size.height - thumbHeight)
        
        // Draw Thumb (No track background)
        drawRoundRect(
            color = Color.White.copy(alpha = 0.3f),
            topLeft = Offset(size.width - thumbWidth - 4.dp.toPx(), scrollbarYOffset),
            size = Size(thumbWidth, thumbHeight),
            cornerRadius = CornerRadius(thumbWidth / 2, thumbWidth / 2)
        )
    }
}

fun Modifier.drawLazyVerticalScrollbar(
    state: LazyListState
): Modifier = drawWithContent {
    drawContent()
    val layoutInfo = state.layoutInfo
    val visibleItemsInfo = layoutInfo.visibleItemsInfo
    if (visibleItemsInfo.isNotEmpty()) {
        val totalItemsCount = layoutInfo.totalItemsCount
        val viewportSize = layoutInfo.viewportSize.height.toFloat()
        
        val avgItemHeight = visibleItemsInfo.sumOf { it.size }.toFloat() / visibleItemsInfo.size
        val estimatedTotalHeight = avgItemHeight * totalItemsCount
        
        if (estimatedTotalHeight > viewportSize) {
            val thumbWidth = 4.dp.toPx()
            val thumbHeight = 32.dp.toPx() // Fixed small height

            val firstVisibleItemIndex = state.firstVisibleItemIndex
            val firstVisibleItemOffset = state.firstVisibleItemScrollOffset
            val scrollOffset = (firstVisibleItemIndex * avgItemHeight) + firstVisibleItemOffset
            val scrollbarYOffset = min(viewportSize - thumbHeight, (scrollOffset / estimatedTotalHeight) * viewportSize)
            
            // Draw Thumb (No track background)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.3f),
                topLeft = Offset(size.width - thumbWidth - 4.dp.toPx(), scrollbarYOffset),
                size = Size(thumbWidth, thumbHeight),
                cornerRadius = CornerRadius(thumbWidth / 2, thumbWidth / 2)
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(GlassWhite)
            .border(0.5.dp, Color(0x40FFFFFF), RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Column {
            content()
        }
    }
}

@Composable
fun AddReminderScreen(viewModel: ReminderViewModel, onNavigateToView: () -> Unit) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }
    var locationStr by remember { mutableStateOf<String?>(null) }
    var priority by remember { mutableStateOf("Medium") }
    var category by remember { mutableStateOf("Personal") }

    val calendar = Calendar.getInstance()
    val scrollState = rememberScrollState()

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            getCurrentLocation(context, fusedLocationClient) { lat, lon ->
                locationStr = "$lat, $lon"
            }
        }
    }

    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(scrollState)
                .drawVerticalScrollbar(scrollState),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "New Reminder",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 32.sp
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ElectricViolet.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = ElectricViolet)
                }
            }

            // Title Field
            TextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Reminder title", color = TextGrey) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = ElectricViolet,
                    unfocusedIndicatorColor = TextGrey,
                    cursorColor = ElectricViolet,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            // Description Field
            TextField(
                value = description,
                onValueChange = { description = it },
                placeholder = { Text("Add description...", color = TextGrey) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(16.dp)),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFF1E293B),
                    focusedContainerColor = Color(0xFF1E293B),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            // Time Picker Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF1E293B))
                    .clickable {
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute ->
                                        val cal = Calendar.getInstance()
                                        cal.set(year, month, day, hour, minute)
                                        selectedTime = SimpleDateFormat(
                                            "dd/MM/yyyy, hh:mm a",
                                            Locale.getDefault()
                                        ).format(cal.time)
                                    },
                                    calendar.get(Calendar.HOUR_OF_DAY),
                                    calendar.get(Calendar.MINUTE),
                                    false
                                ).show()
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (selectedTime.isEmpty()) "Select Time" else selectedTime,
                    color = if (selectedTime.isEmpty()) TextGrey else Color.White
                )
                Icon(Icons.Outlined.AccessTime, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(24.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Priority", color = TextGrey, fontSize = 14.sp)
                    PriorityDropdown(priority) { priority = it }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Category", color = TextGrey, fontSize = 14.sp)
                    CategoryDropdown(category) { category = it }
                }
            }

            // Location Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Brush.linearGradient(listOf(ElectricViolet, SecondaryTeal)), RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Location (Optional)", color = TextGrey, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                                getCurrentLocation(context, fusedLocationClient) { lat, lon ->
                                    locationStr = "$lat, $lon"
                                }
                            } else {
                                locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Get Current Location")
                    }
                    locationStr?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, color = SecondaryTeal, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Button(
                onClick = {
                    if (title.isNotBlank() && selectedTime.isNotBlank()) {
                        viewModel.addReminder(
                            Reminder(
                                title = title,
                                description = description,
                                time = selectedTime,
                                location = locationStr,
                                priority = priority,
                                category = category
                            )
                        )
                        onNavigateToView()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Reminder", fontSize = 18.sp)
            }

            TextButton(
                onClick = onNavigateToView,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, tint = TextGrey, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Reminders", color = TextGrey)
            }
        }
    }
}

@Composable
fun PriorityDropdown(selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val priorities = listOf("Low", "Medium", "High")
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
        ) {
            Text(selected)
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            priorities.forEach { p ->
                DropdownMenuItem(text = { Text(p) }, onClick = {
                    onSelect(p)
                    expanded = false
                })
            }
        }
    }
}

@Composable
fun CategoryDropdown(selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val categories = listOf("Personal", "Work", "Health")
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
        ) {
            Text(selected)
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            categories.forEach { c ->
                DropdownMenuItem(text = { Text(c) }, onClick = {
                    onSelect(c)
                    expanded = false
                })
            }
        }
    }
}

@SuppressLint("MissingPermission")
fun getCurrentLocation(context: Context, fusedLocationClient: com.google.android.gms.location.FusedLocationProviderClient, onLocationReceived: (Double, Double) -> Unit) {
    fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .addOnSuccessListener { location: Location? ->
            location?.let {
                onLocationReceived(it.latitude, it.longitude)
            }
        }
}

@Composable
fun RemindersScreen(viewModel: ReminderViewModel, onNavigateToAdd: () -> Unit) {
    val lazyListState = rememberLazyListState()
    
    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Active Reminders",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold, color = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(ElectricViolet),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(viewModel.reminders.size.toString(), color = Color.White, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = "",
                onValueChange = {},
                placeholder = { Text("Search reminders...", color = TextGrey) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50)),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextGrey, modifier = Modifier.size(20.dp)) },
                trailingIcon = { Icon(Icons.Default.FilterList, contentDescription = null, tint = TextGrey, modifier = Modifier.size(20.dp)) },
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = GlassWhite,
                    focusedContainerColor = GlassWhite,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn(
                state = lazyListState,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .drawLazyVerticalScrollbar(lazyListState)
            ) {
                items(viewModel.reminders) { reminder ->
                    ReminderItem(reminder, onDelete = { viewModel.deleteReminder(reminder) }, onDone = { viewModel.markAsDone(reminder) })
                }
            }
        }
    }
}

@Composable
fun ReminderItem(reminder: Reminder, onDelete: () -> Unit, onDone: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = reminder.title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold, color = Color.White
                )
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                StatusChip(reminder.priority, getPriorityColor(reminder.priority))
                StatusChip(reminder.category, getCategoryColor(reminder.category))
                StatusChip(reminder.status, getStatusColor(reminder.status))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = reminder.description, color = TextGrey, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.AccessTime, contentDescription = null, tint = TextGrey, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = reminder.time, color = TextGrey, fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Place, contentDescription = null, tint = SecondaryTeal, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = reminder.location ?: "No location",
                color = if (reminder.location != null) SecondaryTeal else TextGrey,
                fontSize = 14.sp
            )
        }
        
        if (reminder.status == "Pending") {
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDone) {
                    Text("Mark Done", color = SecondaryTeal)
                }
                TextButton(onClick = onDelete) {
                    Text("Delete", color = Color(0xFFEF4444))
                }
            }
        }
    }
}

@Composable
fun StatusChip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.2f))
            .border(0.5.dp, color, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(text = text.lowercase(), color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

fun getPriorityColor(priority: String) = when (priority) {
    "High" -> Color(0xFFEF4444)
    "Medium" -> Color(0xFFF59E0B)
    else -> Color(0xFF10B981)
}

fun getCategoryColor(category: String) = when (category) {
    "Work" -> Color(0xFF3B82F6)
    "Health" -> Color(0xFF14B8A6)
    else -> Color(0xFFA855F7)
}

fun getStatusColor(status: String) = when (status) {
    "Done" -> Color(0xFF10B981)
    else -> Color(0xFFF59E0B)
}

@Composable
fun SettingsScreen() {
    val scrollState = rememberScrollState()
    
    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(scrollState)
                .drawVerticalScrollbar(scrollState),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Settings", style = MaterialTheme.typography.headlineLarge.copy(color = Color.White, fontWeight = FontWeight.Bold))
            }
            
            Text("Manage background checks and notifications", color = TextGrey, fontSize = 14.sp)

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(ElectricViolet))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Background Check Active", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Smart reminder service is monitoring your locations and time", color = TextGrey, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1E293B))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.AccessTime, contentDescription = null, tint = SecondaryTeal, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Next check in", color = TextGrey, fontSize = 12.sp)
                        Text("20 min", color = SecondaryTeal, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text("Notification Preview", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)

            // Collapsed Notification Mockup
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.linearGradient(listOf(ElectricViolet, SecondaryTeal))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Smart Reminder", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("now", color = TextGrey, fontSize = 12.sp)
                        }
                        Text("Alert: You have a pending reminder", color = TextGrey, fontSize = 13.sp)
                    }
                }
            }

            // Expanded Notification Mockup
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.linearGradient(listOf(ElectricViolet, SecondaryTeal))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Smart Reminder", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("now", color = TextGrey, fontSize = 12.sp)
                        }
                        Text("Alert: You have a pending reminder", color = TextGrey, fontSize = 13.sp)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1E293B))
                        .padding(16.dp)
                ) {
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "Submit documents to the office",
                                modifier = Modifier.weight(1f),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                StatusChip("high", getPriorityColor("High"))
                                StatusChip("work", getCategoryColor("Work"))
                                StatusChip("pending", getStatusColor("Pending"))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Need to submit all marksheets and certificates to the exam department", color = TextGrey, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AccessTime, contentDescription = null, tint = TextGrey, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("23/03/2026, 12:30 PM", color = TextGrey, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Place, contentDescription = null, tint = SecondaryTeal, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("37.4219983, -122.084", color = SecondaryTeal, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { }) {
                        Text("Mark Done", color = SecondaryTeal, fontSize = 12.sp)
                    }
                    TextButton(onClick = { }) {
                        Text("Delete", color = Color(0xFFEF4444), fontSize = 12.sp)
                    }
                }
            }

            Text("Preferences", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)

            PreferenceItem(Icons.Default.Notifications, "Notification Sound", "On")
            PreferenceItem(Icons.Default.FlashOn, "Haptic Feedback", "On")
            PreferenceItem(Icons.Default.AccessTime, "Check Interval", "20 min")
            PreferenceItem(Icons.Default.Place, "Location Accuracy", "High")
            
            Spacer(modifier = Modifier.height(80.dp)) // Extra space for bottom bar
        }
    }
}

@Composable
fun PreferenceItem(icon: ImageVector, title: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GlassWhite)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(title, color = Color.White, fontSize = 14.sp)
        }
        Text(value, color = SecondaryTeal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun BottomNavigationBar(currentRoute: String, onNavigate: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .height(80.dp)
            .clip(RoundedCornerShape(40.dp))
            .background(Color(0xCC0F172A))
            .border(0.5.dp, Color(0x40FFFFFF), RoundedCornerShape(40.dp)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(Icons.Default.Add, "Add", currentRoute == "add") { onNavigate("add") }
            NavItem(Icons.AutoMirrored.Filled.List, "Reminders", currentRoute == "view") { onNavigate("view") }
            NavItem(Icons.Default.Settings, "Settings", currentRoute == "settings") { onNavigate("settings") }
        }
    }
}

@Composable
fun NavItem(icon: ImageVector, label: String, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor by animateColorAsState(if (isSelected) ElectricViolet else Color.Transparent, label = "bgColor")
    val contentColor by animateColorAsState(if (isSelected) Color.White else TextGrey, label = "contentColor")
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(24.dp))
        Text(label, color = contentColor, fontSize = 12.sp)
    }
}
