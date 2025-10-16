package com.example.totaliot

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.totaliot.R
import java.util.Locale

class TtsActivity : AppCompatActivity() {

    private var textToSpeech: TextToSpeech? = null
    private lateinit var textView: TextView
    private lateinit var Button2: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tts) // XML 파일 연결

        textView = findViewById(R.id.edt_speech)
        Button2 = findViewById(R.id.btn_ent)// 텍스트 뷰 참조

        // TTS 초기화
        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = textToSpeech?.setLanguage(Locale.KOREAN) // 한국어 설정
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Toast.makeText(this, "언어를 지원하지 않습니다.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "TTS 초기화 실패", Toast.LENGTH_SHORT).show()
            }
        }

        // Intent에서 문자열 가져오기
        val text = intent.getStringExtra("textToSpeak")
        if (!text.isNullOrEmpty()) {
            textView.text = text // 텍스트뷰에 표시
            speakText(text) // 텍스트를 음성으로 변환
        } else {
            Toast.makeText(this, "텍스트를 입력받지 못했습니다.", Toast.LENGTH_SHORT).show()
        }

        Button2.setOnClickListener {
            val text = textView.text.toString()
            if (text.isNotEmpty()) {
                speakText(text)
            } else {
                Toast.makeText(this, "텍스트를 입력해주세요.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun speakText(text: String) {
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onDestroy() {
        super.onDestroy()
        // TTS 리소스 정리
        textToSpeech?.stop()
        textToSpeech?.shutdown()
    }
}