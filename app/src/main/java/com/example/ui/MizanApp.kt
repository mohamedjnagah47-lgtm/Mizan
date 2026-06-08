package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MizanApp(viewModel: MizanViewModel = viewModel()) {
    val context = LocalContext.current
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val toastMsg by viewModel.templateToastMessage.collectAsStateWithLifecycle()

    // Handle ViewModel toast message internally via Compose SideEffect
    LaunchedEffect(toastMsg) {
        toastMsg?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearTemplateToast()
        }
    }

    // Force RTL locale presentation for the entire Egyptian Legal System UI
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                MizanTopBar(onClearHistory = {
                    if (currentTab == MizanTab.ADVISOR) {
                        viewModel.clearAdvisorHistory()
                        Toast.makeText(context, "تم مسح سجل الاستشارات.", Toast.LENGTH_SHORT).show()
                    }
                }, showClear = currentTab == MizanTab.ADVISOR)
            },
            bottomBar = {
                MizanBottomNavigation(
                    currentTab = currentTab,
                    onTabSelected = { viewModel.selectTab(it) }
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    // Visual atmosphere background: subtle slate-to-deep radial backdrop gradient
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(DeepSlateBg, Color(0xFF020617))
                        )
                    )
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                    },
                    label = "TabTransition"
                ) { tab ->
                    when (tab) {
                        MizanTab.ADVISOR -> AdvisorScreen(viewModel = viewModel)
                        MizanTab.TEMPLATES -> TemplatesScreen(viewModel = viewModel)
                        MizanTab.PROCEDURES -> ProceduresScreen(viewModel = viewModel)
                        MizanTab.TRANSLATE -> TranslationScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MizanTopBar(onClearHistory: () -> Unit, showClear: Boolean) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                // Golden Scale Icon Representation
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CardSlate)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Balance,
                        contentDescription = "Scale of Justice",
                        tint = AccentGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "مـيــزان AI",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = AccentGold,
                            letterSpacing = 1.2.sp
                        )
                    )
                    Text(
                        text = "المستشار القانوني المصري الذكي",
                        fontSize = 11.sp,
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        actions = {
            if (showClear) {
                IconButton(onClick = onClearHistory) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Clear Session History",
                        tint = TextMuted
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = DeepSlateBg,
            scrolledContainerColor = DeepSlateBg
        )
    )
}

