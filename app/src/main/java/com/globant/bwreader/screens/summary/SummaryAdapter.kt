package com.globant.bwreader.screens.summary

import android.view.LayoutInflater
import android.view.ViewGroup
import com.globant.bwreader.databinding.ItemSummaryBodyBinding
import com.globant.bwreader.databinding.ItemSummaryHeaderBinding
import com.globant.bwreader.view.adapters.ItemBw
import com.globant.bwreader.view.adapters.ItemBw.ItemType.HEADER
import com.globant.bwreader.view.adapters.ItemListAdapter
import com.globant.bwreader.view.adapters.ItemViewHolder

class SummaryAdapter : ItemListAdapter<ItemBw>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder<*, ItemBw> {
        return if (viewType == HEADER.ordinal) {
            ItemSummaryHeaderViewHolder(parent)
        } else {
            ItemSummaryBodyViewHolder(parent)
        }
    }

    class ItemSummaryHeaderViewHolder(parent: ViewGroup) :
        ItemViewHolder<ItemSummaryHeaderBinding, ItemBw>(getBinding(parent)) {

        companion object {
            fun getBinding(parent: ViewGroup): ItemSummaryHeaderBinding =
                ItemSummaryHeaderBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
        }

        override fun initBinding(item: ItemBw) {
            binding?.item = item as ItemSummaryHeader
        }
    }

    class ItemSummaryBodyViewHolder(parent: ViewGroup) :
        ItemViewHolder<ItemSummaryBodyBinding, ItemBw>(getBinding(parent)) {

        companion object {
            fun getBinding(parent: ViewGroup): ItemSummaryBodyBinding =
                ItemSummaryBodyBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
        }

        override fun initBinding(item: ItemBw) {
            binding?.item = item as ItemSummaryBody
        }
    }
}