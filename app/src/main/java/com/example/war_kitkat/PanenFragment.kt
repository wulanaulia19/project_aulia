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

        // Pasang ViewPager2 dengan 2 Tab (Simulasi Timbangan & Riwayat Panen)
        binding.viewPagerPanen.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = 2
            override fun createFragment(position: Int): Fragment {
                return if (position == 0) TabTimbanganFragment() else TabRiwayatFragment()
            }
        }

        TabLayoutMediator(binding.tabLayoutPanen, binding.viewPagerPanen) { tab, position ->
            if (position == 0) {
                tab.text = "Hitung Timbangan"
            } else {
                tab.text = "Riwayat & Kasbon"
                val badge = tab.getOrCreateBadge()
                badge.isVisible = true
                badge.number = 3
            }
        }.attach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}