package com.example.totaliot

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import org.w3c.dom.Text

class BarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bar)

        val textView = findViewById<TextView>(R.id.textView)
        val barChart = findViewById<BarChart>(R.id.barChart)


        val posture = intent.getIntExtra("posture", 0)
        val decibel = intent.getIntExtra("decibel", 0)
        val notSmile = intent.getIntExtra("notSmile", 0)
        val bpm = intent.getIntExtra("bpm", 0)

        val answer = intent.getStringExtra("answer")
        val quesion = intent.getStringExtra("question")
        val comments = intent.getStringExtra("comments")

        textView.text = "질문: ${quesion}\n답변: ${answer}\n피드백: ${comments}"

        val values = ArrayList<BarEntry>()

        Log.d("posture", posture.toString())

        values.add(BarEntry(1f, posture.toFloat()))
        values.add(BarEntry(2f, decibel.toFloat()))
        values.add(BarEntry(3f, notSmile.toFloat()))
        values.add(BarEntry(4f, bpm.toFloat()))

        basicSetting(barChart)
        setData(barChart, values)

    }

    private fun basicSetting(barChart: BarChart){

        barChart.setDrawGridBackground(false) // 차트 회색 배경

        barChart.setDrawBarShadow(true) // 그림자

        barChart.setDrawBorders(false) // 차트 테두리

        val description = Description()
        // 오른쪽 하단 모서리 설명 레이블 텍스트 표시 (default = false)
        description.isEnabled = false
        barChart.description = description

        // 애니메이션 효과
        barChart.animateX(1000)
        barChart.animateY(1000)

        // 바텀 좌표 값
        val xAxis: XAxis = barChart.xAxis
        // X축 위치(아래로)
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f // 수평 거리
        xAxis.textColor = Color.RED // 텍스트 색상 설정
        xAxis.setDrawAxisLine(false) // 선 설정

        val leftAxis: YAxis = barChart.axisLeft
        // 좌측 선 설정 (default = true)
        leftAxis.setDrawAxisLine(false)
        // 좌측 텍스트 컬러 설정
        leftAxis.textColor = Color.BLUE

        val rightAxis: YAxis = barChart.axisRight
        // 우측 선 설정 (default = true)
        rightAxis.setDrawAxisLine(false)
        // 우측 텍스트 컬러 설정
        rightAxis.textColor = Color.GREEN

        // 바차트의 타이틀
        val legend: Legend = barChart.legend
        // 범례 모양 설정 (default = 정사각형)
        legend.form = Legend.LegendForm.LINE
        // 타이틀 텍스트 사이즈 설정
        legend.textSize = 20f
        // 타이틀 텍스트 컬러 설정
        legend.textColor = Color.BLACK
        // 범례 위치 설정
        legend.verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
        legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
        // 범례 방향 설정
        legend.orientation = Legend.LegendOrientation.VERTICAL
        // 차트 내부 범례 위치하게 함 (default = false)
        legend.setDrawInside(false)
    }

    private fun setData(barChart: BarChart, values: ArrayList<BarEntry>){
        barChart.setScaleEnabled(false) // 줌인 여부

        val title = "hello"


        val barDataSet = BarDataSet(values, title)
        // 바 색상 설정 (ColorTemplate.LIBERTY_COLORS)
        barDataSet.setColors(
            Color.rgb(207, 248, 246), Color.rgb(148, 212, 212), Color.rgb(136, 180, 187),
            Color.rgb(118, 174, 175))

        val data = BarData(barDataSet)
        barChart.data = data
        barChart.invalidate()
    }
}