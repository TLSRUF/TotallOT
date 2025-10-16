package com.example.totaliot

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.totaliot.databinding.ActivitySecondBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.io.IOException
import java.io.InputStream
import java.util.UUID

class SecondActivity : AppCompatActivity() {
    companion object {
        private const val TAG = "SecondActivity"
        private val BT_MODULE_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }

    private var btAdapter: BluetoothAdapter? = null
    private var btSocket: BluetoothSocket? = null
    private var connectedThread: ConnectedThread? = null

    private lateinit var binding: ActivitySecondBinding

    // Handler to update UI from another thread
    private val handler = Handler(Looper.getMainLooper()) { msg ->
        val receivedData = msg.obj as String
        binding.heartRateText.text = "Heart Rate: $receivedData bpm"
        true
    }

    // GPT API instance
    private val gptApi by lazy { GptapiClass() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ViewBinding setup
        binding = ActivitySecondBinding.inflate(layoutInflater)
        setContentView(binding.root)

        btAdapter = BluetoothAdapter.getDefaultAdapter()

        // Get '분야' value from Intent
        val getField: Int = intent.getIntExtra("분야", 0)
        Log.d(TAG, "Received field: $getField")

        // Connect button setup
        binding.connectButton.setOnClickListener {
            onClickConnect()
        }

        // GPT API button setup
        binding.gptApiButton.setOnClickListener {
            lifecycleScope.launch {
                val systemMessage = "This is a system message."
                val assistantMessage = "What is your heart rate?"
                val userMessage = binding.heartRateText.text.toString()

                gptApi.callInterviewGptApi(systemMessage, assistantMessage, userMessage)
                    .onSuccess { content ->
                        binding.gptResponseText.text = "GPT Response: $content"
                    }
                    .onFailure { error ->
                        binding.gptResponseText.text = "Error: ${error.message}"
                    }
            }
        }
    }

    private fun onClickConnect() {
        val deviceAddress = "00:21:11:01:14:6F" // Replace with your Bluetooth device's MAC address
        val btDevice: BluetoothDevice? = btAdapter?.getRemoteDevice(deviceAddress)

        try {
            btSocket = btDevice?.createRfcommSocketToServiceRecord(BT_MODULE_UUID)
            btSocket?.connect()

            connectedThread = ConnectedThread(btSocket!!)
            connectedThread?.start()

            Log.d(TAG, "Connected to device")
        } catch (e: IOException) {
            Log.e(TAG, "Connection failed", e)
        } catch (e: SecurityException) {
            Log.e(TAG, "Security exception during connection", e)
        }
    }

    private inner class ConnectedThread(socket: BluetoothSocket) : Thread() {
        private val mmInStream: InputStream? = socket.inputStream

        override fun run() {
            val buffer = ByteArray(1024)
            var bytes: Int

            while (true) {
                try {
                    bytes = mmInStream?.read(buffer) ?: -1
                    if (bytes > 0) {
                        val readMessage = String(buffer, 0, bytes).trim()
                        Log.d(TAG, "Received data: $readMessage")
                        handler.obtainMessage(0, readMessage).sendToTarget()
                    } else {
                        Log.d(TAG, "No data received")
                    }
                } catch (e: IOException) {
                    Log.e(TAG, "Error reading from input stream", e)
                    break
                }
            }
        }
    }
}

class GptapiClass {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.openai.com/v1/chat/")
        .client(
            OkHttpClient.Builder()
                .addInterceptor(OpenAIHeaderInterceptor())
                .build()
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    class OpenAIHeaderInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
            val originalRequest = chain.request()
            val newRequest = originalRequest.newBuilder()
                .addHeader("Authorization", "Bearer YOUR_API_KEY")
                .addHeader("Content-Type", "application/json")
                .build()
            return chain.proceed(newRequest)
        }
    }

    interface InterviewApiService {
        @POST("completions")
        suspend fun getInterviewFeedback(@Body requestBody: InterviewRequestBody): InterviewResponseBody
    }

    suspend fun callInterviewGptApi(
        systemMessage: String,
        assistantMessage: String,
        userMessage: String
    ): Result<String> {
        val apiService = retrofit.create(InterviewApiService::class.java)

        return try {
            val messages = listOf(
                InterviewRequestBody.Message("system", systemMessage),
                InterviewRequestBody.Message("assistant", assistantMessage),
                InterviewRequestBody.Message("user", userMessage)
            )

            val requestBody = InterviewRequestBody(
                model = "ft:gpt-4o-mini-2024-07-18:tukrea-iot2-team3::AmwovmfN",
                messages = messages
            )

            val response = withContext(Dispatchers.IO) {
                apiService.getInterviewFeedback(requestBody)
            }

            Result.success(response.choices.first().message.content)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

data class InterviewRequestBody(
    val model: String,
    val messages: List<Message>
) {
    data class Message(
        val role: String,
        val content: String
    )
}

data class InterviewResponseBody(
    val choices: List<Choice>
) {
    data class Choice(
        val message: Message
    ) {
        data class Message(
            val content: String
        )
    }
}
