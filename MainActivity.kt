package com.example.bat_project


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.bat_project.ui.theme.Bat_ProjectTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ── Color Palette ──────────────────────────────────────────────
val PrimaryBlue   = Color(0xFF2196F3)
val PrimaryGreen  = Color(0xFF00C896)
val PrimaryPink   = Color(0xFFE91E63)
val PrimaryYellow = Color(0xFFFFC107)
val PrimaryRed    = Color(0xFFE53935)
val CardBackground = Color(0xFFF0F2F5)
val TextGray      = Color(0xFF757575)

// ── Data Models ────────────────────────────────────────────────
data class ClassItem(val time: String, val endTime: String, val subject: String, val room: String, val color: Color)
data class RoomData(val name: String, val capacity: String, val type: String, val status: String, val currentSubject: String = "")
data class FacultyData(val name: String, val dept: String, val subjects: List<String>, val load: Int, val max: Int)
data class SubjectData(val name: String, val code: String, val credits: Int, val faculty: String, val freq: String)
data class ChatMessage(val text: String, val isUser: Boolean, val isTyping: Boolean = false)
data class NotificationItem(val title: String, val time: String, var isRead: Boolean)
data class SearchResult(val label: String, val subLabel: String, val type: String, val tab: Int)

// ── App Data ───────────────────────────────────────────────────
val timetableData = mapOf(
    "Mon" to listOf(
        ClassItem("9:00", "10:00", "Data Structures", "Room 101", PrimaryBlue),
        ClassItem("11:00", "12:00", "Discrete Math",  "Room 205", PrimaryPink),
        ClassItem("1:00",  "2:00",  "Physics Lab",    "Lab 3",    PrimaryGreen)
    ),
    "Tue" to listOf(
        ClassItem("10:00", "11:00", "DBMS",            "Room 102", PrimaryYellow),
        ClassItem("12:00", "1:00",  "Data Structures", "Room 101", PrimaryBlue)
    ),
    "Wed" to listOf(
        ClassItem("9:00",  "10:00", "Operating Systems", "Room 303", PrimaryPink),
        ClassItem("11:00", "12:00", "DBMS",              "Room 102", PrimaryYellow)
    ),
    "Thu" to listOf(
        ClassItem("10:00", "11:00", "Discrete Math", "Room 205", PrimaryPink),
        ClassItem("2:00",  "3:00",  "Physics Lab",   "Lab 3",    PrimaryGreen)
    ),
    "Fri" to listOf(
        ClassItem("9:00",  "10:00", "Operating Systems", "Room 303", PrimaryBlue),
        ClassItem("11:00", "12:00", "Data Structures",   "Room 101", PrimaryYellow)
    ),
    "Sat" to emptyList()
)

val roomList = listOf(
    RoomData("Room 101", "60", "Lecture",      "Occupied",    "Data Structures"),
    RoomData("Room 102", "60", "Lecture",      "Available",   ""),
    RoomData("Room 205", "40", "Seminar",      "Occupied",    "Discrete Math"),
    RoomData("Room 303", "80", "Lecture",      "Available",   ""),
    RoomData("Lab 1",    "30", "Computer Lab", "Occupied",    "DBMS Practical"),
    RoomData("Lab 3",    "25", "Physics Lab",  "Maintenance", "")
)

val facultyList = listOf(
    FacultyData("Prof. Kapoor", "CS",      listOf("Data Structures", "Discrete Math"),    10, 14),
    FacultyData("Dr. Mehta",    "CS",      listOf("DBMS", "Operating Systems"),            8, 14),
    FacultyData("Prof. Singh",  "Physics", listOf("Physics Lab"),                          6, 10),
    FacultyData("Dr. Verma",    "Math",    listOf("Discrete Math"),                       12, 14)
)

val subjectList = listOf(
    SubjectData("Data Structures",   "CS301", 4, "Prof. Kapoor", "3x/week"),
    SubjectData("Discrete Math",     "CS201", 3, "Dr. Verma",    "2x/week"),
    SubjectData("DBMS",              "CS401", 4, "Dr. Mehta",    "2x/week"),
    SubjectData("Operating Systems", "CS402", 3, "Dr. Mehta",    "2x/week"),
    SubjectData("Physics Lab",       "PH101", 2, "Prof. Singh",  "2x/week")
)

val initialNotifications = listOf(
    NotificationItem("Room 303 booking confirmed",        "10 mins ago",  false),
    NotificationItem("Faculty clash detected in CS Dept", "1 hour ago",   false),
    NotificationItem("Week 13 schedule ready for review", "3 hours ago",  false),
    NotificationItem("Lab 1 maintenance complete",        "Yesterday",    true)
)

