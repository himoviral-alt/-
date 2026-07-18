package com.example.mathduel.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.mathduel.data.MatchRecord
import com.example.mathduel.logic.Difficulty
import com.example.mathduel.logic.MathDuelViewModel
import com.example.mathduel.logic.MathDuelViewModel.AppScreen
import com.example.mathduel.logic.OperationType
import com.example.mathduel.logic.Question
import java.text.SimpleDateFormat
import java.util.*

// Team Colors
val Player1Color = Color(0xFF0061A4)      // Clean Blue
val Player1Light = Color(0xFFD1E4FF).copy(alpha = 0.3f)
val Player1Dark = Color(0xFF0061A4)

val Player2Color = Color(0xFF8F4E00)      // Clean Warm Orange/Bronze
val Player2Light = Color(0xFFFFDEC0).copy(alpha = 0.3f)
val Player2Dark = Color(0xFF8F4E00)

val CorrectColor = Color(0xFF2E7D32)
val WrongColor = Color(0xFFBA1A1A)
val GoldColor = Color(0xFFE5A93C)         // Elegant Gold

val CleanBgColor = Color(0xFFFDFCFF)
val DarkTextColor = Color(0xFF1A1C1E)
val BorderColor = Color(0xFF1A1C1E).copy(alpha = 0.12f)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MathDuelApp(viewModel: MathDuelViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                fadeIn() with fadeOut()
            }
        ) { screen ->
            when (screen) {
                AppScreen.SPLASH -> SplashScreen(viewModel)
                AppScreen.SETTINGS -> SettingsScreen(viewModel)
                AppScreen.HISTORY -> HistoryScreen(viewModel)
                AppScreen.SETUP_PLAYERS -> SetupPlayersScreen(viewModel)
                AppScreen.SETUP_DIFFICULTY -> SetupDifficultyScreen(viewModel)
                AppScreen.SETUP_OPERATIONS -> SetupOperationsScreen(viewModel)
                AppScreen.SETUP_ROUNDS -> SetupRoundsScreen(viewModel)
                AppScreen.PLAY -> PlayScreen(viewModel)
                AppScreen.RESULTS -> ResultsScreen(viewModel)
            }
        }
    }
}

// 1. SPLASH SCREEN
@Composable
fun SplashScreen(viewModel: MathDuelViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanBgColor)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 600.dp)
        ) {
            Text(
                text = "تحدي الرياضيات",
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Player1Color,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Text(
                text = "المواجهة الكبرى للأرقام والتفكير السريع",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = DarkTextColor.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Animated / Beautiful Math Illustration Banner with soft border
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                    .shadow(4.dp, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_game_banner_1784377943602),
                    contentDescription = "Math Duel Illustration Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Main Menu Action Buttons (Clean Minimalism)
            Button(
                onClick = { viewModel.navigateTo(AppScreen.SETUP_PLAYERS) },
                colors = ButtonDefaults.buttonColors(containerColor = Player1Color, contentColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 24.dp)
                    .shadow(2.dp, RoundedCornerShape(16.dp))
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("بدء تحدي جديد", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Settings Button
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.SETTINGS) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = DarkTextColor),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = null, tint = Player1Color, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("الإعدادات", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                // History Button
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.HISTORY) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = DarkTextColor),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                ) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = Player2Color, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("السجل", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
            
            Text(
                text = "مناسب لجميع الأعمار • العب ثنائيًا مع صديقك على نفس الجهاز",
                fontSize = 12.sp,
                color = DarkTextColor.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
        }
    }
}

