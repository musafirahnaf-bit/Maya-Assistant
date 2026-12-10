package com.musafir.maya

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var tvStatus: TextView
    private lateinit var etCommand: EditText
    private val VOICE_REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        etCommand = findViewById(R.id.etCommand)
        val btnVoice: Button = findViewById(R.id.btnVoice)
        val btnSend: Button = findViewById(R.id.btnSend)

        tts = TextToSpeech(this, this)
        checkPermissions()

        btnVoice.setOnClickListener {
            startVoiceInput()
        }

        btnSend.setOnClickListener {
            val command = etCommand.text.toString().trim()
            if (command.isNotEmpty()) {
                processCommand(command)
            }
        }
    }

    private fun checkPermissions() {
        val permissions = arrayOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_CONTACTS
        )
        val needed = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, needed.toTypedArray(), 101)
        }
    }

    private fun startVoiceInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "মায়াকে বাংলায় বলুন...")
        }
        try {
            startActivityForResult(intent, VOICE_REQUEST_CODE)
        } catch (e: Exception) {
            Toast.makeText(this, "ভয়েস ইনপুট সাপোর্ট করছে না", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == VOICE_REQUEST_CODE && resultCode == RESULT_OK) {
            val result = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = result?.get(0) ?: ""
            etCommand.setText(spokenText)
            processCommand(spokenText)
        }
    }

    private fun processCommand(input: String) {
        val cmd = input.lowercase(Locale.getDefault())
        when {
            cmd.contains("অ্যালার্ম") || cmd.contains("alarm") -> {
                speakAndShow("অ্যালার্ম সেট করার জন্য ক্লক অ্যাপ খুলছি।")
                val intent = Intent(AlarmClock.ACTION_SET_ALARM)
                startActivity(intent)
            }
            cmd.contains("সেটিংস") || cmd.contains("settings") -> {
                speakAndShow("ফোনের সেটিংস ওপেন করছি।")
                startActivity(Intent(Settings.ACTION_SETTINGS))
            }
            cmd.contains("ইউটিউব") || cmd.contains("youtube") -> {
                speakAndShow("ইউটিউব চালু করছি।")
                openAppOrWeb("com.google.android.youtube", "https://youtube.com")
            }
            cmd.contains("হোয়াটসঅ্যাপ") || cmd.contains("whatsapp") -> {
                speakAndShow("হোয়াটসঅ্যাপ ওপেন করছি।")
                openAppOrWeb("com.whatsapp", "https://whatsapp.com")
            }
            cmd.contains("সার্চ") || cmd.contains("খুঁজুন") -> {
                val query = cmd.replace("সার্চ", "").replace("খুঁজুন", "").trim()
                speakAndShow("$query সম্পর্কে গুগলে খুঁজছি।")
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://google.com"))
                startActivity(intent)
            }
            else -> {
                val reply = "আপনি বলেছেন: \"$input\"। আমি এটি প্রসেস করছি।"
                speakAndShow(reply)
            }
        }
    }

    private fun openAppOrWeb(packageName: String, fallbackUrl: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)))
        }
    }

    private fun speakAndShow(text: String) {
        tvStatus.text = text
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("bn", "BD")
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
