package com.example.digitwellbeing

import android.app.AppOpsManager
import android.app.Dialog
import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.digitwellbeing.activity.ApiWithRoomDBActivity
import com.example.digitwellbeing.activity.NewGalleryActivity
import com.example.digitwellbeing.databinding.ActivityMainBinding
import com.example.digitwellbeing.databinding.DialogTimerDesignBinding
import java.util.Calendar

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: AppUsageAdapter
    val categories = listOf(
        "All Categories",
        "No Specified",
        "Education/Business",
        "Entertainment",
        "Family",
        "Game",
        "Health/Fitness",
        "Social Networking",
        "System Apps",
        "Utility"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }


    private fun initView() {

        binding.btnRoom.setOnClickListener {
            startActivity(Intent(this, RoomDatabaseActivity::class.java))
        }

        binding.btnPagination.setOnClickListener {
            startActivity(Intent(this, ApiWithRoomDBActivity::class.java))
        }

        binding.btnGallery.setOnClickListener {
            startActivity(Intent(this, NewGalleryActivity::class.java))
        }

        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategories.adapter = spinnerAdapter

        adapter = AppUsageAdapter(emptyList(), { itemData ->

            if (Settings.canDrawOverlays(this) && isAccessibilityServiceEnabled(this)) {
                showTimerDialog(itemData)
            } else {
                if (!Settings.canDrawOverlays(this)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                }

                if (!isAccessibilityServiceEnabled(this)) {
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
            }

        })
        binding.recyclerApps.layoutManager = LinearLayoutManager(this)
        binding.recyclerApps.adapter = adapter

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)

        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()

        val usageStatsManager = getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager

        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )

        val pm = packageManager
        val appMap = mutableMapOf<String, AppUsage>()

        for (usage in stats) {
            val totalTime = usage.totalTimeInForeground

            if (totalTime > 0) {
                try {
                    val packageName = usage.packageName

                    val appInfo = pm.getApplicationInfo(packageName, 0)
                    val appName = pm.getApplicationLabel(appInfo).toString()

                    val category = getCategoryName(appInfo.category, packageName)

                    if (appMap.containsKey(packageName)) {
                        val existing = appMap[packageName]!!
                        appMap[packageName] = existing.copy(
                            usageTime = existing.usageTime + totalTime
                        )
                    } else {
                        appMap[packageName] = AppUsage(
                            appName = appName,
                            packageName = packageName,
                            usageTime = totalTime,
                            category = category
                        )
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        val appList = appMap.values
            .sortedByDescending { it.usageTime }

        binding.spinnerCategories.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    val selectedCategory = categories[position]
                    val filteredList = filterApps(selectedCategory, appList)

                    adapter.updateList(filteredList)
                }

                override fun onNothingSelected(parent: AdapterView<*>) {}
            }

        val totalUsageTime = appList.sumOf { it.usageTime }

        val formattedTime = formatTime(totalUsageTime)

        binding.tvTotalTime.text = "Total Uses Time:- $formattedTime"
    }

    override fun onResume() {
        super.onResume()
        if (!isUsageAccessGranted(this)) {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        } else {
            initView()
        }
    }

    fun filterApps(category: String, list: List<AppUsage>): List<AppUsage> {
        return if (category == "All Categories") {
            list
        } else {
            list.filter { it.category == category }
        }
    }

    fun isUsageAccessGranted(context: Context): Boolean {
        val appOps = context.getSystemService(APP_OPS_SERVICE) as AppOpsManager

        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )

        return if (mode == AppOpsManager.MODE_DEFAULT) {
            context.checkCallingOrSelfPermission(
                android.Manifest.permission.PACKAGE_USAGE_STATS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            mode == AppOpsManager.MODE_ALLOWED
        }
    }

    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val expectedComponent = ComponentName(context, MyAccessibilityService::class.java)
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        return enabledServices.contains(expectedComponent.flattenToString())
    }

    fun formatTime(ms: Long): String {
        val seconds = ms / 1000
        val minutes = seconds / 60
        val hours = minutes / 60

        return "${hours}h ${minutes % 60}m"
    }

    fun getCategoryName(category: Int, packageName: String): String {
        return when (category) {
            ApplicationInfo.CATEGORY_GAME -> "Game"
            ApplicationInfo.CATEGORY_SOCIAL -> "Social Networking"
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> "Education/Business"
            ApplicationInfo.CATEGORY_AUDIO,
            ApplicationInfo.CATEGORY_VIDEO -> "Entertainment"

            ApplicationInfo.CATEGORY_NEWS -> "Education/Business"
            ApplicationInfo.CATEGORY_MAPS -> "Utility"
            ApplicationInfo.CATEGORY_ACCESSIBILITY -> "Utility"
            ApplicationInfo.CATEGORY_IMAGE -> "Entertainment"
            ApplicationInfo.CATEGORY_UNDEFINED -> {
                if (isSystemApp(packageName)) "System Apps"
                else "No Specified"
            }

            else -> "No Specified"
        }
    }

    fun isSystemApp(packageName: String): Boolean {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        } catch (e: Exception) {
            false
        }
    }

    fun showTimerDialog(app: AppUsage) {
        val dialog = Dialog(this)
        val binding = DialogTimerDesignBinding.inflate(LayoutInflater.from(this), null, false)
        dialog.setContentView(binding.root)

        binding.btnSet.setOnClickListener {
            val minutes = binding.etMinutes.text.toString().toIntOrNull() ?: 0

            if (minutes > 0) {
                val endTime = System.currentTimeMillis() + minutes * 60 * 1000

                val pref = getSharedPreferences("app_limits", MODE_PRIVATE)
                pref.edit { putLong(app.packageName, endTime) }

                Toast.makeText(this, "Timer Set", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }

        dialog.show()
    }
}