// 2. SETUP PLAYERS SCREEN
@Composable
fun SetupPlayersScreen(viewModel: MathDuelViewModel) {
    var p1Input by remember { mutableStateOf(viewModel.player1Name.value) }
    var p2Input by remember { mutableStateOf(viewModel.player2Name.value) }
 
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanBgColor)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 500.dp)
        ) {
            Text(
                text = "أسماء المتنافسين",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Player1Color,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Text(
                text = "أدخل اسم كل لاعب لبدء التحدي",
                fontSize = 15.sp,
                color = DarkTextColor.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 32.dp)
            )
 
            // Player 1 Card (Blue Team)
            Card(
                colors = CardDefaults.cardColors(containerColor = Player1Light),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Player1Color.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                    .padding(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("اللاعب الأول (الجهة العلوية - الأزرق)", color = Player1Color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = p1Input,
                        onValueChange = { p1Input = it },
                        placeholder = { Text("اللاعب 1") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Player1Color,
                            unfocusedBorderColor = Player1Color.copy(alpha = 0.3f),
                            focusedTextColor = DarkTextColor,
                            unfocusedTextColor = DarkTextColor,
                            focusedPlaceholderColor = DarkTextColor.copy(alpha = 0.4f),
                            unfocusedPlaceholderColor = DarkTextColor.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
 
            Spacer(modifier = Modifier.height(20.dp))
 
            // Player 2 Card (Orange Team)
            Card(
                colors = CardDefaults.cardColors(containerColor = Player2Light),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Player2Color.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                    .padding(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("اللاعب الثاني (الجهة السفلية - البرتقالي)", color = Player2Color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = p2Input,
                        onValueChange = { p2Input = it },
                        placeholder = { Text("اللاعب 2") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Player2Color,
                            unfocusedBorderColor = Player2Color.copy(alpha = 0.3f),
                            focusedTextColor = DarkTextColor,
                            unfocusedTextColor = DarkTextColor,
                            focusedPlaceholderColor = DarkTextColor.copy(alpha = 0.4f),
                            unfocusedPlaceholderColor = DarkTextColor.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
 
            Spacer(modifier = Modifier.height(32.dp))
 
            Button(
                onClick = {
                    viewModel.updatePlayerNames(p1Input, p2Input)
                    viewModel.navigateTo(AppScreen.SETUP_DIFFICULTY)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Player1Color, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(2.dp, RoundedCornerShape(14.dp))
            ) {
                Text("التالي: اختيار الصعوبة", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Filled.ChevronRight, contentDescription = null)
            }
 
            Spacer(modifier = Modifier.height(16.dp))
 
            TextButton(onClick = { viewModel.navigateTo(AppScreen.SPLASH) }) {
                Text("إلغاء والعودة", color = DarkTextColor.copy(alpha = 0.6f))
            }
        }
    }
}

// 3. SETUP DIFFICULTY SCREEN
@Composable
fun SetupDifficultyScreen(viewModel: MathDuelViewModel) {
    val selectedDifficulty by viewModel.difficulty.collectAsState()
 
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanBgColor)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 500.dp)
        ) {
            Text(
                text = "اختر مستوى الصعوبة",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Player1Color,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "حدد مستوى التحدي الحسابي المناسب لكم",
                fontSize = 15.sp,
                color = DarkTextColor.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 24.dp)
            )
 
            val difficulties = listOf(
                Triple(Difficulty.EASY, "سهل", "أرقام صغيرة وعمليات بسيطة، رائع للأطفال والبدء السريع."),
                Triple(Difficulty.MEDIUM, "متوسط", "عمليات متنوعة (جمع وطرح وضرب وقسمة) لجميع الأعمار."),
                Triple(Difficulty.HARD, "صعب", "أرقام كبيرة، عمليات مختلطة معقدة، ومسائل تحتاج للتفكير المتقدم."),
                Triple(Difficulty.AUTO, "تلقائي", "تتعدل الصعوبة تلقائيًا وصعودًا/هبوطًا بناءً على مستوى أدائكم!")
            )
 
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                difficulties.forEach { (diff, title, desc) ->
                    val isSelected = selectedDifficulty == diff
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Player1Color.copy(alpha = 0.08f) else Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.updateDifficulty(diff) }
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Player1Color else BorderColor,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .shadow(if (isSelected) 2.dp else 1.dp, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { viewModel.updateDifficulty(diff) },
                                colors = RadioButtonDefaults.colors(selectedColor = Player1Color, unselectedColor = DarkTextColor.copy(alpha = 0.3f))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(title, color = if (isSelected) Player1Color else DarkTextColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(desc, color = DarkTextColor.copy(alpha = 0.6f), fontSize = 12.sp, lineHeight = 16.sp)
                            }
                        }
                    }
                }
            }
 
            Spacer(modifier = Modifier.height(28.dp))
 
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.SETUP_PLAYERS) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                ) {
                    Text("السابق", color = DarkTextColor)
                }
 
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.SETUP_OPERATIONS) },
                    colors = ButtonDefaults.buttonColors(containerColor = Player1Color, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .shadow(2.dp, RoundedCornerShape(12.dp))
                ) {
                    Text("التالي: نوع العمليات", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Filled.ChevronRight, contentDescription = null)
                }
            }
        }
    }
}

