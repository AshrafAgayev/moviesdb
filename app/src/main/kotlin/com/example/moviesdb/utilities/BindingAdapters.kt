package com.example.moviesdb.utilities

import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.squareup.picasso.Callback
import com.squareup.picasso.Picasso

object BindingAdapters {
    @JvmStatic
    @BindingAdapter("android:imageURL")
    fun setImageUrl(imageView: ImageView, url: String?) {
        if (url.isNullOrEmpty()) {
            return
        }
        try {
            imageView.alpha = 0f
            Picasso.get()
                .load(url)
                .noFade()
                .into(imageView, object : Callback {
                    override fun onSuccess() {
                        imageView.animate().setDuration(300).alpha(1f).start()
                    }

                    override fun onError(e: Exception) = Unit
                })
        } catch (_: Exception) {
        }
    }
}
