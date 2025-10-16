package com.example.totaliot

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.annotation.LayoutRes
import com.example.totaliot.databinding.ActivityItemSpinnerBuyOptionBinding
import com.example.totaliot.databinding.ActivityMainBinding

class OptionSpinnerAdapter(context: Context, @LayoutRes private val resId: Int, private val menuList: List<String>): ArrayAdapter<String>(context, resId, menuList) {

    override fun getView(pos: Int, converView: View?, parent: ViewGroup): View {
        val binding = ActivityItemSpinnerBuyOptionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        binding.tvSpinner.text = menuList[pos]

        return binding.root
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = ActivityItemSpinnerBuyOptionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        binding.tvSpinner.text = menuList[position]

        return binding.root
    }

    override fun getCount() = menuList.size

}