package com.example.remainder.screens.profile

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.remainder.data.models.Account
import com.example.remainder.screens.accountdetail.AccountDetailActivity
import com.example.remainder.utils.NavHelper

class AccountAdapter(
    private var items: List<Account>,
    private val username: String,
    private val onRemove: (Account) -> Unit
) : RecyclerView.Adapter<AccountAdapter.ViewHolder>() {

    inner class ViewHolder(val row: LinearLayout) : RecyclerView.ViewHolder(row)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val ctx = parent.context
        val density = ctx.resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()

        // Card row
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity     = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#EFF6FF"))
            val lp = RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT,
                RecyclerView.LayoutParams.WRAP_CONTENT
            )
            lp.setMargins(0, 0, 0, dp(8))
            layoutParams = lp
            setPadding(dp(14), dp(14), dp(10), dp(14))
        }

        // Left: name + balance
        val left = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        left.addView(TextView(ctx).apply {   // account name
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1E3A8A"))
        })
        left.addView(TextView(ctx).apply {   // balance
            textSize = 12f
            setTextColor(Color.parseColor("#6B7280"))
        })

        // Right: chevron hint
        val chevron = TextView(ctx).apply {
            text      = "›"
            textSize  = 20f
            setTextColor(Color.parseColor("#9CA3AF"))
            setPadding(dp(8), 0, dp(4), 0)
        }

        // Remove button
        val removeBtn = TextView(ctx).apply {
            text     = "×"
            textSize = 18f
            setTextColor(Color.parseColor("#DC2626"))
            setPadding(dp(8), 0, 0, 0)
        }

        row.addView(left)
        row.addView(chevron)
        row.addView(removeBtn)

        return ViewHolder(row)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val account = items[position]
        val left    = holder.row.getChildAt(0) as LinearLayout
        val removeBtn = holder.row.getChildAt(2) as TextView

        (left.getChildAt(0) as TextView).text = account.name
        (left.getChildAt(1) as TextView).text = "Balance: ₱%.2f".format(account.balance)

        holder.row.setOnClickListener {
            val intent = Intent(holder.row.context, AccountDetailActivity::class.java)
            intent.putExtra(NavHelper.EXTRA_USERNAME, username)
            intent.putExtra(AccountDetailActivity.EXTRA_ACCOUNT_NAME, account.name)
            holder.row.context.startActivity(intent)
        }

        removeBtn.setOnClickListener { onRemove(account) }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<Account>) {
        items = newItems
        notifyDataSetChanged()
    }
}