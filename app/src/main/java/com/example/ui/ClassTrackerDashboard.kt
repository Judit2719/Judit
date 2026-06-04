package com.example.ui

import android.app.Application
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ClassDate
import com.example.data.Subject
import com.example.viewmodel.SubjectViewModel
import com.example.viewmodel.SubjectStats
import java.text.SimpleDateFormat
import java.util.*

// Selection of gorgeous Material-grade hex colors for classes
val CLASS_COLORS = listMapOf(
    "Indigo" to "#6366F1",
    "Blue" to "#3B82F6",
    "Emerald" to "#10B981",
    "Amber" to "#F59E0B",
    "Crimson" to "#EF4444",
    "Purple" to "#8B5CF6",
    "Pink" to "#EC4899",
    "Teal" to "#14B8A6"
)

// Geometric Balance Theme definitions
val GEO_BG = Color(0xFFFEF7FF)
val GEO_TEXT_PRIMARY = Color(0xFF1D1B20)
val GEO_TEXT_SECONDARY = Color(0xFF49454F)
val GEO_HEADER_SURFACE = Color(0xFFF3EDF7)
val GEO_CARD_BORDER = Color(0xFFCAC4D0)
val GEO_HIGHLIGHT_BG = Color(0xFFEADDFF)
val GEO_HIGHLIGHT_BORDER = Color(0xFFD0BCFF)
val GEO_HIGHLIGHT_TEXT = Color(0xFF21005D)
val GEO_FAB_BG = Color(0xFFE8DEF8)
val GEO_FAB_TEXT = Color(0xFF21005D)
val GEO_NAV_BAR_BORDER = Color(0xFFE6E1E5)
val GEO_PRIMARY_BRAND = Color(0xFF6750A4)

