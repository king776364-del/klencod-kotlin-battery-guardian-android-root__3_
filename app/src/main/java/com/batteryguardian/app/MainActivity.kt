package com.batteryguardian.app

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.text.InputType
import androidx.appcompat.app.AppCompatActivity
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {
    private val batteryReader by lazy { BatteryReader(this) }
    private val shizuku by lazy { ShizukuBridge() }
    private val root by lazy { RootController() }
    private lateinit var statusView: TextView
    private lateinit var shizukuView: TextView
    private lateinit var rootView: TextView

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, _ ->
        if (requestCode == ShizukuBridge.REQUEST_CODE) refreshShizuku()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "حارس البطارية"
        Shizuku.addRequestPermissionResultListener(permissionListener)
        Shizuku.addBinderReceivedListener { refreshShizuku() }
        Shizuku.addBinderDeadListener { refreshShizuku() }
        setContentView(buildView())
        refreshBattery()
        refreshShizuku()
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        super.onDestroy()
    }

    private fun buildView(): ScrollView {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            textDirection = TextView.TEXT_DIRECTION_RTL
        }
        val title = TextView(this).apply { text = "حارس البطارية\nقراءة حقيقية من Android"; textSize = 24f }
        statusView = TextView(this).apply { textSize = 18f; setPadding(0, 32, 0, 24) }
        val refresh = Button(this).apply { text = "تحديث حالة البطارية"; setOnClickListener { refreshBattery() } }
        shizukuView = TextView(this).apply { textSize = 16f; setPadding(0, 30, 0, 14) }
        val request = Button(this).apply { text = "طلب إذن Shizuku"; setOnClickListener { shizuku.requestPermission(); refreshShizuku() } }
        rootView = TextView(this).apply { textSize = 16f; setPadding(0, 30, 0, 14) }
        val rootButton = Button(this).apply { text = "فحص خيارات Root"; setOnClickListener { refreshRoot() } }
        val stopInput = EditText(this).apply {
            hint = "إيقاف الشحن عند % (مثال: 80)"
            setText("80")
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        val resumeInput = EditText(this).apply {
            hint = "إعادة الشحن عند % (مثال: 20)"
            setText("20")
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        val policyView = TextView(this).apply { textSize = 13f; setPadding(0, 12, 0, 8) }
        val policyButton = Button(this).apply {
            text = "حفظ حد الشحن"
            setOnClickListener {
                val policy = ChargePolicy(
                    enabled = true,
                    stopAtPercent = stopInput.text.toString().toIntOrNull() ?: 80,
                    resumeAtPercent = resumeInput.text.toString().toIntOrNull() ?: 20
                )
                policyView.text = policy.validate()?.let { "خطأ: $it" }
                    ?: "تم حفظ السياسة: إيقاف عند ${policy.stopAtPercent}% وإعادة عند ${policy.resumeAtPercent}%.\n" +
                        "التنفيذ الفعلي يتطلب مسار إيقاف شحن مدعومًا من نواة الهاتف."
            }
        }
        val note = TextView(this).apply {
            text = "ملاحظة: قراءة البطارية تعمل بدون Root. خيارات الشحن لا تظهر إلا إذا وجدت النواة مسارًا مدعومًا؛ لا يتم تنفيذ أوامر عشوائية على الجهاز."
            textSize = 13f; setPadding(0, 30, 0, 0)
        }
        content.addView(title); content.addView(statusView); content.addView(refresh); content.addView(shizukuView); content.addView(request); content.addView(rootView); content.addView(rootButton)
        content.addView(TextView(this).apply { text = "سياسة الشحن"; textSize = 20f; setPadding(0, 28, 0, 8) })
        content.addView(stopInput); content.addView(resumeInput); content.addView(policyButton); content.addView(policyView); content.addView(note)
        return ScrollView(this).apply { addView(content) }
    }

    private fun refreshBattery() {
        val b = runCatching { batteryReader.read() }.getOrNull() ?: run {
            statusView.text = "تعذر قراءة حالة البطارية"; return
        }
        val current = b.currentMa?.let { "$it mA" } ?: "غير متاح"
        val counter = b.chargeCounterMah?.let { "$it mAh" } ?: "غير متاح"
        statusView.text = "البطارية: ${b.percent}%\n" +
            "الشحن: ${if (b.isCharging) "قيد الشحن (${b.chargingSource})" else "غير متصل"}\n" +
            "الصحة: ${b.health}\n" +
            "الحرارة: ${b.temperatureC?.let { "%.1f°C".format(it) } ?: "غير متاح"}\n" +
            "الجهد: ${b.voltageV?.let { "%.2f V".format(it) } ?: "غير متاح"}\n" +
            "التيار: $current\n" +
            "عداد الشحن: $counter\n" +
            "التقنية: ${b.technology ?: "غير متاحة"}"
    }

    private fun refreshShizuku() { if (::shizukuView.isInitialized) shizukuView.text = "Shizuku: ${shizuku.privilegeSource()}" }

    private fun refreshRoot() {
        val c = root.detect()
        rootView.text = if (!c.rootAvailable) {
            "Root: غير متاح\nامنح Termux/التطبيق إذن Root من Magisk أو KernelSU."
        } else {
            "Root: متاح\n" +
                "حدود تيار الشحن: ${if (c.currentLimitPaths.isEmpty()) "غير مكتشفة" else c.currentLimitPaths.joinToString("، ")}\n" +
                "حد الشحن عند نسبة: ${if (c.chargeLimitPaths.isEmpty()) "غير مدعوم في النواة" else c.chargeLimitPaths.joinToString("، ")}\n" +
                "توفير الطاقة: ${if (c.powerSaveAvailable) "جاهز للفحص" else "غير متاح"}\n" +
                "ملاحظة: حد التيار ليس مفتاح شحن سريع."
        }
    }
}