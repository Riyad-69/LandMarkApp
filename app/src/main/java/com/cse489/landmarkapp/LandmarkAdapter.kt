package com.cse489.landmarkapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class LandmarkAdapter : ListAdapter<Landmark, LandmarkAdapter.LandmarkViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Landmark>() {
            override fun areItemsTheSame(oldItem: Landmark, newItem: Landmark): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Landmark, newItem: Landmark): Boolean =
                oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LandmarkViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_landmark, parent, false)
        return LandmarkViewHolder(view)
    }

    override fun onBindViewHolder(holder: LandmarkViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class LandmarkViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.landmarkTitle)
        private val coordinates: TextView = itemView.findViewById(R.id.landmarkCoordinates)
        private val image: ImageView = itemView.findViewById(R.id.landmarkImage)

        fun bind(landmark: Landmark) {
            title.text = landmark.title.ifBlank {
                itemView.context.getString(R.string.untitled_landmark)
            }
            coordinates.text = itemView.context.getString(
                R.string.landmark_coordinates,
                landmark.lat.orEmpty(),
                landmark.lon.orEmpty()
            )

            val imageUrl = LandmarkImageUrl.resolve(landmark.image)
            if (imageUrl == null) {
                image.setImageResource(R.mipmap.ic_launcher)
            } else {
                Glide.with(image)
                    .load(imageUrl)
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(image)
            }
        }
    }
}
