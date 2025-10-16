package com.example.totaliot

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.totaliot.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var field: Int = 0



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val list = listOf("옵션1 선택하기","IT","교육","인문","사회")

        binding.userField.adapter = OptionSpinnerAdapter(this, R.layout.activity_item_spinner_buy_option, list)

        binding.userField.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                val value = binding.userField.getItemAtPosition(p2).toString()
                // 선택한 분야를 전역 변수에 저장
                field = p2
                Toast.makeText(this@MainActivity, value, Toast.LENGTH_SHORT).show()
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {
                // 선택되지 않은 경우
            }
        }

        // 면접 시작 버튼
        binding.startBtn.setOnClickListener {
            if(field != 0) {
                val intent = Intent(this@MainActivity, SecondActivity::class.java)
                intent.putExtra("field", field)
                startActivity(intent)
            }
        }

        // 저장된 DB에서 날짜별 또는 전체 통계 그래프를 그려줌
        binding.totalBtn.setOnClickListener {
            val intent = Intent(this, TotalStatisticsActivity::class.java)
            Log.d("field", field.toString())
            intent.putExtra("field", field)
            startActivity(intent)
        }

        binding.videoBtn.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivity(intent)
        }

        binding.feedbackBtn.setOnClickListener {
            if(field != 0) {
                val fragment = FeedbackFragment()
                val args = Bundle()
                args.putInt("fieldID", field) // 데이터 전달
                fragment.arguments = args

                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit()

            }
        }


//        val AnswerList = intent.getSerializableExtra("answerList") as? Array<String?>
//        if(AnswerList != null) {
//            Toast.makeText(this, AnswerList[1], Toast.LENGTH_SHORT).show()
//            Toast.makeText(this, AnswerList[2], Toast.LENGTH_SHORT).show()
//
//        }



    }
}