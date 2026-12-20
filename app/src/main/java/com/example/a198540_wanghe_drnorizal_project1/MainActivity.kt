package com.example.a198540_wanghe_drnorizal_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


// 1. Theme & Colors (美化版暗黑主题)
private val PrimaryGreen = Color(0xFF2E7D32)
private val SecondaryGreen = Color(0xFF81C784)
private val DarkBg = Color(0xFF0F172A)
private val CardBg = Color(0xFF1E293B)


// 2. Data Classes (复杂化：不仅记录总水量，还记录每次喝水的列表)

data class WaterLog(
    val id: Int,
    val amount: Float,
    val time: String
)

data class FitPulseState(
    val userName: String = "",
    val dailyGoal: Float = 2.5f,
    val logs: List<WaterLog> = emptyList()
) {
    // 动态计算总水量
    val totalWater: Float get() = logs.sumOf { it.amount.toDouble() }.toFloat()
    val isGoalReached: Boolean get() = totalWater >= dailyGoal
}


// 3. ViewModel (严格遵循 Project 1 要求，只用 StateFlow)

class FitPulseViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FitPulseState())
    val uiState: StateFlow<FitPulseState> = _uiState.asStateFlow()
    private var currentId = 0 // 简单自增ID，学生常用写法

    fun saveName(name: String) {
        _uiState.update { it.copy(userName = name) }
    }

    fun addWaterLog(amountStr: String, time: String) {
        val amount = amountStr.toFloatOrNull() ?: 0f
        if (amount > 0) {
            currentId++
            val newLog = WaterLog(id = currentId, amount = amount, time = time)
            _uiState.update { currentState ->
                // 把新数据加入列表，完全符合 ADD and display 要求
                currentState.copy(logs = currentState.logs + newLog)
            }
        }
    }

    fun clearData() {
        _uiState.value = FitPulseState(userName = _uiState.value.userName)
    }
}


// 4. Navigation Routes (必须 5 个 Screens)

enum class Screen {
    Welcome,   // Screen 1: 欢迎与命名
    Input,     // Screen 2: 喝水输入表单
    Dashboard, // Screen 3: 数据仪表盘(主图/进度)
    History,   // Screen 4: 喝水历史列表
    Advice     // Screen 5: SDG 健康建议
}


