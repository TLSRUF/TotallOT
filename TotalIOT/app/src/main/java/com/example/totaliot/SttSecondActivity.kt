package com.example.totaliot

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SttSecondActivity : AppCompatActivity() {

    private lateinit var stt: SttActivity
    private lateinit var btnStart: Button
    private lateinit var tvResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stt)

        btnStart = findViewById(R.id.btn_start)
        tvResult = findViewById(R.id.tv_result)

        // STT 초기화
        stt = SttActivity(this)

        btnStart.setOnClickListener {
            stt.startListening(
                onResult = { result ->
                    tvResult.text = result ?: "결과 없음"
                },
                onError = { errorMessage ->
                    tvResult.text = "오류: $errorMessage"
                }
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stt.destroy() // STT 리소스 정리
    }
}