package com.example.baitapcuoiky.ui.customer

import com.example.baitapcuoiky.R

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class PlaceholderFragment : Fragment() {
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        val v = i.inflate(R.layout.fragment_placeholder, c, false)
        v.findViewById<TextView>(R.id.tvTitle).text = "${arguments?.getString("title")} (sẽ làm ở phần sau)"
        return v
    }
    companion object {
        fun of(title: String) = PlaceholderFragment().apply { arguments = Bundle().apply { putString("title", title) } }
    }
}



