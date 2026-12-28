package com.android.lod;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.Service;
import android.content.Context;
import android.content.DialogInterface;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.widget.ImageButton;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatSeekBar;
import androidx.core.content.ContextCompat;

public class VolumeHandler {
    private AudioManager audioManager;
    public ImageButton btn_volume;
    private boolean isInVideo;
    private Context mContext;
    private AlertDialog.Builder volumeDialog = null;

    public VolumeHandler(Context context) {
        this.mContext = context;
        audioManager = (AudioManager) mContext.getSystemService(Service.AUDIO_SERVICE);
        initVolumeDialog();
    }

    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void volumeControl(boolean isInVideo) {
        this.isInVideo = isInVideo;
        mHandler.sendEmptyMessage(1);
    }

    private Handler mHandler = new Handler(Looper.getMainLooper()){
        @Override
        public void handleMessage(@NonNull Message msg) {
            if (msg.what == 1){
                initVolumeDialog();
                volumeDialog.show();
            }
        }
    };

        /**
     * 音量 dialog
     */
    public void initVolumeDialog() {
        LayoutInflater inflater = ((AppCompatActivity) this.mContext).getLayoutInflater();
        View volumeView = inflater.inflate(R.layout.audio_volume, (ViewGroup) null);
        AlertDialog.Builder builder = new AlertDialog.Builder(this.mContext);
        builder.setView(volumeView);
        AppCompatSeekBar volumeBar = (AppCompatSeekBar) volumeView.findViewById(R.id.volumeBar);
        int maxVolume = this.audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int currVolume = this.audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        volumeBar.setMax(maxVolume);
        volumeBar.setProgress(currVolume);
        volumeBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.android.lod.VolumeHandler.1
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                VolumeHandler.this.audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, i, 0);
                if (VolumeHandler.this.isInVideo && VolumeHandler.this.audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) == 0) {
                    VolumeHandler.this.btn_volume.setImageDrawable(ContextCompat.getDrawable(VolumeHandler.this.mContext, R.drawable.ic_baseline_volume_off));
                }else if(VolumeHandler.this.isInVideo && VolumeHandler.this.audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) > 0){
                    VolumeHandler.this.btn_volume.setImageDrawable(ContextCompat.getDrawable(VolumeHandler.this.mContext, R.drawable.ic_baseline_volume_up));
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        builder.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                dialogInterface.dismiss();
            }
        });
        volumeDialog = builder;
    }

    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void resetVolume() {
        int maxVolume = this.audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        this.audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 7, 0); // 15 格的大概一半取 7
    }

    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public int getVolume() {
        this.audioManager.getStreamMaxVolume(AudioManager.STREAM_SYSTEM);
        int vol = this.audioManager.getStreamVolume(AudioManager.STREAM_SYSTEM);
        return vol;
    }
}