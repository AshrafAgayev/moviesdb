package com.example.moviesdb.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.example.moviesdb.R
import com.example.moviesdb.adapters.TVShowsAdapter
import com.example.moviesdb.databinding.ActivitySearchBinding
import com.example.moviesdb.listeners.TVShowsListener
import com.example.moviesdb.models.TVShow
import com.example.moviesdb.viewmodels.SearchViewModel
import java.util.Timer
import java.util.TimerTask

class SearchActivity : AppCompatActivity(), TVShowsListener {

    private lateinit var binding: ActivitySearchBinding
    private lateinit var viewModel: SearchViewModel
    private val tvShows = mutableListOf<TVShow>()
    private lateinit var adapter: TVShowsAdapter
    private var currentPage = 1
    private var totalAvailablePages = 1
    private var timer: Timer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_search)
        initialize()
    }

    private fun initialize() {
        binding.imageBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.tvShowsRecyclerView.setHasFixedSize(true)
        viewModel = ViewModelProvider(this)[SearchViewModel::class.java]

        adapter = TVShowsAdapter(tvShows, this)
        binding.tvShowsRecyclerView.adapter = adapter

        binding.inputSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                timer?.cancel()
            }

            override fun afterTextChanged(editable: Editable?) {
                val query = editable?.toString()?.trim().orEmpty()
                if (query.isEmpty()) {
                    tvShows.clear()
                    adapter.notifyDataSetChanged()
                    return
                }

                timer = Timer()
                timer?.schedule(object : TimerTask() {
                    override fun run() {
                        currentPage = 1
                        Handler(Looper.getMainLooper()).post {
                            searchTVShow(query)
                        }
                    }
                }, 800)
            }
        })

        binding.tvShowsRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.tvShowsRecyclerView.canScrollVertically(1)) {
                    val query = binding.inputSearch.text?.toString().orEmpty()
                    if (query.isNotBlank() && currentPage < totalAvailablePages) {
                        currentPage += 1
                        searchTVShow(query)
                    }
                }
            }
        })

        binding.inputSearch.requestFocus()
    }

    private fun searchTVShow(query: String) {
        toggleLoading()
        viewModel.searchTVShow(query, currentPage).observe(this) { response ->
            toggleLoading()
            val shows = response?.tvShows

            if (shows.isNullOrEmpty()) {
                if (currentPage == 1) {
                    tvShows.clear()
                    adapter.notifyDataSetChanged()
                }
                Toast.makeText(this, "No results found", Toast.LENGTH_SHORT).show()
                return@observe
            }

            if (currentPage == 1) {
                tvShows.clear()
                adapter.notifyDataSetChanged()
            }

            val oldCount = tvShows.size
            tvShows.addAll(shows)
            totalAvailablePages = response.pages
            adapter.notifyItemRangeInserted(oldCount, tvShows.size - oldCount)
        }
    }

    private fun toggleLoading() {
        if (currentPage == 1) {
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

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}