// 4. SETUP OPERATIONS SCREEN
@Composable
fun SetupOperationsScreen(viewModel: MathDuelViewModel) {
    val selectedOp by viewModel.operationType.collectAsState()
 
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanBgColor)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 500.dp)
        ) {
            Text(
                text = "اختر نوع العمليات",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Player1Color,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "حدد العمليات الرياضية التي ترغبون في حلها",
                fontSize = 15.sp,
                color = DarkTextColor.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 20.dp)
            )
 
            val ops = listOf(
                Quadruple(OperationType.ADD, "الجمع (+)", "مثالي للأطفال والمهارات الحسابية السريعة.", "+"),
                Quadruple(OperationType.SUB, "الطرح (-)", "مهارات الطرح والفرق بين الأرقام بدون سوالب.", "-"),
                Quadruple(OperationType.MULT, "الضرب (×)", "اختبر مهارات جداول الضرب الأساسية والمتقدمة.", "×"),
                Quadruple(OperationType.DIV, "القسمة (÷)", "قسمة صحيحة بدون باقٍ ومصممة بعناية.", "÷"),
                Quadruple(OperationType.MIXED, "العمليات المختلطة", "مزيج يراعي أولويات العمليات الحسابية والأقواس.", "±"),
                Quadruple(OperationType.COMPARE, "مقارنة الأعداد", "مقارنة العمليات والأرقام باستخدام (> , < , =).", "?"),
                Quadruple(OperationType.FRACTIONS, "الكسور والنسب المئوية", "مهارات متقدمة للنسب والكسور في مستويات الصعوبة.", "%"),
                Quadruple(OperationType.WORD_PROBLEMS, "مسائل كلامية تفكيرية", "أسئلة ذكاء كلامية قصيرة ممتعة ومبسطة.", "💬"),
                Quadruple(OperationType.ALL, "عمليات مشكلة عشوائية", "يتم تشكيل الأسئلة عشوائيًا من كافة الأنواع لتشويق كامل!", "🎲")
            )
 
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(ops) { (op, title, desc, iconText) ->
                    val isSelected = selectedOp == op
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Player1Color.copy(alpha = 0.08f) else Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.updateOperationType(op) }
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Player1Color else BorderColor,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .shadow(if (isSelected) 2.dp else 1.dp, RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Player1Color else Color.LightGray.copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    iconText,
                                    color = if (isSelected) Color.White else DarkTextColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, color = if (isSelected) Player1Color else DarkTextColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(desc, color = DarkTextColor.copy(alpha = 0.5f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            RadioButton(
                                selected = isSelected,
                                onClick = { viewModel.updateOperationType(op) },
                                colors = RadioButtonDefaults.colors(selectedColor = Player1Color, unselectedColor = DarkTextColor.copy(alpha = 0.3f))
                            )
                        }
                    }
                }
            }
 
            Spacer(modifier = Modifier.height(16.dp))
 
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.SETUP_DIFFICULTY) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                ) {
                    Text("السابق", color = DarkTextColor)
                }
 
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.SETUP_ROUNDS) },
                    colors = ButtonDefaults.buttonColors(containerColor = Player1Color, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .shadow(2.dp, RoundedCornerShape(12.dp))
                ) {
                    Text("التالي: عدد الجولات والوقت", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Filled.ChevronRight, contentDescription = null)
                }
            }
        }
    }
}

