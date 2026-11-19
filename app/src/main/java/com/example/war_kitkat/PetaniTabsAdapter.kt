package com.example.war_kitkat

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class PetaniTabsAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TabTimbanganFragment()
            1 -> TabRiwayatFragment()
            else -> throw IllegalStateException("Posisi tab tidak valid")
        }
    }
}