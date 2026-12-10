package com.bandnavigator

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)
        }

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
            setBackgroundColor(0xFF080808.toInt())
        }
        val title = TextView(this).apply {
            text = "BAND NAVIGATOR"
            textSize = 25f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Chuyển thông báo chỉ đường Google Maps\nsang Huawei Band 11 qua Huawei Health"
            textSize = 15f
            setTextColor(0xFFCCCCCC.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 24)
        }
        status = TextView(this).apply {
            textSize = 14f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 24)
        }
        val access = Button(this).apply {
            text = "CẤP QUYỀN ĐỌC THÔNG BÁO"
            setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        }
        val health = Button(this).apply {
            text = "MỞ HUAWEI HEALTH"
            setOnClickListener {
                val launch = packageManager.getLaunchIntentForPackage("com.huawei.health")
                if (launch != null) startActivity(launch)
                else startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.huawei.health")))
            }
        }
        val note = TextView(this).apply {
            text = "Cách dùng: cấp quyền đọc thông báo cho Band Navigator, sau đó bật thông báo Band Navigator trong Huawei Health.\n\nỨng dụng chỉ giữ MỘT thẻ điều hướng im lặng và cập nhật thẻ đó khi Google Maps đổi chỉ dẫn. Không gửi ảnh bản đồ, không tạo chuỗi thông báo mới. Nội dung hiển thị phụ thuộc dữ liệu Google Maps và cách Huawei Health đồng bộ với Band 11."
            textSize = 13f
            setTextColor(0xFF999999.toInt())
            setPadding(0, 26, 0, 0)
        }
        page.addView(title); page.addView(subtitle); page.addView(status)
        page.addView(access); page.addView(health); page.addView(note)
        setContentView(page)
    }

    override fun onResume() {
        super.onResume()
        val enabled = NotificationManagerCompatCheck.isListenerEnabled(this)
        status.text = if (enabled) "● ĐÃ CẤP QUYỀN ĐỌC THÔNG BÁO" else "● CHƯA CẤP QUYỀN ĐỌC THÔNG BÁO"
        status.setTextColor(if (enabled) 0xFF7CDA8A.toInt() else 0xFFFFCC66.toInt())
    }
}
