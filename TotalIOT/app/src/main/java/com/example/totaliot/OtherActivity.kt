package com.example.totaliot

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.example.totaliot.R

class OtherActivity : AppCompatActivity() {

    private lateinit var editText: EditText
    private lateinit var buttonSend: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.other) // XML 파일 연결

        editText = findViewById(R.id.edt_text)
        buttonSend = findViewById(R.id.btn_send)

        buttonSend.setOnClickListener {
            val text = editText.text.toString()
            if (text.isNotEmpty()) {
                val intent = Intent(this, TtsActivity::class.java).apply {
                    putExtra("textToSpeak", text) // 텍스트 전달
                }
                startActivity(intent)
            }
        }
    }
}