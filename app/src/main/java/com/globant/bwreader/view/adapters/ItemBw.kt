package com.globant.bwreader.view.adapters

interface ItemBw {

    enum class ItemType { HEADER, BODY }

    val id: String
    val type: ItemType
}