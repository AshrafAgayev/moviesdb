package com.example.moviesdb.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.moviesdb.R
import com.example.moviesdb.databinding.ItemContainerBinding
import com.example.moviesdb.listeners.TVShowsListener
import com.example.moviesdb.models.TVShow

class TVShowsAdapter(
    private val tvShows: List<TVShow>,
    private val listener: TVShowsListener
) : RecyclerView.Adapter<TVShowsAdapter.TvShowViewHolder>() {

    private var layoutInflater: LayoutInflater? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TvShowViewHolder {
        val inflater = layoutInflater ?: LayoutInflater.from(parent.context).also {
            layoutInflater = it
        }

        val binding: ItemContainerBinding = DataBindingUtil.inflate(
            inflater,
            R.layout.item_container,
            parent,
            false
        )
        return TvShowViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TvShowViewHolder, position: Int) {
        holder.bindTVShow(tvShows[position])
    }

    override fun getItemCount(): Int = tvShows.size

    inner class TvShowViewHolder(
        private val binding: ItemContainerBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bindTVShow(tvShow: TVShow) {
            binding.tvShowData = tvShow
            binding.executePendingBindings()
            binding.root.setOnClickListener { listener.onTVShowClicked(tvShow) }
        }
    }
}
