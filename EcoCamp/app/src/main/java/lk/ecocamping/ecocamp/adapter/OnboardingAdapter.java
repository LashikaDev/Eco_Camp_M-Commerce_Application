package lk.ecocamping.ecocamp.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import lk.ecocamping.ecocamp.fragments.CampFirstFragment;
import lk.ecocamping.ecocamp.fragments.CampGearFragment;
import lk.ecocamping.ecocamp.fragments.CampSiteFragment;

public class OnboardingAdapter extends FragmentStateAdapter {
    public OnboardingAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 1:
                return new CampGearFragment();
            case 2:
                return new CampSiteFragment();
            case 0:
            default:
                return new CampFirstFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
