package com.example.remainder.screens.transactions

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.remainder.data.models.Transaction

sealed class TransactionListItem {
    data class DateHeader(val label: String) : TransactionListItem()
    data class TransactionRow(val transaction: Transaction) : TransactionListItem()
}

class TransactionAdapter(
    private var items: List<TransactionListItem>,
    private val onItemClick: (Transaction) -> Unit,
    private val onItemLongClick: (Transaction) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER      = 0
        private const val TYPE_TRANSACTION = 1
    }

    //View Holders

    inner class HeaderViewHolder(val root: LinearLayout) : RecyclerView.ViewHolder(root) {
        val textDate: TextView     = root.getChildAt(0) as TextView
        val divider: android.view.View = root.getChildAt(1)
    }

    inner class TransactionViewHolder(val root: LinearLayout) : RecyclerView.ViewHolder(root) {
        val left: LinearLayout  = root.getChildAt(0) as LinearLayout
        val right: LinearLayout = root.getChildAt(1) as LinearLayout

        val textCategory: TextView = left.getChildAt(0) as TextView
        val textMeta: TextView     = left.getChildAt(1) as TextView   // account [· tag]
        val textNotes: TextView    = left.getChildAt(2) as TextView

        val textAmount: TextView = right.getChildAt(0) as TextView
        val textType: TextView   = right.getChildAt(1) as TextView
    }

    //Factory

    override fun getItemViewType(position: Int): Int = when (items[position]) {
        is TransactionListItem.DateHeader     -> TYPE_HEADER
        is TransactionListItem.TransactionRow -> TYPE_TRANSACTION
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val ctx     = parent.context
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
                val divider = android.view.View(ctx).apply {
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
                    layoutParams = RecyclerView.LayoutParams(
                        RecyclerView.LayoutParams.MATCH_PARENT,
                        RecyclerView.LayoutParams.WRAP_CONTENT
                    ).apply { setMargins(dp(16), dp(2), dp(16), dp(2)) }
                }

                val left = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    )
                }
                left.addView(TextView(ctx).apply {          // category
                    textSize = 15f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#111827"))
                })
                left.addView(TextView(ctx).apply {          // account  [· Need/Want for expenses]
                    textSize = 12f
                    setTextColor(Color.parseColor("#6B7280"))
                })
                left.addView(TextView(ctx).apply {          // notes preview
                    textSize  = 11f
                    setTextColor(Color.parseColor("#9CA3AF"))
                    maxLines  = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    visibility = android.view.View.GONE
                })

                val right = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity     = Gravity.END
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                }
                right.addView(TextView(ctx).apply {         // amount
                    textSize = 15f
                    setTypeface(null, Typeface.BOLD)
                    gravity  = Gravity.END
                })
                right.addView(TextView(ctx).apply {         // type label
                    textSize = 11f
                    setTextColor(Color.parseColor("#9CA3AF"))
                    gravity  = Gravity.END
                })

                root.addView(left)
                root.addView(right)
                TransactionViewHolder(root)
            }
        }
    }

    //Binding

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {

            is TransactionListItem.DateHeader -> {
                (holder as HeaderViewHolder).textDate.text = item.label
            }

            is TransactionListItem.TransactionRow -> {
                val h  = holder as TransactionViewHolder
                val tx = item.transaction
                val isExpense = tx.type.equals("Expense", ignoreCase = true)

                h.textCategory.text = tx.category

                //Show "account · Need/Want" only for Expense/Transfer.
                //Income rows only show the account name — no tag.
                val isIncome = tx.type.equals("Income", ignoreCase = true)
                h.textMeta.text = if (isIncome || tx.tag.isBlank()) {
                    tx.account
                } else {
                    "${tx.account}  ·  ${tx.tag}"
                }

                //Notes (only show row if there's something to show)
                if (tx.notes.isNotBlank()) {
                    h.textNotes.visibility = android.view.View.VISIBLE
                    h.textNotes.text       = tx.notes
                } else {
                    h.textNotes.visibility = android.view.View.GONE
                }

                h.textAmount.text = "${if (isExpense) "-" else "+"}₱%.2f".format(tx.amount)
                h.textType.text   = tx.type
                h.textAmount.setTextColor(
                    if (isExpense) Color.parseColor("#DC2626") else Color.parseColor("#16A34A")
                )

                h.root.setOnClickListener     { onItemClick(tx) }
                h.root.setOnLongClickListener { onItemLongClick(tx); true }
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<TransactionListItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
