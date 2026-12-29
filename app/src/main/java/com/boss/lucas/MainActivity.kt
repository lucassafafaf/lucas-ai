package com.boss.lucas

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var status: TextView
    private var torchOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            setPadding(40, 40, 40, 40)
        }

        val title = TextView(this).apply {
            text = "L.U.C.A.S"
            textSize = 42f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "Tap the button and talk to me, Boss"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 40, 0, 40)
        }

        val button = Button(this).apply {
            text = "🎤 Talk to Lucas"
            textSize = 20f
            setOnClickListener { listen() }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(button)
        setContentView(layout)

        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CALL_PHONE, Manifest.permission.READ_CONTACTS),
            1
        )
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            tts.language = Locale.UK
            speak("Lucas online. Hello Boss")
        }
    }

    private fun speak(text: String) {
        status.text = text
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "lucas")
    }

    private fun listen() {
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
            val heard = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.get(0)?.lowercase() ?: ""
            handleCommand(heard)
        }
    }

    private fun handleCommand(cmd: String) {
        when {
            "hello" in cmd || "hi" in cmd -> speak("Hello Boss, how can I help?")
            "your name" in cmd -> speak("I am Lucas, your personal AI")
            "flashlight on" in cmd || "torch on" in cmd -> { toggleTorch(true); speak("Flashlight on") }
            "flashlight off" in cmd || "torch off" in cmd -> { toggleTorch(false); speak("Flashlight off") }
            "open youtube" in cmd -> openApp("com.google.android.youtube", "Opening YouTube")
            "open whatsapp" in cmd -> openApp("com.whatsapp", "Opening WhatsApp")
            "open chrome" in cmd -> openApp("com.android.chrome", "Opening Chrome")
            "time" in cmd -> speak("The time is " + java.text.SimpleDateFormat("h:mm a", Locale.getDefault()).format(java.util.Date()))
            else -> speak("You said: $cmd. I am still learning that command, Boss")
        }
    }

    private fun openApp(pkg: String, msg: String) {
        val intent = packageManager.getLaunchIntentForPackage(pkg)
        if (intent != null) {
            speak(msg)
            startActivity(intent)
        } else {
            speak("That app is not installed, Boss")
        }
    }

    private fun toggleTorch(on: Boolean) {
        try {
            val manager = getSystemService(CAMERA_SERVICE) as CameraManager
            val id = manager.cameraIdList[0]
            manager.setTorchMode(id, on)
            torchOn = on
        } catch (e: Exception) {
            speak("Sorry Boss, flashlight failed")
        }
    }
}