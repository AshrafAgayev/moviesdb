package com.example.moviesdb.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.moviesdb.R
import com.example.moviesdb.databinding.ItemContainterSliderImageBinding

class ImageSliderAdapter(
    private val sliderImages: Array<String>
) : RecyclerView.Adapter<ImageSliderAdapter.ImageSliderViewHolder>() {

    private var layoutInflater: LayoutInflater? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageSliderViewHolder {
        val inflater = layoutInflater ?: LayoutInflater.from(parent.context).also {
            layoutInflater = it
        }

        val binding: ItemContainterSliderImageBinding = DataBindingUtil.inflate(
            inflater,
            R.layout.item_containter_slider_image,
            parent,
            false
        )
        return ImageSliderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ImageSliderViewHolder, position: Int) {
        holder.bindSliderImage(sliderImages[position])
    }

    override fun getItemCount(): Int = sliderImages.size

    class ImageSliderViewHolder(
        private val binding: ItemContainterSliderImageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bindSliderImage(url: String) {
            binding.imageUrl = url
            binding.executePendingBindings()
        }
    }
}
