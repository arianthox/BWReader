package com.globant.bwreader.screens.summary

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.globant.bwreader.R
import com.globant.bwreader.databinding.FragmentSummaryBinding

class SummaryFragment : Fragment() {

    private lateinit var viewModel: SummaryViewModel
    private lateinit var binding: FragmentSummaryBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_summary,
            container,
            false
        )
        viewModel = ViewModelProvider(this).get(SummaryViewModel::class.java)
        binding.viewModel = viewModel
        binding.lifecycleOwner = this

        initViews()

        return binding.root
    }

    private fun initViews() {
        val adapter = SummaryAdapter()
        binding.rvSummaryWaves.adapter = adapter
        viewModel.itemList.observe(requireActivity(), Observer {
            adapter.submitList(it)
        })
        viewModel.loadData()
    }
}
