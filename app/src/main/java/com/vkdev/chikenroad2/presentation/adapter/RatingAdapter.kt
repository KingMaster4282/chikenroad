package com.vkdev.chikenroad2.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vkdev.chikenroad2.R
import com.vkdev.chikenroad2.domain.model.BestTimeModel

class RatingAdapter :
    ListAdapter<BestTimeModel, RatingAdapter.VH>(DIFF) {

    init {
        setHasStableIds(true)
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<BestTimeModel>() {
            override fun areItemsTheSame(oldItem: BestTimeModel, newItem: BestTimeModel) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: BestTimeModel, newItem: BestTimeModel) =
                oldItem == newItem
        }

        private fun ordinal(n: Int): String {
            val mod100 = n % 100
            val suffix = if (mod100 in 11..13) "th" else when (n % 10) {
                1 -> "st"
                2 -> "nd"
                3 -> "rd"
                else -> "th"
            }
            return "$n$suffix"
        }

        fun formatTime(ms: Long): String {
            val total = ms / 1000
            val m = total / 60
            val s = total % 60
            return String.format("%02d:%02d", m, s)
        }
    }

    override fun getItemId(position: Int): Long = getItem(position).id.toLong()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_rating, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(
            placeText = ordinal(position + 1),
            entity = getItem(position)
        )
    }

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvPlace: TextView = itemView.findViewById(R.id.tv_place)
        private val tvTime: TextView = itemView.findViewById(R.id.tv_time)

        fun bind(placeText: String, entity: BestTimeModel) {
            tvPlace.text = placeText
            tvTime.text = entity.formatted.takeUnless { it.isBlank() }
                ?: formatTime(entity.timeMillis)
        }
    }
}