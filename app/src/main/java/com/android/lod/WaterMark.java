package com.android.lod;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import java.util.Timer;
import java.util.TimerTask;

public class WaterMark extends ConstraintLayout {
    private Context mContext;
    private TextView watermark, chronograph;
    float scale;
    float positionX_px = 0;
    float positionY_py = 0;
    private Timer visibilityTimer, positionTimer, displayChronographTimer;
    private TimerTask visibilityTimerTask, positionTimerTask, displayChronographTimerTask;

    public WaterMark(@NonNull Context context) {
        super(context);

        mContext = context;
        init();
    }

    public WaterMark(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);

        mContext = context;
        init();
    }

    public WaterMark(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        mContext = context;
        init();
    }

    public WaterMark(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);

        mContext = context;
        init();
    }

    private void init(){
        // 1. 必須先載入佈局！
        // 假設你的佈局檔案名稱為 watermark.xml
        LayoutInflater.from(mContext).inflate(R.layout.watermark, this, true);

        // 2. 載入後才能 findViewById
        watermark = findViewById(R.id.watermark);
        chronograph = findViewById(R.id.chronograph);

        scale = mContext.getResources().getDisplayMetrics().density;

        // 3. 加上空值預防保護（保險起見）
        if (watermark != null) {
            watermark.setAlpha(1.0f);
        }

        if (chronograph != null) {
            chronograph.setAlpha(0.0f); // 根據你的 start() 邏輯，初始可能為 0
        }
    }

    public void addText(String text){
        if (watermark != null) {
            watermark.setText(text);
            watermark.setAlpha(1.0f); // 強制顯示，避免被 Alpha 0 遮蔽
            invalidate(); // 提醒系統重繪
        }
    }

    public void addChronographText(String text){
        chronograph.setText(text);
    }

    public void setChronographAlpha(float alpha){
        chronograph.setAlpha(alpha);
    }

    public void start(){
        watermark.setAlpha(1.0f);
        chronograph.setAlpha(0.0f);
        visibilityTimer = new Timer();
        positionTimer = new Timer();
        visibilityTask();
    }

    public void stop(){
        visibilityTimer.cancel();
        visibilityTimerTask.cancel();
        positionTimer.cancel();
        if(positionTimerTask != null){
            positionTimerTask.cancel();
        }
    }

    private void visibilityTask(){
        visibilityTimerTask = new TimerTask() {
            @Override
            public void run() {
                watermark.setAlpha(0.0f);

                if(positionTimerTask != null){
                    positionTimerTask.cancel();
                }
                positionTask();
            }
        };
        visibilityTimer.schedule(visibilityTimerTask, 3*60*1000);
    }

    private void positionTask(){

        positionTimerTask = new TimerTask() {
            @Override
            public void run() {
                watermark.setAlpha(1.0f);

                positionX_px = (float) ((Math.random() * 800 + 10) * scale);
                positionY_py = (float) ((Math.random() * 350 + 10) * scale);

                watermark.setX(positionX_px);
                watermark.setY(positionY_py);

                if(visibilityTimerTask != null){
                    visibilityTimerTask.cancel();
                }
                visibilityTask();
            }
        };
        positionTimer.schedule(positionTimerTask,10*60*1000);
    }
}