// 5. SETUP ROUNDS AND TIMER SCREEN
@Composable
fun SetupRoundsScreen(viewModel: MathDuelViewModel) {
    val currentRounds by viewModel.totalRounds.collectAsState()
    val currentTimeSec by viewModel.roundTimeSeconds.collectAsState()
 
    val roundsOptions = listOf(3, 5, 10, 15)
    val timeOptions = listOf(
        Pair(5, "5 ثوانٍ"),
        Pair(10, "10 ثوانٍ"),
        Pair(15, "15 ثانية"),
        Pair(0, "بدون مؤقت")
    )
 
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanBgColor)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 500.dp)
        ) {
            Text(
                text = "ضبط الجولات والمؤقت",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Player1Color,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "اختر عدد جولات المواجهة وسرعة المؤقت الحسابي",
                fontSize = 15.sp,
                color = DarkTextColor.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 32.dp)
            )
 
            // 1. Rounds Selection Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
                    .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                    .shadow(1.dp, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("عدد جولات اللعب الكلي", color = Player1Color, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        roundsOptions.forEach { rounds ->
                            val isSelected = currentRounds == rounds
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Player1Color else Color.White)
                                    .clickable { viewModel.updateRoundsAndTime(rounds, currentTimeSec) }
                                    .border(1.dp, if (isSelected) Player1Color else BorderColor, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$rounds جولات",
                                    color = if (isSelected) Color.White else DarkTextColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
 
            // 2. Timer Selection Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
                    .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                    .shadow(1.dp, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("المؤقت الزمني لكل سؤال", color = Player1Color, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        timeOptions.forEach { (sec, label) ->
                            val isSelected = currentTimeSec == sec
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Player1Color else Color.White)
                                    .clickable { viewModel.updateRoundsAndTime(currentRounds, sec) }
                                    .border(1.dp, if (isSelected) Player1Color else BorderColor, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) Color.White else DarkTextColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
 
            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.SETUP_OPERATIONS) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                ) {
                    Text("السابق", color = DarkTextColor)
                }
 
                Button(
                    onClick = { viewModel.startNewMatch() },
                    colors = ButtonDefaults.buttonColors(containerColor = Player2Color, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .shadow(2.dp, RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ابدأ المواجهة الآن!", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
            }
        }
    }
}

// 6. PLAY SCREEN (Split Screen Masterpiece)
@Composable
fun PlayScreen(viewModel: MathDuelViewModel) {
    val p1Name by viewModel.player1Name.collectAsState()
    val p2Name by viewModel.player2Name.collectAsState()
    val p1Score by viewModel.player1Score.collectAsState()
    val p2Score by viewModel.player2Score.collectAsState()

    val currentRound by viewModel.currentRound.collectAsState()
    val totalRounds by viewModel.totalRounds.collectAsState()
    val question by viewModel.currentQuestion.collectAsState()
    val timeLeft by viewModel.timeLeftMillis.collectAsState()
    val roundTimeSec by viewModel.roundTimeSeconds.collectAsState()

    val isRoundOver by viewModel.isRoundOver.collectAsState()
    val isTieBreaker by viewModel.isTieBreaker.collectAsState()

    val p1Answered by viewModel.player1Answered.collectAsState()
    val p2Answered by viewModel.player2Answered.collectAsState()
    val p1ChoiceIsCorrect by viewModel.player1ChoiceIsCorrect.collectAsState()
    val p2ChoiceIsCorrect by viewModel.player2ChoiceIsCorrect.collectAsState()

    val p1Choice by viewModel.player1Choice.collectAsState()
    val p2Choice by viewModel.player2Choice.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanBgColor)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ================== PLAYER 1 ZONE (TOP 50%, ROTATED 180 DEG) ==================
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Player1Light)
                    .graphicsLayer(rotationZ = 180f) // Face Player 1 perfectly!
            ) {
                PlayerZoneContent(
                    playerName = p1Name,
                    playerScore = p1Score,
                    teamColor = Player1Color,
                    teamDarkColor = Player1Dark,
                    question = question,
                    answered = p1Answered,
                    myChoice = p1Choice,
                    myChoiceIsCorrect = p1ChoiceIsCorrect,
                    otherAnswered = p2Answered,
                    otherChoiceIsCorrect = p2ChoiceIsCorrect,
                    isRoundOver = isRoundOver,
                    onAnswerSelected = { choice -> viewModel.submitAnswer(1, choice) }
                )
            }

            // ================== MIDDLE CONTROL DIVIDER ==================
            MiddleDivider(
                question = question,
                currentRound = currentRound,
                totalRounds = totalRounds,
                timeLeftMs = timeLeft,
                totalTimeSec = roundTimeSec,
                isTieBreaker = isTieBreaker,
                isRoundOver = isRoundOver,
                p1Name = p1Name,
                p2Name = p2Name,
                p1ChoiceIsCorrect = p1ChoiceIsCorrect,
                p2ChoiceIsCorrect = p2ChoiceIsCorrect,
                onExitClick = { viewModel.navigateTo(AppScreen.SPLASH) }
            )

            // ================== PLAYER 2 ZONE (BOTTOM 50%, UPRIGHT) ==================
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Player2Light)
            ) {
                PlayerZoneContent(
                    playerName = p2Name,
                    playerScore = p2Score,
                    teamColor = Player2Color,
                    teamDarkColor = Player2Dark,
                    question = question,
                    answered = p2Answered,
                    myChoice = p2Choice,
                    myChoiceIsCorrect = p2ChoiceIsCorrect,
                    otherAnswered = p1Answered,
                    otherChoiceIsCorrect = p1ChoiceIsCorrect,
                    isRoundOver = isRoundOver,
                    onAnswerSelected = { choice -> viewModel.submitAnswer(2, choice) }
                )
            }
        }
    }
}

