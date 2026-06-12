package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IOPsychDashboard(viewModel: IOPsychViewModel) {
    // Force Persian RTL layout direction beautifully
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val projects by viewModel.projects.collectAsState()
        val currentProjectId by viewModel.currentProjectId.collectAsState()
        val currentProject by viewModel.currentProject.collectAsState()
        val employees by viewModel.employees.collectAsState()
        val selectedEmployee by viewModel.selectedEmployee.collectAsState()

        var showCreateProjectDialog by remember { mutableStateOf(false) }
        var currentTab by remember { mutableStateOf(0) }

        Scaffold(
            topBar = {
                Surface(
                    color = EditorialSurface,
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // SCU Logo Box and Titles (RTL arrangement is natural in Compose with LayoutDirection.Rtl)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(EditorialPrimary, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "SCU",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                Column {
                                    Text(
                                        text = "سامانه تحلیل روانشناختی",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = EditorialTextDark
                                    )
                                    Text(
                                        text = "دانشگاه شهید چمران اهواز",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EditorialTextMuted,
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            // Researcher Info and Quick Action
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "پژوهشگر ارشد",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EditorialPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                    Text(
                                        text = "پیام مکنت‌خواه",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EditorialTextDark,
                                        fontSize = 11.sp
                                    )
                                }
                                IconButton(
                                    onClick = { showCreateProjectDialog = true },
                                    modifier = Modifier
                                        .background(EditorialPrimary.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                        .size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "ایجاد پروژه جدید",
                                        tint = EditorialPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = EditorialBorder
                        )
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    modifier = Modifier.navigationBarsPadding(),
                    containerColor = EditorialNavigationBg,
                    tonalElevation = 1.dp
                ) {
                    val tabs = listOf(
                        Triple("پروژه‌ها", Icons.Default.Work, 0),
                        Triple("متقاضیان", Icons.Default.People, 1),
                        Triple("داشبورد", Icons.Default.Assessment, 2),
                        Triple("تحلیل متنی", Icons.Default.Psychology, 3),
                        Triple("تنظیمات آزمون", Icons.Default.Settings, 4)
                    )

                    tabs.forEach { (label, icon, index) ->
                        NavigationBarItem(
                            selected = currentTab == index,
                            onClick = { currentTab = index },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EditorialSecondary,
                                unselectedIconColor = EditorialTextMuted,
                                selectedTextColor = EditorialSecondary,
                                unselectedTextColor = EditorialTextMuted,
                                indicatorColor = EditorialPillContainer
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
                if (projects.isEmpty()) {
                    // Empty state layout
                    EmptyProjectsState(onCreateClick = { showCreateProjectDialog = true })
                } else if (currentProjectId == null) {
                    // Select project screen
                    ProjectSelectorScreen(
                        projects = projects,
                        onSelect = { viewModel.selectProject(it) },
                        onDelete = { viewModel.deleteProject(it) },
                        onCreateClick = { showCreateProjectDialog = true }
                    )
                } else {
                    // Main workspace
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Project Banner Detail (Editorial Aesthetic)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = EditorialTertiary),
                            border = BorderStroke(1.dp, EditorialBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Status pill matching px-2 py-1 bg-white/50 rounded-full
                                    Box(
                                        modifier = Modifier
                                            .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "پروژه فعال: ${currentProject?.name ?: ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EditorialSecondary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Text(
                                        text = "کد: #${currentProject?.id?.toString()?.takeLast(4) ?: "1284"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EditorialSecondary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "تحلیل تناسب فرد-شغل",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = EditorialSecondary,
                                    fontSize = 18.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = currentProject?.description ?: "تطبیق با شاخص موفقیت سازمان",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = EditorialTextMuted,
                                            maxLines = 2
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Button(
                                        onClick = { viewModel.selectProject(-1) }, // Back to select screen
                                        colors = ButtonDefaults.buttonColors(containerColor = EditorialPrimary),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text("تغییر پروژه", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Tab Contents
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "tab_fade"
                        ) { targetTab ->
                            when (targetTab) {
                                0 -> JobProfileScreen(viewModel = viewModel)
                                1 -> EmployeesScreen(viewModel = viewModel)
                                2 -> ResultsDashboardScreen(viewModel = viewModel)
                                3 -> TextAnalysisScreen(viewModel = viewModel)
                                4 -> CustomTestsScreen(viewModel = viewModel)
                            }
                        }
                    }
                }

                // Dialog to create a project
                if (showCreateProjectDialog) {
                    CreateProjectDialog(
                        onDismiss = { showCreateProjectDialog = false },
                        onSubmit = { name, desc ->
                            viewModel.createProject(name, desc)
                            showCreateProjectDialog = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyProjectsState(onCreateClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.School,
            contentDescription = null,
            modifier = Modifier.size(96.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "به سامانه پژوهشی روانشناسی سازمانی دانشگاه چمران خوش آمدید",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "طراحی و توسعه سیستم توسط پیام مکنت‌خواه جهت ارزیابی ابعاد شخصیت، سازگاری، تاب‌آوری و تناسب فرد با شغل انجام شده است.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onCreateClick,
            modifier = Modifier.testTag("create_first_project")
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("تعریف اولین پروژه سازمانی / پژوهشی")
        }
    }
}

@Composable
fun ProjectSelectorScreen(
    projects: List<Project>,
    onSelect: (Int) -> Unit,
    onDelete: (Project) -> Unit,
    onCreateClick: () -> Unit
) {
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
                text = "پروژه‌ها و سازمان‌های تحت ارزیابی",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            FilledTonalButton(onClick = onCreateClick) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("پروژه جدید", fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(projects) { project ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(project.id) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = project.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = project.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                maxLines = 2
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "تاریخ ثبت: ${project.createdDate}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { onDelete(project) }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف پروژه", tint = Color.Red.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreateProjectDialog(onDismiss: () -> Unit, onSubmit: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "تعریف پروژه یا سازمان جدید",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("عنوان سازمان یا پروژه") },
                    placeholder = { Text("مثلاً: شرکت پتروشیمی اهواز") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("توضیحات و شرح سناریو") },
                    placeholder = { Text("مثلاً: ارزیابی تناسب متقاضیان بخش حراست") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("انصراف")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { if (name.isNotBlank()) onSubmit(name, desc) },
                        enabled = name.isNotBlank(),
                        modifier = Modifier.testTag("submit_project_btn")
                    ) {
                        Text("ثبت و شروع")
                    }
                }
            }
        }
    }
}

// --- TAB 0: JOB PROFILE SCREEN ---
@Composable
fun JobProfileScreen(viewModel: IOPsychViewModel) {
    val jobProfile by viewModel.jobProfile.collectAsState()

    var jobTitle by remember { mutableStateOf("") }
    var duties by remember { mutableStateOf("") }
    var requiredSkills by remember { mutableStateOf("") }
    var workConditions by remember { mutableStateOf("") }
    var workInteractions by remember { mutableStateOf("") }
    var jobPressures by remember { mutableStateOf("") }
    var successIndicators by remember { mutableStateOf("") }

    // Personality sliders (target baseline scores)
    var targetExtraversion by remember { mutableFloatStateOf(60f) }
    var targetConscientiousness by remember { mutableFloatStateOf(70f) }
    var targetNeuroticism by remember { mutableFloatStateOf(30f) }
    var targetAgreeableness by remember { mutableFloatStateOf(65f) }
    var targetOpenness by remember { mutableFloatStateOf(60f) }
    var targetResilience by remember { mutableFloatStateOf(70f) }
    var targetMaxBurnout by remember { mutableFloatStateOf(40f) }
    var targetMaxStress by remember { mutableFloatStateOf(45f) }

    // Sync state when database loads jobProfile
    LaunchedEffect(jobProfile) {
        jobProfile?.let {
            jobTitle = it.jobTitle
            duties = it.duties
            requiredSkills = it.requiredSkills
            workConditions = it.workConditions
            workInteractions = it.workInteractions
            jobPressures = it.jobPressures
            successIndicators = it.successIndicators
            targetExtraversion = it.targetExtraversion
            targetConscientiousness = it.targetConscientiousness
            targetNeuroticism = it.targetNeuroticism
            targetAgreeableness = it.targetAgreeableness
            targetOpenness = it.targetOpenness
            targetResilience = it.targetResilience
            targetMaxBurnout = it.targetMaxBurnout
            targetMaxStress = it.targetMaxStress
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "تعریف مشخصات شغلی و ماتریس انتظارات روانشناختی",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "اطلاعات ثبت شده در این صفحه بنیان تناسب عاطفی-رفتاری فرد و شغل (Person-Job Fit) را تشکیل خواهد داد.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("۱. اطلاعات اساسی موقعیت شغلی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    
                    OutlinedTextField(
                        value = jobTitle,
                        onValueChange = { jobTitle = it },
                        label = { Text("عنوان شغل / رده سازمانی") },
                        placeholder = { Text("مثلاً: مهندس فرآیند ارشد") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = duties,
                        onValueChange = { duties = it },
                        label = { Text("شرح وظایف و فعالیت‌ها") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = requiredSkills,
                        onValueChange = { requiredSkills = it },
                        label = { Text("مهارت‌های تخصصی مورد نیاز (با کاما جدا کنید)") },
                        placeholder = { Text("مثلاً: شبیه‌سازی فرآیند، محاسبات هیدرولیک، کار با اسپن") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = workConditions,
                        onValueChange = { workConditions = it },
                        label = { Text("شرایط فیزیکی محیط کار") },
                        placeholder = { Text("مثلاً: کار در سایت صنعتی گرمسیری، نوبت‌کاری ۱۲ ساعته") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = workInteractions,
                        onValueChange = { workInteractions = it },
                        label = { Text("نوع تعاملات تیمی و مشتری") },
                        placeholder = { Text("مثلاً: هماهنگی شدید با اتاق کنترل مرکزی و پیمانکاران فرعی") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = jobPressures,
                        onValueChange = { jobPressures = it },
                        label = { Text("فشارهای شغلی متمایز کننده") },
                        placeholder = { Text("مثلاً: حساسیت ایمنی بالا در واکنش به شرایط اضطراری") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = successIndicators,
                        onValueChange = { successIndicators = it },
                        label = { Text("شاخص‌های روانشناختی موفقیت کاندیدا") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("۲. حداقل انتظارات رفتاری هدف (ماتریس استاندارد)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))

                    TargetSlider(label = "برون‌گرایی مطلوب در تعاملات تیمی", value = targetExtraversion, onValueChange = { targetExtraversion = it })
                    TargetSlider(label = "مسئولیت‌پذیری و سازمان‌یافتگی مورد نیاز", value = targetConscientiousness, onValueChange = { targetConscientiousness = it })
                    TargetSlider(label = "آستانه کنترل ثبات عاطفی و تنش کلامی (معکوس نوروتیسیزم)", value = 100f - targetNeuroticism, onValueChange = { targetNeuroticism = 100f - it })
                    TargetSlider(label = "سازگاری، همدلی و توافق با فرآیندهای تیمی", value = targetAgreeableness, onValueChange = { targetAgreeableness = it })
                    TargetSlider(label = "گشودگی به تغییرات و خلاقیت ساختار شکن", value = targetOpenness, onValueChange = { targetOpenness = it })
                    TargetSlider(label = "حداقل شاخص تاب‌آوری در برابر مشکلات کاری", value = targetResilience, onValueChange = { targetResilience = it })
                    TargetSlider(label = "حداکثر درصد فرسودگی قابل تحمل", value = targetMaxBurnout, onValueChange = { targetMaxBurnout = it })
                    TargetSlider(label = "سطح تحمل استرس بالا کشش عاطفی", value = targetMaxStress, onValueChange = { targetMaxStress = it })
                }
            }
        }

        item {
            Button(
                onClick = {
                    viewModel.saveJobProfile(
                        jobTitle, duties, requiredSkills, workConditions, workInteractions, jobPressures, successIndicators,
                        targetExtraversion, targetConscientiousness, targetNeuroticism, targetAgreeableness, targetOpenness,
                        targetResilience, targetMaxBurnout, targetMaxStress
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_job_profile_btn")
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("ذخیره پروفایل توصیفی و عاطفی شغل")
            }
        }
    }
}

@Composable
fun TargetSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text("${value.toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            )
        )
    }
}

// --- TAB 1: EMPLOYEES & TESTING SCREEN ---
@Composable
fun EmployeesScreen(viewModel: IOPsychViewModel) {
    val employees by viewModel.employees.collectAsState()
    val selectedEmployee by viewModel.selectedEmployee.collectAsState()
    val psychTests by viewModel.psychTests.collectAsState()
    val activeTestId by viewModel.activeTestId.collectAsState()
    val activeQuestions by viewModel.activeQuestions.collectAsState()

    var showRegisterDialog by remember { mutableStateOf(false) }
    var activeTestingAnswers by remember { mutableStateOf<MutableMap<Int, Int>>(mutableStateMapOf()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (selectedEmployee == null) {
            // Screen 1: Register or choose candidate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ثبت مراجع / کارمند تحت ارزیابی",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(onClick = { showRegisterDialog = true }) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("کاندید جدید", fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (employees.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "هیچ مراجع یا کاندیدی در این پروژه ثبت نشده است. گزینه‌ی «کاندید جدید» را کلیک کنید.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                    items(employees) { employee ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectEmployee(employee.id) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(employee.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${employee.roleTitle} | سن: ${employee.age} | تحصیلات: ${employee.education}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                    }
                                }
                                Row {
                                    FilledTonalButton(
                                        onClick = { viewModel.selectEmployee(employee.id) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("شروع سنجش", fontSize = 11.sp)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(onClick = { viewModel.deleteEmployee(employee) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف فرد", tint = Color.Red.copy(alpha = 0.7f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Screen 2: Active candidate panel — show tests
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ارزیابی تخصصی روانشناختی: ${selectedEmployee?.fullName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "موقعیت متقاضی: ${selectedEmployee?.roleTitle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }
                IconButton(onClick = { viewModel.clearEmployeeSelection() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "بازگشت")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (activeTestId == null) {
                // Show list of available tests
                Text("لیست آزمون‌های روانشناسی صنعتی و سازمانی آماده اجرا:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    items(psychTests) { test ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeTestingAnswers.clear()
                                    viewModel.selectTest(test.id)
                                },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (test.isCustom) {
                                            Icon(Icons.Default.SettingsSuggest, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }
                                        Text(test.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(test.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        activeTestingAnswers.clear()
                                        viewModel.selectTest(test.id)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text("اجرای آزمون", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                // ACTIVE TEST EXECUTION
                val currentTest = psychTests.find { it.id == activeTestId }
                
                Column(modifier = Modifier.fillMaxSize()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(currentTest?.title ?: "", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(currentTest?.description ?: "", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    if (activeQuestions.isEmpty()) {
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Text("این آزمون هنوز فاقد سوال در پایگاه داده است.", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(activeQuestions) { question ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = question.questionText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    // Scale options 1-5 or 0-4 depending on test
                                    val isResilienceOrMbi = activeTestId == "CD_RISC" || activeTestId == "MBI"
                                    val options = if (isResilienceOrMbi) {
                                        listOf("اصلاً درست نیست", "کمی درست است", "گاهی درست است", "بیشتر درست است", "تقریباً همیشه درست است").mapIndexed { idx, label -> idx to label }
                                    } else {
                                        listOf("کاملاً مخالفم", "مخالفم", "نظری ندارم", "موافقم", "کاملاً موافقم").mapIndexed { idx, label -> (idx + 1) to label }
                                    }

                                    // Display horizontal or grid options to guarantee targets > 48dp
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        options.forEach { (valOutput, label) ->
                                            val isSelected = activeTestingAnswers[question.id] == valOutput
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(44.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(
                                                            alpha = 0.05f
                                                        )
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                                        RoundedCornerShape(6.dp)
                                                    )
                                                    .clickable {
                                                        activeTestingAnswers[question.id] = valOutput
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label.split(" ")[0] + if (label.contains(" ")) ".." else "", // shorthand for small layout
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = { viewModel.selectTest(null) }) {
                            Text("انصراف")
                        }
                        
                        val isAllQuestionsAnswered = activeQuestions.isNotEmpty() && activeQuestions.all { activeTestingAnswers.containsKey(it.id) }
                        
                        Button(
                            onClick = {
                                viewModel.submitAnswers(activeTestId!!, activeTestingAnswers)
                                viewModel.selectTest(null)
                            },
                            enabled = isAllQuestionsAnswered,
                            modifier = Modifier.testTag("submit_answers_btn")
                        ) {
                            Text("ذخیره نهایی پاسخ‌نامه")
                        }
                    }
                }
            }
        }

        if (showRegisterDialog) {
            RegisterCandidateDialog(
                onDismiss = { showRegisterDialog = false },
                onSubmit = { name, gender, age, education, role ->
                    viewModel.registerEmployee(name, gender, age, education, role)
                    showRegisterDialog = false
                }
            )
        }
    }
}

@Composable
fun RegisterCandidateDialog(onDismiss: () -> Unit, onSubmit: (String, String, Int, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("مرد") }
    var age by remember { mutableStateOf("") }
    var education by remember { mutableStateOf("لیسانس") }
    var role by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ثبت مراجع / کارمند جدید",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام و نام خانوادگی مراجع") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it },
                        label = { Text("سن") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    
                    Column(modifier = Modifier.weight(2f)) {
                        Text("جنسیت", fontSize = 11.sp)
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("مرد", "زن").forEach { gen ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { gender = gen }.padding(end = 6.dp)
                                ) {
                                    RadioButton(selected = gender == gen, onClick = { gender = gen })
                                    Text(gen, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = education,
                    onValueChange = { education = it },
                    label = { Text("تحصیلات") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("سمت شغلی یا کاندیدا شده") },
                    placeholder = { Text("مثال: کارشناس فرآیند") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("انصراف")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val ageInt = age.toIntOrNull() ?: 25
                            if (name.isNotBlank()) onSubmit(name, gender, ageInt, education, role)
                        },
                        enabled = name.isNotBlank()
                    ) {
                        Text("ثبت کاندیدا")
                    }
                }
            }
        }
    }
}

// --- TAB 2: RESULTS DASHBOARD SCREEN ---
@Composable
fun ResultsDashboardScreen(viewModel: IOPsychViewModel) {
    val employees by viewModel.employees.collectAsState()
    val selectedEmployee by viewModel.selectedEmployee.collectAsState()
    val answers by viewModel.selectedEmployeeAnswers.collectAsState()
    val questions by viewModel.allQuestions.collectAsState()
    val jobProfile by viewModel.jobProfile.collectAsState()

    var showCompareDialog by remember { mutableStateOf(false) }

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
                text = "پروفایل نتایج و ارزیابی تناسب فرد-شغل",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            if (employees.size >= 2) {
                Button(
                    onClick = { showCompareDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.testTag("compare_candidates_btn")
                ) {
                    Icon(Icons.Default.Compare, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("مقایسه متقاضیان", fontSize = 11.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (employees.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("مراجع یا کاندیدی وجود ندارد. ابتدا ثبت مراجع و تکمیل آزمون را انجام دهید.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            // Select employee to view result profile
            var expanded by remember { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = true }
                        .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = selectedEmployee?.fullName ?: "جهت مشاهده کارنامه ارزیابی، فرد را انتخاب کنید",
                            fontWeight = FontWeight.Bold,
                            color = if (selectedEmployee != null) MaterialTheme.colorScheme.primary else Color.Gray
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    employees.forEach { emp ->
                        DropdownMenuItem(
                            text = { Text(emp.fullName) },
                            onClick = {
                                viewModel.selectEmployee(emp.id)
                                expanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (selectedEmployee != null) {
                val profile = PsychologyCalculator.calculateProfile(
                    selectedEmployee!!.id, selectedEmployee!!.fullName, questions, answers
                )

                if (!profile.hasCompletedAll) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("در حال تکمیل ارزیابی روانی...", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "مراجع عزیز هنوز آزمون‌های لازم را تکمیل نکرده است. لطفاً وارد تب «متقاضیان و آزمون» شوید و حداقل سه آزمون اصلی را تکمیل کنید تا گزارش پاشنه‌ای و ماتریس تناسب نمایان شود.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                } else {
                    val jobFitScore = PsychologyCalculator.calculateJobFit(profile, jobProfile)

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.weight(1f)) {
                        // Fit Quotient Widget
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1.5f)) {
                                        Text("ضریب تناسب فرد و شغل (Person-Job Fit)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("مقایسه رفتاری و عاطفی فرد با پروفایل مطلوب تعریف شده توسط محقق.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Box(
                                        modifier = Modifier.size(72.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            drawCircle(color = Color.LightGray.copy(alpha = 0.5f), style = Stroke(width = 8.dp.toPx()))
                                            drawArc(
                                                color = ScientificTeal,
                                                startAngle = -90f,
                                                sweepAngle = (jobFitScore / 100f) * 360f,
                                                useCenter = false,
                                                style = Stroke(width = 8.dp.toPx())
                                            )
                                        }
                                        Text("${jobFitScore.toInt()}%", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ScientificTeal)
                                    }
                                }
                            }
                        }

                        // Dimensions radar / visual comparative canvas
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("ماتریس انطباق هوش عاطفی و رفتاری", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    MetricGauge(label = "برون‌گرایی", score = profile.extraversion, target = jobProfile?.targetExtraversion ?: 60f)
                                    MetricGauge(label = "مسئولیت‌پذیری روانی", score = profile.conscientiousness, target = jobProfile?.targetConscientiousness ?: 70f)
                                    MetricGauge(label = "آستانه کنترل ثبات عاطفی", score = 100f - profile.neuroticism, target = 100f - (jobProfile?.targetNeuroticism ?: 30f))
                                    MetricGauge(label = "سازگاری بین‌فردی", score = profile.agreeableness, target = jobProfile?.targetAgreeableness ?: 65f)
                                    MetricGauge(label = "گشودگی اندیشه‌ای", score = profile.openness, target = jobProfile?.targetOpenness ?: 60f)
                                    MetricGauge(label = "تاب‌آوری روحی", score = profile.resilience, target = jobProfile?.targetResilience ?: 70f)
                                    MetricGauge(label = "ثبات فرسودگی شغلی (مطلوب: کمتر)", score = 100f - profile.burnout, target = 100f - (jobProfile?.targetMaxBurnout ?: 40f))
                                    MetricGauge(label = "کشش در برابر استرس", score = 100f - profile.stress, target = 100f - (jobProfile?.targetMaxStress ?: 45f))
                                }
                            }
                        }

                        // Clinical psychology interpretation
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Insights, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("تفسیر روانشناختی و راهکارهای کارشناسی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = PsychologyCalculator.generateInterpretation(profile, jobFitScore),
                                        style = MaterialTheme.typography.bodyMedium,
                                        lineHeight = 22.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showCompareDialog) {
            CompareCandidatesDialog(
                employees = employees,
                questions = questions,
                jobProfile = jobProfile,
                onDismiss = { showCompareDialog = false },
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun MetricGauge(label: String, score: Float, target: Float) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text("واقعی: ${score.toInt()}% | هدف: ${target.toInt()}%", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.LightGray.copy(alpha = 0.3f))
        ) {
            // Target point
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(score / 100f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ScientificTeal)
            )
            // Draw Target marker as indicator
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(4.dp)
                    .align(Alignment.CenterStart)
                    .offset(x = 340.dp * (target / 100f)) // rough offset for visual pointer
                    .background(AccentAmber)
            )
        }
    }
}

@Composable
fun CompareCandidatesDialog(
    employees: List<Employee>,
    questions: List<TestQuestion>,
    jobProfile: JobProfile?,
    onDismiss: () -> Unit,
    viewModel: IOPsychViewModel
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "جدول مقایسه همزمان کاندیداها با الگوی شغل",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(modifier = Modifier.height(350.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                .padding(8.dp)
                        ) {
                            Text("نام متقاضی", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text("سازگاری", modifier = Modifier.weight(0.7f), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                            Text("تاب‌آوری", modifier = Modifier.weight(0.7f), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                            Text("استرس", modifier = Modifier.weight(0.7f), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                            Text("ضریب تناسب", modifier = Modifier.weight(0.8f), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                        }
                    }

                    items(employees) { emp ->
                        // Gather details
                        var empAnswers by remember { mutableStateOf<List<Answer>>(emptyList()) }
                        LaunchedEffect(emp.id) {
                            empAnswers = viewModel.submitAnswersGet(emp.id) // Get answers for comparison
                        }
                        
                        val prof = PsychologyCalculator.calculateProfile(emp.id, emp.fullName, questions, empAnswers)
                        val fitScore = PsychologyCalculator.calculateJobFit(prof, jobProfile)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(emp.fullName, modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (prof.hasCompletedAll) "${prof.agreeableness.toInt()}%" else "--",
                                modifier = Modifier.weight(0.7f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                if (prof.hasCompletedAll) "${prof.resilience.toInt()}%" else "--",
                                modifier = Modifier.weight(0.7f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                if (prof.hasCompletedAll) "${prof.stress.toInt()}%" else "--",
                                modifier = Modifier.weight(0.7f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                if (prof.hasCompletedAll) "${fitScore.toInt()}%" else "ناتمام",
                                modifier = Modifier.weight(0.8f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                color = if (fitScore >= 70f) ScientificTeal else Color.Red,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = onDismiss) {
                        Text("بستن جدول")
                    }
                }
            }
        }
    }
}

// Help query answers inside comparison dialog
private suspend fun IOPsychViewModel.submitAnswersGet(employeeId: Int): List<Answer> {
    val database = IOPsychDatabase.getInstance(getApplication())
    return database.ioPsychDao.getAnswersByEmployeeSync(employeeId)
}


// --- TAB 3: TEXT ANALYSIS SCREEN (NLP) ---
@Composable
fun TextAnalysisScreen(viewModel: IOPsychViewModel) {
    val selectedEmployee by viewModel.selectedEmployee.collectAsState()
    val isAnalyzingText by viewModel.isAnalyzingText.collectAsState()
    val employeeTextAnalyses by viewModel.employeeTextAnalyses.collectAsState()

    var narrativeText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "تحلیل هوشمند متنی مشکلات و تعارضات کاری",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "مراجع با نوشتن آزادانه مشکلات، تعارضات بین فردی، خستگی روحی و تجربیات تلخ خود می‌تواند تحلیل مبتنی بر روانشناسی صنعتی دریافت کند.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        }

        if (selectedEmployee == null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f))
                ) {
                    Text(
                        "جهت استفاده از ماژول تحلیل متن، ابتدا از زبانه «متقاضیان و آزمون» یک مراجع فعال را انتخاب کنید.",
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "شرح آزاد تعارض یا فشار شغلی جاری کارمند: (${selectedEmployee?.fullName})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        OutlinedTextField(
                            value = narrativeText,
                            onValueChange = { narrativeText = it },
                            placeholder = { Text("مثال: من احساس می‌کنم مدیر دپارتمان کارهای همکاران دیگر را بدون مشورت به من ارجاع می‌دهد و زمان کافی برای بررسی ندارم. حجم کار بالاست و رفتارهای سرد مدیریت مرا نسبت به آینده شغلی کاملاً سرد کرده است...") },
                            minLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("work_problem_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (isAnalyzingText) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator()
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("هوش مصنوعی چمران در حال واکاوی روانشناختی متن...", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = {
                                    viewModel.submitTextAnalysis(narrativeText) {
                                        narrativeText = ""
                                    }
                                },
                                enabled = narrativeText.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("analyze_text_btn")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("پردازش زبانی و ریشه‌یابی تعارض")
                            }
                        }
                    }
                }
            }

            if (employeeTextAnalyses.isNotEmpty()) {
                item {
                    Text("سوابق تحلیل کلامی و گزارش‌های تولید شده مراجع:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }

                items(employeeTextAnalyses) { analysis ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("تاریخ ثبت تعامل: ${analysis.dateTime}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "روایت کاربر:\n\"${analysis.narrativeText}\"",
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = analysis.analysisResultText,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }
            }
        }
    }
}


// --- TAB 4: MODULAR TEST CREATOR ---
@Composable
fun CustomTestsScreen(viewModel: IOPsychViewModel) {
    val psychTests by viewModel.psychTests.collectAsState()
    
    var testId by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    
    var qText by remember { mutableStateOf("") }
    var qDimension by remember { mutableStateOf("") }
    var qGrading by remember { mutableIntStateOf(1) } // 1 for normal, -1 reverse
    
    var questionsList = remember { mutableStateListOf<Triple<String, String, Int>>() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "ماژول توسعه‌پذیر و پویاساز سازنده آزمون‌ها",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "یک محقق روانشناسی I/O می‌تواند فرضیات یا مقیاس‌های آزمایشی جدیدی اضافه کرده بدون لمس کدهای برنامه، آن را به پایگاه داده تزریق کند.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("تعریف سربرگ پرسشنامه جدید (روانشناسی)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    
                    OutlinedTextField(
                        value = testId,
                        onValueChange = { testId = it },
                        label = { Text("شناسه انگلیسی آزمون") },
                        placeholder = { Text("مثال: WORK_MOTIVATION") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("عنوان عمومی پرسشنامه") },
                        placeholder = { Text("مثال: مقیاس انگیزشی درونی هاکمن") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("توضیحات و دستورالعمل پاسخ‌دهی") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("افزودن گزاره / سوال تخصصی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    
                    OutlinedTextField(
                        value = qText,
                        onValueChange = { qText = it },
                        label = { Text("متن سوال") },
                        placeholder = { Text("مثال: کار فعلی من فاقد هر نوع خلاقیت برای بهبود فرآیند است.") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = qDimension,
                        onValueChange = { qDimension = it },
                        label = { Text("بعد روانشناختی ارزیابی شونده") },
                        placeholder = { Text("مثال: انگیزه درونی") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    // Grading rule options
                    Column {
                        Text("قوانین نمره‌گذاری سوال:", fontSize = 11.sp)
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { qGrading = 1 }.padding(end = 12.dp)
                            ) {
                                RadioButton(selected = qGrading == 1, onClick = { qGrading = 1 })
                                Text("عددی مستقیم (۱ تا ۵)", fontSize = 11.sp)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { qGrading = -1 }
                            ) {
                                RadioButton(selected = qGrading == -1, onClick = { qGrading = -1 })
                                Text("نمره‌گذاری معکوس (مثبت متمایل به انتها)", fontSize = 11.sp)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (qText.isNotBlank() && qDimension.isNotBlank()) {
                                questionsList.add(Triple(qText, qDimension, qGrading))
                                qText = ""
                                qDimension = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("درج در بسته سوالات")
                    }
                }
            }
        }

        if (questionsList.isNotEmpty()) {
            item {
                Text("سوالات موقت بسته جاری: (${questionsList.size} سوال)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            
            items(questionsList.toList()) { (q, d, g) ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(q, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("بعد هدف: $d | قاعده: ${if (g == 1) "مستقیم" else "معکوس"}", fontSize = 10.sp)
                        }
                        IconButton(onClick = { questionsList.remove(Triple(q, d, g)) }) {
                            Icon(Icons.Default.RemoveCircle, contentDescription = "حذف سوال", tint = Color.Red)
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        if (testId.isNotBlank() && title.isNotBlank()) {
                            viewModel.createCustomTest(testId, title, description, questionsList.toList())
                            // Clear inputs
                            testId = ""
                            title = ""
                            description = ""
                            questionsList.clear()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("انتشار پرسشنامه در کل سیستم")
                }
            }
        }

        item {
            Text("لیست پرسشنامه‌های روانشناسی کل سیستم:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }

        items(psychTests) { test ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(test.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            if (test.isCustom) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(AccentAmber.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("پویا و سفارشی", fontSize = 9.sp, color = AccentAmber, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(test.description, style = MaterialTheme.typography.labelSmall)
                    }
                    if (test.isCustom) {
                        IconButton(onClick = { viewModel.deleteCustomTest(test) }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف آزمون", tint = Color.Red.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }
}