fun listMapOf(vararg pairs: Pair<String, String>): List<Pair<String, Color>> {
    return pairs.map { it.first to Color(android.graphics.Color.parseColor(it.second)) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassTrackerDashboard(
    viewModel: SubjectViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val subjects by viewModel.subjects.collectAsState()
    val allClassDates by viewModel.allClassDates.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()
    val selectedSubjectId by viewModel.selectedSubjectDetailId.collectAsState()
    val selectedDayClassDates by viewModel.selectedDayClassDates.collectAsState()

    var showAddSubjectDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(GEO_BG),
        containerColor = GEO_BG,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "My Classes",
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp,
                        color = GEO_TEXT_PRIMARY
                    )
                },
                navigationIcon = {
                    if (selectedSubjectId != null) {
                        IconButton(
                            onClick = { viewModel.viewSubjectDetail(null) },
                            modifier = Modifier.testTag("back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = GEO_TEXT_PRIMARY
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "Academic Icon",
                            tint = GEO_PRIMARY_BRAND,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                },
                actions = {
                    // Quick overview metric
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .background(GEO_HEADER_SURFACE, RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${subjects.size} Class${if (subjects.size == 1) "" else "es"}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GEO_PRIMARY_BRAND
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = GEO_BG
                )
            )
        },
        bottomBar = {
            if (selectedSubjectId == null) {
                NavigationBar(
                    containerColor = GEO_HEADER_SURFACE,
                    tonalElevation = 0.dp,
                    modifier = Modifier.navigationBarsPadding().border(width = 0.5.dp, color = GEO_NAV_BAR_BORDER)
                ) {
                    NavigationBarItem(
                        selected = activeTab == 0,
                        onClick = { viewModel.selectTab(0) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GEO_HIGHLIGHT_TEXT,
                            selectedTextColor = GEO_TEXT_PRIMARY,
                            indicatorColor = GEO_FAB_BG,
                            unselectedIconColor = GEO_TEXT_SECONDARY,
                            unselectedTextColor = GEO_TEXT_SECONDARY
                        ),
                        icon = {
                            Icon(
                                imageVector = if (activeTab == 0) Icons.Default.CalendarMonth else Icons.Outlined.CalendarMonth,
                                contentDescription = "Calendar Tracker"
                            )
                        },
                        label = { Text("Tracker", fontWeight = if (activeTab == 0) FontWeight.Bold else FontWeight.Medium) }
                    )
                    NavigationBarItem(
                        selected = activeTab == 1,
                        onClick = { viewModel.selectTab(1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GEO_HIGHLIGHT_TEXT,
                            selectedTextColor = GEO_TEXT_PRIMARY,
                            indicatorColor = GEO_FAB_BG,
                            unselectedIconColor = GEO_TEXT_SECONDARY,
                            unselectedTextColor = GEO_TEXT_SECONDARY
                        ),
                        icon = {
                            Icon(
                                imageVector = if (activeTab == 1) Icons.Default.ListAlt else Icons.Outlined.ListAlt,
                                contentDescription = "Subjects list"
                            )
                        },
                        label = { Text("Classes", fontWeight = if (activeTab == 1) FontWeight.Bold else FontWeight.Medium) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedSubjectId == null) {
                FloatingActionButton(
                    onClick = { showAddSubjectDialog = true },
                    containerColor = GEO_FAB_BG,
                    contentColor = GEO_FAB_TEXT,
                    shape = RoundedCornerShape(16.dp),
                    elevation = FloatingActionButtonDefaults.elevation(4.dp),
                    modifier = Modifier.testTag("add_subject_fab")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Class", tint = GEO_FAB_TEXT)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Class", fontWeight = FontWeight.Bold, color = GEO_FAB_TEXT)
                    }
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = GEO_BG
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (selectedSubjectId != null) {
                    val subject = subjects.find { it.id == selectedSubjectId }
                    if (subject != null) {
                        SubjectDetailScreen(
                            subject = subject,
                            classDates = allClassDates,
                            viewModel = viewModel
                        )
                    } else {
                        viewModel.viewSubjectDetail(null)
                    }
                } else {
                    when (activeTab) {
                        0 -> TrackerTabScreen(
                            selectedDate = selectedDate,
                            allClassDates = allClassDates,
                            subjects = subjects,
                            selectedDayClassDates = selectedDayClassDates,
                            viewModel = viewModel
                        )
                        1 -> SubjectsTabScreen(
                            subjects = subjects,
                            allClassDates = allClassDates,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }

    if (showAddSubjectDialog) {
        AddSubjectDialog(
            viewModel = viewModel,
            onDismiss = { showAddSubjectDialog = false }
        )
    }
}

@Composable
fun TrackerTabScreen(
    selectedDate: String,
    allClassDates: List<ClassDate>,
    subjects: List<Subject>,
    selectedDayClassDates: List<Pair<ClassDate, Subject>>,
    viewModel: SubjectViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // High visibility calendar wrapper card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .border(BorderStroke(1.dp, GEO_CARD_BORDER), RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Calendar Schedule",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GEO_TEXT_PRIMARY,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                MonthlyCalendar(
                    selectedDateStr = selectedDate,
                    allClassDates = allClassDates,
                    subjects = subjects,
                    onDateSelected = { clicked -> viewModel.selectDate(clicked) }
                )
            }
        }

        // Today's Date Panel and Class list header
        val formattedDate = remember(selectedDate) {
            try {
                val inputSdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val outputSdf = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.US)
                val parsed = inputSdf.parse(selectedDate)
                parsed?.let { outputSdf.format(it) } ?: selectedDate
            } catch (e: Exception) {
                selectedDate
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Schedule For",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GEO_TEXT_SECONDARY
                )
                Text(
                    text = formattedDate,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = GEO_TEXT_PRIMARY
                )
            }

            Box(
                modifier = Modifier
                    .background(GEO_HEADER_SURFACE, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${selectedDayClassDates.size} Session${if (selectedDayClassDates.size == 1) "" else "s"}",
                    color = GEO_PRIMARY_BRAND,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (selectedDayClassDates.isEmpty()) {
            EmptyScheduleState()
        } else {
            selectedDayClassDates.forEach { (classDate, subject) ->
                ClassDateCardRow(
                    classDate = classDate,
                    subject = subject,
                    viewModel = viewModel
                )
            }
        }
        
        Spacer(modifier = Modifier.height(72.dp)) // padding for FAB
    }
}

@Composable
fun ClassDateCardRow(
    classDate: ClassDate,
    subject: Subject,
    viewModel: SubjectViewModel
) {
    val accentColor = Color(android.graphics.Color.parseColor(subject.colorHex))
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(BorderStroke(1.dp, GEO_CARD_BORDER), RoundedCornerShape(24.dp))
            .clickable { viewModel.viewSubjectDetail(subject.id) },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .height(IntrinsicSize.Min)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Visual dynamic color indicator band
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(6.dp)
                    .background(accentColor)
            )

            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(accentColor.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = subject.code,
                                color = accentColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        Text(
                            text = "Room: ${subject.room}",
                            color = GEO_TEXT_SECONDARY,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = subject.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (classDate.isCompleted) GEO_TEXT_SECONDARY else GEO_TEXT_PRIMARY,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Time",
                            tint = GEO_TEXT_SECONDARY,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${classDate.startTime} - ${classDate.endTime}",
                            color = GEO_TEXT_SECONDARY,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (classDate.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier
                                .background(GEO_HEADER_SURFACE, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notes,
                                contentDescription = "Notes",
                                tint = GEO_TEXT_SECONDARY,
                                modifier = Modifier
                                    .size(12.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = classDate.notes,
                                color = GEO_TEXT_PRIMARY,
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { viewModel.toggleClassDateCompletion(classDate) },
                    modifier = Modifier.testTag("attendance_${classDate.id}")
                ) {
                    if (classDate.isCompleted) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Attended",
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(28.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Circle,
                            contentDescription = "Pending Class",
                            tint = GEO_TEXT_SECONDARY,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyScheduleState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(modifier = Modifier.size(120.dp)) {
            val w = size.width
            val h = size.height

            // Stack of books
            val bookColor1 = Color(0xFF6750A4)
            val bookColor2 = Color(0xFFEADDFF)
            val accentCover = Color(0xFFFFD700)

            // Bottom Book
            drawRoundRect(
                color = bookColor1,
                topLeft = Offset(w * 0.15f, h * 0.55f),
                size = Size(w * 0.7f, h * 0.2f),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            // Bottom Book Page line
            drawRect(
                color = Color.White.copy(alpha = 0.9f),
                topLeft = Offset(w * 0.18f, h * 0.70f),
                size = Size(w * 0.64f, h * 0.03f)
            )

            // Top Book (tilted)
            drawRoundRect(
                color = bookColor2,
                topLeft = Offset(w * 0.22f, h * 0.38f),
                size = Size(w * 0.56f, h * 0.18f),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            // Top Book Page line
            drawRect(
                color = Color.White.copy(alpha = 0.9f),
                topLeft = Offset(w * 0.24f, h * 0.51f),
                size = Size(w * 0.52f, h * 0.03f)
            )

            // Highlight bookmark on top book
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.45f, h * 0.56f)
                    lineTo(w * 0.5f, h * 0.68f)
                    lineTo(w * 0.55f, h * 0.56f)
                },
                color = accentCover
            )

            // Floating stars
            drawCircle(
                color = Color(0xFFFFD700),
                radius = 4.dp.toPx(),
                center = Offset(w * 0.85f, h * 0.25f)
            )
            drawCircle(
                color = Color(0xFFFFD700),
                radius = 3.dp.toPx(),
                center = Offset(w * 0.15f, h * 0.35f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Clean Slate!",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = GEO_TEXT_PRIMARY,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "No classes scheduled on this date. Grab a snack, read a book, or enjoy some study-free downtime!",
            fontSize = 13.sp,
            color = GEO_TEXT_SECONDARY,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

@Composable
fun SubjectsTabScreen(
    subjects: List<Subject>,
    allClassDates: List<ClassDate>,
    viewModel: SubjectViewModel
) {
    if (subjects.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.School,
                contentDescription = "No classes",
                tint = GEO_TEXT_SECONDARY,
                modifier = Modifier.size(80.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No classes added yet",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = GEO_TEXT_PRIMARY
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Click the 'Add Class' button below to add your courses and generate schedules in calendar format.",
                fontSize = 13.sp,
                color = GEO_TEXT_SECONDARY,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "My Classes",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = GEO_TEXT_PRIMARY,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            subjects.forEach { subject ->
                val stats = viewModel.getStatsForSubject(subject.id, allClassDates)
                SubjectRowCard(
                    subject = subject,
                    stats = stats,
                    onSelect = { viewModel.viewSubjectDetail(subject.id) }
                )
            }

            Spacer(modifier = Modifier.height(80.dp)) // Safe padding for FAB
        }
    }
}

@Composable
fun SubjectRowCard(
    subject: Subject,
    stats: SubjectStats,
    onSelect: () -> Unit
) {
    val cardColor = Color(android.graphics.Color.parseColor(subject.colorHex))
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .border(BorderStroke(1.dp, GEO_CARD_BORDER), RoundedCornerShape(24.dp))
            .clickable { onSelect() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(cardColor.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = subject.code,
                                color = cardColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Room: ${subject.room}",
                            color = GEO_TEXT_SECONDARY,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = subject.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = GEO_TEXT_PRIMARY
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Details",
                    tint = GEO_TEXT_SECONDARY
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Instructor: ${subject.instructor}",
                fontSize = 12.sp,
                color = GEO_TEXT_SECONDARY
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Progress tracking
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Completion Status",
                    fontSize = 11.sp,
                    color = GEO_TEXT_SECONDARY,
                    fontWeight = FontWeight.SemiBold
                )
                
                Text(
                    text = "${stats.attendedClasses}/${stats.totalClasses} Classes (${stats.percentage}%)",
                    fontSize = 11.sp,
                    color = if (stats.percentage == 100 && stats.totalClasses > 0) Color(0xFF10B981) else GEO_TEXT_PRIMARY,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { if (stats.totalClasses > 0) stats.attendedClasses.toFloat() / stats.totalClasses else 0f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = cardColor,
                trackColor = GEO_HEADER_SURFACE
            )
        }
    }
}

@Composable
fun MonthlyCalendar(
    selectedDateStr: String,
    allClassDates: List<ClassDate>,
    subjects: List<Subject>,
    onDateSelected: (String) -> Unit
) {
    var calendarState by remember { mutableStateOf(Calendar.getInstance()) }
    
    val year = calendarState.get(Calendar.YEAR)
    val month = calendarState.get(Calendar.MONTH) // 0-indexed

    val monthDisplayName = remember(month, year) {
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.US)
        sdf.format(calendarState.time)
    }

    // Days in Month
    val daysInMonth = calendarState.getActualMaximum(Calendar.DAY_OF_MONTH)
    
    // Day of week of the 1st
    val firstDayCal = (calendarState.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
    val dayOfWeekOfFirst = firstDayCal.get(Calendar.DAY_OF_WEEK) // 1 = Sunday ... 7 = Saturday

    // Convert Sunday start -> Monday start or keep Sunday start
    // Let's use simple Sunday design:
    val leadingEmptyCells = dayOfWeekOfFirst - 1

    // Group class dates by day string for fast indicator rendering
    val classDatesByDate = remember(allClassDates) {
        allClassDates.groupBy { it.date }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Month Selector row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    val cloned = calendarState.clone() as Calendar
                    cloned.add(Calendar.MONTH, -1)
                    calendarState = cloned
                }
            ) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Prev Month", tint = GEO_TEXT_PRIMARY)
            }

            Text(
                text = monthDisplayName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = GEO_TEXT_PRIMARY
            )

            IconButton(
                onClick = {
                    val cloned = calendarState.clone() as Calendar
                    cloned.add(Calendar.MONTH, 1)
                    calendarState = cloned
                }
            ) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next Month", tint = GEO_TEXT_PRIMARY)
            }
        }

        // Days Header (S, M, T, W, T, F, S)
        val daysHeader = listOf("S", "M", "T", "W", "T", "F", "S")
        Row(modifier = Modifier.fillMaxWidth()) {
            daysHeader.forEach { dayName ->
                Text(
                    text = dayName,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GEO_TEXT_SECONDARY
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Grid cells
        val totalCells = leadingEmptyCells + daysInMonth
        val rows = (totalCells + 6) / 7

        Column(modifier = Modifier.fillMaxWidth()) {
            for (row in 0 until rows) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (col in 0..6) {
                        val cellIndex = row * 7 + col
                        val dayNumber = cellIndex - leadingEmptyCells + 1
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.1f),
                            contentAlignment = Alignment.Center
                        ) {
                            if (cellIndex >= leadingEmptyCells && dayNumber <= daysInMonth) {
                                val currentCellDateStr = String.format(
                                    Locale.US,
                                    "%04d-%02d-%02d",
                                    year,
                                    month + 1,
                                    dayNumber
                                )
                                val isSelected = currentCellDateStr == selectedDateStr
                                val dayClasses = classDatesByDate[currentCellDateStr] ?: emptyList()

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) GEO_PRIMARY_BRAND else Color.Transparent
                                        )
                                        .clickable { onDateSelected(currentCellDateStr) }
                                ) {
                                    Text(
                                        text = dayNumber.toString(),
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else GEO_TEXT_PRIMARY
                                    )

                                    if (dayClasses.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Get up to 3 distinct subject colors scheduled on this day
                                            val distinctColors = dayClasses
                                                .mapNotNull { classDate ->
                                                    subjects.find { it.id == classDate.subjectId }?.colorHex
                                                }
                                                .distinct()
                                                .take(3)
                                            
                                            distinctColors.forEach { hex ->
                                                val c = Color(android.graphics.Color.parseColor(hex))
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isSelected) Color.White else c)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectDetailScreen(
    subject: Subject,
    classDates: List<ClassDate>,
    viewModel: SubjectViewModel
) {
    val subjectColor = Color(android.graphics.Color.parseColor(subject.colorHex))
    val filteredDates = remember(classDates, subject.id) {
        classDates.filter { it.subjectId == subject.id }
    }
    val stats = remember(filteredDates) {
        viewModel.getStatsForSubject(subject.id, classDates)
    }

    var showAddSingleDateDialog by remember { mutableStateOf(false) }
    var classDateToEditNotes by remember { mutableStateOf<ClassDate?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Class Header Card
        Card(
            modifier = Modifier.fillMaxWidth().border(BorderStroke(1.dp, GEO_CARD_BORDER), RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .background(subjectColor.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = subject.code,
                                color = subjectColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = subject.name,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GEO_TEXT_PRIMARY
                        )
                    }

                    IconButton(
                        onClick = { viewModel.deleteSubject(subject) },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color(0xFFEF4444).copy(alpha = 0.08f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Class",
                            tint = Color(0xFFEF4444)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalDivider(color = GEO_NAV_BAR_BORDER, modifier = Modifier.padding(vertical = 4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "INSTRUCTOR",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = GEO_TEXT_SECONDARY
                        )
                        Text(
                            text = subject.instructor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GEO_TEXT_PRIMARY
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "ROOM / HALL",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = GEO_TEXT_SECONDARY
                        )
                        Text(
                            text = subject.room,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GEO_TEXT_PRIMARY
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Track attendance statistics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Attendance Progress",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GEO_TEXT_SECONDARY
                    )
                    Text(
                        text = "${stats.attendedClasses} / ${stats.totalClasses} Attended (${stats.percentage}%)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = (if (stats.percentage == 100 && stats.totalClasses > 0) Color(0xFF10B981) else GEO_TEXT_PRIMARY)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { if (stats.totalClasses > 0) stats.attendedClasses.toFloat() / stats.totalClasses else 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = subjectColor,
                    trackColor = GEO_HEADER_SURFACE
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Session Heading list
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Class Sessions (${filteredDates.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = GEO_TEXT_PRIMARY
            )

            Button(
                onClick = { showAddSingleDateDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = subjectColor.copy(alpha = 0.12f), contentColor = subjectColor),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Class Date", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (filteredDates.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .border(BorderStroke(1.dp, GEO_CARD_BORDER), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = GEO_TEXT_SECONDARY, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No dates scheduled",
                        fontWeight = FontWeight.Bold,
                        color = GEO_TEXT_PRIMARY
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add single make-up classes, exams, or recurring sessions for this course.",
                        fontSize = 12.sp,
                        color = GEO_TEXT_SECONDARY,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            filteredDates.forEach { classDate ->
                ClassDateOccurrenceRow(
                    classDate = classDate,
                    color = subjectColor,
                    viewModel = viewModel,
                    onEditNotes = { classDateToEditNotes = classDate }
                )
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }

    if (showAddSingleDateDialog) {
        AddSingleDateDialog(
            subjectId = subject.id,
            viewModel = viewModel,
            onDismiss = { showAddSingleDateDialog = false }
        )
    }

    if (classDateToEditNotes != null) {
        EditNotesDialog(
            classDate = classDateToEditNotes!!,
            viewModel = viewModel,
            onDismiss = { classDateToEditNotes = null }
        )
    }
}

@Composable
fun ClassDateOccurrenceRow(
    classDate: ClassDate,
    color: Color,
    viewModel: SubjectViewModel,
    onEditNotes: () -> Unit
) {
    val friendlyDate = remember(classDate.date) {
        try {
            val inputSdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outputSdf = SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.US)
            val parsed = inputSdf.parse(classDate.date)
            parsed?.let { outputSdf.format(it) } ?: classDate.date
        } catch (e: Exception) {
            classDate.date
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(BorderStroke(1.dp, GEO_CARD_BORDER), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = { viewModel.toggleClassDateCompletion(classDate) }
                    ) {
                        if (classDate.isCompleted) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Attended",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Circle,
                                contentDescription = "Mark Present",
                                tint = GEO_TEXT_SECONDARY,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Column {
                        Text(
                            text = friendlyDate,
                            fontWeight = FontWeight.Bold,
                            color = if (classDate.isCompleted) GEO_TEXT_SECONDARY else GEO_TEXT_PRIMARY,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "${classDate.startTime} - ${classDate.endTime}",
                            fontSize = 12.sp,
                            color = GEO_TEXT_SECONDARY,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row {
                    IconButton(onClick = onEditNotes) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit notes",
                            tint = if (classDate.notes.isNotBlank()) color else GEO_TEXT_SECONDARY
                        )
                    }
                    IconButton(onClick = { viewModel.deleteClassDate(classDate.id) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete date event",
                            tint = Color(0xFFEF4444).copy(alpha = 0.6f)
                        )
                    }
                }
            }

            if (classDate.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GEO_HEADER_SURFACE, RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "NOTES / ASSIGNMENTS:",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = color,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = classDate.notes,
                        fontSize = 12.sp,
                        color = GEO_TEXT_PRIMARY
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddSubjectDialog(
    viewModel: SubjectViewModel,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var instructor by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }
    
    // Choose starting color
    var selectedColorIndex by remember { mutableStateOf(0) }

    // Schedule generation states
    var setupSchedule by remember { mutableStateOf(true) }
    var recurrenceStartDate by remember { mutableStateOf(viewModel.todayDateStr) }
    
    // Set standard default end date to exactly 2 months from today
    val defaultEndDateStr = remember {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, 2)
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }
    var recurrenceEndDate by remember { mutableStateOf(defaultEndDateStr) }
    
    var startTime by remember { mutableStateOf("09:00 AM") }
    var endTime by remember { mutableStateOf("10:30 AM") }
    
    val selectedDaysOfWeek = remember { mutableStateListOf(Calendar.MONDAY, Calendar.WEDNESDAY) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1E24))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Add Course / Class",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Course Name") },
                    placeholder = { Text("e.g. Calculus I") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_subject_name")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("Course Code") },
                        placeholder = { Text("MATH-201") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = room,
                        onValueChange = { room = it },
                        label = { Text("Room / Lab") },
                        placeholder = { Text("Auditorium B") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = instructor,
                    onValueChange = { instructor = it },
                    label = { Text("Instructor Name") },
                    placeholder = { Text("Dr. Alan Turing") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Select Theme Color Row
                Column {
                    Text(
                        text = "Class Label Color",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CLASS_COLORS.forEachIndexed { idx, pair ->
                            val isChosen = idx == selectedColorIndex
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(pair.second)
                                    .border(
                                        width = if (isChosen) 2.dp else 0.dp,
                                        color = if (isChosen) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColorIndex = idx },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isChosen) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Setup Scheduling Accordion
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF252932), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EventRepeat, contentDescription = null, tint = Color(0xFF6366F1))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Auto-Schedule Dates",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Switch(
                            checked = setupSchedule,
                            onCheckedChange = { setupSchedule = it }
                        )
                    }

                    if (setupSchedule) {
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "1. SELECT RECURRING WEEK DAYS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Mon (2), Tue (3), Wed (4), Thu (5), Fri (6), Sat (7), Sun (1)
                            val weekdayItems = listOf(
                                "M" to Calendar.MONDAY,
                                "T" to Calendar.TUESDAY,
                                "W" to Calendar.WEDNESDAY,
                                "Th" to Calendar.THURSDAY,
                                "F" to Calendar.FRIDAY,
                                "Sa" to Calendar.SATURDAY,
                                "Su" to Calendar.SUNDAY
                            )

                            weekdayItems.forEach { (label, calDayValue) ->
                                val active = selectedDaysOfWeek.contains(calDayValue)
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (active) Color(0xFF6366F1) else Color(0xFF121418))
                                        .clickable {
                                            if (active) {
                                                selectedDaysOfWeek.remove(calDayValue)
                                            } else {
                                                selectedDaysOfWeek.add(calDayValue)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else Color(0xFF94A3B8)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Date boundaries inputs
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = recurrenceStartDate,
                                onValueChange = { recurrenceStartDate = it },
                                label = { Text("Start Date") },
                                placeholder = { Text("YYYY-MM-DD") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = recurrenceEndDate,
                                onValueChange = { recurrenceEndDate = it },
                                label = { Text("End Date") },
                                placeholder = { Text("YYYY-MM-DD") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Time slots inputs
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = startTime,
                                onValueChange = { startTime = it },
                                label = { Text("Start Time") },
                                placeholder = { Text("HH:MM AM/PM") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = endTime,
                                onValueChange = { endTime = it },
                                label = { Text("End Time") },
                                placeholder = { Text("HH:MM AM/PM") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Submit Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.testTag("dismiss_dialog")) {
                        Text("Cancel", color = Color(0xFF94A3B8))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isBlank()) {
                                name = "My Class"
                            }
                            viewModel.addSubject(
                                name = name,
                                code = code,
                                instructor = instructor,
                                room = room,
                                colorHex = CLASS_COLORS[selectedColorIndex].first,
                                setupSchedule = setupSchedule,
                                startDate = recurrenceStartDate,
                                endDate = recurrenceEndDate,
                                daysOfWeek = selectedDaysOfWeek.toList(),
                                startTime = startTime,
                                endTime = endTime
                            )
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        modifier = Modifier.testTag("submit_subject_btn")
                    ) {
                        Text("Save Course", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AddSingleDateDialog(
    subjectId: Int,
    viewModel: SubjectViewModel,
    onDismiss: () -> Unit
) {
    var date by remember { mutableStateOf(viewModel.todayDateStr) }
    var startTime by remember { mutableStateOf("10:00 AM") }
    var endTime by remember { mutableStateOf("11:30 AM") }
    var notes by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1E24))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Add Individual Class Date",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    placeholder = { Text("e.g. 2026-06-15") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("single_date_input")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Start Time") },
                        placeholder = { Text("10:00 AM") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("End Time") },
                        placeholder = { Text("11:30 AM") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Homework") },
                    placeholder = { Text("Bring textbook, lab quiz tomorrow.") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color(0xFF94A3B8))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            viewModel.addSingleClassDate(
                                subjectId = subjectId,
                                dateStr = date,
                                startTime = startTime,
                                endTime = endTime,
                                notes = notes
                            )
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        modifier = Modifier.testTag("submit_single_date")
                    ) {
                        Text("Add Date", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun EditNotesDialog(
    classDate: ClassDate,
    viewModel: SubjectViewModel,
    onDismiss: () -> Unit
) {
    var notes by remember { mutableStateOf(classDate.notes) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1E24))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Edit Class Notes",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Assignments, test dates, homework...") },
                    placeholder = { Text("e.g. Read Chapters 3 and 4, draft thesis.") },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("notes_input_field")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color(0xFF94A3B8))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            viewModel.updateClassDateNotes(classDate, notes)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        modifier = Modifier.testTag("save_notes_btn")
                    ) {
                        Text("Save Notes", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
