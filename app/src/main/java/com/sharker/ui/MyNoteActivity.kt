package com.sharker.ui

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.transition.*
import com.sharker.R
import com.sharker.bean.NoteByAlbum
import com.sharker.databinding.ActivityMyNoteBinding
import com.sharker.util.immersive
import com.sharker.viewmodel.MyNoteViewModel
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel


class MyNoteActivity : AppCompatActivity(), MyNoteFragment.OnInteractListener {
    private val binding by lazy { ActivityMyNoteBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<MyNoteViewModel>()

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.toolBar.setNavigationOnClickListener { onBackPressed() }
        viewModel.noteClear.observe(this) {
            onBackPressed()
        }
    }

    override fun onInteract(view: View, data: NoteByAlbum) {
        viewModel.onClickItem(data)

        val listFragment = supportFragmentManager.findFragmentByTag("noteList")
        val detailFragment = supportFragmentManager.findFragmentByTag("detail")
            ?: get<MyNoteDetailFragment>()
        val transaction = supportFragmentManager.beginTransaction()
        if (listFragment != null) {
            transaction.hide(listFragment)
        }
        if (!detailFragment.isAdded) {
            transaction.add(R.id.fragment_container, detailFragment, "detail")
        }

        transaction
            .addSharedElement(view, view.transitionName)
            .setReorderingAllowed(true)
            .show(detailFragment)
            .addToBackStack(null)
            .commit()
    }
}