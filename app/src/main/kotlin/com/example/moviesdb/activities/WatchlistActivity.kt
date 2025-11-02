package com.example.moviesdb.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.example.moviesdb.R
import com.example.moviesdb.adapters.WatchlistAdapter
import com.example.moviesdb.databinding.ActivityWatchlistBinding
import com.example.moviesdb.listeners.WatchlistListener
import com.example.moviesdb.models.TVShow
import com.example.moviesdb.utilities.TempDataHolder
import com.example.moviesdb.viewmodels.WatchlistViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class WatchlistActivity : AppCompatActivity(), WatchlistListener {

    private lateinit var binding: ActivityWatchlistBinding
    private lateinit var viewModel: WatchlistViewModel
    private lateinit var adapter: WatchlistAdapter
    private val watchlist = mutableListOf<TVShow>()
    private val disposables = CompositeDisposable()
    private var watchlistDisposable: Disposable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_watchlist)
        initialize()
    }

    private fun initialize() {
        viewModel = ViewModelProvider(this)[WatchlistViewModel::class.java]
        binding.imageBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        adapter = WatchlistAdapter(watchlist, this)
        binding.watchlistRecyclerview.adapter = adapter
        loadWatchlist()
    }

    private fun loadWatchlist() {
        binding.isLoading = true
        watchlistDisposable?.dispose()
        watchlistDisposable = viewModel.loadWatchlist()
            .subscribeOn(Schedulers.computation())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ tvShows ->
                binding.isLoading = false
                watchlist.clear()
                watchlist.addAll(tvShows)
                adapter.notifyDataSetChanged()
                binding.watchlistRecyclerview.visibility = if (watchlist.isEmpty()) View.GONE else View.VISIBLE
            }, {
                binding.isLoading = false
            })
    }

    override fun onResume() {
        super.onResume()
        if (TempDataHolder.isWatchlistUpdated) {
            loadWatchlist()
            TempDataHolder.isWatchlistUpdated = false
        }
    }

    override fun onTVShowClicked(tvShow: TVShow) {
        val intent = Intent(this, TVShowDetailsActivity::class.java)
        intent.putExtra("tvShow", tvShow)
        startActivity(intent)
    }

    override fun removeTVShowFromWatchlist(tvShow: TVShow, position: Int) {
        val disposable = viewModel.removeTVShowFromWatchlist(tvShow)
            .subscribeOn(Schedulers.computation())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe {
                adapter.removeTVShow(position)
                if (watchlist.isEmpty()) {
                    binding.watchlistRecyclerview.visibility = View.GONE
                }
            }
        disposables.add(disposable)
    }

    override fun onDestroy() {
        super.onDestroy()
        watchlistDisposable?.dispose()
        disposables.clear()
    }
}
