package com.example.turnwise;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class QueuePagerAdapter extends FragmentStateAdapter {

    public QueuePagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // position 0 = All, 1 = Open, 2 = Closed (same numbers as the DbHelper filters)
        return QueueListFragment.newInstance(position);
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}