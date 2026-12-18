package com.earendel.glyphtorch

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.DrawableRes

object SegmentRows {

    class Row(
        @DrawableRes val icon: Int,
        val label: String,
        val value: String,
        val onClick: (() -> Unit)? = null
    )

    fun populate(context: Context, group: LinearLayout, rows: List<Row>) {
        val inflater = LayoutInflater.from(context)
        val gap = (2 * context.resources.displayMetrics.density).toInt()

        rows.forEachIndexed { index, row ->
            val item = inflater.inflate(R.layout.item_segment, group, false)

            item.setBackgroundResource(
                when {
                    rows.size == 1 -> R.drawable.segment_single
                    index == 0 -> R.drawable.segment_top
                    index == rows.lastIndex -> R.drawable.segment_bottom
                    else -> R.drawable.segment_middle
                }
            )

            item.findViewById<ImageView>(R.id.rowIcon).setImageResource(row.icon)
            item.findViewById<TextView>(R.id.rowLabel).text = row.label
            item.findViewById<TextView>(R.id.rowValue).text = row.value

            val onClick = row.onClick
            if (onClick != null) {
                item.setOnClickListener { onClick() }
            } else {
                item.isClickable = false
                item.isFocusable = false
                item.findViewById<View>(R.id.rowArrow).visibility = View.GONE
            }

            val params = item.layoutParams as LinearLayout.LayoutParams
            if (index > 0) params.topMargin = gap
            group.addView(item, params)
        }
    }
}
