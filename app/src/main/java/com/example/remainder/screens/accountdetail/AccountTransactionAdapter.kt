package com.example.remainder.screens.accountdetail

import android.graphics.Color
import android.graphics.Typeface
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.remainder.data.models.Transaction
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Same grouped-list approach as TransactionAdapter
sealed class AccountListItem {
    data class DateHeader(val label: String) : AccountListItem()
    data class TransactionRow(val transaction: Transaction) : AccountListItem()
}

class AccountTransactionAdapter(
    private var items: List<AccountListItem>,
    private val onItemLongPress: (Transaction) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER      = 0
        private const val TYPE_TRANSACTION = 1

        fun buildGroupedList(transactions: List<Transaction>): List<AccountListItem> {
            val sorted = transactions.sortedByDescending { it.timestamp }
            val result = mutableListOf<AccountListItem>()
            val dayFmt = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
            var lastKey = ""
            for (tx in sorted) {
                val cal = Calendar.getInstance().apply { timeInMillis = tx.timestamp }
                val key = "%04d%02d%02d".format(
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
                )
                if (key != lastKey) {
                    lastKey = key
                    result.add(AccountListItem.DateHeader(dayFmt.format(Date(tx.timestamp))))
                }
                result.add(AccountListItem.TransactionRow(tx))
            }
            return result
        }
    }

    private val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())

    inner class HeaderViewHolder(val root: LinearLayout) : RecyclerView.ViewHolder(root) {
        val textDate: TextView = root.getChildAt(0) as TextView
    }

    inner class TxViewHolder(val root: LinearLayout) : RecyclerView.ViewHolder(root) {
        val left: LinearLayout  = root.getChildAt(0) as LinearLayout
        val textDate: TextView  = root.getChildAt(1) as TextView
        val textAmount: TextView = root.getChildAt(2) as TextView

        val textCategory: TextView = left.getChildAt(0) as TextView
        val textType: TextView     = left.getChildAt(1) as TextView
        val textNotes: TextView    = left.getChildAt(2) as TextView
    }

    override fun getItemViewType(position: Int) = when (items[position]) {
        is AccountListItem.DateHeader    -> TYPE_HEADER
        is AccountListItem.TransactionRow -> TYPE_TRANSACTION
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val ctx = parent.context
        val density = ctx.resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()

        return when (viewType) {
            TYPE_HEADER -> {
                val root = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = RecyclerView.LayoutParams(
                        RecyclerView.LayoutParams.MATCH_PARENT,
                        RecyclerView.LayoutParams.WRAP_CONTENT
                    ).apply { setMargins(0, dp(16), 0, 0) }
                    setPadding(dp(16), dp(8), dp(16), dp(4))
                }
                val textDate = TextView(ctx).apply {
                    textSize = 13f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#1E3A8A"))
                }
                val divider = View(ctx).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(1)
                    ).apply { topMargin = dp(4) }
                    setBackgroundColor(Color.parseColor("#E5E7EB"))
                }
                root.addView(textDate)
                root.addView(divider)
                HeaderViewHolder(root)
            }

            else -> {
                val root = LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity     = Gravity.CENTER_VERTICAL
                    setPadding(dp(16), dp(12), dp(16), dp(12))
                    setBackgroundColor(Color.WHITE)
                    val lp = RecyclerView.LayoutParams(
                        RecyclerView.LayoutParams.MATCH_PARENT,
                        RecyclerView.LayoutParams.WRAP_CONTENT
                    )
                    lp.setMargins(dp(16), dp(2), dp(16), dp(2))
                    layoutParams = lp
                }

                val left = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }
                left.addView(TextView(ctx).apply {   // category
                    textSize = 14f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#111827"))
                })
                left.addView(TextView(ctx).apply {   // type
                    textSize = 11f
                    setTextColor(Color.parseColor("#6B7280"))
                })
                left.addView(TextView(ctx).apply {   // notes preview
                    textSize  = 11f
                    setTextColor(Color.parseColor("#9CA3AF"))
                    maxLines  = 1
                    ellipsize = TextUtils.TruncateAt.END
                    visibility = View.GONE
                })

                val textDate = TextView(ctx).apply {
                    textSize = 11f
                    setTextColor(Color.parseColor("#9CA3AF"))
                    gravity = Gravity.END
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { marginStart = dp(8) }
                }

                val textAmount = TextView(ctx).apply {
                    textSize = 14f
                    setTypeface(null, Typeface.BOLD)
                    gravity = Gravity.END
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { marginStart = dp(12) }
                }

                root.addView(left)
                root.addView(textDate)
                root.addView(textAmount)

                TxViewHolder(root)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is AccountListItem.DateHeader -> {
                (holder as HeaderViewHolder).textDate.text = item.label
            }
            is AccountListItem.TransactionRow -> {
                val h  = holder as TxViewHolder
                val tx = item.transaction
                val isExpense = tx.type.equals("Expense", ignoreCase = true)

                h.textCategory.text = tx.category
                h.textType.text     = tx.type

                if (tx.notes.isNotBlank()) {
                    h.textNotes.visibility = View.VISIBLE
                    h.textNotes.text       = tx.notes
                } else {
                    h.textNotes.visibility = View.GONE
                }

                h.textDate.text   = dateFormat.format(Date(tx.timestamp))
                h.textAmount.text = "${if (isExpense) "-" else "+"}₱%.2f".format(tx.amount)
                h.textAmount.setTextColor(
                    if (isExpense) Color.parseColor("#DC2626") else Color.parseColor("#16A34A")
                )

                h.root.setOnLongClickListener { onItemLongPress(tx); true }
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<AccountListItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}