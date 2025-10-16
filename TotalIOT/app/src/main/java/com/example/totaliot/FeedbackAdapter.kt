package com.example.totaliot

import android.annotation.SuppressLint
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FeedbackAdapter(private val feedbackList: List<String>) :
    RecyclerView.Adapter<FeedbackAdapter.FeedbackViewHolder>() {

    @SuppressLint("Range")
    inner class FeedbackViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val feedbackTextView: TextView = itemView.findViewById(R.id.title)

        init {
            itemView.setOnClickListener {
                val pos = adapterPosition + 1 // 몇 번째 아이템인지 알아내기
                Log.d("pos", pos.toString())
                if (pos != RecyclerView.NO_POSITION) { // 삭제되지 않았다면
                    val context = itemView.context

                    val helper = MyDBHelper(context)
                    val db = helper.readableDatabase

                    // SQL 쿼리에서 pos를 안전하게 사용
                    val cursor = db.rawQuery(
                        "SELECT posture, decibel, notSmile, bpm, question, answer, comments FROM PostureRecords pr, Feedback fb WHERE pr.practice = fb.practice and pr.practice = ? and pr.fieldID = fb.fieldID;",
                        arrayOf(pos.toString())
                    )

                    if (cursor.moveToFirst()) { // 커서가 데이터가 있는지 확인
                        Log.d("Posture", cursor.getInt(cursor.getColumnIndex("posture")).toString())
                        val intent = Intent(context, BarActivity::class.java).apply {
                            putExtra("posture", cursor.getInt(cursor.getColumnIndex("posture")))
                            putExtra("decibel", cursor.getInt(cursor.getColumnIndex("decibel")))
                            putExtra("notSmile", cursor.getInt(cursor.getColumnIndex("notSmile")))
                            putExtra("bpm", cursor.getInt(cursor.getColumnIndex("bpm")))
                            putExtra("question", cursor.getString(cursor.getColumnIndex("question")))
                            putExtra("answer", cursor.getString(cursor.getColumnIndex("answer")))
                            putExtra("comments", cursor.getString(cursor.getColumnIndex("comments")))
                        }

                        context.startActivity(intent) // Intent로 NewActivity 시작
                    }
                    cursor.close() // 커서 닫기
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeedbackViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item, parent, false)
        return FeedbackViewHolder(view)
    }

    override fun onBindViewHolder(holder: FeedbackViewHolder, position: Int) {
        holder.feedbackTextView.text = feedbackList[position]
    }

    override fun getItemCount(): Int = feedbackList.size
}
