package com.example.totaliot

import android.database.Cursor
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.totaliot.databinding.FragmentFeedbackBinding

class FeedbackFragment : Fragment() {

    private lateinit var binding: FragmentFeedbackBinding
    private lateinit var adapter: FeedbackAdapter
    private var cursor: Cursor? = null
    private val feedbackList = mutableListOf<String>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerView.layoutManager = LinearLayoutManager(context)

        // fieldID 가져오기
        val fieldID = requireArguments().getInt("fieldID")

        // Adapter 초기화
        adapter = FeedbackAdapter(feedbackList)
        binding.recyclerView.adapter = adapter

        // DB에서 데이터를 가져오기
        val helper = MyDBHelper(view.context)
        val db = helper.readableDatabase
        cursor = db.rawQuery(
            "SELECT practice FROM PostureRecords WHERE fieldID = ?",
            arrayOf(fieldID.toString())
        )

        if (cursor!!.moveToFirst()) {
            do {
                val practice = cursor!!.getString(cursor!!.getColumnIndexOrThrow("practice"))
                feedbackList.add(practice) // 데이터를 리스트에 추가
                Log.d("FeedbackFragment", "Data: $practice")
            } while (cursor!!.moveToNext())
        } else {
            Log.d("FeedbackFragment", "No data found for fieldID: $fieldID")
        }

        // RecyclerView 갱신
        adapter.notifyDataSetChanged()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Cursor 닫기
        cursor?.close()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentFeedbackBinding.inflate(inflater, container, false)
        return binding.root
    }
}