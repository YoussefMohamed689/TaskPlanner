package com.taskplanner.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskplanner.ui.theme.*

// 1. نموذج البيانات التجريبية (Mock Data Model) للمعاينة
enum class TaskPriority { HIGH, MEDIUM, LOW }

data class TaskItem(
    val id: Int,
    val title: String,
    val description: String,
    val time: String,
    val priority: TaskPriority,
    val isCompleted: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    // قائمة بيانات تجريبية تفاعلية
    val mockTasks = remember {
        mutableStateListOf(
            TaskItem(1, "المهمة الأولى", "الأنتهاء من تمارين رفع الأثقال", "10:00 ص", TaskPriority.HIGH),
            TaskItem(2, "المهمة الثانية", "الأنتهاء من مهام الجامعة", "01:30 م", TaskPriority.MEDIUM),
            TaskItem(3, "المهمة الثالثة", "تجهيز وجبه صحية متكاملة", "06:00 م", TaskPriority.LOW, isCompleted = true),
            TaskItem(4, "المهمة الرابعة", "التحضير قبل النوم", "09:00 م", TaskPriority.MEDIUM)
        )
    }

    var selectedTab by remember { mutableStateOf(0) } // 0: الكل, 1: المعلقة, 2: المكتملة

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* فتح واجهة إضافة مهمة لاحقاً */ },
                containerColor = PrimaryColor,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "إضافة مهمة")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // شريط علوي ترحيبي
            HeaderSection()

            Spacer(modifier = Modifier.height(20.dp))

            // شريط الأيام الأفقي
            CalendarStripSection()

            Spacer(modifier = Modifier.height(24.dp))

            // التبويبات لتصفية المهام
            CategoryTabs(selectedTab = selectedTab, onTabSelected = { selectedTab = it })

            Spacer(modifier = Modifier.height(16.dp))

            // تصفية القائمة بناءً على التبويب المختار
            val filteredTasks = when (selectedTab) {
                1 -> mockTasks.filter { !it.isCompleted }
                2 -> mockTasks.filter { it.isCompleted }
                else -> mockTasks
            }

            // قائمة المهام
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (filteredTasks.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = "لا توجد مهام في هذا القسم", color = Color.Gray)
                        }
                    }
                } else {
                    items(filteredTasks, key = { it.id }) { task ->
                        TaskCard(
                            task = task,
                            onCheckedChange = { isChecked ->
                                val index = mockTasks.indexOfFirst { it.id == task.id }
                                if (index != -1) {
                                    mockTasks[index] = mockTasks[index].copy(isCompleted = isChecked)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "مرحباً بك 👋",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
            Text(
                text = "إليك مهامك اليومية",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        IconButton(
            onClick = { },
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
        ) {
            Icon(Icons.Default.Notifications, contentDescription = "التنبيهات", tint = PrimaryColor)
        }
    }
}

@Composable
fun CalendarStripSection() {
    val days = listOf("السبت", "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة")
    val dates = listOf("20", "21", "22", "23", "24", "25", "26")
    var activeIndex by remember { mutableStateOf(4) }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(days.size) { index ->
            val isSelected = index == activeIndex
            val cardBg by animateColorAsState(if (isSelected) PrimaryColor else MaterialTheme.colorScheme.surface)
            val textColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground

            Column(
                modifier = Modifier
                    .width(60.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardBg)
                    .clickable { activeIndex = index }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = days[index], fontSize = 12.sp, color = textColor.copy(alpha = 0.8f))
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = dates[index], fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
            }
        }
    }
}

@Composable
fun CategoryTabs(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    val tabs = listOf("الكل", "المعلقة", "المكتملة")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        tabs.forEachIndexed { index, title ->
            val isSelected = selectedTab == index
            val btnBg by animateColorAsState(if (isSelected) PrimaryColor.copy(alpha = 0.15f) else Color.Transparent)
            val btnTextColor = if (isSelected) PrimaryColor else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(btnBg)
                    .clickable { onTabSelected(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = btnTextColor,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun TaskCard(task: TaskItem, onCheckedChange: (Boolean) -> Unit) {
    val priorityColor = when (task.priority) {
        TaskPriority.HIGH -> HighPriorityColor
        TaskPriority.MEDIUM -> MediumPriorityColor
        TaskPriority.LOW -> LowPriorityColor
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // زر تغيير حالة المهمة
            IconButton(onClick = { onCheckedChange(!task.isCompleted) }) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.CheckCircle, // يمكنك تغيير الأيقونة للـ Unchecked لاحقاً
                    contentDescription = "حالة المهمة",
                    tint = if (task.isCompleted) SecondaryColor else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onBackground,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = task.description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = task.time,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.width(16.dp))

                    Box(
                        modifier = Modifier
                            .size(width = 45.dp, height = 6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(priorityColor)
                    )
                }
            }
        }
    }
}