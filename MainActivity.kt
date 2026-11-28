package com.royalmatch.ai

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
        }
        root.addView(TextView(this).apply {
            text = "ROYAL MATCH AI\nمساعد اللعب"
            textSize = 25f
            gravity = Gravity.CENTER
        }, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(TextView(this).apply {
            text = "هذه نسخة تطويرية. توفر لوحة تحكم عائمة مع إيقاف فوري، وتتضمن نواة أولية لتقييم المطابقات على لوحة مُدخلة برمجياً. التعرف البصري على القطع وتوليد الحركات تلقائياً لم يكتمل بعد."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 22, 0, 22)
        })
        root.addView(Button(this).apply {
            text = "تفعيل خدمة لوحة التحكم"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "فتح Royal Match"
            setOnClickListener {
                packageManager.getLaunchIntentForPackage("com.dreamgames.royalmatch")?.let { startActivity(it) }
            }
        })
        root.addView(Button(this).apply {
            text = "تعليمات الاستخدام"
            setOnClickListener {
                android.app.AlertDialog.Builder(this@MainActivity)
                    .setTitle("قبل الاستخدام")
                    .setMessage("فعّل خدمة Royal Match AI من إعدادات إمكانية الوصول. ستظهر لوحة عائمة فيها تشغيل/إيقاف وإيقاف فوري. التشغيل حالياً يبدّل حالة الواجهة فقط؛ لا ينفذ حركات تلقائية حتى يكتمل التعرف البصري ومخطط الحركات.")
                    .setPositiveButton("حسناً", null).show()
            }
        })
        setContentView(root)
    }
}