@Composable
fun MizanBottomNavigation(
    currentTab: MizanTab,
    onTabSelected: (MizanTab) -> Unit
) {
    NavigationBar(
        containerColor = CardSlate,
        tonalElevation = 8.dp,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        NavigationBarItem(
            selected = currentTab == MizanTab.ADVISOR,
            onClick = { onTabSelected(MizanTab.ADVISOR) },
            icon = {
                Icon(
                    imageVector = if (currentTab == MizanTab.ADVISOR) Icons.Default.ChatBubble else Icons.Default.ChatBubbleOutline,
                    contentDescription = "AI Advisor",
                    modifier = Modifier.testTag("nav_advisor")
                )
            },
            label = { Text("مستشار الذكاء", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DeepSlateBg,
                selectedTextColor = AccentGold,
                indicatorColor = AccentGold,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
            )
        )

        NavigationBarItem(
            selected = currentTab == MizanTab.TEMPLATES,
            onClick = { onTabSelected(MizanTab.TEMPLATES) },
            icon = {
                Icon(
                    imageVector = if (currentTab == MizanTab.TEMPLATES) Icons.Default.Description else Icons.Default.Description,
                    contentDescription = "Templates",
                    modifier = Modifier.testTag("nav_templates")
                )
            },
            label = { Text("عقود ومذكرات", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DeepSlateBg,
                selectedTextColor = AccentGold,
                indicatorColor = AccentGold,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
            )
        )

        NavigationBarItem(
            selected = currentTab == MizanTab.PROCEDURES,
            onClick = { onTabSelected(MizanTab.PROCEDURES) },
            icon = {
                Icon(
                    imageVector = if (currentTab == MizanTab.PROCEDURES) Icons.Default.Gavel else Icons.Outlined.Gavel,
                    contentDescription = "Procedures",
                    modifier = Modifier.testTag("nav_procedures")
                )
            },
            label = { Text("إجراءات مصرية", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DeepSlateBg,
                selectedTextColor = AccentGold,
                indicatorColor = AccentGold,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
            )
        )

        NavigationBarItem(
            selected = currentTab == MizanTab.TRANSLATE,
            onClick = { onTabSelected(MizanTab.TRANSLATE) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Translate,
                    contentDescription = "Legal Translate",
                    modifier = Modifier.testTag("nav_translate")
                )
            },
            label = { Text("مترجم ميزان", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DeepSlateBg,
                selectedTextColor = AccentGold,
                indicatorColor = AccentGold,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
            )
        )
    }
}

// ==================== Screen 1: AI Legal Advisor ====================
@Composable
fun AdvisorScreen(viewModel: MizanViewModel) {
    val chatInput by viewModel.chatInput.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    val currentResponse by viewModel.currentResponse.collectAsStateWithLifecycle()
    val history by viewModel.consultationHistory.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current

    val preSetSuggestions = listOf(
        "كيف أشتري شقة سكنية بأمان لتفادي النصب العقاري بمصر؟",
        "ما هي عقوبة التبديد وخيانة الأمانة لإيصال الأمانة؟",
        "هل عقد البيع الابتدائي يورث طبقاً للقانون المدني المصري؟",
        "ما شروط وإجراءات دعوى صحة توقيع بمحكمة مصرية؟"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Quick suggestions carousel
        Text(
            text = "اقتراحات لاستشاراتك القانونية:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = AccentGold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(preSetSuggestions) { sug ->
                Box(
                    modifier = Modifier
                        .background(CardSlate, RoundedCornerShape(20.dp))
                        .border(1.dp, BorderSlate, RoundedCornerShape(20.dp))
                        .clickable {
                            viewModel.updateChatInput(sug)
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = sug,
                        fontSize = 11.sp,
                        color = TextLight,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Live Chat Q&A Frame State
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (currentResponse == null && !isChatLoading && history.isEmpty()) {
                // Empty State Setup
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = "Tips",
                        tint = AccentGold.copy(alpha = 0.6f),
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "اسأل ميزان أي سؤال قانوني في مصر",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "مثل: قوانين الإيجارات، تأسيس شركة، عقود الملكية، المواريث، الضرائب العقارية، الأحوال الشخصية وغيرها.",
                        fontSize = 12.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Ongoing AI Response
                    if (currentResponse != null || isChatLoading) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CardSlate)
                                    .border(1.dp, BorderSlate, RoundedCornerShape(12.dp))
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(
                                                if (isChatLoading) ModelGreen else AccentGold,
                                                CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isChatLoading) "جاري دراسة استشارتك وتحليل البنود القانونية..." else "مستشار ميزان يجيبك:",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isChatLoading) ModelGreen else AccentGold
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    if (!isChatLoading && currentResponse != null) {
                                        IconButton(onClick = {
                                            val clipboard =
                                                context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("Mizan Advice", currentResponse)
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "تم نسخ الرد القانوني ميزان!", Toast.LENGTH_SHORT).show()
                                        }) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy text",
                                                tint = TextMuted,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                if (isChatLoading) {
                                    ScalesBalanceLoadingAnimation()
                                } else {
                                    Text(
                                        text = currentResponse ?: "",
                                        fontSize = 14.sp,
                                        lineHeight = 22.sp,
                                        color = TextLight,
                                        modifier = Modifier.testTag("ai_result_text")
                                    )
                                }
                            }
                        }
                    }

                    // Historic list from SQLite Room
                    if (history.isNotEmpty()) {
                        item {
                            Divider(color = BorderSlate, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
                            Text(
                                text = "جلسات الاستشارات السابقة المحفوظة:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted
                            )
                        }

                        items(history) { record ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectHistoryItem(record) },
                                colors = CardDefaults.cardColors(containerColor = CardSlate.copy(alpha = 0.5f)),
                                border = BorderStroke(1.dp, BorderSlate.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = record.question,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextLight,
                                        maxLines = 1,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = record.answer,
                                        fontSize = 12.sp,
                                        color = TextMuted,
                                        maxLines = 2,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Chat Input Field
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = chatInput,
                onValueChange = { viewModel.updateChatInput(it) },
                placeholder = { Text("اكتب استشارتك القانونية المصرية هنا...", color = TextMuted, fontSize = 13.sp) },
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, BorderSlate, RoundedCornerShape(24.dp))
                    .testTag("advisor_input_field"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = CardSlate,
                    unfocusedContainerColor = CardSlate,
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    viewModel.askAdvisor()
                    keyboardController?.hide()
                })
            )

            Spacer(modifier = Modifier.width(8.dp))

            FloatingActionButton(
                onClick = {
                    viewModel.askAdvisor()
                    keyboardController?.hide()
                },
                containerColor = AccentGold,
                contentColor = DeepSlateBg,
                shape = CircleShape,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("ask_ai_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send consultations query",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Super modern custom scaling balance scale AI animation indicating analytical calculations
 */
@Composable
fun ScalesBalanceLoadingAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "ScaleSweep")
    val rotation by infiniteTransition.animateFloat(
        initialValue = -15f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .drawBehind {
                    // Draw a modern custom glowing golden balance scale swinging
                    val pivot = Offset(size.width / 2, size.height / 3)
                    val beamLength = size.width * 0.7f

                    // Draw base vertical stem
                    drawLine(
                        color = Color(0xFFE2B659),
                        start = Offset(size.width / 2, size.height),
                        end = pivot,
                        strokeWidth = 6f
                    )

                    // Draw the rotating beam
                    val angleRad = Math.toRadians(rotation.toDouble())
                    val dx = (beamLength / 2 * Math.cos(angleRad)).toFloat()
                    val dy = (beamLength / 2 * Math.sin(angleRad)).toFloat()

                    val leftHook = Offset(pivot.x - dx, pivot.y - dy)
                    val rightHook = Offset(pivot.x + dx, pivot.y + dy)

                    drawLine(
                        color = Color(0xFFE2B659),
                        start = leftHook,
                        end = rightHook,
                        strokeWidth = 5f
                    )

                    // Draw balance plates
                    // Left plate hanging down
                    val plateRadius = size.width * 0.12f
                    val leftCenter = Offset(leftHook.x, leftHook.y + 24f)
                    drawLine(Color(0xFF9A7432), leftHook, Offset(leftHook.x - 8, leftHook.y + 16), 3f)
                    drawLine(Color(0xFF9A7432), leftHook, Offset(leftHook.x + 8, leftHook.y + 16), 3f)
                    drawArc(
                        color = Color(0xFFE2B659),
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(leftCenter.x - plateRadius, leftCenter.y - plateRadius / 2),
                        size = androidx.compose.ui.geometry.Size(plateRadius * 2, plateRadius),
                        style = Stroke(width = 4f)
                    )

                    // Right plate hanging down
                    val rightCenter = Offset(rightHook.x, rightHook.y + 24f)
                    drawLine(Color(0xFF9A7432), rightHook, Offset(rightHook.x - 8, rightHook.y + 16), 3f)
                    drawLine(Color(0xFF9A7432), rightHook, Offset(rightHook.x + 8, rightHook.y + 16), 3f)
                    drawArc(
                        color = Color(0xFFE2B659),
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(rightCenter.x - plateRadius, rightCenter.y - plateRadius / 2),
                        size = androidx.compose.ui.geometry.Size(plateRadius * 2, plateRadius),
                        style = Stroke(width = 4f)
                    )
                }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "ميزان العدالة يتحقق من القوانين والتشريعات والمبادئ القضائية المصرية...",
            fontSize = 11.sp,
            color = TextMuted,
            textAlign = TextAlign.Center
        )
    }
}


// ==================== Screen 2: Templates (Contracts & Memos) ====================
@Composable
fun TemplatesScreen(viewModel: MizanViewModel) {
    val category by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedTemplate by viewModel.selectedTemplate.collectAsStateWithLifecycle()
    val editorText by viewModel.editorText.collectAsStateWithLifecycle()
    val savedDrafts by viewModel.savedDrafts.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val categories = listOf("عقود", "مذكرات", "دعاوى")

    if (selectedTemplate == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Category Tabs Swapper
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSlate, RoundedCornerShape(10.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                categories.forEach { cat ->
                    val active = category == cat
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) AccentGold else Color.Transparent)
                            .clickable { viewModel.setCategory(cat) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
                            color = if (active) DeepSlateBg else TextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Scrollable template matching items
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val list = LegalPresets.templates.filter { it.category == category }
                items(list) { temp ->
                    // Check if local Room matching draft exists
                    val hasDraft = savedDrafts.any { it.templateKey == temp.key }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectTemplate(temp) }
                            .testTag("template_card_${temp.key}"),
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        border = BorderStroke(1.dp, if (hasDraft) ModelGreen.copy(alpha = 0.6f) else BorderSlate)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = temp.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentGold
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                if (hasDraft) {
                                    Box(
                                        modifier = Modifier
                                            .background(ModelGreen.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("مسودة محفوظة", fontSize = 10.sp, color = ModelGreen)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = temp.description,
                                fontSize = 12.sp,
                                color = TextMuted,
                                lineHeight = 18.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "تعديل، معاينة ونسخ ⟵",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ModelGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Document Customization & Preview Panel
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = { viewModel.closeTemplateEditor() }) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = AccentGold)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = selectedTemplate!!.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGold
                    )
                    Text(
                        text = "صياغة قانونية قابلة للتعديل والنسخ للحافظة",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dynamic Editing Panel Box
            TextField(
                value = editorText,
                onValueChange = { viewModel.updateEditorText(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
                    .testTag("document_editor_field"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = CardSlate,
                    unfocusedContainerColor = CardSlate,
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 13.sp,
                    lineHeight = 22.sp,
                    fontFamily = FontFamily.Monospace
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Control Actions Panel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.saveTemplateDraft()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ModelGreen, contentColor = White),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_draft_button")
                ) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = "Save")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حفظ المسودة", fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Contract Content", editorText)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "تم نسخ محتوى النموذج الحافظة!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGold, contentColor = DeepSlateBg),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("copy_template_button")
                ) {
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("نسخ مستند", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { viewModel.resetTemplateToDefault() },
                border = BorderStroke(1.dp, SoftSlate),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.Restore, contentDescription = "Restore Default")
                Spacer(modifier = Modifier.width(6.dp))
                Text("استعادة البنود النموذجية الرسمية", fontSize = 12.sp)
            }
        }
    }
}


// ==================== Screen 3: Procedures (Civil / Administrative) ====================
@Composable
fun ProceduresScreen(viewModel: MizanViewModel) {
    val selectedProcedure by viewModel.selectedProcedure.collectAsStateWithLifecycle()

    if (selectedProcedure == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "دليل الإجراءات القانونية والمؤسساتية بمصر:",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = AccentGold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(LegalPresets.procedures) { proc ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectProcedure(proc) }
                            .testTag("procedure_card_${proc.title}"),
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        border = BorderStroke(1.dp, BorderSlate)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(AccentGold.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Gavel,
                                        contentDescription = "Law",
                                        tint = AccentGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = proc.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextLight
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = proc.description,
                                fontSize = 12.sp,
                                color = TextMuted,
                                maxLines = 2,
                                lineHeight = 18.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "استعراض الخطوات والأوراق الرسمية ⟵",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentGold
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        val proc = selectedProcedure!!
        // Interactive Checklist State Management
        var selectedRequirements by remember(proc.title) { mutableStateOf(setOf<Int>()) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.selectProcedure(null) }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = AccentGold)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = proc.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentGold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress status header
            val progress = selectedRequirements.size.toFloat() / proc.requirements.size.toFloat()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CardSlate)
                    .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "جاهزية أوراقك ومستنداتك القانونية:",
                    fontSize = 12.sp,
                    color = TextLight,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = ModelGreen,
                    trackColor = BorderSlate
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "لقد جمعت ${selectedRequirements.size} من أصل ${proc.requirements.size} أوراق مطلوبة للعملية.",
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Documents requirement interactive checkboxes
            Text(
                text = "المستندات والأوراق اللازمة لتفادي الرفض:",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = AccentGold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            proc.requirements.forEachIndexed { index, req ->
                val checked = selectedRequirements.contains(index)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedRequirements = if (checked) {
                                selectedRequirements - index
                            } else {
                                selectedRequirements + index
                            }
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = {
                            selectedRequirements = if (checked) {
                                selectedRequirements - index
                            } else {
                                selectedRequirements + index
                            }
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = ModelGreen,
                            checkmarkColor = DeepSlateBg
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = req,
                        fontSize = 12.sp,
                        color = if (checked) TextMuted else TextLight,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Steps section
            Text(
                text = "الخطوات التسلسلية للإجراء بالتفصيل:",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = AccentGold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            proc.steps.forEach { step ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSlate.copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, BorderSlate.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = step,
                        fontSize = 12.sp,
                        color = TextLight,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}


// ==================== Screen 4: Translation & Dictionary ====================
@Composable
fun TranslationScreen(viewModel: MizanViewModel) {
    val translateInput by viewModel.translationInput.collectAsStateWithLifecycle()
    val translateOutput by viewModel.translationOutput.collectAsStateWithLifecycle()
    val isTranslating by viewModel.isTranslating.collectAsStateWithLifecycle()
    val direction by viewModel.translationDirection.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchTranslationQuery.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Box 1: AI Interactive Legal Translator
        Text(
            text = "مترجم ميزان القانوني بالذكاء الاصطناعي:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = AccentGold
        )
        Text(
            text = "لترجمة بنود العقود، شروط الدعاوي وتفسيرات المصطلحات بدقة",
            fontSize = 11.sp,
            color = TextMuted,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Direction toggler row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSlate, RoundedCornerShape(8.dp))
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val arToEn = direction == "ar_to_en"
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (arToEn) AccentGold else Color.Transparent)
                    .clickable { viewModel.setTranslationDirection("ar_to_en") }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "عربي ⟵ إنجليزي",
                    color = if (arToEn) DeepSlateBg else TextMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (!arToEn) AccentGold else Color.Transparent)
                    .clickable { viewModel.setTranslationDirection("en_to_ar") }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "English ⟵ Arabic",
                    color = if (!arToEn) DeepSlateBg else TextMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Input sentence
        TextField(
            value = translateInput,
            onValueChange = { viewModel.updateTranslationInput(it) },
            placeholder = {
                Text(
                    if (direction == "ar_to_en") "أدخل المصطلح أو البند القانوني العربي هنا لترجمته..."
                    else "Enter English legal phrase here for translation...",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
                .testTag("translation_input_field"),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = CardSlate,
                unfocusedContainerColor = CardSlate,
                focusedTextColor = TextLight,
                unfocusedTextColor = TextLight,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            textStyle = TextStyle(
                fontSize = 13.sp,
                textDirection = if (direction == "ar_to_en") androidx.compose.ui.text.style.TextDirection.Rtl else androidx.compose.ui.text.style.TextDirection.Ltr
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Trigger translate button
        Button(
            onClick = {
                viewModel.translateAIDirectly()
                keyboardController?.hide()
            },
            colors = ButtonDefaults.buttonColors(containerColor = ModelGreen, contentColor = White),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("translate_now_button")
        ) {
            Icon(imageVector = Icons.Default.Gavel, contentDescription = "Translate")
            Spacer(modifier = Modifier.width(8.dp))
            Text("ترجمة وصياغة ذكية بميزان كود", fontSize = 13.sp)
        }

        // Output translation frame
        if (isTranslating || translateOutput != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardSlate)
                    .border(1.dp, BorderSlate, RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "الترجمة القانونية المعتمدة:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGold
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    if (!isTranslating && translateOutput != null) {
                        IconButton(onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Legal Translation", translateOutput)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "تم نسخ الترجمة القانونية!", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = TextMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (isTranslating) {
                    CircularProgressIndicator(color = ModelGreen, modifier = Modifier.size(24.dp).align(Alignment.CenterHorizontally))
                } else {
                    Text(
                        text = translateOutput ?: "",
                        fontSize = 13.sp,
                        color = TextLight,
                        lineHeight = 20.sp,
                        modifier = Modifier.testTag("translation_output_result")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Box 2: Static dictionary lookup for Egypt terms
        Text(
            text = "القاموس القانوني المصري السريع:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = AccentGold
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Dictionary search bar
        TextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchTranslationQuery(it) },
            placeholder = { Text("ابحث في القاموس عن تعبير أو كلمة...", color = TextMuted, fontSize = 12.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, BorderSlate, RoundedCornerShape(8.dp)),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = CardSlate,
                unfocusedContainerColor = CardSlate,
                focusedTextColor = TextLight,
                unfocusedTextColor = TextLight,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search Dictionary", tint = TextMuted) },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // List inside column since parent verticalScroll is used (or manual heights)
        val filteredList = viewModel.getFilteredTranslations()
        if (filteredList.isEmpty()) {
            Text(
                text = "لا توجد نتائج مطابقة لبحثك في القاموس.",
                fontSize = 12.sp,
                color = TextMuted,
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                textAlign = TextAlign.Center
            )
        } else {
            filteredList.forEach { term ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSlate.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, BorderSlate.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = term.arabic,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextLight,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(imageVector = Icons.Default.SwapHoriz, contentDescription = "to", tint = AccentGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = term.english,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ModelGreen,
                                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                                textAlign = TextAlign.End
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = term.explanation,
                            fontSize = 11.sp,
                            color = TextMuted,
                            lineHeight = 16.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