// 5. Main Activity & App Structure

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(primary = PrimaryGreen, background = DarkBg, surface = CardBg)
            ) {
                FitPulseApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitPulseApp(
    viewModel: FitPulseViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val uiState by viewModel.uiState.collectAsState()

    //决定 TopAppBar 的标题
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Screen.Welcome.name

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FitPulse SDG 3", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = SecondaryGreen
                ),
                // 除了欢迎页，其他页面都显示返回按钮
                navigationIcon = {
                    if (currentRoute != Screen.Welcome.name) {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        // Navigation 统管 5 个页面
        NavHost(
            navController = navController,
            startDestination = Screen.Welcome.name,
            modifier = Modifier.padding(innerPadding).padding(16.dp)
        ) {
            // Screen 1: 欢迎页
            composable(Screen.Welcome.name) {
                WelcomeScreen(
                    uiState = uiState,
                    onNameChange = { viewModel.saveName(it) },
                    onStartClick = { navController.navigate(Screen.Dashboard.name) }
                )
            }

            // Screen 2: 数据面板页 (核心总览)
            composable(Screen.Dashboard.name) {
                DashboardScreen(
                    uiState = uiState,
                    onAddClick = { navController.navigate(Screen.Input.name) },
                    onHistoryClick = { navController.navigate(Screen.History.name) },
                    onAdviceClick = { navController.navigate(Screen.Advice.name) }
                )
            }

            // Screen 3: 添加输入页
            composable(Screen.Input.name) {
                InputScreen(
                    onSaveClick = { amount, time ->
                        viewModel.addWaterLog(amount, time)
                        navController.popBackStack() // 保存后返回面板
                    }
                )
            }

            // Screen 4: 历史记录列表 (LazyColumn)
            composable(Screen.History.name) {
                HistoryScreen(uiState = uiState)
            }

            // Screen 5: SDG 建议页
            composable(Screen.Advice.name) {
                AdviceScreen(
                    uiState = uiState,
                    onResetClick = {
                        viewModel.clearData()
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}


// 6. UI Composables (5个页面的具体长相)


// Screen 1
@Composable
fun WelcomeScreen(uiState: FitPulseState, onNameChange: (String) -> Unit, onStartClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Favorite, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("Welcome to FitPulse", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Your Metabolism Booster", fontSize = 16.sp, color = Color.LightGray)
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = uiState.userName,
            onValueChange = onNameChange,
            label = { Text("Enter your nickname") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onStartClick,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            enabled = uiState.userName.isNotBlank() // 填了名字才能进
        ) {
            Text("Start Tracking", fontSize = 18.sp)
        }
    }
}

// Screen 2
@Composable
fun DashboardScreen(uiState: FitPulseState, onAddClick: () -> Unit, onHistoryClick: () -> Unit, onAdviceClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Hello, ${uiState.userName}!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)

        Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(8.dp)) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Daily Progress", fontSize = 18.sp, color = SecondaryGreen)
                Spacer(modifier = Modifier.height(8.dp))
                Text("${uiState.totalWater} / ${uiState.dailyGoal} L", fontSize = 32.sp, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(16.dp))
                // 美化：进度条
                val progress = (uiState.totalWater / uiState.dailyGoal).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(50)),
                    color = PrimaryGreen,
                    trackColor = Color.DarkGray
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onAddClick, modifier = Modifier.weight(1f).height(60.dp)) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Water")
            }
            Button(onClick = onHistoryClick, modifier = Modifier.weight(1f).height(60.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Icon(Icons.Default.List, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("View History")
            }
        }

        Button(
            onClick = onAdviceClick,
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SecondaryGreen, contentColor = DarkBg)
        ) {
            Icon(Icons.Default.Info, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Get Health Advice", fontWeight = FontWeight.Bold)
        }
    }
}

// Screen 3
@Composable
fun InputScreen(onSaveClick: (String, String) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("Morning") }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Log New Intake", fontSize = 22.sp, color = Color.White, fontWeight = FontWeight.Bold)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount in Liters (e.g. 0.5)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Time (e.g. Morning, 2:00 PM)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSaveClick(amount, time) },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Save Record")
                }
            }
        }
    }
}

// Screen 4 (完美展示跨页面添加数据)
@Composable
fun HistoryScreen(uiState: FitPulseState) {
    Column {
        Text("Intake History", fontSize = 22.sp, color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.logs.isEmpty()) {
            Text("No records yet. Go drink some water!", color = Color.LightGray)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(uiState.logs) { log ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Time: ${log.time}", fontSize = 16.sp)
                            Text("+ ${log.amount} L", fontSize = 18.sp, color = SecondaryGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// Screen 5
@Composable
fun AdviceScreen(uiState: FitPulseState, onResetClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("SDG 3: Health Advice", fontSize = 22.sp, color = Color.White, fontWeight = FontWeight.Bold)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (uiState.isGoalReached) {
                    Text("Excellent work, ${uiState.userName}!", fontSize = 20.sp, color = SecondaryGreen, fontWeight = FontWeight.Bold)
                    Text("You have reached your 2.5L daily goal. This keeps your metabolism high and ensures maximum focus throughout the day.")
                } else {
                    Text("Keep pushing, ${uiState.userName}!", fontSize = 20.sp, color = Color(0xFFE57373), fontWeight = FontWeight.Bold)
                    Text("You are currently at ${uiState.totalWater}L. Remember, dehydration slows down your metabolism and causes fatigue. Drink up!")
                }

                Spacer(modifier = Modifier.height(24.dp))
                OutlinedButton(onClick = onResetClick, modifier = Modifier.fillMaxWidth()) {
                    Text("Reset All Data", color = Color(0xFFE57373))
                }
            }
        }
    }
}