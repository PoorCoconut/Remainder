package com.example.remainder.screens.profile

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/*
 * Renders a horizontal list of "chip" items (accounts or categories).
 * Each chip shows a label and an × button.
 * Used by both the Accounts and Categories sections on the Profile screen.
 */
class ChipAdapter(
    private var items: List<String>,
    private val onRemove: (String) -> Unit
) : RecyclerView.Adapter<ChipAdapter.ViewHolder>() {

    inner class ViewHolder(val chip: LinearLayout) : RecyclerView.ViewHolder(chip)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val ctx = parent.context
        val density = ctx.resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()

        // Chip row: label + × button side by side
        val chip = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity     = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#EFF6FF"))
            val params = RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT,
                RecyclerView.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, 0, dp(8))
            layoutParams = params
            setPadding(dp(14), dp(12), dp(10), dp(12))
        }

        val label = TextView(ctx).apply {
            textSize = 14f
            setTextColor(Color.parseColor("#1E3A8A"))
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val removeBtn = TextView(ctx).apply {
            text      = "×"
            textSize  = 18f
            setTextColor(Color.parseColor("#DC2626"))
            setPadding(dp(8), 0, 0, 0)
        }

        chip.addView(label)
        chip.addView(removeBtn)

        return ViewHolder(chip)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item  = items[position]
        val label = (holder.chip.getChildAt(0) as TextView)
        val btn   = (holder.chip.getChildAt(1) as TextView)

        label.text = item
        btn.setOnClickListener { onRemove(item) }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<String>) {
        items = newItems
        notifyDataSetChanged()
    }
}