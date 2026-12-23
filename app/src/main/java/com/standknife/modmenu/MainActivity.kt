package com.moonstone.mobile

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.Context

class MainActivity : Activity() {
    private val bg = Color.rgb(9,9,9)
    private val panel = Color.rgb(20,20,20)
    private val line = Color.rgb(55,55,55)
    private val white = Color.WHITE
    private val muted = Color.rgb(155,155,155)
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private val prefs by lazy { getSharedPreferences("moonstone_settings", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        build()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun label(text: String, size: Float, color: Int = white, bold: Boolean = false): TextView =
        TextView(this).apply {
            this.text = text; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun build() {
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg); setPadding(dp(18), dp(14), dp(18), dp(12)) }
        root.addView(label("MOONSTONE", 12f, muted, true))
        root.addView(label("MOBILE", 28f, white, true))
        root.addView(label("ANDROID  •  COMPANION", 10f, muted))
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(18), 0, dp(12)) }
        listOf("HOME", "SKINS", "VISUAL", "SETTINGS").forEach { t ->
            val b = Button(this).apply {
                text = t; textSize = 10f; setTextColor(white)
                setBackgroundColor(panel); isAllCaps = false
                setOnClickListener { showTab(t) }
            }
            tabs.addView(b, LinearLayout.LayoutParams(0, dp(42), 1f).apply { setMargins(dp(2),0,dp(2),0) })
        }
        root.addView(tabs)
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        showTab("HOME")
    }

    private fun heading(t: String) {
        content.addView(label(t, 12f, muted, true).apply { setPadding(0, dp(14), 0, dp(8)) })
    }

    private fun card(title: String, sub: String? = null) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(13), dp(14), dp(13))
            setBackgroundColor(panel)
        }
        box.addView(label(title, 15f, white, true))
        if (sub != null) box.addView(label(sub, 11f, muted).apply { setPadding(0, dp(4), 0, 0) })
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
    }

    private fun toggle(title: String, key: String, description: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(10), dp(10), dp(10)); setBackgroundColor(panel)
        }
        val textCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        textCol.addView(label(title, 14f, white, true))
        textCol.addView(label(description, 10f, muted))
        row.addView(textCol, LinearLayout.LayoutParams(0, -2, 1f))
        val sw = Switch(this).apply {
            buttonTintList = null
            isChecked = prefs.getBoolean(key, false)
            setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean(key, checked).apply() }
        }
        row.addView(sw)
        content.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(6) })
    }

    private fun edit(title: String, key: String, hint: String) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(10), dp(14), dp(10)); setBackgroundColor(panel) }
        box.addView(label(title, 13f, white, true))
        val input = EditText(this).apply {
            setTextColor(white); setHintTextColor(muted); setHint(hint); textSize = 13f
            setSingleLine(true); setText(prefs.getString(key, "") ?: "")
            setOnFocusChangeListener { _, hasFocus -> if (!hasFocus) prefs.edit().putString(key, text.toString()).apply() }
        }
        box.addView(input)
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) })
    }

    private fun showTab(tab: String) {
        content.removeAllViews()
        when(tab) {
            "HOME" -> {
                heading("OVERVIEW")
                card("MOONSTONE CONFIG", "Standalone companion interface • no game modification")
                card("DEVICE", "Android ${android.os.Build.VERSION.RELEASE} • ${android.os.Build.MODEL}")
                heading("LOCAL VISUAL OPTIONS")
                toggle("Custom crosshair preview", "crosshair", "Preview setting stored on this device")
                toggle("Practice overlay demo", "overlay", "Demo-only toggle; does not read game memory")
                toggle("Compact interface", "compact", "Remember your interface preference")
            }
            "SKINS" -> {
                heading("COSMETIC LAB • PREVIEW")
                card("WEAPON FINISH", "Cosmetic mockup settings; not applied to StandKnife")
                edit("Weapon skin name", "weapon_skin", "e.g. Crimson Web")
                edit("Glove style", "gloves", "e.g. Blackout")
                edit("StatTrak counter", "stattrak", "Enter a demo counter")
                edit("Kill counter", "kills", "Enter a demo kill count")
                card("SYNC STATUS", "Local only • other players will not see these changes")
            }
            "VISUAL" -> {
                heading("VISUAL LAB")
                toggle("Crosshair enabled", "vis_crosshair", "Local preview preference")
                edit("Crosshair size", "crosshair_size", "e.g. 6")
                edit("Crosshair thickness", "crosshair_thickness", "e.g. 2")
                card("PRACTICE TOOLS", "Not available: this app does not inspect, alter, or automate a live game.")
                card("DEVICE DISPLAY", "Shows this phone's actual Android model; no device spoofing.")
            }
            else -> {
                heading("PREFERENCES")
                toggle("Haptic feedback preference", "haptics", "Saved locally")
                toggle("Launch on home tab", "home_tab", "Interface preference")
                card("CONFIGURATION", "Settings are stored locally using Android preferences.")
                val reset = Button(this).apply {
                    text = "RESET LOCAL SETTINGS"; setTextColor(white); setBackgroundColor(line)
                    setOnClickListener { prefs.edit().clear().apply(); showTab("SETTINGS") }
                }
                content.addView(reset, LinearLayout.LayoutParams(-1, dp(48)))
            }
        }
    }
}
