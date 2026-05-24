package com.example.ea.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ea.R
import com.example.ea.ui.theme.*
import org.junit.Rule
import org.junit.Test

/**
 * 页面截图测试 - 运行命令：
 * ./gradlew :app:recordPaparazziDebug
 *
 * 截图输出到: app/src/test/snapshots/
 */
class ScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        theme = "android:Theme.Material.Light.NoActionBar"
    )

    @Test
    fun splashScreen() {
        paparazzi.snapshot {
            EATheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(WarmBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_splash_logo),
                            contentDescription = null,
                            modifier = Modifier.size(160.dp)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            "🐾 宠伴健康",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = PeachPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "关爱每一个毛孩子",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }

    @Test
    fun personalScreen_login() {
        paparazzi.snapshot {
            EATheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(WarmBackground)
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Row {
                            Image(
                                painter = painterResource(id = R.drawable.ic_cat_cute),
                                contentDescription = null,
                                modifier = Modifier.size(60.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Image(
                                painter = painterResource(id = R.drawable.ic_dog_cute),
                                contentDescription = null,
                                modifier = Modifier.size(60.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "欢迎回来 🐾",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = WarmSurface),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                OutlinedTextField(
                                    value = "petlover",
                                    onValueChange = {},
                                    label = { Text("用户名") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = "password",
                                    onValueChange = {},
                                    label = { Text("密码") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    visualTransformation = PasswordVisualTransformation()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = true,
                                        onClick = {},
                                        colors = RadioButtonDefaults.colors(selectedColor = PeachPrimary)
                                    )
                                    Text("普通用户")
                                    Spacer(modifier = Modifier.width(16.dp))
                                    RadioButton(
                                        selected = false,
                                        onClick = {},
                                        colors = RadioButtonDefaults.colors(selectedColor = PeachPrimary)
                                    )
                                    Text("医生")
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = {},
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary)
                                ) {
                                    Text("登录", style = MaterialTheme.typography.titleMedium)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(onClick = {}) { Text("注册账号", color = CoralSecondary) }
                                    TextButton(onClick = {}) { Text("忘记密码?", color = CoralSecondary) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun deviceScreen() {
        paparazzi.snapshot {
            EATheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(WarmBackground)
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_dog_cute),
                            contentDescription = null,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "蓝牙设备连接",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // 模式选择卡片
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = WarmSurfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("连接方式", style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = "经典蓝牙 SPP",
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 设备连接区域
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = WarmSurfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("设备状态", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("🐾 设备状态：空闲")
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {},
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("搜索设备")
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun recordScreen() {
        paparazzi.snapshot {
            EATheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(WarmBackground)
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_paw_print),
                            contentDescription = null,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "检测记录",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // 示例记录卡片
                    listOf("小花 - 心率检测", "旺财 - 体温监测", "咪咪 - 综合检测").forEach { title ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = WarmSurfaceVariant),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text("2024-01-15 14:30", color = TextSecondary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row {
                                    Button(
                                        onClick = {},
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("查看详情") }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = {},
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("删除") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun petScreen() {
        paparazzi.snapshot {
            EATheme {
                Box(modifier = Modifier.fillMaxSize().background(WarmBackground)) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Text(
                            "🐾 我的宠物",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // 示例宠物卡片
                        listOf(
                            Triple("🐱 小花", "2 岁", "母"),
                            Triple("🐶 旺财", "3 岁", "公")
                        ).forEach { (name, age, gender) ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = WarmSurfaceVariant),
                                elevation = CardDefaults.cardElevation(3.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                        Icon(Icons.Default.Delete, contentDescription = "删除", tint = PeachPrimary)
                                    }
                                    Text("年龄：$age")
                                    Text("性别：$gender")
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {},
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = PeachPrimaryLight,
                                            contentColor = PeachPrimary
                                        )
                                    ) { Text("编辑信息") }
                                }
                            }
                        }
                    }

                    // FAB
                    FloatingActionButton(
                        onClick = {},
                        shape = RoundedCornerShape(18.dp),
                        containerColor = PeachPrimary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(24.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "添加宠物")
                    }
                }
            }
        }
    }

    @Test
    fun bottomNavBar() {
        paparazzi.snapshot {
            EATheme {
                NavigationBar(
                    containerColor = WarmBackground,
                    tonalElevation = 4.dp
                ) {
                    NavigationBarItem(
                        selected = true,
                        onClick = {},
                        icon = { Icon(Icons.Rounded.FavoriteBorder, contentDescription = null) },
                        label = { Text("记录") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PeachPrimary,
                            selectedTextColor = PeachPrimary,
                            indicatorColor = PeachPrimaryLight
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = {},
                        icon = { Icon(Icons.Rounded.Bluetooth, contentDescription = null) },
                        label = { Text("设备") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = {},
                        icon = { Icon(Icons.Rounded.LocalHospital, contentDescription = null) },
                        label = { Text("问诊") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = {},
                        icon = { Icon(Icons.Rounded.Pets, contentDescription = null) },
                        label = { Text("我的") }
                    )
                }
            }
        }
    }

    @Test
    fun chartScreen_topBar() {
        paparazzi.snapshot {
            EATheme {
                Scaffold(
                    topBar = {
                        @OptIn(ExperimentalMaterial3Api::class)
                        TopAppBar(
                            title = { Text("🐾 检测详情") },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = WarmBackground)
                        )
                    },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(
                            onClick = {},
                            icon = { Icon(Icons.Default.MedicalInformation, contentDescription = "诊断") },
                            text = { Text("一键问诊") },
                            shape = RoundedCornerShape(18.dp),
                            containerColor = PeachPrimary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(16.dp)
                    ) {
                        Text("📋 诊断结果：宠物心率正常，体温略高建议观察", color = PeachPrimary)
                        Spacer(modifier = Modifier.height(16.dp))
                        // Tab模拟
                        ScrollableTabRow(selectedTabIndex = 0) {
                            listOf("折线图", "堆叠柱状图", "雷达图", "异常图", "滑动均值", "箱线图").forEachIndexed { i, t ->
                                Tab(selected = i == 0, onClick = {}, text = { Text(t) })
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = WarmSurfaceVariant)
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("📊 图表区域", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun dialogs_petSelection() {
        paparazzi.snapshot {
            EATheme {
                AlertDialog(
                    onDismissRequest = {},
                    shape = RoundedCornerShape(24.dp),
                    title = { Text("选择宠物 🐾") },
                    text = {
                        Column {
                            listOf("小花", "旺财", "咪咪").forEach { name ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    RadioButton(
                                        selected = name == "小花",
                                        onClick = {},
                                        colors = RadioButtonDefaults.colors(selectedColor = PeachPrimary)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(name)
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {},
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary)
                        ) { Text("确认") }
                    },
                    dismissButton = {
                        TextButton(onClick = {}) { Text("取消") }
                    }
                )
            }
        }
    }

    @Test
    fun doctorScreen() {
        paparazzi.snapshot {
            EATheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(WarmBackground)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_paw_print),
                            contentDescription = null,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "问诊医生",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    listOf(
                        Triple("张爱宠", "犬猫内科", "女"),
                        Triple("李明达", "宠物外科", "男"),
                        Triple("王小萌", "宠物皮肤科", "女")
                    ).forEach { (name, specialty, gender) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = WarmSurfaceVariant),
                            elevation = CardDefaults.cardElevation(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .background(PeachPrimaryLight, shape = androidx.compose.foundation.shape.CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(
                                            id = if (gender == "女") R.drawable.ic_cat_cute else R.drawable.ic_dog_cute
                                        ),
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(specialty, color = PeachPrimary)
                                    Text("爱心宠物医院 · 8年经验", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("⭐ 4.8", color = PeachPrimary)
                                    Text("接诊56", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun petPhotoGallery() {
        paparazzi.snapshot {
            EATheme {
                Scaffold(
                    topBar = {
                        @OptIn(ExperimentalMaterial3Api::class)
                        TopAppBar(
                            title = { Text("小花 的相册 📷") },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = WarmBackground)
                        )
                    },
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = {},
                            shape = RoundedCornerShape(18.dp),
                            containerColor = PeachPrimary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "添加照片")
                        }
                    }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .background(WarmBackground)
                    ) {
                        TabRow(
                            selectedTabIndex = 0,
                            containerColor = WarmBackground,
                            contentColor = PeachPrimary
                        ) {
                            Tab(selected = true, onClick = {}, text = { Text("📸 日常记录", fontWeight = FontWeight.Bold) })
                            Tab(selected = false, onClick = {}, text = { Text("🏥 病情照片") })
                        }
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("暂无照片，点击 + 添加 🐾", color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
