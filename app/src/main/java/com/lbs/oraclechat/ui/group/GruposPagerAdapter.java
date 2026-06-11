package com.lbs.oraclechat.ui.group;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class GruposPagerAdapter extends FragmentStateAdapter {

    private final MeusGruposFragment meusGruposFragment;
    private final ConvitesGruposFragment convitesGruposFragment;

    public GruposPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
        this.meusGruposFragment = new MeusGruposFragment();
        this.convitesGruposFragment = new ConvitesGruposFragment();
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) {
            return meusGruposFragment;
        }
        return convitesGruposFragment;
    }

    @Override
    public int getItemCount() {
        return 2;
    }

    public MeusGruposFragment getMeusGruposFragment() {
        return meusGruposFragment;
    }

    public ConvitesGruposFragment getConvitesGruposFragment() {
        return convitesGruposFragment;
    }
}