// Player Zone UI element
@Composable
fun BoxScope.PlayerZoneContent(
    playerName: String,
    playerScore: Int,
    teamColor: Color,
    teamDarkColor: Color,
    question: Question?,
    answered: Boolean,
    myChoice: String?,
    myChoiceIsCorrect: String?,
    otherAnswered: Boolean,
    otherChoiceIsCorrect: String?,
    isRoundOver: Boolean,
    onAnswerSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Player Info Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.KeepAliveSpaceBetween(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(teamColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (teamColor == Player1Color) "1" else "2",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (teamColor == Player1Color) "اللاعب الأول" else "اللاعب الثاني",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = teamColor,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = playerName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 140.dp)
                    )
                }
            }

            // Score Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100))
                    .background(teamColor)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .shadow(1.dp, RoundedCornerShape(100)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = String.format(Locale.ENGLISH, "%02d", playerScore),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        // Uncluttered, elegant negative spacer replacing duplicate question display
        Spacer(modifier = Modifier.weight(1f))

        // Grid of 4 Answer Buttons (Clean Minimalism style)
        if (question != null) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val chunkedOptions = question.options.chunked(2)
                chunkedOptions.forEach { rowOptions ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowOptions.forEach { option ->
                            val isMyChoice = myChoice == option
                            val isThisCorrect = option == question.correctAnswer

                            // Button State colors
                            val buttonBg = when {
                                isRoundOver && isThisCorrect -> CorrectColor
                                isMyChoice && myChoiceIsCorrect == "CORRECT" -> CorrectColor
                                isMyChoice && myChoiceIsCorrect == "WRONG" -> WrongColor
                                answered -> Color(0xFFF1F5F9).copy(alpha = 0.6f)
                                else -> Color.White
                            }

                            val buttonContentColor = when {
                                isRoundOver && isThisCorrect -> Color.White
                                isMyChoice -> Color.White
                                answered -> Color(0xFF94A3B8)
                                else -> DarkTextColor
                            }

                            val buttonBorderColor = when {
                                isRoundOver && isThisCorrect -> CorrectColor
                                isMyChoice && myChoiceIsCorrect == "CORRECT" -> CorrectColor
                                isMyChoice && myChoiceIsCorrect == "WRONG" -> WrongColor
                                answered -> Color.Transparent
                                else -> teamColor.copy(alpha = 0.2f)
                            }

                            Button(
                                onClick = { onAnswerSelected(option) },
                                enabled = !answered && !isRoundOver,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = buttonBg,
                                    contentColor = buttonContentColor,
                                    disabledContainerColor = buttonBg,
                                    disabledContentColor = buttonContentColor
                                ),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                                    .border(2.dp, buttonBorderColor, RoundedCornerShape(24.dp))
                                    .shadow(if (!answered && !isRoundOver) 2.dp else 0.dp, RoundedCornerShape(24.dp))
                            ) {
                                Text(
                                    text = option,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Loading placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = teamColor)
            }
        }
    }
}

