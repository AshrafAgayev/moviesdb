package com.example.moviesdb.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.example.moviesdb.R
import com.example.moviesdb.adapters.TVShowsAdapter
import com.example.moviesdb.databinding.ActivityMainBinding
import com.example.moviesdb.listeners.TVShowsListener
import com.example.moviesdb.models.TVShow
import com.example.moviesdb.viewmodels.MostPopularTvShowsViewModel

class MainActivity : AppCompatActivity(), TVShowsListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MostPopularTvShowsViewModel
    private val tvShows = mutableListOf<TVShow>()
    private lateinit var adapter: TVShowsAdapter
    private var currentPage = 1
    private var totalAvailablePages = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        initialize()
    }

    private fun initialize() {
        binding.tvShowsRecyclerView.setHasFixedSize(true)
        viewModel = ViewModelProvider(this)[MostPopularTvShowsViewModel::class.java]
        adapter = TVShowsAdapter(tvShows, this)
        binding.tvShowsRecyclerView.adapter = adapter
        binding.tvShowsRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.tvShowsRecyclerView.canScrollVertically(1)) {
                    if (currentPage <= totalAvailablePages) {
                        currentPage += 1
                        getMostPopularTvShows()
                    }
                }
            }
        })

        binding.imageWatchList.setOnClickListener {
            startActivity(Intent(this, WatchlistActivity::class.java))
        }

        binding.imageSearch.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }

        getMostPopularTvShows()
    }

    private fun getMostPopularTvShows() {
        toggleLoading()
        viewModel.getMostPopularTvShows(currentPage).observe(this) { response ->
            toggleLoading()
            response?.let {
                totalAvailablePages = it.pages
                it.tvShows?.let { shows ->
                    val oldCount = tvShows.size
                    tvShows.addAll(shows)
                    adapter.notifyItemRangeInserted(oldCount, tvShows.size - oldCount)
                }
            }
        }
    }

    private fun toggleLoading() {
        if (currentPage == 1 || currentPage == 2) {
            binding.isLoading = !(binding.isLoading ?: false)
        } else {
            binding.isLoadingMore = !(binding.isLoadingMore ?: false)
        }
    }

    override fun onTVShowClicked(tvShow: TVShow) {
        Intent(this, TVShowDetailsActivity::class.java).apply {
            putExtra("tvShow", tvShow)
            startActivity(this)
        }
    }
}
