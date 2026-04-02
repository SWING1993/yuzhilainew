package com.sharker.base

import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.common.anko.dp
import com.common.anko.gone
import com.common.anko.visible
import com.sharker.R
import com.sharker.ui.NowPlayingFragment
import org.koin.android.ext.android.get
import kotlin.math.absoluteValue

/**
 * @description:
 * @author:  79120
 * @date :   2022/7/1 15:49
 */
abstract class AudioBarActivity : AppCompatActivity() {

    fun showAudioFragment() {
        var tagFragment = supportFragmentManager.findFragmentByTag(NowPlayingFragment.TAG)
                as? NowPlayingFragment
        if (tagFragment == null) {
            tagFragment = get()
        }
        if (!tagFragment.isAdded) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.playing, tagFragment, NowPlayingFragment.TAG)
                .commit()
        } else {
            supportFragmentManager.beginTransaction()
                .show(tagFragment)
                .commit()
        }
    }

    fun hideAudioFragment() {
        val tagFragment = supportFragmentManager.findFragmentByTag(NowPlayingFragment.TAG)
                as? NowPlayingFragment
        if (tagFragment != null && tagFragment.isAdded) {
            supportFragmentManager.beginTransaction()
                .hide(tagFragment)
                .commit()
        }
    }

    fun setScrollEvent(target: View, scrolledSpace: Int) {
        if (scrolledSpace.absoluteValue < 4.dp) return
        if (scrolledSpace > 0) {
            if (target.visibility != gone) {
                target.visibility = gone
                val anim = AnimationUtils.loadAnimation(this, R.anim.dialog_push_out_bottom)
                anim.duration=300
                target.startAnimation(anim)
            }
        } else {
            if (target.visibility != visible) {
                target.visibility = visible
                val anim = AnimationUtils.loadAnimation(this, R.anim.dialog_push_in_bottom)
                anim.duration=300
                target.startAnimation(anim)
            }
        }
    }
}