// Split center bar (Clean Minimalism styling with Timer Progress Bars)
@Composable
fun MiddleDivider(
    question: Question?,
    currentRound: Int,
    totalRounds: Int,
    timeLeftMs: Long,
    totalTimeSec: Int,
    isTieBreaker: Boolean,
    isRoundOver: Boolean,
    p1Name: String,
    p2Name: String,
    p1ChoiceIsCorrect: String?,
    p2ChoiceIsCorrect: String?,
    onExitClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .background(Color.White)
            .shadow(4.dp),
        contentAlignment = Alignment.Center
    ) {
        // 1. Dual Timer Progress Bars (Left and Right edges)
        if (totalTimeSec > 0 && !isRoundOver) {
            val progressFraction = timeLeftMs.toFloat() / (totalTimeSec * 1000f)
            val progressHeightFraction = progressFraction.coerceIn(0f, 1f)
            val isUrgent = progressFraction < 0.3f
            val barColor = if (isUrgent) WrongColor else CorrectColor

            // Left progress bar
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .width(8.dp)
                    .background(Color(0xFFF2F0F4))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(progressHeightFraction)
                        .background(barColor)
                        .align(Alignment.BottomCenter)
                )
            }

            // Right progress bar
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(8.dp)
                    .background(Color(0xFFF2F0F4))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(progressHeightFraction)
                        .background(barColor)
                        .align(Alignment.BottomCenter)
                )
            }
        }

        // 2. Central Content Column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 56.dp)
        ) {
            // Round Badge Capsule
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100))
                    .background(Color(0xFFF2F0F4))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (isTieBreaker) "جولة كسر التعادل الفاصلة ⚔️" else "الجولة $currentRound / $totalRounds",
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Mathematical Question or Round Outcome Feedback
            if (question != null) {
                if (isRoundOver) {
                    val outcomeText = when {
                        p1ChoiceIsCorrect == "CORRECT" -> "نقطة لـ $p1Name! 🎉"
                        p2ChoiceIsCorrect == "CORRECT" -> "نقطة لـ $p2Name! 🎉"
                        else -> "تعادل / انتهى الوقت! ⏳"
                    }
                    Text(
                        text = outcomeText,
                        color = if (p1ChoiceIsCorrect == "CORRECT") Player1Color else if (p2ChoiceIsCorrect == "CORRECT") Player2Color else Color.Gray,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                } else {
                    val styledText = getStyledQuestionText(question.questionText)
                    Text(
                        text = styledText,
                        fontSize = if (question.questionText.length > 18) 22.sp else 32.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        lineHeight = 30.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Timer countdown text
            if (totalTimeSec > 0 && !isRoundOver) {
                val secondsRemaining = timeLeftMs / 1000.0
                val totalSeconds = timeLeftMs / 1000
                val formattedTime = String.format(Locale.ENGLISH, "00:%02d", totalSeconds)
                val isUrgent = secondsRemaining < 3.0

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isUrgent) WrongColor else CorrectColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formattedTime,
                        color = if (isUrgent) WrongColor else Color(0xFF64748B),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }
            } else if (totalTimeSec == 0 && !isRoundOver) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AllInclusive,
                        contentDescription = "بدون وقت",
                        tint = Color.Gray.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "بدون وقت",
                        color = Color.Gray.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 3. Floating pause/home shortcut button on left side
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 16.dp)
        ) {
            IconButton(
                onClick = onExitClick,
                modifier = Modifier
                    .size(36.dp)
                    .shadow(4.dp, CircleShape)
                    .background(Color.White, CircleShape)
                    .border(1.dp, Color(0xFFE2E8F0), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Filled.Home,
                    contentDescription = "الخروج للقائمة الرئيسية",
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun getStyledQuestionText(text: String): androidx.compose.ui.text.AnnotatedString {
    val words = text.split(" ")
    return androidx.compose.ui.text.buildAnnotatedString {
        words.forEachIndexed { index, word ->
            if (index > 0) append(" ")
            when {
                index == 0 -> {
                    withStyle(style = androidx.compose.ui.text.SpanStyle(color = Player1Color, fontWeight = FontWeight.Black)) {
                        append(word)
                    }
                }
                index == words.size - 1 -> {
                    withStyle(style = androidx.compose.ui.text.SpanStyle(color = Player2Color, fontWeight = FontWeight.Black)) {
                        append(word)
                    }
                }
                else -> {
                    withStyle(style = androidx.compose.ui.text.SpanStyle(color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)) {
                        append(word)
                    }
                }
            }
        }
    }
}

// 7. RESULTS SCREEN
@Composable
fun ResultsScreen(viewModel: MathDuelViewModel) {
    val p1Name by viewModel.player1Name.collectAsState()
    val p2Name by viewModel.player2Name.collectAsState()
    val p1Score by viewModel.player1Score.collectAsState()
    val p2Score by viewModel.player2Score.collectAsState()
 
    val p1Correct by viewModel.player1CorrectCount.collectAsState()
    val p2Correct by viewModel.player2CorrectCount.collectAsState()
    val p1Wrong by viewModel.player1WrongCount.collectAsState()
    val p2Wrong by viewModel.player2WrongCount.collectAsState()
 
    val winnerName by viewModel.winnerName.collectAsState()
    val isTied = winnerName == "draw"
 
    val records by viewModel.matchHistory.collectAsState()
    val currentRecord = records.firstOrNull() // Latest record
 
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanBgColor)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 550.dp)
        ) {
            // Trophy/Draw Header
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(GoldColor.copy(alpha = 0.2f))
                    .border(2.dp, GoldColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = GoldColor,
                    modifier = Modifier.size(48.dp)
                )
            }
 
            Spacer(modifier = Modifier.height(16.dp))
 
            // Game over titles
            val titleText = when {
                isTied -> "تعادل سلبي! 🤝"
                winnerName == p1Name -> "البطل $p1Name يفوز بالمباراة! 🏆"
                winnerName == p2Name -> "البطل $p2Name يفوز بالمباراة! 🏆"
                else -> "انتهت المباراة!"
            }
 
            Text(
                text = titleText,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Player1Color,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
 
            Text(
                text = "تهانينا للمتنافسين، أداء حسابي رائع!",
                fontSize = 14.sp,
                color = DarkTextColor.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )
 
            // Comparison Breakdown Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Player 1 summary
                Card(
                    colors = CardDefaults.cardColors(containerColor = Player1Light),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.5.dp, Player1Color.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .shadow(1.dp, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(p1Name, color = Player1Color, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(p1Score.toString(), color = DarkTextColor, fontSize = 36.sp, fontWeight = FontWeight.Black)
                        Text("نقطة", color = DarkTextColor.copy(alpha = 0.6f), fontSize = 12.sp)
 
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = BorderColor)
 
                        StatRow("الإجابات الصحيحة", p1Correct.toString(), CorrectColor)
                        StatRow("الإجابات الخاطئة", p1Wrong.toString(), WrongColor)
 
                        val speedStr = if (currentRecord != null) {
                            String.format(Locale.ENGLISH, "%.2fث", currentRecord.player1AvgSpeedSec)
                        } else "0.0ث"
                        StatRow("سرعة الاستجابة", speedStr, DarkTextColor)
                    }
                }
 
                // Player 2 summary
                Card(
                    colors = CardDefaults.cardColors(containerColor = Player2Light),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.5.dp, Player2Color.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .shadow(1.dp, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(p2Name, color = Player2Color, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(p2Score.toString(), color = DarkTextColor, fontSize = 36.sp, fontWeight = FontWeight.Black)
                        Text("نقطة", color = DarkTextColor.copy(alpha = 0.6f), fontSize = 12.sp)
 
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = BorderColor)
 
                        StatRow("الإجابات الصحيحة", p2Correct.toString(), CorrectColor)
                        StatRow("الإجابات الخاطئة", p2Wrong.toString(), WrongColor)
 
                        val speedStr = if (currentRecord != null) {
                            String.format(Locale.ENGLISH, "%.2fث", currentRecord.player2AvgSpeedSec)
                        } else "0.0ث"
                        StatRow("سرعة الاستجابة", speedStr, DarkTextColor)
                    }
                }
            }
 
            Spacer(modifier = Modifier.height(32.dp))
 
            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Main Menu
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.SPLASH) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                ) {
                    Text("القائمة الرئيسية", color = DarkTextColor)
                }
 
                // Rematch
                Button(
                    onClick = { viewModel.startNewMatch() },
                    colors = ButtonDefaults.buttonColors(containerColor = Player1Color, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(50.dp)
                        .shadow(2.dp, RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إعادة التحدي", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
 
            if (isTied) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.triggerManualTieBreaker() },
                    colors = ButtonDefaults.buttonColors(containerColor = WrongColor, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .shadow(2.dp, RoundedCornerShape(12.dp))
                ) {
                    Text("بدء جولة فاصلة (مواجهة كسر التعادل) ⚔️", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}
 
@Composable
fun StatRow(label: String, valStr: String, valColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = DarkTextColor.copy(alpha = 0.6f), fontSize = 11.sp)
        Text(valStr, color = valColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

// 8. SETTINGS SCREEN
@Composable
fun SettingsScreen(viewModel: MathDuelViewModel) {
    val soundEnabled by viewModel.soundEnabled.collectAsState()
    val penaltyEnabled by viewModel.penaltyEnabled.collectAsState()
    val speedBonusEnabled by viewModel.speedBonusEnabled.collectAsState()
 
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanBgColor)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 500.dp)
        ) {
            Text(
                text = "الإعدادات العامة",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Player1Color,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "تخصيص قواعد اللعب والمؤثرات الصوتية والجزاءات",
                fontSize = 14.sp,
                color = DarkTextColor.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 32.dp)
            )
 
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderColor, RoundedCornerShape(20.dp))
                    .shadow(1.dp, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // 1. Sound toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("المؤثرات الصوتية", color = DarkTextColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("أصوات التنبيه والعد التنازلي ونغمة الإجابات.", color = DarkTextColor.copy(alpha = 0.5f), fontSize = 12.sp)
                        }
                        Switch(
                            checked = soundEnabled,
                            onCheckedChange = { viewModel.toggleSound(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Player1Color)
                        )
                    }
 
                    Divider(color = BorderColor)
 
                    // 2. Penalty toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("خصم نقطة للإجابة الخاطئة", color = DarkTextColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("عند الخطأ يخصم نقطة من اللاعب بالإضافة لمنعه من الإجابة مجددًا.", color = DarkTextColor.copy(alpha = 0.5f), fontSize = 12.sp)
                        }
                        Switch(
                            checked = penaltyEnabled,
                            onCheckedChange = { viewModel.togglePenalty(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Player1Color)
                        )
                    }
 
                    Divider(color = BorderColor)
 
                    // 3. Speed Bonus toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("مكافأة السرعة الحسابية", color = DarkTextColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("منح نقطة إضافية عند اختيار الإجابة الصحيحة في أقل من ثانيتين.", color = DarkTextColor.copy(alpha = 0.5f), fontSize = 12.sp)
                        }
                        Switch(
                            checked = speedBonusEnabled,
                            onCheckedChange = { viewModel.toggleSpeedBonus(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Player1Color)
                        )
                    }
                }
            }
 
            Spacer(modifier = Modifier.height(32.dp))
 
            Button(
                onClick = { viewModel.navigateTo(AppScreen.SPLASH) },
                colors = ButtonDefaults.buttonColors(containerColor = Player1Color, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .shadow(2.dp, RoundedCornerShape(12.dp))
            ) {
                Text("حفظ والعودة للقائمة", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
 
// 9. HISTORY SCREEN
@Composable
fun HistoryScreen(viewModel: MathDuelViewModel) {
    val matches by viewModel.matchHistory.collectAsState()
    var showConfirmDialog by remember { mutableStateOf(false) }
 
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanBgColor)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 550.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.SPLASH) }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = DarkTextColor)
                }
                Text(
                    text = "سجل المواجهات الكبرى",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Player1Color
                )
                if (matches.isNotEmpty()) {
                    IconButton(onClick = { showConfirmDialog = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Clear all", tint = WrongColor)
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }
 
            Text(
                text = "نتائج المباريات التاريخية السابقة المخزنة محليًا",
                fontSize = 13.sp,
                color = DarkTextColor.copy(alpha = 0.5f),
                modifier = Modifier.padding(bottom = 24.dp)
            )
 
            if (matches.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = DarkTextColor.copy(alpha = 0.15f),
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "لا توجد نتائج مسجلة حتى الآن",
                            color = DarkTextColor.copy(alpha = 0.4f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp
                        )
                        Text(
                            "ابدأوا التحدي وسجلوا مواجهاتكم الرياضية هنا!",
                            color = DarkTextColor.copy(alpha = 0.3f),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(matches) { record ->
                        MatchHistoryRow(record)
                    }
                }
            }
 
            Spacer(modifier = Modifier.height(16.dp))
 
            Button(
                onClick = { viewModel.navigateTo(AppScreen.SPLASH) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = DarkTextColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
            ) {
                Text("العودة للقائمة الرئيسية", fontWeight = FontWeight.Bold)
            }
        }
    }
 
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("مسح السجل الكلي", fontWeight = FontWeight.Bold) },
            text = { Text("هل أنت متأكد من رغبتك في مسح سجل نتائج المباريات السابقة نهائيًا؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearHistory()
                        showConfirmDialog = false
                    }
                ) {
                    Text("نعم، امسح السجل", color = WrongColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("إلغاء", color = Color.Gray)
                }
            }
        )
    }
}
 
