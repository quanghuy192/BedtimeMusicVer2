package com.hn.huy.bedtimemusicver2.view.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Intent;
import android.os.Build;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.view.ContextMenu;
import android.view.MenuInflater;
import com.hn.huy.bedtimemusicver2.model.entity.Music;
import com.hn.huy.bedtimemusicver2.model.business.MusicAccessDatabase;
import com.hn.huy.bedtimemusicver2.service.PlayerService;
import java.util.ArrayList;
import java.util.HashMap;

import com.hn.huy.bedtimemusicver2.R;
import com.hn.huy.bedtimemusicver2.view.activity.FavoriteTab;

/**
 * Created by Huy on 12/13/2016.
 */

public class MusicFavoriteFragment extends BaseFragment {

    /**
     * The fragment argument representing the section number for this
     * fragment.
     */
    private static final String ARG_SECTION_NUMBER = "section_number";

    public MusicFavoriteFragment() {
    }

    /**
     * Returns a new instance of this fragment for the given section
     * number.
     */
    public BaseFragment newInstance(int sectionNumber) {
        MusicFavoriteFragment fragment = new MusicFavoriteFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_SECTION_NUMBER, sectionNumber);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.music_favorite_fragment, container, false);
        MusicAccessDatabase db = new MusicAccessDatabase(requireContext()); db.openToRead();
        ArrayList<HashMap<String, String>> rows = db.getList(); db.close();
        if (rows == null) rows = new ArrayList<>();
        ArrayList<Music> tracks = new ArrayList<>();
        for (HashMap<String, String> row : rows) {
            Music track = new Music(); track.setSongTitle(row.get("songTitle")); track.setSongArtist(row.get("songArtist"));
            track.setSongPath(row.get("songPath")); track.setId(Long.parseLong(row.get("songId"))); tracks.add(track);
        }
        ListView list = root.findViewById(R.id.listview);
        ArrayAdapter<Music> adapter = new ArrayAdapter<Music>(requireContext(), R.layout.favorite_item, tracks) {
            @Override public View getView(int position, View convertView, ViewGroup parent) {
                View row = convertView == null ? inflater.inflate(R.layout.favorite_item, parent, false) : convertView;
                Music music = getItem(position);
                ((TextView) row.findViewById(R.id.songTitle)).setText(music.getSongTitle());
                ((TextView) row.findViewById(R.id.songArtist)).setText(music.getSongArtist()); return row;
            }
        };
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, row, position, id) -> {
            ArrayList<HashMap<String, String>> playlist = new ArrayList<>();
            for (Music track : tracks) { HashMap<String, String> map = new HashMap<>(); map.put("songTitle", track.getSongTitle()); map.put("songArtist", track.getSongArtist()); map.put("songPath", track.getSongPath()); playlist.add(map); }
            Intent intent = new Intent(requireContext(), PlayerService.class); intent.putExtra("playlist", playlist); intent.putExtra("songIndex", position);
            PlayerService.setPlaylist(playlist, position);
            if (Build.VERSION.SDK_INT >= 26) androidx.core.content.ContextCompat.startForegroundService(requireContext(), intent); else requireContext().startService(intent);
        });
        registerForContextMenu(list);
        return root;
    }

    @Override public void onCreateContextMenu(ContextMenu menu, View view, ContextMenu.ContextMenuInfo info) { new MenuInflater(requireContext()).inflate(R.menu.favorite_context, menu); }
    @Override public boolean onContextItemSelected(android.view.MenuItem item) {
        if (item.getItemId() != R.id.remove) return super.onContextItemSelected(item);
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        ListView list = getView().findViewById(R.id.listview); Music track = (Music) list.getAdapter().getItem(info.position);
        MusicAccessDatabase db = new MusicAccessDatabase(requireContext()); db.openToWrite(); db.remove(track); db.close();
        ((ArrayAdapter<?>) list.getAdapter()).remove(track); Toast.makeText(requireContext(), "Removed from favorites", Toast.LENGTH_SHORT).show(); return true;
    }
}
