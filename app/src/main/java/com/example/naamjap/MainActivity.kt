package com.example.naamjap

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("naam_jap", Context.MODE_PRIVATE) }
    private val mantras = mutableListOf(
        "ఓం నమః శివాయ",
        "స్వామియే శరణం అయ్యప్ప",
        "ఓం నమో నారాయణాయ",
        "శ్రీ రామ్ జయ రామ్",
        "ఓం గం గణపతయే నమః"
    )
    private var selected = 0
    private var count = 0
    private var malas = 0
    private var vibrationOn = true
    private lateinit var countView: TextView
    private lateinit var malaView: TextView
    private lateinit var vibrationButton: Button
    private lateinit var tapButton: Button
    private lateinit var mantraSpinner: Spinner
    private val gold = Color.rgb(220, 184, 112)
    private val bg = Color.rgb(5, 5, 5)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val saved = prefs.getString("mantras", null)
        if (saved != null) {
            mantras.clear()
            mantras.addAll(saved.split("|||").filter { it.isNotBlank() })
            if (mantras.isEmpty()) mantras.add("ఓం నమః శివాయ")
        }
        selected = prefs.getInt("selected", 0).coerceIn(0, mantras.lastIndex)
        vibrationOn = prefs.getBoolean("vibration", true)
        buildScreen()
        loadSelectedJapam()
        refresh()
    }

    private fun key(suffix: String) = "mantra_${mantras[selected].hashCode()}_$suffix"

    private fun loadSelectedJapam() {
        count = prefs.getInt(key("count"), 0)
        malas = prefs.getInt(key("malas"), 0)
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
            setBackgroundColor(bg)
        }
        root.addView(label("ॐ", 42, gold, true), matchWrap())
        root.addView(label("Naam Jap", 30, Color.WHITE, true), matchWrap())
        root.addView(label("ప్రతి నామానికి ప్రత్యేక కౌంట్", 14, Color.LTGRAY, false), matchWrap())
        root.addView(space(22), matchWrap())

        mantraSpinner = Spinner(this)
        updateSpinner()
        mantraSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {}
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position in mantras.indices && position != selected) {
                    selected = position
                    prefs.edit().putInt("selected", selected).apply()
                    loadSelectedJapam()
                    refresh()
                }
            }
        }
        root.addView(mantraSpinner, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 58
        ))

        val addButton = Button(this).apply {
            text = "+ కొత్త జపం Add చేయండి"
            isAllCaps = false
            setOnClickListener { showAddMantraDialog() }
        }
        root.addView(addButton, matchWrap())
        root.addView(space(18), matchWrap())

        countView = label("0 / 108", 48, Color.WHITE, true)
        root.addView(countView, matchWrap())
        root.addView(label("ఈ జపం కౌంట్", 14, Color.GRAY, false), matchWrap())
        root.addView(space(24), matchWrap())

        tapButton = Button(this).apply {
            text = "జపం చేయండి  +1"
            textSize = 20f
            setTextColor(Color.BLACK)
            setBackgroundColor(gold)
            isAllCaps = false
            setOnClickListener { addJap() }
        }
        root.addView(tapButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 76
        ))
        root.addView(space(22), matchWrap())
        malaView = label("పూర్తయిన మాలలు: 0", 18, Color.WHITE, true)
        root.addView(malaView, matchWrap())
        root.addView(space(18), matchWrap())

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        vibrationButton = Button(this).apply {
            isAllCaps = false
            setOnClickListener {
                vibrationOn = !vibrationOn
                prefs.edit().putBoolean("vibration", vibrationOn).apply()
                refresh()
            }
        }
        val reset = Button(this).apply {
            text = "ఈ జపం Reset"
            isAllCaps = false
            setOnClickListener {
                count = 0
                malas = 0
                saveSelected()
                refresh()
                Toast.makeText(this@MainActivity, "ఈ జపం కౌంట్ reset అయింది", Toast.LENGTH_SHORT).show()
            }
        }
        controls.addView(vibrationButton)
        controls.addView(reset)
        root.addView(controls, matchWrap())
        root.addView(space(8), matchWrap())
        root.addView(label("108 పూర్తయితే 3 చిన్న vibrations", 13, Color.GRAY, false), matchWrap())
        setContentView(root)
    }

    private fun updateSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, mantras)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        mantraSpinner.adapter = adapter
        mantraSpinner.setSelection(selected, false)
    }

    private fun showAddMantraDialog() {
        val input = EditText(this).apply {
            hint = "ఉదా: హరే రామ"
            inputType = InputType.TYPE_CLASS_TEXT
            setSingleLine(true)
        }
        AlertDialog.Builder(this)
            .setTitle("కొత్త జపం పేరు")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Add") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty() && !mantras.contains(name)) {
                    mantras.add(name)
                    prefs.edit().putString("mantras", mantras.joinToString("|||")).apply()
                    selected = mantras.lastIndex
                    prefs.edit().putInt("selected", selected).apply()
                    updateSpinner()
                    loadSelectedJapam()
                    refresh()
                }
            }.show()
    }

    private fun addJap() {
        count += 1
        val completedNow = (count % 108 == 0)
        malas = count / 108
        saveSelected()
        refresh()
        if (completedNow) {
            if (vibrationOn) vibrateThreeTimes()
            Toast.makeText(this, "ఒక మాల పూర్తయింది 🙏", Toast.LENGTH_SHORT).show()
        }
    }

    private fun vibrateThreeTimes() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (vibrator.hasVibrator()) {
                val pattern = longArrayOf(0, 100, 100, 100, 100, 100)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(pattern, -1)
                }
            }
        } catch (_: Exception) {}
    }

    private fun saveSelected() {
        prefs.edit()
            .putInt(key("count"), count)
            .putInt(key("malas"), malas)
            .putString("mantras", mantras.joinToString("|||"))
            .putInt("selected", selected)
            .apply()
    }

    private fun refresh() {
        if (!::countView.isInitialized) return
        countView.text = "మొత్తం జపం: $count"
        val progress = count % 108
        malaView.text = "పూర్తయిన మాలలు: $malas   |   ఈ మాల: $progress / 108"
        vibrationButton.text = if (vibrationOn) "Vibration: ON" else "Vibration: OFF"
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean) =
        TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(4, 5, 4, 5)
        }

    private fun space(height: Int) = View(this).apply { minimumHeight = height }
    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    )
}
