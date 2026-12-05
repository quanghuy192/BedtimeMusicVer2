package com.hn.huy.bedtimemusicver2.service;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.app.NotificationChannel;
import android.app.PendingIntent;
import android.view.View;
import android.net.Uri;
import android.os.Build;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnCompletionListener;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;
import android.widget.Toast;

import com.hn.huy.bedtimemusicver2.R;
import com.hn.huy.bedtimemusicver2.Utilities.Utilities;
import com.hn.huy.bedtimemusicver2.view.activity.MainActivity;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;
import androidx.core.content.ContextCompat;
import android.content.pm.ServiceInfo;

public class PlayerService extends Service implements OnClickListener,
        OnCompletionListener, OnSeekBarChangeListener {

    private ArrayList<HashMap<String, String>> songsListingSD = new ArrayList<HashMap<String, String>>();
    private int seekForwardTime = 5000;
    private int seekBackwardTime = 5000;
    private boolean mRepeat = false;
    private boolean mShuffle = false;

    public static SeekBar progress;
    public static Handler progressBarHandler = new Handler(android.os.Looper.getMainLooper());
    public static ImageView play, next, privious, reload, shuffle, btnForward,
            btnBackward;
    public static TextView textSong, mTextTime;
    public static int currentSongIndex = -1;
    public static ArrayList<HashMap<String, String>> songsListFavorite = new ArrayList<HashMap<String, String>>();
    public static MediaPlayer mediaPlayer;
    public static TextView songCurrentDurationLabel;
    public static TextView songTotalDurationLabel;
    public static int key = 1;
    private static ArrayList<HashMap<String, String>> currentPlaylist = new ArrayList<>();

    public static void setPlaylist(ArrayList<HashMap<String, String>> playlist, int index) {
        currentPlaylist = new ArrayList<>(playlist);
        currentSongIndex = index;
    }

    public static void attachPlayerUi(View root) {
        textSong = root.findViewById(R.id.textSong);
        mTextTime = root.findViewById(R.id.current_time_txt);
        progress = root.findViewById(R.id.progress);
        play = root.findViewById(R.id.btn_play_imageview);
        next = root.findViewById(R.id.btn_next_imageview);
        privious = root.findViewById(R.id.btn_previous_imageview);
        reload = root.findViewById(R.id.btnRepeat);
        shuffle = root.findViewById(R.id.btnShuffle);
        btnForward = root.findViewById(R.id.btn_forward_imageview);
        btnBackward = root.findViewById(R.id.btn_backward_imageview);
        songCurrentDurationLabel = root.findViewById(R.id.current_time_txt);
        songTotalDurationLabel = root.findViewById(R.id.total_time_txt);
        if (mediaPlayer != null && textSong != null && play != null && progress != null && currentSongIndex >= 0 && currentSongIndex < currentPlaylist.size()) {
            textSong.setText(currentPlaylist.get(currentSongIndex).get("songTitle"));
            play.setImageResource(mediaPlayer.isPlaying() ? R.mipmap.outline_pause_64 : R.mipmap.outline_play_64);
        }
        if (instance != null) {
            play.setOnClickListener(instance); next.setOnClickListener(instance);
            privious.setOnClickListener(instance); reload.setOnClickListener(instance);
            shuffle.setOnClickListener(instance); btnForward.setOnClickListener(instance);
            progress.setOnSeekBarChangeListener(instance);
        }
    }

    public static void detachPlayerUi() {
        progressBarHandler.removeCallbacks(mUpdateTimeTask);
        progress = null; play = null; next = null; privious = null; reload = null;
        shuffle = null; btnForward = null; btnBackward = null; textSong = null;
        songCurrentDurationLabel = null; songTotalDurationLabel = null; mTextTime = null;
    }
    public static void togglePlayback() {
        if (mediaPlayer == null) return;
        if (mediaPlayer.isPlaying()) mediaPlayer.pause(); else mediaPlayer.start();
        if (play != null) play.setImageResource(mediaPlayer.isPlaying() ? R.mipmap.outline_pause_64 : R.mipmap.outline_play_64);
        if (mediaPlayer.isPlaying() && instance != null) instance.updateProgressBar();
    }
    public static void skipNext() { skipTo(currentSongIndex + 1); }
    public static void skipPrevious() { skipTo(currentSongIndex - 1); }
    private static void skipTo(int index) {
        if (instance == null || currentPlaylist.isEmpty()) return;
        if (mShuffle) index = new Random().nextInt(currentPlaylist.size());
        else if (index < 0) index = currentPlaylist.size() - 1;
        else if (index >= currentPlaylist.size()) index = 0;
        currentSongIndex = index;
        instance.songsListingSD = currentPlaylist;
        instance.playSong(index);
    }
    public static void toggleRepeat() { mRepeat = !mRepeat; if (mRepeat) mShuffle = false; }
    public static void toggleShuffle() { mShuffle = !mShuffle; if (mShuffle) mRepeat = false; }
    public static void seekBy(int milliseconds) {
        if (mediaPlayer != null) mediaPlayer.seekTo(Math.max(0, Math.min(mediaPlayer.getDuration(), mediaPlayer.getCurrentPosition() + milliseconds)));
    }
    public static void seekToPercent(int percent) {
        if (mediaPlayer != null) mediaPlayer.seekTo((int) (mediaPlayer.getDuration() * (percent / 100f)));
    }
    private static PlayerService instance;

    @Override
    public void onCreate() {
        // TODO Auto-generated method stub
        super.onCreate();
        mediaPlayer = new MediaPlayer();
        instance = this;

        /**
         *
         * Dang ki phuong thuc khi 1 bai nhac da chay xong De chuyen sang bai
         * khac
         *
         * */

        mediaPlayer.setOnCompletionListener(this);
        mediaPlayer.reset();
        mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
    }

    // TODO Auto-generated constructor stub

    /**
     * Phuong thuc chay dau tien khi goi toi service
     */

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // TODO Auto-generated method stub

        /**
         *
         * Khoi tao giao diennguoi dung
         *
         * */

        if (intent != null && intent.hasExtra("songIndex")) currentSongIndex = intent.getIntExtra("songIndex", 0);
        boolean playlistUpdated = intent != null && intent.hasExtra("playlist");
        if (playlistUpdated) {
            if (Build.VERSION.SDK_INT >= 33) currentPlaylist = (ArrayList<HashMap<String, String>>) intent.getSerializableExtra("playlist", ArrayList.class);
            else currentPlaylist = (ArrayList<HashMap<String, String>>) intent.getSerializableExtra("playlist");
        }
        key = intent == null ? 1 : intent.getIntExtra("Key", 1);
        if (currentPlaylist == null || currentPlaylist.isEmpty()) currentPlaylist = new ArrayList<>();
        songsListingSD = currentPlaylist;
        if (currentPlaylist.isEmpty() || currentSongIndex < 0 || currentSongIndex >= currentPlaylist.size()) {
            stopSelf(); return START_NOT_STICKY;
        }
        initNotification(currentSongIndex);
        if (mediaPlayer == null) { mediaPlayer = new MediaPlayer(); mediaPlayer.setOnCompletionListener(this); }
        if (playlistUpdated || mediaPlayer == null || !mediaPlayer.isPlaying()) playSong(currentSongIndex);
        return START_NOT_STICKY;
        /* legacy implementation retained below */
        /*
        initUI();
        int songIndex;

        /**
         *
         * Neu gia tri intent nhan ve khac null Lay gia tri vij tri bai hat duoc
         * nguoi dung click de chay nhac
         *
         * */

        if (intent == null) {

            /**
             *
             * Gan mac dinh neu intent = null
             *
             * */

            songIndex = 0;
        } else {
            songIndex = intent.getIntExtra("songIndex", 0);
        }

        /**
         *
         * Key la de kiem tra service duoc goi tu list hay favorite Neu key bang
         * 1 thi dc goi tu list Neu key = 0 thi dc goi tu favorite
         *
         * */

        key = intent.getIntExtra("Key", 1);
        // Playlist is passed explicitly by the caller, so it remains stable across UI pages.

        /**
         *
         * Chay bai nhac hien tai neu song index khac currentSongindex , sau khi
         * gan
         *
         * */

        if (songIndex != currentSongIndex) {
            currentSongIndex = songIndex;
            playSong(currentSongIndex);

        } else if (currentSongIndex != -1) {
            textSong.setText(songsListingSD.get(songIndex).get("songTitle"));
            playSong(currentSongIndex);
            if (mediaPlayer.isPlaying()) {
                play.setImageResource(R.mipmap.outline_pause_64);
            } else {
                play.setImageResource(R.mipmap.outline_play_64);
            }

        }
        initNotification(songIndex);
        /**
         *
         * Se khong chay lai , khi service bi dung bat thuong
         *
         * */

        return START_NOT_STICKY;
        */
    }

    private void setCurrentListSong(int keyId) {
        if (keyId == 1) {
        //    songsListingSD = MainActivity.songsList;
        } else {
            songsListingSD = songsListFavorite;
        }
    }

    private void playSong(int songIndex) {
        try {
            if (mediaPlayer == null) mediaPlayer = new MediaPlayer();
            mediaPlayer.reset();
            mediaPlayer.setDataSource(this, Uri.parse(songsListingSD.get(songIndex).get("songPath")));
            mediaPlayer.prepare();
            mediaPlayer.start();
            if (play != null) play.setImageResource(R.mipmap.outline_pause_64);
            if (textSong != null) textSong.setText(songsListingSD.get(songIndex).get("songTitle"));
            if (progress != null) { progress.setProgress(0); progress.setMax(100); }
            updateProgressBar();

        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (IllegalStateException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SecurityException e) { e.printStackTrace(); }
    }

    private void updateProgressBar() {
        // TODO Auto-generated method stub

        if (progress != null) progressBarHandler.postDelayed(mUpdateTimeTask, 100);

    }

    private void initUI() {
        /*
        try {
			MusicAccessDatabase readList = new MusicAccessDatabase(this);
			readList.openToRead();

			songsListFavorite = readList.getList();
			readList.close();

			textSong = MainActivity.text;
			mTextTime = MainActivity.mSetTime;

			songCurrentDurationLabel = MainActivity.songCurrentDurationLabel;

			songTotalDurationLabel = MainActivity.songTotalDurationLabel;
			progress = MainActivity.progress;
			reload = MainActivity.reload;
			shuffle = MainActivity.shuffle;
			play = MainActivity.play;
			next = MainActivity.next;
			privious = MainActivity.privious;
			btnForward = MainActivity.btnForward;
			btnBackward = MainActivity.btnBackward;

			mTextTime.setOnClickListener(this);
			reload.setOnClickListener(this);
			shuffle.setOnClickListener(this);
			play.setOnClickListener(this);
			next.setOnClickListener(this);
			privious.setOnClickListener(this);
			btnForward.setOnClickListener(this);
			btnBackward.setOnClickListener(this);

			progress.setOnSeekBarChangeListener(this);
		} catch (Exception e) {
			e.printStackTrace();
			Log.e("TAG", e.toString());
		}
*/
    }

    /**
     * Chay bai tiep theo
     */

    @Override
    public void onCompletion(MediaPlayer mp) {
        if (songsListingSD == null || songsListingSD.isEmpty()) return;
        // TODO Auto-generated method stub
        if (mRepeat) {
            playSong(currentSongIndex);
        } else if (mShuffle) {
            Random rand = new Random();
            currentSongIndex = rand.nextInt((songsListingSD.size() - 1) + 1);
        } else if (currentSongIndex == songsListingSD.size() - 1)
            currentSongIndex = 0;
        else
            currentSongIndex++;
        playSong(currentSongIndex);

    }

    @Override
    public void onClick(View view) {
        // TODO Auto-generated method stub
        switch (view.getId()) {

            /**
             *
             * Repeat
             *
             * */

            case R.id.btnRepeat: {
                if (!mRepeat) {
                    Toast.makeText(getBaseContext(), " Repeat on ",
                            Toast.LENGTH_SHORT).show();
                    mRepeat = true;
                    mShuffle = false;
                    reload.setImageResource(R.drawable.btn_repeat_focused);
                    shuffle.setImageResource(R.drawable.btn_shuffle);
                } else {
                    mRepeat = false;
                    // mShuffle = true;
                    reload.setImageResource(R.drawable.btn_repeat);
                }

            }
            break;

            /**
             *
             * Shuffle
             *
             * */

            case R.id.btnShuffle: {
                if (!mShuffle) {
                    Toast.makeText(getBaseContext(), " Shuffle on ",
                            Toast.LENGTH_SHORT).show();
                    mShuffle = true;
                    mRepeat = false;
                    shuffle.setImageResource(R.drawable.btn_shuffle_focused);
                    reload.setImageResource(R.drawable.btn_repeat);
                } else {
                    mShuffle = false;
                    // mRepeat = true;
                    shuffle.setImageResource(R.drawable.btn_shuffle);
                }

            }
            break;

            /**
             *
             * Play
             *
             * */

            case R.id.btn_play_imageview: {
                if (mediaPlayer.isPlaying()) {
                    if (mediaPlayer != null) {
                        mediaPlayer.pause();
                        play.setImageResource(R.mipmap.outline_play_64);
                    }
                } else {
                    if (mediaPlayer != null) {
                        mediaPlayer.start();
                        play.setImageResource(R.mipmap.outline_pause_64);
                    }
                }

            }

            break;

            /**
             *
             * Next
             *
             * */

            case R.id.btn_next_imageview: {
                onCompletion(mediaPlayer);
            }

            break;

            /**
             *
             * Privious
             *
             * */

            case R.id.btn_previous_imageview: {
                if (mRepeat) {
                    playSong(currentSongIndex);
                } else if (mShuffle) {
                    Random rand = new Random();
                    currentSongIndex = rand
                            .nextInt((songsListingSD.size() - 1) + 1);
                } else if (currentSongIndex == songsListingSD.size() - 1)
                    currentSongIndex = 0;
                else
                    currentSongIndex--;
                playSong(currentSongIndex);

            }

            break;

            /**
             *
             * Forward
             *
             * */

            case R.id.btn_forward_imageview: {

                int currentPosition = mediaPlayer.getCurrentPosition();

                if (currentPosition + seekForwardTime <= mediaPlayer.getDuration()) {

                    mediaPlayer.seekTo(currentPosition + seekForwardTime);
                } else {

                    mediaPlayer.seekTo(mediaPlayer.getDuration());
                }
            }

            break;

            /**
             *
             * Backward
             *
             * */
/*
		case R.id.btn_backward_imagview: {

			int currentPosition2 = mediaPlayer.getCurrentPosition();

			if (currentPosition2 - seekBackwardTime >= 0) {

				mediaPlayer.seekTo(currentPosition2 - seekBackwardTime);

			} else {

				mediaPlayer.seekTo(0);
			}
		}

            break; */

            default:
                break;
        }
    }

    @Override
    public IBinder onBind(Intent arg0) {
        // TODO Auto-generated method stub
        return null;
    }

    /**
     * Phuong thuc run chay ngam de update seekbar
     */

    private static Runnable mUpdateTimeTask = new Runnable() {
        public void run() {
            if (mediaPlayer == null || progress == null || songCurrentDurationLabel == null || songTotalDurationLabel == null) return;
            long totalDuration = 0;
            try {

                // Lay gia tri thoi gian cua ca bai hat
                totalDuration = mediaPlayer.getDuration();

            } catch (IllegalStateException e) {
                e.printStackTrace();
            }
            long currentDuration = 0;
            try {

                // Lay gia tri thoi gian hien tai
                currentDuration = mediaPlayer.getCurrentPosition();

            } catch (IllegalStateException e) {
                e.printStackTrace();
            }

            // Displaying Total Duration time
            if (songTotalDurationLabel == null || songCurrentDurationLabel == null || progress == null || mediaPlayer == null) return;
            songTotalDurationLabel.setText("" + Utilities.milliSecondsToTimer(totalDuration));

            Log.i("Total>>>>>", Utilities.milliSecondsToTimer(currentDuration));

            // Displaying time completed playing
            songCurrentDurationLabel.setText(""
                    + Utilities.milliSecondsToTimer(currentDuration));

            Log.i("Current>>>>>",
                    Utilities.milliSecondsToTimer(currentDuration));

            // Updating progress bar
            int mProgress = (int) (Utilities.getProgressPercentage(currentDuration, totalDuration));

            progress.setProgress(mProgress);

            Log.d("percent", String.valueOf(mProgress));
            Log.d("total", String.valueOf(songCurrentDurationLabel));
            Log.d("curent", String.valueOf(songTotalDurationLabel));
            // Running this thread after 100 milliseconds
            progressBarHandler.postDelayed(this, 100);

        }
    };

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress,
                                  boolean fromUser) {
        // TODO Auto-generated method stub

    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
        // TODO Auto-generated method stub
        progressBarHandler.removeCallbacks(mUpdateTimeTask);
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        // TODO Auto-generated method stub
        progressBarHandler.removeCallbacks(mUpdateTimeTask);
        int totalDuration = mediaPlayer.getDuration();
        int currentPosition = Utilities.progressToTimer(seekBar.getProgress(),
                totalDuration);

        // forward or backward to certain seconds
        mediaPlayer.seekTo(currentPosition);

        // update timer progress again
        updateProgressBar();
    }

    public void onDestroy() {
        super.onDestroy();
        cancelService();
    }

    public static void cancelService() {
        currentSongIndex = -1;
        // Remove progress bar update Hanlder callBacks
        progressBarHandler.removeCallbacks(mUpdateTimeTask);
        Log.d("Player Service", "Player Service Stopped");

        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
        instance = null;
    }

    // --------------------Push Notification
    // Set up the notification ID
    public static final int NOTIFICATION_ID = 1;
    private NotificationManager mNotificationManager;

    // Create Notification
    private void initNotification(int songIndex) {
        String channelId = "music_playback";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Music playback", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
        String title = songsListingSD.get(songIndex).get("songTitle");
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent content = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        Notification notification = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.mipmap.outline_play_64).setContentTitle(title)
                .setContentText("BedTime Music").setContentIntent(content)
                .setOngoing(true).setCategory(NotificationCompat.CATEGORY_TRANSPORT).build();
        if (Build.VERSION.SDK_INT >= 29) {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

}