// ── Activity ───────────────────────────────────────────────────
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Bat_ProjectTheme {
                MainAppContainer()
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun DefaultPreview() {
    Bat_ProjectTheme { MainAppContainer() }
}

// ── Root Container ─────────────────────────────────────────────
@Composable
fun MainAppContainer() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf(0) }
    var showSearch by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showFacultyModal by remember { mutableStateOf(false) }
    var showSubjectModal by remember { mutableStateOf(false) }
    var selectedClassDetail by remember { mutableStateOf<ClassItem?>(null) }
    var selectedRoomDetail by remember { mutableStateOf<RoomData?>(null) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var notifications by remember { mutableStateOf(initialNotifications.map { it.copy() }) }
    val scope = rememberCoroutineScope()

    fun showToast(msg: String) {
        toastMessage = msg
        scope.launch { delay(2600); toastMessage = null }
    }

    if (!isLoggedIn) {
        SmartScheduleLogin(onLogin = { isLoggedIn = true })
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                bottomBar = {
                    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                        val tabs = listOf(
                            Triple("Home",     Icons.Default.Home,          0),
                            Triple("Schedule", Icons.Default.CalendarToday, 1),
                            Triple("Rooms",    Icons.Default.Business,      2),
                            Triple("Chat",     Icons.Default.Chat,          3),
                            Triple("Profile",  Icons.Default.Person,        4)
                        )
                        tabs.forEach { (label, icon, index) ->
                            NavigationBarItem(
                                selected  = currentTab == index,
                                onClick   = { currentTab = index },
                                icon      = { Icon(icon, contentDescription = label) },
                                label     = { Text(label, fontSize = 10.sp) },
                                colors    = NavigationBarItemDefaults.colors(
                                    selectedIconColor   = PrimaryBlue,
                                    unselectedIconColor = TextGray,
                                    indicatorColor      = PrimaryBlue.copy(alpha = 0.1f)
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    when (currentTab) {
                        0 -> HomeScreen(
                            onNavigate        = { currentTab = it },
                            onSearch          = { showSearch = true },
                            onNotifications   = { showNotifications = true },
                            onFacultyWorkload  = { showFacultyModal = true },
                            onSubjectConfig    = { showSubjectModal = true },
                            onShowToast       = { showToast(it) },
                            unreadCount       = notifications.count { !it.isRead }
                        )
                        1 -> TimetableScreen(
                            onClassClick  = { selectedClassDetail = it },
                            onShowToast   = { showToast(it) }
                        )
                        2 -> ClassroomsScreen(
                            onRoomClick = { selectedRoomDetail = it },
                            onShowToast = { showToast(it) }
                        )
                        3 -> ChatScreen()
                        4 -> ProfileScreen(
                            onNotifications  = { showNotifications = true },
                            onNavigate       = { currentTab = it },
                            onSignOut        = {
                                isLoggedIn = false
                                currentTab = 0
                                showToast("Signed out successfully")
                            },
                            onShowToast      = { showToast(it) }
                        )
                    }
                }
            }

            // ── Search Overlay ──
            if (showSearch) {
                SearchOverlay(
                    onClose     = { showSearch = false },
                    onNavigate  = { tab -> showSearch = false; currentTab = tab },
                    onShowToast = { showToast(it) }
                )
            }

            // ── Notifications Sheet ──
            if (showNotifications) {
                BottomSheetModal(onDismiss = { showNotifications = false }) {
                    NotificationsSheet(
                        notifications = notifications,
                        onMarkRead    = { idx ->
                            notifications = notifications.toMutableList().also { it[idx] = it[idx].copy(isRead = true) }
                        },
                        onClearAll    = {
                            notifications = notifications.map { it.copy(isRead = true) }
                            showToast("All notifications cleared ✓")
                            showNotifications = false
                        }
                    )
                }
            }

            // ── Faculty Workload Sheet ──
            if (showFacultyModal) {
                BottomSheetModal(onDismiss = { showFacultyModal = false }) {
                    FacultyWorkloadSheet()
                }
            }

            // ── Subject Config Sheet ──
            if (showSubjectModal) {
                BottomSheetModal(onDismiss = { showSubjectModal = false }) {
                    SubjectConfigSheet()
                }
            }

            // ── Class Detail Sheet ──
            selectedClassDetail?.let { cls ->
                BottomSheetModal(onDismiss = { selectedClassDetail = null }) {
                    ClassDetailSheet(
                        cls = cls,
                        onBook = {
                            selectedClassDetail = null
                            showToast("Added to personal calendar ✓")
                        }
                    )
                }
            }

            // ── Room Detail Sheet ──
            selectedRoomDetail?.let { room ->
                BottomSheetModal(onDismiss = { selectedRoomDetail = null }) {
                    RoomDetailSheet(
                        room = room,
                        onBook = {
                            selectedRoomDetail = null
                            showToast("Room booking request sent ✓")
                        },
                        onViewSchedule = {
                            selectedRoomDetail = null
                            showToast("Timetable view opened")
                        }
                    )
                }
            }

            // ── Toast ──
            toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 90.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = Color(0xFF333333),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            msg,
                            color    = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

// ── Bottom Sheet Modal Wrapper ─────────────────────────────────
@Composable
fun BottomSheetModal(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier  = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {},
                shape     = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color     = Color.White
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .background(Color(0xFFDDDDDD), RoundedCornerShape(2.dp))
                            .align(Alignment.CenterHorizontally)
                    )
                    Spacer(Modifier.height(20.dp))
                    content()
                }
            }
        }
    }
}

