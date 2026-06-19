package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.*
import com.example.viewmodel.StudentViewModel
import java.text.SimpleDateFormat
import java.util.*

enum class StudentTab(val title: String) {
    DASHBOARD("Overview"),
    TIMETABLE("Timetable"),
    TASKS("Tasks"),
    ATTENDANCE("Attendance"),
    LIFE("Life & Diary")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: StudentViewModel,
    modifier: Modifier = Modifier
) {
    var currentTab by remember { mutableStateOf(StudentTab.DASHBOARD) }

    // Observe Room data sources reactively
    val scheduleItems by viewModel.scheduleItems.collectAsStateWithLifecycle()
    val tasks by viewModel.studentTasks.collectAsStateWithLifecycle()
    val attendance by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val activities by viewModel.activityLogs.collectAsStateWithLifecycle()
    val journals by viewModel.dailyJournals.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = "School Logo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "Student Planner",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("navigation_bar"),
                containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
                windowInsets = WindowInsets.navigationBars
            ) {
                StudentTab.values().forEach { tab ->
                    val selected = currentTab == tab
                    val icon = when (tab) {
                        StudentTab.DASHBOARD -> Icons.Rounded.Dashboard
                        StudentTab.TIMETABLE -> Icons.Rounded.EventNote
                        StudentTab.TASKS -> Icons.Rounded.Assignment
                        StudentTab.ATTENDANCE -> Icons.Rounded.CheckCircle
                        StudentTab.LIFE -> Icons.Rounded.Favorite
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentTab = tab },
                        icon = { Icon(imageVector = icon, contentDescription = tab.title) },
                        label = { Text(tab.title, fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "PanelTransition"
            ) { targetTab ->
                when (targetTab) {
                    StudentTab.DASHBOARD -> {
                        DashboardOverviewPanel(
                            scheduleItems = scheduleItems,
                            tasks = tasks,
                            attendance = attendance,
                            journals = journals,
                            onNavigateToTab = { currentTab = it }
                        )
                    }
                    StudentTab.TIMETABLE -> {
                        TimetablePanel(
                            scheduleItems = scheduleItems,
                            onAddItem = { subject, day, start, end, room, teacher ->
                                viewModel.addScheduleItem(subject, day, start, end, room, teacher)
                            },
                            onDeleteItem = { viewModel.deleteScheduleItem(it) }
                        )
                    }
                    StudentTab.TASKS -> {
                        TasksPanel(
                            tasks = tasks,
                            onToggleComplete = { viewModel.toggleTaskCompletion(it) },
                            onDeleteTask = { viewModel.deleteStudentTask(it) },
                            onAddTask = { title, desc, days, subject, priority ->
                                val dueMillis = System.currentTimeMillis() + (days * 24 * 60 * 60 * 1000L)
                                viewModel.addStudentTask(title, desc, dueMillis, subject, priority)
                            }
                        )
                    }
                    StudentTab.ATTENDANCE -> {
                        AttendancePanel(
                            attendanceRecords = attendance,
                            onAddRecord = { dateStr, subject, status ->
                                viewModel.addAttendanceRecord(dateStr, subject, status)
                            },
                            onDeleteRecord = { viewModel.deleteAttendanceRecord(it) }
                        )
                    }
                    StudentTab.LIFE -> {
                        LifeAndDiaryPanel(
                            activityLogs = activities,
                            dailyJournals = journals,
                            onAddActivity = { title, desc, cat, duration ->
                                viewModel.addActivityLog(title, desc, cat, duration)
                            },
                            onDeleteActivity = { viewModel.deleteActivityLog(it) },
                            onSaveJournal = { dateStr, notes, rating ->
                                viewModel.saveDailyJournal(dateStr, notes, rating)
                            },
                            onDeleteJournal = { viewModel.deleteDailyJournal(it) }
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 1. DASHBOARD PANEL
// ----------------------------------------------------
@Composable
fun DashboardOverviewPanel(
    scheduleItems: List<ScheduleItem>,
    tasks: List<StudentTask>,
    attendance: List<AttendanceRecord>,
    journals: List<DailyJournal>,
    onNavigateToTab: (StudentTab) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Image Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_student_dashboard_hero),
                    contentDescription = "Workspace banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Linear gradient over image to ensure readable text
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Hello, Student!",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    )
                    Text(
                        text = "Welcome to your digital workspace. Stay on track!",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    )
                }
            }
        }

        // Metrics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Task Completion widget
                val completed = tasks.count { it.isCompleted }
                val total = tasks.size
                val taskProgress = if (total > 0) completed.toFloat() / total else 0f
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTab(StudentTab.TASKS) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.AssignmentTurnedIn,
                            contentDescription = "Tasks",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tasks Progress",
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "$completed / $total Done",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { taskProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        )
                    }
                }

                // Attendance Average widget
                val presents = attendance.count { it.status == "Present" }
                val totalAtt = attendance.size
                val attendanceRate = if (totalAtt > 0) (presents.toFloat() / totalAtt) * 100 else null
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTab(StudentTab.ATTENDANCE) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Percent,
                            contentDescription = "Attendance",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Attendance Rate",
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                        Text(
                            text = if (attendanceRate != null) "${attendanceRate.toInt()}% Present" else "No Logs",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { if (attendanceRate != null) attendanceRate / 100f else 0f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                        )
                    }
                }
            }
        }

        // Today's classes section
        item {
            val sdf = SimpleDateFormat("EEEE", Locale.US)
            val currentDay = sdf.format(Date()) // e.g. "Monday"
            val todayClasses = scheduleItems.filter { it.dayOfWeek.equals(currentDay, ignoreCase = true) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Today's Schedule",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Classes scheduled for $currentDay",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                        Button(
                            onClick = { onNavigateToTab(StudentTab.TIMETABLE) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text("Full Week", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (todayClasses.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🎉 Hooray! No classes scheduled for today.",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                    } else {
                        todayClasses.forEach { classItem ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .background(
                                        MaterialTheme.colorScheme.background,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MenuBook,
                                            contentDescription = "Subject Class Logo",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = classItem.subjectName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${classItem.roomNumber} • ${classItem.teacher}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Text(
                                    text = classItem.startTime,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }
        }

        // Reflection overview
        item {
            val moodRating = if (journals.isNotEmpty()) journals.first().moodRating else null
            val recentNote = if (journals.isNotEmpty()) journals.first().notes else "No reflections logged yet. Keep track of how your week is going."
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToTab(StudentTab.LIFE) },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Latest Reflection",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Row {
                            if (moodRating != null) {
                                repeat(5) { index ->
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = "Star $index",
                                        tint = if (index < moodRating) Color(0xFFFFD700) else Color.LightGray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = recentNote,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// 2. TIMETABLE PANEL
// ----------------------------------------------------
@Composable
fun TimetablePanel(
    scheduleItems: List<ScheduleItem>,
    onAddItem: (String, String, String, String, String, String) -> Unit,
    onDeleteItem: (ScheduleItem) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedFilterDay by remember { mutableStateOf("Monday") }

    val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Timetable Schedule",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Class")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Class")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Days of week sliding horizontal selector
        ScrollableTabRow(
            selectedTabIndex = daysOfWeek.indexOf(selectedFilterDay).coerceAtLeast(0),
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            divider = {},
            indicator = {}
        ) {
            daysOfWeek.forEach { day ->
                val isSelected = day == selectedFilterDay
                Tab(
                    selected = isSelected,
                    onClick = { selectedFilterDay = day },
                    text = {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = day.take(3), // Mon, Tue, etc.
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Classes for current day
        val filteredList = scheduleItems.filter { it.dayOfWeek == selectedFilterDay }

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.EventAvailable,
                        contentDescription = "No classes",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No classes on $selectedFilterDay!",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "Use the add button at top to create classes.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredList) { classItem ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = classItem.subjectName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Instructor: ${classItem.teacher}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = "Time",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${classItem.startTime} - ${classItem.endTime}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Room,
                                            contentDescription = "Venue",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = classItem.roomNumber,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { onDeleteItem(classItem) },
                                modifier = Modifier.testTag("delete_class_${classItem.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete Class",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Class Dialog Overlay
    if (showAddDialog) {
        var inputSubject by remember { mutableStateOf("") }
        var inputDay by remember { mutableStateOf(selectedFilterDay) }
        var inputStart by remember { mutableStateOf("09:00 AM") }
        var inputEnd by remember { mutableStateOf("10:30 AM") }
        var inputRoom by remember { mutableStateOf("") }
        var inputTeacher by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .background(MaterialTheme.colorScheme.surface),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Add Classroom Lecture",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = inputSubject,
                        onValueChange = { inputSubject = it },
                        label = { Text("Subject Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Day selection
                    var dropdownExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = inputDay,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Day of Week") },
                            trailingIcon = {
                                IconButton(onClick = { dropdownExpanded = true }) {
                                    Icon(Icons.Filled.ArrowDropDown, contentDescription = "Choose Day")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            daysOfWeek.forEach { d ->
                                DropdownMenuItem(
                                    text = { Text(d) },
                                    onClick = {
                                        inputDay = d
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = inputStart,
                            onValueChange = { inputStart = it },
                            label = { Text("Start Time") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = inputEnd,
                            onValueChange = { inputEnd = it },
                            label = { Text("End Time") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = inputRoom,
                        onValueChange = { inputRoom = it },
                        label = { Text("Room/Location") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = inputTeacher,
                        onValueChange = { inputTeacher = it },
                        label = { Text("Teacher/Professor") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showAddDialog = false }) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (inputSubject.isNotBlank()) {
                                    onAddItem(
                                        inputSubject,
                                        inputDay,
                                        inputStart,
                                        inputEnd,
                                        if (inputRoom.isBlank()) "TBD" else inputRoom,
                                        if (inputTeacher.isBlank()) "TBD" else inputTeacher
                                    )
                                    showAddDialog = false
                                }
                            }
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 3. TASKS PANEL
// ----------------------------------------------------
@Composable
fun TasksPanel(
    tasks: List<StudentTask>,
    onToggleComplete: (StudentTask) -> Unit,
    onDeleteTask: (StudentTask) -> Unit,
    onAddTask: (String, String, Int, String, String) -> Unit
) {
    var showAddTaskDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Homework & Study Tasks",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Stay ahead of your assignment deadlines",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            }
            Button(
                onClick = { showAddTaskDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(2.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Task")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Task")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (tasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.PlaylistAddCheck,
                        contentDescription = "No homework",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "All tasks caught up!",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "Nice job! Rest up or log extracurriculars.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(tasks) { task ->
                    val daysRemaining = ((task.dueDateMillis - System.currentTimeMillis()) / (24 * 60 * 60 * 1000L)).toInt()
                    val deadlineText = when {
                        daysRemaining < 0 -> "Overdue by ${-daysRemaining}d"
                        daysRemaining == 0 -> "Due Today"
                        daysRemaining == 1 -> "Due Tomorrow"
                        else -> "Due in $daysRemaining days"
                    }
                    val deadlineColor = when {
                        task.isCompleted -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        daysRemaining <= 1 -> MaterialTheme.colorScheme.error
                        daysRemaining <= 3 -> Color(255, 127, 80) // coral/orange
                        else -> MaterialTheme.colorScheme.primary
                    }

                    val priorityColor = when (task.priority) {
                        "High" -> Color(0xFFD32F2F)
                        "Medium" -> Color(0xFFF57C00)
                        else -> Color(0xFF388E3C)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (task.isCompleted) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            }
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.Top
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { onToggleComplete(task) },
                                    modifier = Modifier.testTag("checkbox_task_${task.id}")
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = task.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = if (task.isCompleted) {
                                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(priorityColor.copy(alpha = 0.15f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = task.priority,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = priorityColor
                                            )
                                        }
                                    }
                                    if (task.subjectName.isNotBlank()) {
                                        Text(
                                            text = "Subject: ${task.subjectName}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                        )
                                    }
                                    if (task.description.isNotBlank()) {
                                        Text(
                                            text = task.description,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (task.isCompleted) 0.5f else 0.75f),
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = deadlineText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = deadlineColor
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteTask(task) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete task",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddTaskDialog) {
        var inputTitle by remember { mutableStateOf("") }
        var inputDesc by remember { mutableStateOf("") }
        var inputSubject by remember { mutableStateOf("") }
        var inputPriority by remember { mutableStateOf("Medium") }
        var daysSliderState by remember { mutableStateOf(2f) }

        val prioritiesList = listOf("High", "Medium", "Low")

        Dialog(onDismissRequest = { showAddTaskDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .background(MaterialTheme.colorScheme.surface),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Add Assignment Task",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = inputTitle,
                        onValueChange = { inputTitle = it },
                        label = { Text("Task / Homework Title") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = inputDesc,
                        onValueChange = { inputDesc = it },
                        label = { Text("Description / Study notes") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = inputSubject,
                        onValueChange = { inputSubject = it },
                        label = { Text("Subject (e.g. Maths, Chemistry)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Priority Chip Row
                    Text("Deadline Priority Level", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        prioritiesList.forEach { p ->
                            val isSelected = p == inputPriority
                            FilterChip(
                                selected = isSelected,
                                onClick = { inputPriority = p },
                                label = { Text(p) }
                            )
                        }
                    }

                    // Simple dead-proof Due Date Slider selector (prevents android calendar date picker failures)
                    Text("Due Timeline: ${daysSliderState.toInt()} days", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Slider(
                        value = daysSliderState,
                        onValueChange = { daysSliderState = it },
                        valueRange = 0f..14f,
                        steps = 13
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showAddTaskDialog = false }) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (inputTitle.isNotBlank()) {
                                    onAddTask(
                                        inputTitle,
                                        inputDesc,
                                        daysSliderState.toInt(),
                                        inputSubject,
                                        inputPriority
                                    )
                                    showAddTaskDialog = false
                                }
                            }
                        ) {
                            Text("Add")
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 4. ATTENDANCE PANEL
// ----------------------------------------------------
@Composable
fun AttendancePanel(
    attendanceRecords: List<AttendanceRecord>,
    onAddRecord: (String, String, String) -> Unit,
    onDeleteRecord: (AttendanceRecord) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Attendance Records",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Track your lecture participation rate",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            }
            Button(
                onClick = { showDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Log Attendance")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Log Work")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large stats header
        val total = attendanceRecords.size
        val presentCount = attendanceRecords.count { it.status == "Present" }
        val absentCount = attendanceRecords.count { it.status == "Absent" }
        val attendancePercent = if (total > 0) (presentCount.toFloat() / total) * 100 else 0.0

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Participation Rate",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = String.format("%.1f%%", attendancePercent),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Present", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "$presentCount",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF388E3C)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Absent", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "$absentCount",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFD32F2F)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (attendanceRecords.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.HowToReg,
                        contentDescription = "No logs",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No attendance stamps yet",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "Log subject check-ins to monitor compliance.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(attendanceRecords) { record ->
                    val color = when (record.status) {
                        "Present" -> Color(0xFFE8F5E9)
                        "Absent" -> Color(0xFFFFEBEE)
                        else -> Color(0xFFFFF3E0)
                    }
                    val textColor = when (record.status) {
                        "Present" -> Color(0xFF2E7D32)
                        "Absent" -> Color(0xFFC62828)
                        else -> Color(0xFFEF6C00)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = record.subjectName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = record.dateString,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                                )
                            }

                            Row(
                                modifier = Modifier,
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(color)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = record.status,
                                        color = textColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                        )
                                }
                                IconButton(onClick = { onDeleteRecord(record) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove record",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var subjectInput by remember { mutableStateOf("") }
        var selectedStatus by remember { mutableStateOf("Present") }
        var dropdownExpanded by remember { mutableStateOf(false) }

        val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        var dateInput by remember { mutableStateOf(todayDate) }

        Dialog(onDismissRequest = { showDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .background(MaterialTheme.colorScheme.surface),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Log Lesson Attendance",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = subjectInput,
                        onValueChange = { subjectInput = it },
                        label = { Text("Subject / Lecture Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = dateInput,
                        onValueChange = { dateInput = it },
                        label = { Text("Occurrence Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Status", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Present", "Absent", "Excused").forEach { status ->
                            val selected = status == selectedStatus
                            FilterChip(
                                selected = selected,
                                onClick = { selectedStatus = status },
                                label = { Text(status) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showDialog = false }) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (subjectInput.isNotBlank()) {
                                    onAddRecord(
                                        dateInput,
                                        subjectInput,
                                        selectedStatus
                                    )
                                    showDialog = false
                                }
                            }
                        ) {
                            Text("Log")
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 5. LIFE ACTIVITY & DIARY PANEL
// ----------------------------------------------------
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun LifeAndDiaryPanel(
    activityLogs: List<ActivityLog>,
    dailyJournals: List<DailyJournal>,
    onAddActivity: (String, String, String, Int) -> Unit,
    onDeleteActivity: (ActivityLog) -> Unit,
    onSaveJournal: (String, String, Int) -> Unit,
    onDeleteJournal: (DailyJournal) -> Unit
) {
    var activeSubTab by remember { mutableStateOf("Diary") } // "Diary" or "Activities"
    var showActivityDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Segmented selector at top for Sub tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            listOf("Diary", "Activities").forEach { st ->
                val isSelected = st == activeSubTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(26.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { activeSubTab = st }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = st,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeSubTab == "Diary") {
            // Reflected daily logs
            val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            var selectedNotesDate by remember { mutableStateOf(todayDate) }

            // Check if there is an existing entry for this selected date
            val existingJournal = dailyJournals.find { it.dateString == selectedNotesDate }
            var notebookText by remember(selectedNotesDate, existingJournal) {
                mutableStateOf(existingJournal?.notes ?: "")
            }
            var moodRating by remember(selectedNotesDate, existingJournal) {
                mutableStateOf(existingJournal?.moodRating ?: 5)
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Daily Reflections Journal",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Writing regular logs helps clear student anxiety and track wellness metrics.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Reflecting for Day: $selectedNotesDate",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("How are you feeling today?", fontWeight = FontWeight.Medium, fontSize = 13.sp)

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            repeat(5) { index ->
                                val starValue = index + 1
                                IconButton(
                                    onClick = { moodRating = starValue },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = "Rating $starValue",
                                        tint = if (starValue <= moodRating) Color(0xFFFFD700) else Color.LightGray.copy(alpha = 0.8f),
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = notebookText,
                            onValueChange = { notebookText = it },
                            placeholder = { Text("What did you learn today? What went well?") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            maxLines = 6
                        )

                        Button(
                            onClick = {
                                onSaveJournal(selectedNotesDate, notebookText, moodRating)
                            },
                            modifier = Modifier.align(Alignment.End),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Save Reflection Log")
                        }
                    }
                }

                item {
                    Text(
                        text = "Past Reflection Logs",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                if (dailyJournals.isEmpty()) {
                    item {
                        Text(
                            text = "No history log available. Start writing now!",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                } else {
                    items(dailyJournals) { log ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = log.dateString,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row {
                                        repeat(5) { index ->
                                            Icon(
                                                imageVector = Icons.Filled.Star,
                                                contentDescription = "Star rating",
                                                tint = if (index < log.moodRating) Color(0xFFFFD700) else Color.LightGray,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = log.notes,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                                    IconButton(onClick = { onDeleteJournal(log) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Delete",
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

        } else {
            // Activities Tab
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Extracurricular Activities",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Button(
                    onClick = { showActivityDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Activity")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (activityLogs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.FitnessCenter,
                            contentDescription = "No sports",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No activities logged yet",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "Log sports, student coding club sessions, and hobbies.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(activityLogs) { log ->
                        val (bgColor, icon) = when (log.category) {
                            "Sports" -> Pair(Color(0xFFE3F2FD), Icons.Rounded.SportsSoccer)
                            "Study" -> Pair(Color(0xFFF3E5F5), Icons.Rounded.MenuBook)
                            "Wellness" -> Pair(Color(0xFFE8F5E9), Icons.Rounded.SelfImprovement)
                            "Club" -> Pair(Color(0xFFFFF3E0), Icons.Rounded.Groups)
                            else -> Pair(Color(0xFFECEFF1), Icons.Rounded.Star)
                        }

                        val themeCategoryColor = when (log.category) {
                            "Sports" -> Color(0xFF1E88E5)
                            "Study" -> Color(0xFF8E24AA)
                            "Wellness" -> Color(0xFF43A047)
                            "Club" -> Color(0xFFFB8C00)
                            else -> Color(0xFF546E7A)
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(bgColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = "Category Icon",
                                            tint = themeCategoryColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = log.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = log.category,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = themeCategoryColor
                                            )
                                            Text(
                                                text = "• ${log.durationMinutes} minutes",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                            )
                                        }
                                        if (log.description.isNotBlank()) {
                                            Text(
                                                text = log.description,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                                modifier = Modifier.padding(top = 4.dp),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                IconButton(onClick = { onDeleteActivity(log) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showActivityDialog) {
        var inputTitle by remember { mutableStateOf("") }
        var inputDesc by remember { mutableStateOf("") }
        var selectedCat by remember { mutableStateOf("Sports") }
        var dropdownExpanded by remember { mutableStateOf(false) }
        var inputDuration by remember { mutableStateOf("45") }

        val catsList = listOf("Sports", "Study", "Wellness", "Club", "Other")

        Dialog(onDismissRequest = { showActivityDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .background(MaterialTheme.colorScheme.surface),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Log Activities Info",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = inputTitle,
                        onValueChange = { inputTitle = it },
                        label = { Text("Activity Title (e.g. Karate Class)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = inputDesc,
                        onValueChange = { inputDesc = it },
                        label = { Text("Activity Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = inputDuration,
                            onValueChange = { inputDuration = it },
                            label = { Text("Duration (mins)") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("Category Tag", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        catsList.forEach { c ->
                            val isSelected = c == selectedCat
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCat = c },
                                label = { Text(c) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showActivityDialog = false }) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (inputTitle.isNotBlank()) {
                                    val duration = inputDuration.toIntOrNull() ?: 30
                                    onAddActivity(
                                        inputTitle,
                                        inputDesc,
                                        selectedCat,
                                        duration
                                    )
                                    showActivityDialog = false
                                }
                            }
                        ) {
                            Text("Save Log")
                        }
                    }
                }
            }
        }
    }
}
