package com.example.e_raqib

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class TransactionAdapter(
    private val items: List<Transaction>,
    private val isAdmin: Boolean = false,
    private val onEdit: ((Transaction) -> Unit)? = null,
    private val onDelete: ((Transaction) -> Unit)? = null
) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTypeBadge: TextView = view.findViewById(R.id.tvTypeBadge)
        val tvCategory: TextView = view.findViewById(R.id.tvCategory)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvMethod: TextView = view.findViewById(R.id.tvMethod)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
        val tvDescription: TextView = view.findViewById(R.id.tvDescription)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))

        holder.tvCategory.text = item.category
        holder.tvDate.text = item.date
        holder.tvMethod.text = item.method
        holder.tvDescription.text = item.description.ifEmpty { "-" }

        if (item.type == "Pemasukan") {
            holder.tvTypeBadge.text = "↗"
            holder.tvTypeBadge.backgroundTintList =
                ContextCompat.getColorStateList(holder.itemView.context, R.color.income_green)
        } else {
            holder.tvTypeBadge.text = "↘"
            holder.tvTypeBadge.backgroundTintList =
                ContextCompat.getColorStateList(holder.itemView.context, R.color.expense_red)
        }

        val amountText = "Rp ${formatter.format(item.amount)}"
        holder.tvAmount.text = if (item.type == "Pemasukan") "+$amountText" else "-$amountText"

        val color = if (item.type == "Pemasukan")
            ContextCompat.getColor(holder.itemView.context, R.color.income_green)
        else
            ContextCompat.getColor(holder.itemView.context, R.color.expense_red)
        holder.tvAmount.setTextColor(color)

        if (isAdmin) {
            holder.btnEdit.visibility = View.VISIBLE
            holder.btnDelete.visibility = View.VISIBLE
            holder.btnEdit.setOnClickListener { onEdit?.invoke(item) }
            holder.btnDelete.setOnClickListener { onDelete?.invoke(item) }
        } else {
            holder.btnEdit.visibility = View.GONE
            holder.btnDelete.visibility = View.GONE
        }
    }

    override fun getItemCount() = items.size
}
