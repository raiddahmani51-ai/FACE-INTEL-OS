package com.faceintel.os

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*

class MainActivity : Activity() {
    private lateinit var prefs: SharedPreferences
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var search: EditText
    private var page = "home"
    private var apps: List<ResolveInfo> = emptyList()
    private val handler = Handler(Looper.getMainLooper())
    private val palettes = listOf(
        intArrayOf(Color.rgb(13, 10, 24), Color.rgb(115, 45, 190), Color.rgb(255, 65, 160)),
        intArrayOf(Color.rgb(8, 18, 30), Color.rgb(20, 100, 160), Color.rgb(70, 210, 220)),
        intArrayOf(Color.rgb(18, 18, 18), Color.rgb(85, 85, 95), Color.rgb(210, 210, 220)),
        intArrayOf(Color.rgb(20, 10, 10), Color.rgb(160, 35, 55), Color.rgb(255, 130, 90))
    )
    private val clockTask = object : Runnable {
        override fun run() {
            if (page == "home") {
                findViewById<TextView?>(9001)?.text =
                    java.text.SimpleDateFormat("HH:mm  •  EEEE, dd MMM", java.util.Locale.getDefault()).format(java.util.Date())
            }
            handler.postDelayed(this, 30_000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("face_intel_os", MODE_PRIVATE)
        loadApps()
        showHome()
        handler.post(clockTask)
    }

    override fun onDestroy() {
        handler.removeCallbacks(clockTask)
        super.onDestroy()
    }

    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        apps = packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
    }

    private fun palette(): IntArray = palettes[prefs.getInt("palette", 0).coerceIn(0, palettes.lastIndex)]
    private fun bg(): Int = palette()[0]
    private fun accent(): Int = palette()[1]
    private fun pink(): Int = palette()[2]

    private fun gradient(): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.TL_BR, intArrayOf(accent(), pink())
    ).apply { cornerRadius = dp(22).toFloat() }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }
    }

    private fun base(title: String, subtitle: String? = null) {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(14))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(bg(), Color.rgb(8, 7, 14))
            )
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        brand.addView(text("FACE INTEL", 12f, pink(), true))
        brand.addView(text(title, 25f, Color.WHITE, true))
        header.addView(brand)
        val gear = button("⚙", accent()) { showSettings() }
        header.addView(gear, LinearLayout.LayoutParams(dp(48), dp(48)))
        root.addView(header)
        if (subtitle != null) {
            val sub = text(subtitle, 12f, 0xFFBEB8CA.toInt())
            sub.setPadding(0, dp(4), 0, dp(12))
            root.addView(sub)
        } else {
            root.addView(space(10))
        }
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, 0)
        }
        nav.addView(navButton("⌂", "الرئيسية") { showHome() }, weight())
        nav.addView(navButton("▦", "التطبيقات") { showApps("") }, weight())
        nav.addView(navButton("⚙", "الإعدادات") { showSettings() }, weight())
        root.addView(nav)
        setContentView(root)
    }

    private fun weight() = LinearLayout.LayoutParams(0, dp(54), 1f)
    private fun space(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(h)) }

    private fun button(label: String, color: Int, action: () -> Unit): TextView =
        text(label, 16f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable().apply { setColor(color); cornerRadius = dp(16).toFloat() }
            setOnClickListener { action() }
            isClickable = true
        }

    private fun navButton(icon: String, label: String, action: () -> Unit): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(text(icon, 21f, pink(), true))
            addView(text(label, 10f, 0xFFE5DFF0.toInt()))
            setOnClickListener { action() }
        }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(15), dp(16), dp(15))
        background = GradientDrawable().apply {
            setColor(0x1FFFFFFF)
            cornerRadius = dp(20).toFloat()
            setStroke(dp(1), 0x33FFFFFF)
        }
    }

    private fun showHome() {
        page = "home"
        base("OS 1.0.0", "نظام واجهة FACE INTEL — هاتفك، بطريقتك")
        val clock = text("", 19f, Color.WHITE, true).apply { id = 9001 }
        content.addView(clock)
        clock.text = java.text.SimpleDateFormat("HH:mm  •  EEEE, dd MMM", java.util.Locale.getDefault()).format(java.util.Date())
        content.addView(space(18))
        val welcome = card()
        welcome.background = gradient()
        welcome.addView(text("مرحباً بك", 23f, Color.WHITE, true))
        welcome.addView(text("واجهة جديدة لهاتفك Infinix", 13f, Color.WHITE))
        welcome.addView(space(12))
        welcome.addView(button("استكشف التطبيقات  →", 0x44000000) { showApps("") },
            LinearLayout.LayoutParams(-1, dp(48)))
        content.addView(welcome)
        content.addView(space(16))
        content.addView(text("الوصول السريع", 17f, Color.WHITE, true))
        content.addView(space(10))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(button("التطبيقات", 0xFF292238.toInt()) { showApps("") }, LinearLayout.LayoutParams(0, dp(54), 1f))
        row.addView(space(1).apply { layoutParams = LinearLayout.LayoutParams(dp(10), 1) })
        row.addView(button("التخصيص", 0xFF292238.toInt()) { showAppearance() }, LinearLayout.LayoutParams(0, dp(54), 1f))
        content.addView(row)
        content.addView(space(18))
        content.addView(text("FACE INTEL OS", 12f, pink(), true))
        content.addView(text("إصدار 1.0.0 • مبني فوق Android", 11f, 0xFFAAA3B8.toInt()))
    }

    private fun showApps(query: String) {
        page = "apps"
        base("التطبيقات", "ابحث وافتح التطبيقات المثبتة على هاتفك")
        search = EditText(this).apply {
            hint = "ابحث عن تطبيق..."
            setHintTextColor(0xFFB8B0C5.toInt())
            setTextColor(Color.WHITE)
            textSize = 15f
            singleLine = true
            setPadding(dp(14), 0, dp(14), 0)
            background = GradientDrawable().apply {
                setColor(0x22FFFFFF)
                cornerRadius = dp(15).toFloat()
                setStroke(dp(1), 0x44FFFFFF)
            }
            setText(query)
        }
        content.addView(search, LinearLayout.LayoutParams(-1, dp(50)))
        content.addView(space(10))
        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply { columnCount = 3; useDefaultMargins = true }
        scroll.addView(grid)
        content.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        fun populate(q: String) {
            grid.removeAllViews()
            val filtered = apps.filter { it.loadLabel(packageManager).toString().contains(q, true) }
            filtered.forEach { info ->
                val item = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(5), dp(10), dp(5), dp(10))
                    setOnClickListener {
                        val launch = packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)
                        if (launch != null) startActivity(launch)
                    }
                }
                val icon = ImageView(this).apply {
                    setImageDrawable(info.loadIcon(packageManager))
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }
                item.addView(icon, LinearLayout.LayoutParams(dp(42), dp(42)))
                val name = text(info.loadLabel(packageManager).toString(), 11f, Color.WHITE)
                name.gravity = Gravity.CENTER
                name.maxLines = 2
                item.addView(name)
                grid.addView(item, GridLayout.LayoutParams().apply {
                    width = 0
                    height = dp(94)
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                })
            }
            if (filtered.isEmpty()) {
                val empty = text("لا توجد تطبيقات مطابقة.", 14f, 0xFFCCC5D8.toInt())
                grid.addView(empty)
            }
        }
        populate(query)
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { populate(s?.toString() ?: "") }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun showSettings() {
        page = "settings"
        base("الإعدادات", "إدارة واجهة FACE INTEL OS")
        val items = listOf(
            Triple("المظهر والألوان", "اختر هوية الواجهة", { showAppearance() }),
            Triple("تحديث قائمة التطبيقات", "إعادة فحص التطبيقات المثبتة", {
                loadApps(); Toast.makeText(this, "تم تحديث القائمة", Toast.LENGTH_SHORT).show(); showSettings()
            }),
            Triple("حول النظام", "الإصدار والمعلومات", { showAbout() })
        )
        items.forEach { item ->
            val c = card()
            c.addView(text(item.first, 16f, Color.WHITE, true))
            c.addView(text(item.second, 12f, 0xFFBDB5C9.toInt()))
            c.setOnClickListener { item.third() }
            content.addView(c, LinearLayout.LayoutParams(-1, dp(76)).apply { bottomMargin = dp(10) })
        }
        val reset = button("إعادة ضبط ألوان الواجهة", 0xFF493044.toInt()) {
            prefs.edit().putInt("palette", 0).apply()
            Toast.makeText(this, "تمت استعادة المظهر الافتراضي", Toast.LENGTH_SHORT).show()
            showSettings()
        }
        content.addView(reset, LinearLayout.LayoutParams(-1, dp(50)))
    }

    private fun showAppearance() {
        page = "appearance"
        base("المظهر", "اختر لون FACE INTEL OS")
        val names = listOf("بنفسجي + وردي", "أزرق + سماوي", "رمادي", "أحمر")
        names.forEachIndexed { index, name ->
            val b = button(name, palettes[index][1]) {
                prefs.edit().putInt("palette", index).apply()
                Toast.makeText(this, "تم تطبيق المظهر", Toast.LENGTH_SHORT).show()
                showHome()
            }
            content.addView(b, LinearLayout.LayoutParams(-1, dp(56)).apply { bottomMargin = dp(12) })
        }
        content.addView(space(8))
        content.addView(text("يتم حفظ اختيارك على الهاتف.", 12f, 0xFFBDB5C9.toInt()))
    }

    private fun showAbout() {
        page = "about"
        base("حول النظام", "معلومات الإصدار")
        val c = card()
        listOf(
            "FACE INTEL OS",
            "الإصدار: 1.0.0",
            "نوع المشروع: Android Launcher",
            "معرّف التطبيق: com.faceintel.os",
            "الحد الأدنى: Android 7.0 (API 24)",
            "الوظائف: شاشة رئيسية، ساعة، بحث، تشغيل التطبيقات، إعدادات وألوان."
        ).forEach { c.addView(text(it, 13f, Color.WHITE).apply { setPadding(0, dp(5), 0, dp(5)) }) }
        content.addView(c)
        content.addView(space(12))
        content.addView(text("ملاحظة: هذا التطبيق لا يستبدل Android ولا يغيّر ملفات النظام أو النواة.", 12f, pink()))
    }
}
