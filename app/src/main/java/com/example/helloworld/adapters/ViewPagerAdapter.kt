package com.example.helloworld.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.helloworld.fragments.MonthFragment
import com.example.helloworld.fragments.WeekFragment
import com.example.helloworld.fragments.DayFragment

class ViewPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {
    override fun getItemCount(): Int = 3
    override fun createFragment(position: Int): Fragment = when (position) {
        0 -> MonthFragment()
        1 -> WeekFragment()
        else -> DayFragment()
    }
}