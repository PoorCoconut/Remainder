package com.example.remainder

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.remainder.data.Student

class StudentCustomListViewAdapter(private val context : Context,
                                   private val studentList: List<Student>) : BaseAdapter() {
    override fun getCount(): Int = studentList.size
    override fun getItem(p0: Int): Any = studentList[p0]
    override fun getItemId(p0: Int): Long = p0.toLong()

    //Thing that is very 'all'. Inflates the view with our layout
    override fun getView(p0: Int, p1: View?, p2: ViewGroup?): View {
        val view = p1 ?: LayoutInflater.from(context).inflate(R.layout.student_listview, p2, false)
        val profilePic = view.findViewById<ImageView>(R.id.imageview_profile_pic)
        val fullname = view.findViewById<TextView>(R.id.textview_full_name)
        val student = studentList[p0]
        profilePic.setImageResource(student.photoRes)
        fullname.setText("${student.lastname}, ${student.firstname}, ${student.middlename}")
        return view
    }
}