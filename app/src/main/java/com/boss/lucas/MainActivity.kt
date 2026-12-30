package com.boss.lucas

import android.app.Activity
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.BatteryManager
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private lateinit var status: TextView
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(48), dp(24), dp(24))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#020617"), Color.parseColor("#0B1E4B"), Color.parseColor("#001F2E")))
        }
        val title = TextView(this).apply {
            text = "L U C A S"; textSize = 42f
            setTextColor(Color.parseColor("#22D3EE"))
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        val sub = TextView(this).apply {
            text = "YOUR PERSONAL AI  •  ONLINE"; textSize = 12f
            setTextColor(Color.parseColor("#94A3B8")); gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(28))
        }
        status = TextView(this).apply {
            text = "Hello Boss, tap and speak"; textSize = 17f
            setTextColor(Color.WHITE); gravity = Gravity.CENTER
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = GradientDrawable().apply {
                cornerRadius = dp(20).toFloat()
                setColor(Color.parseColor("#111C3A"))
                setStroke(dp(1), Color.parseColor("#22D3EE"))
            }
        }
        val btn = Button(this).apply {
            text = "🎤\nTAP TO\nSPEAK"; textSize = 20f
            setTextColor(Color.WHITE)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#06B6D4"), Color.parseColor("#2563EB"), Color.parseColor("#7C3AED"))).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(3), Color.parseColor("#67E8F9"))
            }
            setOnClickListener { listen() }
        }
        val hint = TextView(this).apply {
            text = "Try: \"Open Instagram\"  •  \"Open Camera\"\n\"Flashlight on\"  •  \"Battery\"  •  \"What is the time\""
            textSize = 13f; setTextColor(Color.parseColor("#94A3B8"))
            gravity = Gravity.CENTER; setPadding(0, dp(28), 0, 0)
        }
        root.addView(title); root.addView(sub)
        root.addView(status, LinearLayout.LayoutParams(-1, -2))
        val p = LinearLayout.LayoutParams(dp(230), dp(230)); p.topMargin = dp(36)
        root.addView(btn, p); root.addView(hint)
        setContentView(root)
    }

    override fun onInit(s: Int) {
        if (s == TextToSpeech.SUCCESS) { tts.language = Locale.UK; speak("Lucas online. Hello Boss") }
    }
    private fun speak(text: String) {
        status.text = text
        if (::tts.isInitialized) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "lucas")
    }
    private fun listen() {
        status.text = "Listening Boss..."
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Listening Boss...")
        }
        startActivityForResult(intent, 100)
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val cmd = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.get(0)?.lowercase() ?: ""
            handle(cmd)
        }
    }
    private fun handle(cmd: String) {
        when {
            "hello" in cmd -> speak("Hello Boss, how can I help?")
            "your name" in cmd -> speak("I am Lucas, your personal AI")
            "flashlight on" in cmd || "torch on" in cmd -> { toggleTorch(true); speak("Flashlight on") }
            "flashlight off" in cmd || "torch off" in cmd -> { toggleTorch(false); speak("Flashlight off") }
            "open youtube" in cmd -> openApp("com.google.android.youtube", "Opening YouTube")
            "open whatsapp" in cmd -> openApp("com.whatsapp", "Opening WhatsApp")
            "open instagram" in cmd -> openApp("com.instagram.android", "Opening Instagram")
            "open telegram" in cmd -> openApp("org.telegram.messenger", "Opening Telegram")
            "open facebook" in cmd -> openApp("com.facebook.katana", "Opening Facebook")
            "open spotify" in cmd -> openApp("com.spotify.music", "Opening Spotify")
            "open chrome" in cmd -> openApp("com.android.chrome", "Opening Chrome")
            "open gmail" in cmd -> openApp("com.google.android.gm", "Opening Gmail")
            "open maps" in cmd -> openApp("com.google.android.apps.maps", "Opening Maps")
            "play store" in cmd -> openApp("com.android.vending", "Opening Play Store")
            "open gallery" in cmd || "open photos" in cmd -> openApp("com.google.android.apps.photos", "Opening Photos")
            "open messages" in cmd -> openApp("com.google.android.apps.messaging", "Opening Messages")
            "open phone" in cmd -> { speak("Opening Phone"); startActivity(Intent(Intent.ACTION_DIAL)) }
            "open camera" in cmd -> { speak("Opening Camera"); startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE)) }
            "open settings" in cmd -> { speak("Opening Settings"); startActivity(Intent(Settings.ACTION_SETTINGS)) }
            "battery" in cmd -> {
                val i = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                speak("Battery is $level percent, Boss")
            }
            "date" in cmd -> speak("Today is " + SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()))
            "time" in cmd -> speak("The time is " + SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date()))
            else -> speak("You said: $cmd. I am still learning that command, Boss")
        }
    }
    private fun openApp(pkg: String, msg: String) {
        val intent = packageManager.getLaunchIntentForPackage(pkg)
        if (intent != null) { speak(msg); startActivity(intent) } else speak("That app is not installed, Boss")
    }
    private fun toggleTorch(on: Boolean) {
        try {
            val cm = getSystemService(CAMERA_SERVICE) as CameraManager
            val id = cm.cameraIdList.firstOrNull {
                cm.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (id != null) cm.setTorchMode(id, on)
        } catch (e: Exception) { }
    }
    override fun onDestroy() {
        if (::tts.isInitialized) { tts.stop(); tts.shutdown() }
        super.onDestroy()
    }
}
