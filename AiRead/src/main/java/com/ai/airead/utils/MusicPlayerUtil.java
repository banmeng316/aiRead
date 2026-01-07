package com.ai.airead.utils;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.media.MediaPlayer;
import android.util.Log;
import com.ai.airead.AiReadCallbacks;

import java.io.IOException;

/**
 * 音乐播放工具类
 * 用于播放assets文件夹中的音频文件
 */
public class MusicPlayerUtil {
    
    private static final String TAG = "AuthCodeHandler";
    private static MediaPlayer mediaPlayer;
    private static OnPlayCompleteListener playCompleteListener;
    private static AiReadCallbacks.MusicPlayCompleteCallback mExternalCallback = null;

    /**
     * 播放完成回调接口
     */
    public interface OnPlayCompleteListener {
        /**
         * 音频播放完成时调用
         * @param fileName 播放完成的音频文件名
         */
        void onPlayComplete(String fileName);
    }

    /**
     * 播放音乐
     * @param context 上下文
     * @param fileName 音频文件名（assets文件夹中的文件名，如 "sys_startup_qrcode_succeed.mp3"）
     * @param isCallback 是否使用回调，如果为true，需要在调用前通过setOnPlayCompleteListener设置回调监听器
     */
    public static void playMusic(Context context, String fileName, boolean isCallback) {
        playMusic(context, fileName, isCallback, null);
    }

    /**
     * 播放音乐（带回调）
     * @param context 上下文
     * @param fileName 音频文件名（assets文件夹中的文件名，如 "sys_startup_qrcode_succeed.mp3"）
     * @param isCallback 是否使用回调
     * @param listener 播放完成回调监听器，当isCallback为true时有效
     */
    public static void playMusic(Context context, String fileName, boolean isCallback, OnPlayCompleteListener listener) {
        if (context == null) {
            Log.e(TAG, "[步骤] Context为null，无法播放音频");
            return;
        }
        
        if (fileName == null || fileName.isEmpty()) {
            Log.e(TAG, "[步骤] 音频文件名为空，无法播放");
            return;
        }

        AssetManager assetManager = context.getAssets();
        releaseMediaPlayer();

        // 保存回调监听器
        if (isCallback) {
            playCompleteListener = listener;
        } else {
            playCompleteListener = null;
        }

        mediaPlayer = new MediaPlayer();
        try {
            AssetFileDescriptor fd = assetManager.openFd(fileName);
            mediaPlayer.reset();
            mediaPlayer.setDataSource(fd.getFileDescriptor(),
                    fd.getStartOffset(), fd.getLength());
            mediaPlayer.prepare();
            
            // 如果启用回调，设置播放完成监听器
            if (isCallback) {
                mediaPlayer.setOnCompletionListener(mp -> {
                    Log.d(TAG, "[步骤] 音频播放完成，" + fileName);
                    // 先调用外部回调
                    if (mExternalCallback != null) {
                        mExternalCallback.onPlayComplete(fileName);
                    }
                    // 调用旧接口回调（兼容性）
                    if (playCompleteListener != null) {
                        playCompleteListener.onPlayComplete(fileName);
                        playCompleteListener = null;
                    }
                });
            }
            
            mediaPlayer.start();
            Log.d(TAG, "[步骤] 开始播放音频，" + fileName);
        } catch (IOException e) {
            Log.e(TAG, "[步骤] 播放音频失败，" + fileName, e);
            releaseMediaPlayer();
            playCompleteListener = null;
        }
    }

    /**
     * 设置外部回调监听器
     * @param callback 外部回调接口
     */
    public static void setExternalCallback(AiReadCallbacks.MusicPlayCompleteCallback callback) {
        mExternalCallback = callback;
    }

    /**
     * 设置播放完成回调监听器（用于兼容旧接口）
     * @param listener 播放完成回调监听器
     */
    public static void setOnPlayCompleteListener(OnPlayCompleteListener listener) {
        playCompleteListener = listener;
    }

    /**
     * 检查是否正在播放
     * @return true表示正在播放，false表示未播放
     */
    public static boolean isPlaying() {
        if (mediaPlayer != null) {
            try {
                return mediaPlayer.isPlaying();
            } catch (IllegalStateException e) {
                Log.e(TAG, "[步骤] 检查播放状态异常", e);
                return false;
            }
        }
        return false;
    }

    /**
     * 停止并释放MediaPlayer资源
     */
    public static void releaseMediaPlayer() {
        try {
            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
                mediaPlayer = null;
                Log.d(TAG, "[步骤] MediaPlayer已释放");
            }
        } catch (IllegalStateException e) {
            Log.w(TAG, "[步骤] MediaPlayer释放异常", e);
        }
        playCompleteListener = null;
    }
}