@Composable
fun MatchHistoryRow(record: MatchRecord) {
    val formatter = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()) }
    val dateStr = remember(record.timestamp) { formatter.format(Date(record.timestamp)) }
 
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
            .shadow(1.dp, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(dateStr, color = DarkTextColor.copy(alpha = 0.4f), fontSize = 11.sp)
 
                // Winner label
                val outcomeLabel = when (record.winnerName) {
                    "draw" -> "تعادل"
                    else -> "فوز البطل: ${record.winnerName}"
                }
                val outcomeColor = when (record.winnerName) {
                    "draw" -> GoldColor
                    else -> CorrectColor
                }
                Text(
                    text = outcomeLabel,
                    color = outcomeColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
 
            Spacer(modifier = Modifier.height(8.dp))
 
            // Scores row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Player 1
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        record.player1Name,
                        color = Player1Color,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${record.player1Score} نقطة",
                        color = DarkTextColor,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                    Text(
                        "سرعة: " + String.format(Locale.ENGLISH, "%.1fث", record.player1AvgSpeedSec),
                        color = DarkTextColor.copy(alpha = 0.5f),
                        fontSize = 11.sp
                    )
                }
 
                // VS
                Text(
                    text = "ضد",
                    color = DarkTextColor.copy(alpha = 0.2f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
 
                // Player 2
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        record.player2Name,
                        color = Player2Color,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${record.player2Score} نقطة",
                        color = DarkTextColor,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                    Text(
                        "سرعة: " + String.format(Locale.ENGLISH, "%.1fث", record.player2AvgSpeedSec),
                        color = DarkTextColor.copy(alpha = 0.5f),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// Quadruple helper data class for grid lists
private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

// Arrange.SpaceBetween fallback support for standard layout padding
@Composable
private fun Arrangement.KeepAliveSpaceBetween(): Arrangement.HorizontalOrVertical {
    return Arrangement.SpaceBetween
}
