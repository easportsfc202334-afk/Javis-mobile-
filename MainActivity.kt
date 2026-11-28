package br.com.jarvismobile

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import androidx.core.app.ActivityCompat
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var log: TextView
    private lateinit var input: EditText
    private lateinit var tts: TextToSpeech
    private var recognizer: SpeechRecognizer? = null
    private val prefs by lazy { getSharedPreferences("jarvis_memory", MODE_PRIVATE) }
    private val history = StringBuilder()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
        history.append(prefs.getString("history", "") ?: "")
        log.text = if (history.isNotEmpty()) history.toString()
                   else "JARVIS MOBILE\\n\\nSenhor, sistema iniciado. Estou em modo local básico.\\n"
        requestMicPermission()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 18)
            setBackgroundColor(Color.rgb(8, 13, 25))
        }
        val title = TextView(this).apply {
            text = "JARVIS"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(80, 190, 255))
            typeface = Typeface.DEFAULT_BOLD
        }
        val subtitle = TextView(this).apply {
            text = "ASSISTENTE PESSOAL • MODO LOCAL"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
        }
        log = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(14, 14, 14, 14)
            gravity = Gravity.BOTTOM
        }
        val scroll = ScrollView(this).apply {
            addView(log)
            setBackgroundColor(Color.rgb(15, 23, 39))
        }
        input = EditText(this).apply {
            hint = "Digite uma mensagem..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 16f
            setSingleLine(false)
            setPadding(12, 8, 12, 8)
        }
        val send = makeButton("ENVIAR") { sendMessage() }
        val mic = makeButton("🎙 FALAR") { startListening() }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(input, LinearLayout.LayoutParams(0, -2, 1f))
            addView(send)
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            setMargins(0, 22, 0, 14)
        })
        root.addView(row)
        root.addView(mic)
        setContentView(root)
    }

    private fun makeButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(18, 105, 165))
            setOnClickListener { action() }
        }

    private fun requestMicPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 7)
        }
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            answer("O reconhecimento de voz não está disponível neste aparelho.")
            return
        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestMicPermission()
            return
        }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer?.setRecognitionListener(object : android.speech.RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { append("Sistema", "Estou ouvindo.") }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) { append("Sistema", "Não consegui entender. Tente novamente.") }
            override fun onResults(results: Bundle?) {
                val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                input.setText(words?.firstOrNull() ?: "")
                sendMessage()
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        recognizer?.startListening(intent)
    }

    private fun sendMessage() {
        val question = input.text.toString().trim()
        if (question.isBlank()) return
        append("Você", question)
        input.setText("")
        answer(LocalBrain.reply(question, prefs))
    }

    private fun answer(raw: String) {
        val spoken = if (raw.startsWith("Senhor")) raw else "Senhor, $raw"
        append("Jarvis", spoken)
        tts.speak(spoken, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    private fun append(who: String, message: String) {
        history.append("$who: $message\\n\\n")
        log.text = history.toString()
        prefs.edit().putString("history", history.toString().takeLast(12000)).apply()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale("pt", "BR"))
            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Instale dados de voz em português nas configurações de texto para voz do Android.
            }
            tts.setSpeechRate(1.0f)
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}

private object LocalBrain {
    fun reply(question: String, prefs: android.content.SharedPreferences): String {
        val q = question.lowercase(Locale("pt", "BR"))
        return when {
            q.contains("seu nome") || q.contains("quem é você") ->
                "Sou a Jarvis Mobile, sua assistente local."
            q.contains("que horas") ->
                "Agora são ${java.text.SimpleDateFormat("HH:mm", Locale("pt", "BR")).format(java.util.Date())}."
            q.contains("que dia") || q.contains("data de hoje") ->
                "Hoje é ${java.text.SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(java.util.Date())}."
            q.startsWith("lembre") || q.startsWith("memorize") -> {
                val note = question.substringAfter(" ", "").trim()
                prefs.edit().putString("user_note", note).apply()
                "Anotado na memória local."
            }
            q.contains("o que você lembra") || q.contains("minha anotação") ->
                "Sua anotação é: ${prefs.getString("user_note", "Ainda não há anotações.")}."
            q.contains("ajuda") ->
                "Posso conversar, falar a hora, a data e guardar uma anotação. Meu modo de IA avançada ainda não está instalado."
            else ->
                "Ainda não tenho um modelo de linguagem instalado para responder isso. Posso funcionar sem internet, mas preciso de um modelo local para raciocínio avançado."
        }
    }
}
