package com.common.property

import android.view.View
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/22 13:02
 */
object Property {
    @Suppress("UNCHECKED_CAST")
    inline fun <F : Fragment, V : ViewBinding> Fragment.viewBinding(
        crossinline viewBinder: (View) -> V,
        crossinline viewProvider: (F) -> View = Fragment::requireView
    ): FragmentViewBindingProperty<F, V> = when (this) {
        is DialogFragment -> DialogViewBindingProperty { fragment: F ->
            viewBinder(viewProvider(fragment))
        } as FragmentViewBindingProperty<F, V>
        else -> FragmentViewBindingProperty { fragment: F ->
            viewBinder(viewProvider(fragment))
        }
    }
}