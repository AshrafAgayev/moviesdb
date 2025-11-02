package com.example.moviesdb.activities

import android.content.Intent
import android.content.res.Resources
import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.text.HtmlCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.widget.ViewPager2
import com.example.moviesdb.R
import com.example.moviesdb.adapters.EpisodesAdapter
import com.example.moviesdb.adapters.ImageSliderAdapter
import com.example.moviesdb.databinding.ActivityTvshowDetailsBinding
import com.example.moviesdb.databinding.LayoutEpisodesBottomSheetBinding
import com.example.moviesdb.models.Episode
import com.example.moviesdb.models.TVShow
import com.example.moviesdb.utilities.TempDataHolder
import com.example.moviesdb.viewmodels.TVShowDetailsViewModel
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import java.util.Locale

class TVShowDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTvshowDetailsBinding
    private lateinit var viewModel: TVShowDetailsViewModel
    private var episodesBottomSheetDialog: BottomSheetDialog? = null
    private var episodesBinding: LayoutEpisodesBottomSheetBinding? = null
    private lateinit var tvShow: TVShow
    private var isTvShowInWatchlist = false
    private val disposables = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_tvshow_details)
        initialize()
    }

    private fun initialize() {
        viewModel = ViewModelProvider(this)[TVShowDetailsViewModel::class.java]
        binding.imageBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val tvShowExtra = intent.getSerializableExtra("tvShow")
        if (tvShowExtra is TVShow) {
            tvShow = tvShowExtra
        } else {
            finish()
            return
        }

        checkTVShowInWatchList()
        loadTVShowDetails()
    }

    private fun checkTVShowInWatchList() {
        val disposable = viewModel.getTVShowFromWatchlist(tvShow.id.toString())
            .subscribeOn(Schedulers.computation())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ _ ->
                isTvShowInWatchlist = true
                binding.imageWatchList.setImageResource(R.drawable.ic_added)
            }, { /* Ignore errors */ })
        disposables.add(disposable)
    }

    private fun loadTVShowDetails() = binding.apply {
        isLoading = true
        viewModel.getTVShowDetails(tvShow.id.toString()).observe() { response ->
            isLoading = false
            val details = response?.tvShow ?: return@observe

            details.pictures?.takeIf { it.isNotEmpty() }?.let { loadImages(it) }
            setTvShowImageURL(details.imagePath)
            imageTvShow.visibility = View.VISIBLE

            val formattedDescription = HtmlCompat.fromHtml(
                details.description.orEmpty(),
                HtmlCompat.FROM_HTML_MODE_LEGACY
            ).toString()
            setDescription(formattedDescription)

            textDescription.visibility = View.VISIBLE
            textReadMore.visibility = View.VISIBLE
            textReadMore.text = getString(R.string.read_more)
            textDescription.maxLines = 4
            textDescription.ellipsize = TextUtils.TruncateAt.END
            textReadMore.setOnClickListener {
                if (textReadMore.text.toString() == getString(R.string.read_more)) {
                    textDescription.maxLines = Int.MAX_VALUE
                    textDescription.ellipsize = null
                    textReadMore.text = getString(R.string.read_less)
                } else {
                    textDescription.maxLines = 4
                    textDescription.ellipsize = TextUtils.TruncateAt.END
                    textReadMore.text = getString(R.string.read_more)
                }
            }

            setGenre(details.genres?.firstOrNull() ?: "N/A")
            setRuntime("${details.runtime ?: "N/A"} Min ")

            viewDivider.visibility = View.VISIBLE
            viewDivider2.visibility = View.VISIBLE
            layoutMisc.visibility = View.VISIBLE

            buttonWebsite.apply {
                visibility = View.VISIBLE
                setOnClickListener {
                    details.url?.let { url ->
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                }
            }

            buttonEpisodes.apply {
                visibility = View.VISIBLE
                setOnClickListener { showEpisodes(details.episodes) }
            }

            imageWatchList.apply {
                visibility = View.VISIBLE
                setOnClickListener { toggleWatchlist() }
            }

            loadBasicTVShowDetails()
        }
    }

    private fun showEpisodes(episodes: List<Episode>?) {
        if (episodes.isNullOrEmpty()) {
            Snackbar.make(binding.detailsView, "Episodes not available", Snackbar.LENGTH_SHORT)
                .show()
            return
        }

        if (episodesBottomSheetDialog == null) {
            episodesBottomSheetDialog = BottomSheetDialog(this)
            episodesBinding = DataBindingUtil.inflate(
                LayoutInflater.from(this),
                R.layout.layout_episodes_bottom_sheet,
                findViewById(R.id.episodesContainer),
                false
            )
            episodesBottomSheetDialog?.setContentView(episodesBinding!!.root)
        }

        episodesBinding?.apply {
            episodeRecycler.adapter = EpisodesAdapter(episodes)
            textTitle.text = String.format(Locale.getDefault(), "Episodes / %s", tvShow.name)
            imageClose.setOnClickListener { episodesBottomSheetDialog?.dismiss() }
        }

        episodesBottomSheetDialog?.let { dialog ->
            val frameLayout =
                dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            frameLayout?.let {
                val behavior = BottomSheetBehavior.from(it)
                behavior.peekHeight = Resources.getSystem().displayMetrics.heightPixels
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
            }
            dialog.show()
        }
    }

    private fun toggleWatchlist() {
        val disposable = if (isTvShowInWatchlist) {
            viewModel.removeFromWatchlist(tvShow)
                .subscribeOn(Schedulers.computation())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnComplete {
                    isTvShowInWatchlist = false
                    TempDataHolder.isWatchlistUpdated = true
                    binding.imageWatchList.setImageResource(R.drawable.ic_watchlist)
                    Snackbar.make(
                        binding.detailsView,
                        "Removed from watchlist",
                        Snackbar.LENGTH_SHORT
                    ).show()
                }
        } else {
            viewModel.addToWatchlist(tvShow)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnComplete {
                    isTvShowInWatchlist = true
                    TempDataHolder.isWatchlistUpdated = true
                    binding.imageWatchList.setImageResource(R.drawable.ic_added)
                    Snackbar.make(binding.detailsView, "Added to watchlist", Snackbar.LENGTH_SHORT)
                        .show()
                }
        }.subscribe({ }, { })

        disposables.add(disposable)
    }

    private fun loadImages(sliderImages: Array<String>) {
        binding.sliderViewPager.apply {
            offscreenPageLimit = 1
            adapter = ImageSliderAdapter(sliderImages)
            visibility = View.VISIBLE
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    setCurrentSliderIndicator(position)
                }
            })
        }

        binding.viewFadingEdge.visibility = View.VISIBLE
        binding.layoutSliderIndicators.visibility = View.VISIBLE
        setupSliderIndicators(sliderImages.size)
    }

    private fun setupSliderIndicators(count: Int) {
        binding.layoutSliderIndicators.removeAllViews()
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(8, 0, 8, 0)
        }

        repeat(count) {
            val indicator = ImageView(this).apply {
                layoutParams = params
                setImageDrawable(
                    ContextCompat.getDrawable(
                        applicationContext,
                        R.drawable.background_slicer_indicator_inactive
                    )
                )
            }
            binding.layoutSliderIndicators.addView(indicator)
        }
        setCurrentSliderIndicator(0)
    }

    private fun setCurrentSliderIndicator(position: Int) {
        for (i in 0 until binding.layoutSliderIndicators.childCount) {
            val imageView = binding.layoutSliderIndicators.getChildAt(i) as ImageView
            val drawableId = if (i == position) {
                R.drawable.background_slicer_indicator_active
            } else {
                R.drawable.background_slicer_indicator_inactive
            }
            imageView.setImageDrawable(ContextCompat.getDrawable(applicationContext, drawableId))
        }
    }

    private fun loadBasicTVShowDetails() {
        binding.setTvShowName(tvShow.name)
        binding.setStartDate(tvShow.startDate)
        binding.setNetworkCountry("${tvShow.network ?: ""} (${tvShow.country ?: ""})")
        binding.setStatus(tvShow.status)
        binding.tvShowName.visibility = View.VISIBLE
    }

    override fun onDestroy() {
        super.onDestroy()
        disposables.clear()
    }
}