// ── Login ──────────────────────────────────────────────────────
@Composable
fun SmartScheduleLogin(onLogin: () -> Unit) {
    var email    by remember { mutableStateOf("admin@sih.gov.in") }
    var password by remember { mutableStateOf("password123") }
    var errorMsg by remember { mutableStateOf("Invald username or password") }

    fun tryLogin() {
        errorMsg = when {
            email.isBlank() || password.isBlank() -> "Please fill in both fields."
            !email.contains("@")                  -> "Enter a valid email."
            password.length < 6                   -> "Password too short."
            else -> { onLogin(); return }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(CardBackground).systemBarsPadding()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Brand Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(36.dp), color = PrimaryBlue, shape = RoundedCornerShape(10.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.School, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(buildAnnotatedString {
                    withStyle(SpanStyle(PrimaryBlue, fontWeight = FontWeight.Bold)) { append("Smart ") }
                    withStyle(SpanStyle(Color.Black, fontWeight = FontWeight.Bold)) { append("Classroom") }
                }, fontSize = 19.sp)
            }

            Spacer(Modifier.height(48.dp))

            // Hero Title
            Text(buildAnnotatedString {
                withStyle(SpanStyle(Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 44.sp)) { append("Timetable\n") }
                withStyle(SpanStyle(PrimaryBlue, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic, fontSize = 44.sp)) { append("Scheduling App.") }
            }, lineHeight = 50.sp)

            Spacer(Modifier.height(36.dp))

            Card(
                modifier  = Modifier.fillMaxWidth(),
                colors    = CardDefaults.cardColors(containerColor = Color.White),
                shape     = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("INSTITUTE EMAIL", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    Spacer(Modifier.height(6.dp))
                    TextField(
                        value       = email,
                        onValueChange = { email = it },
                        modifier    = Modifier.fillMaxWidth(),
                        placeholder = { Text("admin@sih.gov.in", color = TextGray) },
                        colors      = TextFieldDefaults.colors(
                            focusedContainerColor   = CardBackground,
                            unfocusedContainerColor = CardBackground,
                            focusedIndicatorColor   = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape          = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        singleLine     = true
                    )
                    Spacer(Modifier.height(18.dp))
                    Text("PASSWORD", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    Spacer(Modifier.height(6.dp))
                    TextField(
                        value       = password,
                        onValueChange = { password = it },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier    = Modifier.fillMaxWidth(),
                        placeholder = { Text("••••••••", color = TextGray) },
                        colors      = TextFieldDefaults.colors(
                            focusedContainerColor   = CardBackground,
                            unfocusedContainerColor = CardBackground,
                            focusedIndicatorColor   = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape          = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { tryLogin() }),
                        singleLine     = true
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick  = { tryLogin() },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape    = RoundedCornerShape(12.dp)
                    ) {
                        Text("Login to Dashboard", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    }
                    if (errorMsg.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(errorMsg, color = PrimaryRed, fontSize = 13.sp, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

// ── Home Screen ────────────────────────────────────────────────
@Composable
fun HomeScreen(
    onNavigate: (Int) -> Unit,
    onSearch: () -> Unit,
    onNotifications: () -> Unit,
    onFacultyWorkload: () -> Unit,
    onSubjectConfig: () -> Unit,
    onShowToast: (String) -> Unit,
    unreadCount: Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CardBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("WELCOME BACK", color = TextGray, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                Text("SmartSchedule", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            }
            Row {
                IconButton(onClick = onSearch) {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }
                IconButton(onClick = onNotifications) {
                    BadgedBox(badge = {
                        if (unreadCount > 0) Badge { Text(unreadCount.toString()) }
                    }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Hero Banner
        Card(modifier = Modifier.fillMaxWidth().height(200.dp), shape = RoundedCornerShape(24.dp)) {
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.linearGradient(listOf(Color(0xFF1565C0), Color(0xFF42A5F5)))
                )
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = PrimaryYellow, modifier = Modifier.size(14.dp))
                        Text("  AI Powered", color = PrimaryYellow, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Text("Smart Timetable Generator", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("Optimized scheduling for NEP 2020", color = Color.White.copy(0.8f), fontSize = 13.sp)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Stats Row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatBox("24", "ROOMS",        PrimaryBlue,   Modifier.weight(1f))
            StatBox("48", "FACULTY",      PrimaryPink,   Modifier.weight(1f))
            StatBox("12", "DEPARTMENTS",  PrimaryYellow, Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))

        Text("QUICK ACTIONS", color = TextGray, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        Spacer(Modifier.height(10.dp))

        QuickActionItem("Generate Timetable",    Icons.Default.CalendarToday, onClick = {
            onNavigate(1); onShowToast("Opening Timetable Generator…")
        })
        QuickActionItem("Manage Classrooms",     Icons.Default.Domain,        onClick = { onNavigate(2) })
        QuickActionItem("Faculty Workload",      Icons.Default.Group,         onClick = onFacultyWorkload)
        QuickActionItem("Subject Configuration", Icons.Default.MenuBook,      onClick = onSubjectConfig)
        QuickActionItem("View Active Schedules", Icons.Default.AccessTime,    onClick = { onNavigate(1) })
    }
}

@Composable
fun StatBox(value: String, label: String, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors   = CardDefaults.cardColors(containerColor = color),
        shape    = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(label, fontSize = 10.sp, color = Color.White.copy(0.85f))
        }
    }
}

@Composable
fun QuickActionItem(title: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape  = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp, 14.dp, 16.dp, 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color  = PrimaryBlue.copy(alpha = 0.1f),
                shape  = RoundedCornerShape(12.dp),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Text(title, fontWeight = FontWeight.Medium, fontSize = 15.sp)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, null, tint = TextGray)
        }
    }
}

// ── Timetable Screen ───────────────────────────────────────────
@Composable
fun TimetableScreen(onClassClick: (ClassItem) -> Unit, onShowToast: (String) -> Unit) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    var selectedDay  by remember { mutableStateOf("Mon") }
    var currentWeek  by remember { mutableStateOf(12) }
    val classes = timetableData[selectedDay] ?: emptyList()

    Column(modifier = Modifier.fillMaxSize().background(CardBackground)) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Timetable", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (currentWeek > 1) currentWeek-- }) {
                        Icon(Icons.Default.ChevronLeft, null, tint = TextGray)
                    }
                    Text("Week $currentWeek", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.widthIn(min = 64.dp))
                    IconButton(onClick = { currentWeek++ }) {
                        Icon(Icons.Default.ChevronRight, null, tint = TextGray)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                days.forEach { day ->
                    val isSelected = day == selectedDay
                    Button(
                        onClick  = { selectedDay = day },
                        colors   = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) PrimaryBlue else Color.White,
                            contentColor   = if (isSelected) Color.White else TextGray
                        ),
                        shape    = CircleShape,
                        modifier = Modifier.size(52.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(day, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            if (classes.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors   = CardDefaults.cardColors(containerColor = Color.White),
                    shape    = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(40.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No classes scheduled", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text("Enjoy your free day! 🎉", fontSize = 13.sp, color = TextGray)
                    }
                }
            } else {
                classes.forEachIndexed { _, cls ->
                    ScheduleCard(cls, onClick = { onClassClick(cls) })
                }
            }

            Spacer(Modifier.height(16.dp))

            // Day Summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors   = CardDefaults.cardColors(containerColor = Color.White),
                shape    = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("DAY SUMMARY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextGray, letterSpacing = 0.5.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${classes.size} Class${if (classes.size != 1) "es" else ""}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("${classes.size} hr${if (classes.size != 1) "s" else ""}", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = TextGray)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun ScheduleCard(cls: ClassItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier.padding(vertical = 6.dp).clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(52.dp)) {
            Text(cls.time,    fontWeight = FontWeight.Bold,    fontSize = 13.sp)
            Text(cls.endTime, color      = TextGray,           fontSize = 11.sp)
        }
        Spacer(Modifier.width(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth().height(80.dp),
            colors   = CardDefaults.cardColors(containerColor = cls.color),
            shape    = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(cls.subject, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                Text(cls.room,    color = Color.White.copy(0.85f), fontSize = 13.sp)
            }
        }
    }
}

// ── Class Detail Sheet ─────────────────────────────────────────
@Composable
fun ClassDetailSheet(cls: ClassItem, onBook: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = cls.color),
        shape    = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(cls.subject, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text("${cls.room} · ${cls.time}–${cls.endTime}", color = Color.White.copy(0.85f), modifier = Modifier.padding(top = 4.dp))
        }
    }
    Spacer(Modifier.height(16.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = CardBackground), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("1", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("CREDIT HRS", fontSize = 11.sp, color = TextGray)
            }
        }
        Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = CardBackground), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("60", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("CAPACITY", fontSize = 11.sp, color = TextGray)
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    Button(
        onClick  = onBook,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        colors   = ButtonDefaults.buttonColors(containerColor = cls.color),
        shape    = RoundedCornerShape(12.dp)
    ) {
        Text("Add to My Calendar", fontWeight = FontWeight.Bold, color = Color.White)
    }
}

// ── Classrooms Screen ──────────────────────────────────────────
@Composable
fun ClassroomsScreen(onRoomClick: (RoomData) -> Unit, onShowToast: (String) -> Unit) {
    val filters = listOf("All", "Available", "Occupied", "Labs")
    var selectedFilter by remember { mutableStateOf("All") }

    val occupiedCount  = roomList.count { it.status == "Occupied" }
    val availableCount = roomList.count { it.status == "Available" }
    val maintCount     = roomList.count { it.status == "Maintenance" }
    val utilizationPct = (occupiedCount.toFloat() / roomList.size * 100).toInt()

    val filtered = when (selectedFilter) {
        "Available" -> roomList.filter { it.status == "Available" }
        "Occupied"  -> roomList.filter { it.status == "Occupied" }
        "Labs"      -> roomList.filter { it.name.startsWith("Lab") }
        else        -> roomList
    }

    Column(modifier = Modifier.fillMaxSize().background(CardBackground)) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Classrooms",            fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Text("Real-time room availability", fontSize = 13.sp, color = TextGray)
            Spacer(Modifier.height(16.dp))

            // Utilization Card
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("UTILIZATION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextGray, letterSpacing = 0.5.sp)
                        Text("$utilizationPct%", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { utilizationPct / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color    = PrimaryBlue,
                        trackColor = Color(0xFFEEEEEE)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("🟢 $availableCount Available", fontSize = 12.sp, color = TextGray)
                        Text("🔴 $occupiedCount Occupied",   fontSize = 12.sp, color = TextGray)
                        Text("🟡 $maintCount Maintenance",   fontSize = 12.sp, color = TextGray)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.forEach { filter ->
                    val isSelected = filter == selectedFilter
                    Button(
                        onClick = { selectedFilter = filter },
                        colors  = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) PrimaryBlue else Color.White,
                            contentColor   = if (isSelected) Color.White else TextGray
                        ),
                        shape            = RoundedCornerShape(50),
                        contentPadding   = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) { Text(filter, fontSize = 13.sp) }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            filtered.forEach { room -> RoomItem(room, onClick = { onRoomClick(room) }) }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun RoomItem(room: RoomData, onClick: () -> Unit) {
    val statusColor = when (room.status) {
        "Occupied"    -> PrimaryPink
        "Available"   -> PrimaryBlue
        "Maintenance" -> PrimaryYellow
        else          -> TextGray
    }
    val iconColor = when {
        room.name.contains("Lab") && room.type == "Physics Lab" -> PrimaryPink
        room.name.contains("Lab") -> PrimaryYellow
        room.status == "Available" -> PrimaryGreen
        else -> PrimaryBlue
    }
    val icon = when {
        room.type == "Physics Lab"    -> Icons.Default.Science
        room.type == "Computer Lab"   -> Icons.Default.Computer
        room.type == "Seminar"        -> Icons.Default.Group
        else                          -> Icons.Default.DesktopWindows
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick),
        colors   = CardDefaults.cardColors(containerColor = Color.White),
        shape    = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp, 14.dp, 16.dp, 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(48.dp), color = iconColor, shape = RoundedCornerShape(12.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(room.name, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Spacer(Modifier.width(8.dp))
                    Surface(color = statusColor.copy(alpha = 0.13f), shape = RoundedCornerShape(50)) {
                        Text(
                            room.status.uppercase(),
                            color    = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Group,      null, tint = TextGray, modifier = Modifier.size(13.dp))
                    Text(" ${room.capacity}  ",   color = TextGray, fontSize = 12.sp)
                    Icon(Icons.Default.LocationOn, null, tint = TextGray, modifier = Modifier.size(13.dp))
                    Text(" ${room.type}",          color = TextGray, fontSize = 12.sp)
                }
                if (room.currentSubject.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Text(room.currentSubject, color = PrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

// ── Room Detail Sheet ──────────────────────────────────────────
@Composable
fun RoomDetailSheet(room: RoomData, onBook: () -> Unit, onViewSchedule: () -> Unit) {
    val statusColor = when (room.status) {
        "Occupied"    -> PrimaryPink
        "Available"   -> PrimaryGreen
        "Maintenance" -> PrimaryYellow
        else          -> TextGray
    }
    Text(room.name, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = CardBackground), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(room.capacity, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("CAPACITY", fontSize = 11.sp, color = TextGray)
            }
        }
        Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.1f)), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(room.status, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = statusColor)
                Text("STATUS", fontSize = 11.sp, color = TextGray)
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = CardBackground), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("TYPE", fontSize = 12.sp, color = TextGray)
            Text(room.type, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
            if (room.currentSubject.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("CURRENT CLASS", fontSize = 12.sp, color = TextGray)
                Text(room.currentSubject, color = PrimaryBlue, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick  = onBook,
            modifier = Modifier.weight(1f).height(50.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            shape    = RoundedCornerShape(12.dp)
        ) { Text("Book Room", fontWeight = FontWeight.Bold, color = Color.White) }
        OutlinedButton(
            onClick  = onViewSchedule,
            modifier = Modifier.weight(1f).height(50.dp),
            border   = BorderStroke(1.5.dp, PrimaryBlue),
            shape    = RoundedCornerShape(12.dp)
        ) { Text("View Schedule", color = PrimaryBlue, fontWeight = FontWeight.Bold) }
    }
}

// ── Chat Screen ────────────────────────────────────────────────
@Composable
fun ChatScreen() {
    var messageText by remember { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf(
            ChatMessage("Hello! I'm your Smart Schedule assistant. Ask me anything about timetables, room availability, or faculty workload. 👋", isUser = false)
        )
    }
    val listState    = rememberLazyListState()
    val scope        = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val quickChips = listOf("Show today's schedule", "Which rooms are free?", "Faculty workload", "List all subjects")

    fun buildResponse(input: String): String {
        val low = input.lowercase()
        return when {
            low.contains("today") || low.contains("schedule") -> {
                val dayMap = mapOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun")
                val day    = dayMap[java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK)] ?: "Mon"
                val cls    = timetableData[day] ?: emptyList()
                if (cls.isEmpty()) "No classes today ($day). Enjoy your break! 🎉"
                else "Today ($day) you have ${cls.size} class(es):\n" + cls.joinToString("\n") { "• ${it.subject} at ${it.time} in ${it.room}" }
            }
            low.contains("free") || low.contains("room") || low.contains("available") -> {
                val free = roomList.filter { it.status == "Available" }.map { it.name }
                "Currently available rooms:\n" + free.joinToString("\n") { "• $it" }
            }
            low.contains("faculty") || low.contains("workload") -> {
                "Faculty workload summary:\n" + facultyList.joinToString("\n") { "• ${it.name}: ${it.load}/${it.max} hrs" }
            }
            low.contains("subject") -> {
                "Subjects this semester:\n" + subjectList.joinToString("\n") { "• ${it.name} (${it.code}) — ${it.credits} credits" }
            }
            else -> "I can help with schedules, room availability, or faculty workload. Try:\n• \"Show today's schedule\"\n• \"Which rooms are free?\"\n• \"Faculty workload\""
        }
    }

    fun sendMessage() {
        val text = messageText.trim()
        if (text.isEmpty()) return
        messageText = ""
        focusManager.clearFocus()
        messages.add(ChatMessage(text, isUser = true))
        messages.add(ChatMessage("", isUser = false, isTyping = true))
        scope.launch {
            listState.animateScrollToItem(messages.size - 1)
            delay(900)
            messages.removeLastOrNull()
            messages.add(ChatMessage(buildResponse(text), isUser = false))
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(CardBackground)) {
        // Header
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(44.dp), color = PrimaryBlue, shape = CircleShape) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Chat, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Schedule Assistant", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("● Online", color = PrimaryGreen, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        // Messages
        LazyColumn(
            state    = listState,
            modifier = Modifier.weight(1f).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { msg ->
                if (msg.isTyping) {
                    // Typing indicator
                    Row {
                        Surface(color = Color.White, shape = RoundedCornerShape(4.dp, 20.dp, 20.dp, 20.dp)) {
                            Row(modifier = Modifier.padding(14.dp, 12.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                repeat(3) { i ->
                                    val infiniteTransition = rememberInfiniteTransition(label = "typing$i")
                                    val offset by infiniteTransition.animateFloat(
                                        initialValue = 0f, targetValue = -5f,
                                        animationSpec = infiniteRepeatable(
                                            animation  = tween(400),
                                            repeatMode = RepeatMode.Reverse,
                                            initialStartOffset = StartOffset(i * 150)
                                        ), label = "dot$i"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .offset(y = offset.dp)
                                            .background(TextGray, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                } else if (msg.isUser) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Surface(color = PrimaryBlue, shape = RoundedCornerShape(20.dp, 4.dp, 20.dp, 20.dp)) {
                            Text(msg.text, color = Color.White, modifier = Modifier.padding(12.dp, 10.dp), fontSize = 14.sp, lineHeight = 20.sp)
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(0.85f)) {
                        Surface(color = Color.White, shape = RoundedCornerShape(4.dp, 20.dp, 20.dp, 20.dp)) {
                            Text(msg.text, modifier = Modifier.padding(12.dp, 10.dp), fontSize = 14.sp, lineHeight = 20.sp)
                        }
                    }
                }
            }
        }

        // Quick chips
        LazyRow(
            modifier            = Modifier.fillMaxWidth(),
            contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickChips) { chip ->
                Surface(
                    color    = Color.White,
                    shape    = RoundedCornerShape(50),
                    modifier = Modifier.clickable { messageText = chip; sendMessage() }
                ) {
                    Text(chip, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), fontSize = 12.sp, color = TextGray)
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        // Input row
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value         = messageText,
                onValueChange = { messageText = it },
                modifier      = Modifier.weight(1f),
                placeholder   = { Text("Ask about schedules…") },
                shape         = RoundedCornerShape(50),
                colors        = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor   = Color.White,
                    focusedIndicatorColor   = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { sendMessage() }),
                singleLine      = true
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick  = { sendMessage() },
                modifier = Modifier.size(50.dp),
                shape    = CircleShape,
                colors   = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Default.Send, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// ── Profile Screen ─────────────────────────────────────────────
@Composable
fun ProfileScreen(
    onNotifications: () -> Unit,
    onNavigate: (Int) -> Unit,
    onSignOut: () -> Unit,
    onShowToast: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(CardBackground).verticalScroll(rememberScrollState())) {
        Box(
            modifier = Modifier.fillMaxWidth().background(
                Brush.linearGradient(listOf(Color(0xFFE3F2FD), Color(0xFFBBDEFB)))
            ).padding(24.dp)
        ) {
            Text("Profile", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        }

        Column(modifier = Modifier.padding(20.dp)) {
            // Profile card
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(modifier = Modifier.size(56.dp), color = PrimaryBlue, shape = RoundedCornerShape(16.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Dr. Sharma",          fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        Text("HOD, Computer Science", color = TextGray, fontSize = 13.sp)
                        Spacer(Modifier.height(4.dp))
                        Surface(color = PrimaryBlue.copy(alpha = 0.1f), shape = RoundedCornerShape(50)) {
                            Text("ADMIN", color = PrimaryBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Stats
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(
                    Pair("8", "SCHEDULES CREATED"),
                    Pair("3", "PENDING APPROVALS"),
                    Pair("5", "YEARS ACTIVE")
                ).forEach { (value, label) ->
                    Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(value, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                            Text(label, fontSize = 9.sp,  color = TextGray, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Recent Activity
            Text("RECENT ACTIVITY", color = TextGray, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(8.dp))
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column {
                    ActivityItem("CS Dept Timetable Updated", "2 hours ago",  isRead = true,  onClick = { onShowToast("CS Dept schedule opened") })
                    HorizontalDivider(color = Color(0xFFF5F5F5))
                    ActivityItem("Pending Approval: Room 303", "Yesterday",   isRead = false, onClick = { onShowToast("Approval details opened") })
                    HorizontalDivider(color = Color(0xFFF5F5F5))
                    ActivityItem("Schedule Exported to PDF",   "3 days ago",  isRead = true,  onClick = { onShowToast("Schedule exported") })
                }
            }

            Spacer(Modifier.height(20.dp))

            Text("SETTINGS", color = TextGray, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(8.dp))

            ProfileActionItem("Account Settings",  Icons.Default.Settings,      onClick = { onShowToast("Account Settings") })
            ProfileActionItem("Notifications",     Icons.Default.Notifications,  onClick = onNotifications)
            ProfileActionItem("Approval Workflow", Icons.Default.Shield,         onClick = { onShowToast("Approval Workflow opened") })
            ProfileActionItem("Help & Support",    Icons.Default.HelpOutline,    onClick = { onNavigate(3) })

            Spacer(Modifier.height(8.dp))
            ProfileActionItem("Sign Out", Icons.Default.ExitToApp, isDestructive = true, onClick = onSignOut)
        }
    }
}

@Composable
fun ActivityItem(title: String, time: String, isRead: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .offset(y = 5.dp)
                .background(if (isRead) Color(0xFFDDDDDD) else PrimaryBlue, CircleShape)
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(time,  color = TextGray, fontSize = 12.sp)
        }
    }
}

@Composable
fun ProfileActionItem(title: String, icon: ImageVector, isDestructive: Boolean = false, onClick: () -> Unit) {
    val color = if (isDestructive) PrimaryRed else PrimaryBlue
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick),
        colors   = CardDefaults.cardColors(containerColor = Color.White),
        shape    = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color)
            Spacer(Modifier.width(16.dp))
            Text(title, fontWeight = FontWeight.Medium, color = if (isDestructive) color else Color.Black)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, null, tint = TextGray)
        }
    }
}

// ── Notifications Sheet ────────────────────────────────────────
@Composable
fun NotificationsSheet(
    notifications: List<NotificationItem>,
    onMarkRead: (Int) -> Unit,
    onClearAll: () -> Unit
) {
    Text("Notifications", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
    Spacer(Modifier.height(16.dp))
    Column {
        notifications.forEachIndexed { idx, notif ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onMarkRead(idx) }.padding(vertical = 14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .offset(y = 5.dp)
                        .background(if (notif.isRead) Color(0xFFDDDDDD) else PrimaryBlue, CircleShape)
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(notif.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(notif.time,  color = TextGray, fontSize = 12.sp)
                }
            }
            if (idx < notifications.size - 1)
                HorizontalDivider(color = Color(0xFFF5F5F5))
        }
    }
    Spacer(Modifier.height(16.dp))
    Button(
        onClick  = onClearAll,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        colors   = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
        shape    = RoundedCornerShape(12.dp)
    ) { Text("Mark All as Read", fontWeight = FontWeight.Bold, color = Color.White) }
}

// ── Faculty Workload Sheet ─────────────────────────────────────
@Composable
fun FacultyWorkloadSheet() {
    Text("Faculty Workload", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
    Spacer(Modifier.height(16.dp))
    Column {
        facultyList.forEachIndexed { idx, faculty ->
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(faculty.name, fontWeight = FontWeight.Bold)
                    Text(faculty.dept, fontSize = 12.sp, color = TextGray)
                }
                Text(faculty.subjects.joinToString(", "), fontSize = 12.sp, color = TextGray, modifier = Modifier.padding(top = 4.dp))
                Spacer(Modifier.height(6.dp))
                val pct   = faculty.load.toFloat() / faculty.max
                val color = if (pct > 0.85f) PrimaryPink else PrimaryBlue
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        progress  = { pct },
                        modifier  = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color     = color,
                        trackColor = Color(0xFFEEEEEE)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("${faculty.load}/${faculty.max}h", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextGray)
                }
            }
            if (idx < facultyList.size - 1)
                HorizontalDivider(color = Color(0xFFF5F5F5))
        }
    }
}

// ── Subject Config Sheet ───────────────────────────────────────
@Composable
fun SubjectConfigSheet() {
    Text("Subject Configuration", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
    Spacer(Modifier.height(16.dp))
    Column {
        subjectList.forEachIndexed { idx, subject ->
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(subject.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Surface(color = PrimaryBlue.copy(alpha = 0.1f), shape = RoundedCornerShape(50)) {
                        Text("${subject.credits} CR", color = PrimaryBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
                Text("${subject.code} · ${subject.faculty} · ${subject.freq}", fontSize = 12.sp, color = TextGray, modifier = Modifier.padding(top = 3.dp))
            }
            if (idx < subjectList.size - 1)
                HorizontalDivider(color = Color(0xFFF5F5F5))
        }
    }
}

// ── Search Overlay ─────────────────────────────────────────────
@Composable
fun SearchOverlay(onClose: () -> Unit, onNavigate: (Int) -> Unit, onShowToast: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    val allResults: List<SearchResult> = buildList {
        roomList.forEach    { addAll(listOf(SearchResult(it.name,    "${it.status} · ${it.type}",                      "Room",    2))) }
        subjectList.forEach { addAll(listOf(SearchResult(it.name,    "${it.code} · ${it.faculty}",                     "Subject", 1))) }
        facultyList.forEach { addAll(listOf(SearchResult(it.name,    "${it.dept} · ${it.subjects.joinToString(", ")}", "Faculty", 0))) }
    }

    val filtered = if (query.isBlank()) emptyList()
    else allResults.filter { it.label.contains(query, ignoreCase = true) }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding().padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.ChevronLeft, null)
                }
                TextField(
                    value         = query,
                    onValueChange = { query = it },
                    modifier      = Modifier.weight(1f).focusRequester(focusRequester),
                    placeholder   = { Text("Search rooms, subjects, faculty…") },
                    shape         = RoundedCornerShape(12.dp),
                    colors        = TextFieldDefaults.colors(
                        focusedContainerColor   = CardBackground,
                        unfocusedContainerColor = CardBackground,
                        focusedIndicatorColor   = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    singleLine = true
                )
            }
            Spacer(Modifier.height(20.dp))
            if (query.isNotBlank() && filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No results for \"$query\"", color = TextGray, modifier = Modifier.padding(top = 32.dp))
                }
            }
            LazyColumn {
                items(filtered) { result ->
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onClose()
                            onNavigate(result.tab)
                            onShowToast("Viewing ${result.label}")
                        }
                        .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(result.label, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Spacer(Modifier.width(8.dp))
                            Surface(color = Color(0xFFF0F0F0), shape = RoundedCornerShape(50)) {
                                Text(result.type, fontSize = 11.sp, color = TextGray,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                            }
                        }
                        Text(result.subLabel, fontSize = 12.sp, color = TextGray, modifier = Modifier.padding(top = 2.dp))
                    }
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                }
            }
        }
    }
}
