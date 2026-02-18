package com.globant.bwreader.mvvm

import androidx.lifecycle.ViewModel


abstract class BaseViewModel : ViewModel() {

    /**
     * Perform set up tasks, such as adding listeners, data population, etc.
     */
    fun setUp() {}

    /**
     * Perform tear down tasks, such as removing listeners, etc.
     */
    fun tearDown() {}
}