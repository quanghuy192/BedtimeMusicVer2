package com.hn.huy.bedtimemusicver2.view.fragment;

import android.os.Bundle;
import android.content.Intent;
import android.os.Build;
import android.view.ContextMenu;
import android.view.MenuInflater;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.hn.huy.bedtimemusicver2.model.entity.Music;
import com.hn.huy.bedtimemusicver2.model.business.MusicAccessDatabase;
import com.hn.huy.bedtimemusicver2.service.PlayerService;
import java.util.ArrayList;
import java.util.HashMap;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.content.pm.PackageManager;

import com.hn.huy.bedtimemusicver2.R;

/**
 * Created by Huy on 12/13/2016.
 */

public class MusicListFragment extends BaseFragment {
    private ActivityResultLauncher<String> permissionLauncher;
    private ArrayAdapter<Music> musicAdapter;

    /**
     * The fragment argument representing the section number for this
     * fragment.
     */
    private static final String ARG_SECTION_NUMBER = "section_number";

    public MusicListFragment() {
    }

    /**
     * Returns a new instance of this fragment for the given section
     * number.
     */
    public BaseFragment newInstance(int sectionNumber) {
        MusicListFragment fragment = new MusicListFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_SECTION_NUMBER, sectionNumber);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        permissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            if (granted) {
                AllListTab.songs = new com.hn.huy.bedtimemusicver2.model.business.LoadDataFromSdCard().getList(requireContext());
                if (musicAdapter != null) {
                    ArrayList<Music> refreshed = new ArrayList<>();
                    for (HashMap<String, String> row : AllListTab.songs) { Music m = new Music(); m.setSongTitle(row.get("songTitle")); m.setSongArtist(row.get("songArtist")); m.setSongPath(row.get("songPath")); refreshed.add(m); }
                    musicAdapter.clear(); musicAdapter.addAll(refreshed);
                }
            }
        });
        View root = inflater.inflate(R.layout.music_list_fragment, container, false);
        ListView list = root.findViewById(R.id.listview);
        ArrayList<Music> tracks = new ArrayList<>();
        for (HashMap<String, String> row : AllListTab.songs) {
            Music track = new Music(); track.setSongTitle(row.get("songTitle"));
            track.setSongArtist(row.get("songArtist")); track.setSongPath(row.get("songPath")); tracks.add(track);
        }
        musicAdapter = new ArrayAdapter<Music>(requireContext(), R.layout.item, tracks) {
            @Override public View getView(int position, View convertView, ViewGroup parent) {
                View row = convertView == null ? inflater.inflate(R.layout.item, parent, false) : convertView;
                Music music = getItem(position);
                ((TextView) row.findViewById(R.id.songTitle)).setText(music.getSongTitle());
                ((TextView) row.findViewById(R.id.songArtist)).setText(music.getSongArtist());
                return row;
            }
        };
        list.setAdapter(musicAdapter);
        list.setOnItemClickListener((parent, row, position, id) -> {
            Intent intent = new Intent(requireContext(), PlayerService.class);
            intent.putExtra("playlist", AllListTab.songs); intent.putExtra("songIndex", position);
            intent.putExtra("Key", 1);
            PlayerService.setPlaylist(AllListTab.songs, position);
            if (Build.VERSION.SDK_INT >= 26) androidx.core.content.ContextCompat.startForegroundService(requireContext(), intent);
            else requireContext().startService(intent);
        });
        registerForContextMenu(list);
        String audioPermission = Build.VERSION.SDK_INT >= 33 ? Manifest.permission.READ_MEDIA_AUDIO : Manifest.permission.READ_EXTERNAL_STORAGE;
        if (ContextCompat.checkSelfPermission(requireContext(), audioPermission) != PackageManager.PERMISSION_GRANTED) permissionLauncher.launch(audioPermission);
        return root;
    }

    @Override public void onResume() {
        super.onResume();
        String audioPermission = Build.VERSION.SDK_INT >= 33 ? Manifest.permission.READ_MEDIA_AUDIO : Manifest.permission.READ_EXTERNAL_STORAGE;
        if (ContextCompat.checkSelfPermission(requireContext(), audioPermission) == PackageManager.PERMISSION_GRANTED) {
            AllListTab.songs = new com.hn.huy.bedtimemusicver2.model.business.LoadDataFromSdCard().getList(requireContext());
            ArrayList<Music> refreshed = new ArrayList<>();
            for (HashMap<String, String> row : AllListTab.songs) { Music m = new Music(); m.setSongTitle(row.get("songTitle")); m.setSongArtist(row.get("songArtist")); m.setSongPath(row.get("songPath")); refreshed.add(m); }
            if (musicAdapter != null) { musicAdapter.clear(); musicAdapter.addAll(refreshed); }
        }
    }

    @Override public void onCreateContextMenu(ContextMenu menu, View view, ContextMenu.ContextMenuInfo info) {
        new MenuInflater(requireContext()).inflate(R.menu.context, menu);
    }
    @Override public boolean onContextItemSelected(android.view.MenuItem item) {
        if (item.getItemId() != R.id.add) return super.onContextItemSelected(item);
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        ListView list = getView().findViewById(R.id.listview);
        Music track = (Music) list.getAdapter().getItem(info.position);
        MusicAccessDatabase db = new MusicAccessDatabase(requireContext()); db.openToWrite(); db.add(track); db.close();
        Toast.makeText(requireContext(), "Added to favorites", Toast.LENGTH_SHORT).show();
        return true;
    }
}
