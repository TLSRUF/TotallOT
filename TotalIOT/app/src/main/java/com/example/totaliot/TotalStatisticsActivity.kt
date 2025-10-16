package com.example.totaliot

import android.content.Intent
import android.graphics.Color
import android.net.wifi.WpsInfo.LABEL
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.totaliot.databinding.ActivityTotalStatisticsBinding
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import kotlin.math.roundToInt

class TotalStatisticsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTotalStatisticsBinding
    private val helper = MyDBHelper(this@TotalStatisticsActivity)
    private var getField: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTotalStatisticsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //val intent = Intent(this@TotalStatisticsActivity, TotalStatisticsActivity::class.java)
        val getField = intent.getIntExtra("field", 0)
        Log.d("getField", getField.toString())
//        basicSetting(binding.barChart)
//        setData(binding.barChart)

        lineGraph(binding.lineChart, getField.toInt())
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

    private fun setData(barChart: BarChart){
        barChart.setScaleEnabled(false) // 줌인 여부

        val title = "hello"


        val db = helper.readableDatabase
        val cursor = db.rawQuery("SELECT AVG(posture), AVG(decibel), AVG(notSmile), AVG(bpm) FROM PostureRecords; ", null)

        cursor.moveToFirst()

        val values = ArrayList<BarEntry>()

        values.add(BarEntry(1f, cursor.getFloat(0)))
        values.add(BarEntry(2f, cursor.getFloat(1)))
        values.add(BarEntry(3f, cursor.getFloat(2)))
        values.add(BarEntry(4f, cursor.getFloat(3)))

        val barDataSet = BarDataSet(values, title)
        // 바 색상 설정 (ColorTemplate.LIBERTY_COLORS)
        barDataSet.setColors(
            Color.rgb(207, 248, 246), Color.rgb(148, 212, 212), Color.rgb(136, 180, 187),
            Color.rgb(118, 174, 175))

        val data = BarData(barDataSet)
        barChart.data = data
        barChart.invalidate()
    }

    private fun baseLineGraph(lineChart: LineChart, maxValue: Float, dateList: List<String>){
        lineChart.setExtraBottomOffset(15f) // 간격
        lineChart.getDescription().setEnabled(false) // chart 밑에 description 표시 유무

        // XAxis (아래쪽) - 선 유무, 사이즈, 색상, 축 위치 설정
        val xAxis = lineChart.xAxis
        xAxis.setDrawAxisLine(false)
        xAxis.setDrawGridLines(false)
        xAxis.position = XAxis.XAxisPosition.BOTTOM // x축 데이터 표시 위치
        xAxis.granularity = 1f
        xAxis.textSize = 14f
        xAxis.textColor = Color.rgb(118, 118, 118)
        xAxis.spaceMin = 0.1f // Chart 맨 왼쪽 간격 띄우기
        xAxis.spaceMax = 0.1f // Chart 맨 오른쪽 간격 띄우기

        // YAxis (왼쪽) - 선 유무, 데이터 최솟값/최댓값, 색상
        val yAxisLeft = lineChart.axisLeft
        yAxisLeft.textSize = 14f
        yAxisLeft.textColor = Color.rgb(163, 163, 163)
        yAxisLeft.setDrawAxisLine(false)
        yAxisLeft.axisLineWidth = 2f
        yAxisLeft.axisMinimum = 0f // 최솟값
        yAxisLeft.axisMaximum = maxValue
        yAxisLeft.granularity = 5f

        // YAxis (오른쪽) - 선 유무, 데이터 최솟값/최댓값, 색상
        val yAxisRight = lineChart.axisRight
        yAxisRight.setDrawLabels(false) // label 삭제
        yAxisRight.textColor = Color.rgb(163, 163, 163)
        yAxisRight.setDrawAxisLine(false)
        yAxisRight.axisLineWidth = 2f
        yAxisRight.axisMinimum = 0f // 최솟값
        yAxisRight.axisMaximum = maxValue
        yAxisRight.granularity = 5f // 값만큼 라인 설정

        // 데이터를 특정 형식으로 표시하도록 도와줌
        // value: Float은 차트의 X축 값을 float으로 만들어줌 만약 x축에 데이터가 2개이면 1.0, 2.0으로 만든다.
        xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                // getOrNull은 가져올 값이 있으면 가져오고 없으면 Null처리로 ""로 함
                return dateList.getOrNull(value.roundToInt() - 1) ?: "" // 1.0처럼 float으로 되어있는 걸 int형으로 바꾸고 -1을 해 인덱스로 만들어준다.
            }
        }
    }

    // 최근 일주일 동안 저장된 데이터를 가져와서 각 변수에 맞는 가중치를 곱해서 최종 점수를 구함 높을수록 안좋음ㅇ
    // 추가할 내용: 각 점을 누르면 평균에 관해서 나오게
    // 쓸때없는 주변 숫자 지우기
    private fun lineGraph(lineChart: LineChart, field: Int){
        val dateList = mutableListOf<String>()

        val db = helper.readableDatabase // 전역 변수로 사용하면 helper가 초기화되지 않아 에러가 뜸(NullPointer)
        // 날짜별 평균을 구한다.
        // 날짜 기준으로 내림차순(최근 날짜가 가장 위에 올라오게)
        val cursor = db.rawQuery("SELECT AVG(posture), AVG(decibel), AVG(notSmile), AVG(bpm), date FROM PostureRecords WHERE fieldID = $field GROUP BY date ORDER BY date ASC;", null)
        Log.d("cursor", cursor.count.toString())
        var values = ArrayList<Entry>()
        var touchValues = mutableListOf<List<Float>>()

        var cnt = 1f
        var maxValue = 0f

        if(cursor.count > 0) {

            // 가중치는 임의로 0.25씩 곱하기
            // 최근 일주일 데이터
            // 가져온 데이터가 최대 7개만
            for (i in 0 until cursor.count ) {
                cursor.moveToNext()
                dateList.add(cursor.getString(4))
                touchValues.add(
                    listOf(
                        cursor.getFloat(0),
                        cursor.getFloat(1),
                        cursor.getFloat(2),
                        cursor.getFloat(3)
                    ).toList()
                )
                val sum =
                    cursor.getFloat(0) * 0.3 + cursor.getFloat(1) * 0.3 + cursor.getFloat(2) * 0.3 + cursor.getFloat(
                        3
                    ) * 0.1
                if (maxValue < sum) maxValue = sum.toFloat()
                values.add(Entry(cnt, sum.toFloat()))
                cnt += 1f
            }

            val lineDataSet = LineDataSet(values, "SSSSS")
            lineDataSet.setColors(Color.BLACK)

            val mv = MyMarkerView(this, R.layout.custom_marker_view)

            lineChart.setMarker(mv)

            val data = LineData(lineDataSet)
            lineChart.data = data
            baseLineGraph(lineChart, maxValue, dateList.toList())
            lineChart.invalidate()
            lineChart.setTouchEnabled(true)
        }
        else{
            //TODO: 데이터가 없다고 알림
        }
    }

}