package com.globant.bwreader.screens.summary

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.globant.bwreader.view.adapters.ItemBw

class SummaryViewModel : ViewModel() {

    private var _itemList = MutableLiveData(listOf<ItemBw>())
    val itemList: LiveData<List<ItemBw>> get() = _itemList

    fun loadData() {
        _itemList.value = listOf(
            ItemSummaryHeader("Summary"),
            ItemSummaryBody("id1", "Attention", "seconds", "60"),
            ItemSummaryBody("id2", "Meditation", "seconds", "35"),
            ItemSummaryHeader("Indicator"),
            ItemSummaryBody("id4", "Attention", "4 dB", "46"),
            ItemSummaryBody("id5", "Meditation", "4 dB", "18"),
            ItemSummaryBody("id3", "Eye Blink", "seconds", "5"),
            ItemSummaryHeader("Waves"),
            ItemSummaryBody("id6", "Low Alpha", "4 dB", "91"),
            ItemSummaryBody("id8", "High Alpha", "4 dB", "91"),
            ItemSummaryBody("id7", "Low Beta", "4 dB", "91"),
            ItemSummaryBody("id9", "High Beta", "4 dB", "91"),
            ItemSummaryBody("id10", "Low Gamma", "4 dB", "91"),
            ItemSummaryBody("id11", "High Gamma", "4 dB", "91"),
            ItemSummaryBody("id12", "Delta", "4 dB", "91"),
            ItemSummaryBody("id12", "Theta", "4 dB", "91")
        )
    }
}