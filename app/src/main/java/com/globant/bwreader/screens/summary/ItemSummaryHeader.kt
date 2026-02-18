package com.globant.bwreader.screens.summary

import com.globant.bwreader.view.adapters.ItemBw
import com.globant.bwreader.view.adapters.ItemBw.ItemType
import com.globant.bwreader.view.adapters.ItemBw.ItemType.HEADER

class ItemSummaryHeader(val title: String) : ItemBw {

    override val id: String
        get() = title

    override val type: ItemType
        get() = HEADER

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ItemSummaryHeader) return false

        if (title != other.title) return false
        if (type != other.type) return false

        return true
    }

    override fun hashCode(): Int {
        var result = title.hashCode()
        result = 31 * result + type.hashCode()
        return result
    }
}