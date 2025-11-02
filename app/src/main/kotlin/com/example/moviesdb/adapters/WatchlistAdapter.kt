package com.example.moviesdb.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.moviesdb.R
import com.example.moviesdb.databinding.ItemContainerBinding
import com.example.moviesdb.listeners.WatchlistListener
import com.example.moviesdb.models.TVShow

class WatchlistAdapter(
    private val tvShows: MutableList<TVShow>,
    private val listener: WatchlistListener
) : RecyclerView.Adapter<WatchlistAdapter.TvShowViewHolder>() {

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

    fun removeTVShow(position: Int) {
        tvShows.removeAt(position)
        notifyItemRemoved(position)
    }

    inner class TvShowViewHolder(
        private val binding: ItemContainerBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bindTVShow(tvShow: TVShow) = binding.run {
            tvShowData = tvShow
            executePendingBindings()
            root.setOnClickListener { listener.onTVShowClicked(tvShow) }
            imageDeleteWatchlist.visibility = View.VISIBLE
            imageDeleteWatchlist.setOnClickListener {
                listener.removeTVShowFromWatchlist(tvShow, adapterPosition)
            }
        }
    }
}
