package com.example.totaliot

import android.content.Context
import android.util.Log
import android.widget.TextView
import com.github.mikephil.charting.components.MarkerView
import com.github.mikephil.charting.data.CandleEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.utils.MPPointF
import com.github.mikephil.charting.utils.Utils

class MyMarkerView(context: Context, layoutResource: Int) : MarkerView(context, layoutResource) {

    private val tvContent: TextView = findViewById(R.id.tvContentHead)

    // 콜백: MarkerView가 다시 그려질 때마다 호출, UI 업데이트 가능
    // 각각 전체 내용을 보여줌(자세, 데시벨 등)
    override fun refreshContent(e: Entry?, highlight: Highlight?) {
        e?.let {
            Log.d("Entry", e.toString())
            val content = if (e is CandleEntry) {
                "${Utils.formatNumber(e.high.toInt().toFloat(), 0, true)}점"
            } else {
                "${Utils.formatNumber(e.y.toInt().toFloat(), 0, true)}점"
            }
            tvContent.text = content
        }

        super.refreshContent(e, highlight)
    }

    override fun getOffset(): MPPointF {
        return MPPointF(-(width / 2f), -height.toFloat())
    }
}
