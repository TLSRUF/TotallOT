package com.example.totaliot

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.core.app.ActivityCompat

class SttActivity(private val context: Context) {
    // SpeechRecognizer 및 Intent
    private var speechRecognizer: SpeechRecognizer? = null
    private lateinit var intentRecognizer: Intent

    // 목소리 크기 리스트
    private val rmsBuffer = mutableListOf<Float>()
    var soundSize: Int = 0
        private set
    private var isListening = false

    // 답변을 저장할 리스트
    val answerList = arrayOfNulls<String>(10)
    private var num: Int = 0

    init {
        // 권한 요청
        if (context is androidx.appcompat.app.AppCompatActivity && Build.VERSION.SDK_INT >= 23) {
            ActivityCompat.requestPermissions(
                context, arrayOf(
                    Manifest.permission.INTERNET,
                    Manifest.permission.RECORD_AUDIO
                ), 1
            )
        }
        // RecognizerIntent 생성
        intentRecognizer = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ko-KR")
        }
    }
    /*
    fun printanswer() {
        Toast.makeText(context, "${answerList[0]}, ${answerList[1]}, ${answerList[2]}, ${answerList[3]}, ${answerList[4]}", Toast.LENGTH_SHORT).show()

    }
    */

    fun startListening(onResult: (String?) -> Unit, onError: (String) -> Unit) {
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(bundle: Bundle) {
                    Toast.makeText(context, "음성인식 시작", Toast.LENGTH_SHORT).show()
                }

                override fun onBeginningOfSpeech() {
                    rmsBuffer.clear() // RMS 버퍼 초기화
                }

                override fun onRmsChanged(rmsdB: Float) {
                    val realdB = (rmsdB * 10).toInt().coerceIn(0, 100)
                    if (realdB > 50) {
                        rmsBuffer.add(realdB.toFloat())
                    }
                }

                override fun onBufferReceived(bytes: ByteArray) {}
                override fun onEndOfSpeech() {
                    val averageRms = rmsBuffer.average().toInt()
                    if (averageRms < 80) {
                        soundSize += 1
                        Toast.makeText(context, "목소리 작음 수치: $soundSize", Toast.LENGTH_SHORT).show()
                    }
                    Toast.makeText(context, "평균 데시벨: $averageRms", Toast.LENGTH_SHORT).show()
                }

                override fun onError(error: Int) {
                    val message = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "오디오 에러"
                        SpeechRecognizer.ERROR_CLIENT -> "클라이언트 에러"
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "퍼미션 없음"
                        SpeechRecognizer.ERROR_NETWORK -> "네트워크 에러"
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "네트워크 타임아웃"
                        SpeechRecognizer.ERROR_NO_MATCH -> "찾을 수 없음"
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "인식기 바쁨"
                        SpeechRecognizer.ERROR_SERVER -> "서버 에러"
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "시간 초과"
                        else -> "알 수 없는 오류"
                    }
                    onError(message)
                }

                override fun onResults(results: Bundle) {
                    val matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        answerList[num] = matches[0]
                        num += 1
                        Toast.makeText(context, "$num", Toast.LENGTH_SHORT).show()
                        onResult(matches[0])
                    } else {
                        onResult(null)
                    }
                }

                override fun onPartialResults(bundle: Bundle) {}
                override fun onEvent(i: Int, bundle: Bundle) {}
            })
        }

        speechRecognizer?.startListening(intentRecognizer)
        isListening = true
        Toast.makeText(context, "녹음을 시작합니다.", Toast.LENGTH_SHORT).show()
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        isListening = false
    }

    fun destroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
    }
}