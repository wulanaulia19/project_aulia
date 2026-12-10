package com.example.war_kitkat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.war_kitkat.databinding.FragmentPanenBinding
import com.google.android.material.tabs.TabLayoutMediator

class PanenFragment : Fragment() {

    private var _binding: FragmentPanenBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPanenBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.viewPagerPanen.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = 3
            override fun createFragment(position: Int): Fragment = when (position) {
                0 -> TabTimbanganFragment()
                1 -> TabRiwayatFragment()
                else -> TabKasbonFragment()
            }
        }

        TabLayoutMediator(binding.tabLayoutPanen, binding.viewPagerPanen) { tab, position ->
            tab.text = when (position) {
                0 -> "Timbangan"
                1 -> "Riwayat Panen"
                else -> "Kasbon"
            }
        }.attach()

        if (initialTab > 0) {
            binding.viewPagerPanen.setCurrentItem(initialTab, false)
            initialTab = 0
        }
    }

    companion object {
        var initialTab = 0
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}