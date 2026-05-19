package com.example.remainder

import android.app.Activity
import android.os.Bundle
import android.widget.ListView
import com.example.remainder.data.Student

class CustomListViewActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_custom_list_view)

        val listview = findViewById<ListView>(R.id.listview)
        val studentList = listOf(
            Student("Xeno", "OhSomething", "Banzon", R.drawable.ic_launcher_foreground),
            Student("Yoichi", "Ichi", "Yukimura", R.drawable.ic_launcher_foreground),
            Student("Coco", "Crafty", "Nut", R.drawable.ic_launcher_background),
        )
        val adapter = StudentCustomListViewAdapter(this, studentList)
        listview.adapter = adapter
    }
}