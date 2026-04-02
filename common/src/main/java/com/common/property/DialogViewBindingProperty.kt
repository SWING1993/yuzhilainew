package com.common.property

import androidx.fragment.app.DialogFragment
import androidx.lifecycle.LifecycleOwner
import androidx.viewbinding.ViewBinding

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/22 13:34
 */
class DialogViewBindingProperty<in F : DialogFragment, out VB : ViewBinding>(
    bind: (F) -> VB,
) : FragmentViewBindingProperty<F, VB>(bind) {

    override fun getLifecycleOwner(thisRef: F): LifecycleOwner {
        return if (thisRef.showsDialog) {
            thisRef
        } else {
            try {
                thisRef.viewLifecycleOwner
            } catch (ignored: IllegalStateException) {
                error("Fragment doesn't have view associated with it or the view has been destroyed")
            }
        }
    }
}