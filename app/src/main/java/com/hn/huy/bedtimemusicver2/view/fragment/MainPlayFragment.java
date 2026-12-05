package com.hn.huy.bedtimemusicver2.view.fragment;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import com.hn.huy.bedtimemusicver2.service.PlayerService;

import com.hn.huy.bedtimemusicver2.R;


/**
 * Created by Huy on 12/13/2016.
 */

public class MainPlayFragment extends BaseFragment {

    /**
     * The fragment argument representing the section number for this
     * fragment.
     */
    private static final String ARG_SECTION_NUMBER = "section_number";

    public MainPlayFragment() {
    }

    /**
     * Returns a new instance of this fragment for the given section
     * number.
     */
    public BaseFragment newInstance(int sectionNumber) {
        MainPlayFragment fragment = new MainPlayFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_SECTION_NUMBER, sectionNumber);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.main_play_fragment, container, false);
        PlayerService.attachPlayerUi(rootView);
        rootView.findViewById(R.id.btn_play_imageview).setOnClickListener(v -> { PlayerService.togglePlayback(); PlayerService.attachPlayerUi(rootView); });
        rootView.findViewById(R.id.btn_next_imageview).setOnClickListener(v -> { PlayerService.skipNext(); PlayerService.attachPlayerUi(rootView); });
        rootView.findViewById(R.id.btn_previous_imageview).setOnClickListener(v -> { PlayerService.skipPrevious(); PlayerService.attachPlayerUi(rootView); });
        rootView.findViewById(R.id.btnRepeat).setOnClickListener(v -> { PlayerService.toggleRepeat(); v.setSelected(!v.isSelected()); });
        rootView.findViewById(R.id.btnShuffle).setOnClickListener(v -> { PlayerService.toggleShuffle(); v.setSelected(!v.isSelected()); });
        rootView.findViewById(R.id.btn_forward_imageview).setOnClickListener(v -> PlayerService.seekBy(5000));
        SeekBar seekBar = rootView.findViewById(R.id.progress);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar, int value, boolean fromUser) { }
            public void onStartTrackingTouch(SeekBar bar) { }
            public void onStopTrackingTouch(SeekBar bar) { PlayerService.seekToPercent(bar.getProgress()); }
        });
        return rootView;
    }

    @Override
    public void onDestroyView() {
        PlayerService.detachPlayerUi();
        super.onDestroyView();
    }
}
