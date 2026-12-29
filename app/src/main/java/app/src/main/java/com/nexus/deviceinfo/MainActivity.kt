package com.nexus.deviceinfo

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NexusApp(this) }
    }
}

data class DeviceInfo(val title: String, val value: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NexusApp(context: Context) {
    var dark by remember { mutableStateOf(true) }
    var persian by remember { mutableStateOf(true) }

    val info = remember(persian) {
        getDeviceInfo(context, persian)
    }

    MaterialTheme(
        colorScheme = if (dark) darkColorScheme() else lightColorScheme()
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Nexus") },
                    actions = {
                        TextButton(onClick = { persian = !persian }) {
                            Text(if (persian) "EN" else "فا")
                        }
                        TextButton(onClick = { dark = !dark }) {
                            Text(if (dark) "☀" else "☾")
                        }
                    }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        if (persian) "اطلاعات دستگاه" else "Device Information",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }

                items(info) { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(item.value)
                        }
                    }
                }
            }
        }
    }
}

fun getDeviceInfo(context: Context, fa: Boolean): List<DeviceInfo> {
    fun label(en: String, ir: String) = if (fa) ir else en

    val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memory = ActivityManager.MemoryInfo()
    manager.getMemoryInfo(memory)

    val ram = "${memory.availMem / 1048576} MB ${label("free", "آزاد")} / ${memory.totalMem / 1048576} MB"

    val stat = StatFs(Environment.getDataDirectory().path)
    val total = stat.totalBytes / 1073741824
    val free = stat.availableBytes / 1073741824

    val batteryIntent = context.registerReceiver(
        null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)
    )
    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val battery = if (level >= 0 && scale > 0) "${level * 100 / scale}%" else "N/A"

    val soc = if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL else Build.HARDWARE

    return listOf(
        DeviceInfo(label("Device", "دستگاه"), "${Build.MANUFACTURER} ${Build.MODEL}"),
        DeviceInfo(label("Processor", "پردازنده"), soc),
        DeviceInfo(label("Android", "اندروید"), "${Build.VERSION.RELEASE}"),
        DeviceInfo(label("RAM", "حافظه رم"), ram),
        DeviceInfo(label("Storage", "حافظه داخلی"), "$free GB ${label("free of", "آزاد از")} $total GB"),
        DeviceInfo(label("Battery", "باتری"), battery),
        DeviceInfo(label("Screen", "نمایشگر"), "${context.resources.displayMetrics.widthPixels} × ${context.resources.displayMetrics.heightPixels}")
    )
}
