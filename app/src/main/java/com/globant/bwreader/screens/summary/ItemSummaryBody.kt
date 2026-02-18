package com.globant.bwreader.screens.summary

import com.globant.bwreader.view.adapters.ItemBw
import com.globant.bwreader.view.adapters.ItemBw.ItemType
import com.globant.bwreader.view.adapters.ItemBw.ItemType.BODY

class ItemSummaryBody(
    val idWave: String,
    val description: String,
    val unit: String,
    val value: String
) : ItemBw {

    override val id: String
        get() = idWave

    override val type: ItemType
        get() = BODY

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ItemSummaryBody) return false

        if (idWave != other.idWave) return false
        if (description != other.description) return false
        if (unit != other.unit) return false
        if (value != other.value) return false
        if (type != other.type) return false

        return true
    }

    override fun hashCode(): Int {
        var result = idWave.hashCode()
        result = 31 * result + description.hashCode()
        result = 31 * result + unit.hashCode()
        result = 31 * result + value.hashCode()
        result = 31 * result + type.hashCode()
        return result
    }


}