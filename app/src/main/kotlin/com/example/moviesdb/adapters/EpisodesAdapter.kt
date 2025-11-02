package com.example.moviesdb.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.moviesdb.R
import com.example.moviesdb.databinding.ItemContainerEpisodeBinding
import com.example.moviesdb.models.Episode

class EpisodesAdapter(
    private val episodes: List<Episode>
) : RecyclerView.Adapter<EpisodesAdapter.EpisodeViewHolder>() {

    private var layoutInflater: LayoutInflater? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EpisodeViewHolder {
        val inflater = layoutInflater ?: LayoutInflater.from(parent.context).also {
            layoutInflater = it
        }

        val binding: ItemContainerEpisodeBinding = DataBindingUtil.inflate(
            inflater,
            R.layout.item_container_episode,
            parent,
            false
        )
        return EpisodeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EpisodeViewHolder, position: Int) {
        holder.bindEpisode(episodes[position])
    }

    override fun getItemCount(): Int = episodes.size

    class EpisodeViewHolder(
        private val binding: ItemContainerEpisodeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bindEpisode(episode: Episode) {
            val episodeNumber = episode.episode?.padStart(2, '0') ?: "--"
            val seasonNumber = episode.season?.padStart(2, '0') ?: "--"

            binding.name = episode.episodeName
            binding.episode = episodeNumber
            binding.season = seasonNumber
            binding.airDate = episode.airDate
            binding.executePendingBindings()
        }
    }
}
