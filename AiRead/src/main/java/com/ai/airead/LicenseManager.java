package com.ai.airead;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import com.ai.airead.utils.MusicPlayerUtil;
import com.ai.airead.utils.SharedPrefsUtil;
import com.visiontalk.basesdk.VTBaseSDKManagerExt;
import com.visiontalk.vtloginsdk.login.callback.QRCodeAuthCallback;

/**
 * License授权管理器
 * 负责License的获取、缓存和管理
 */
public class LicenseManager {
    private static final String TAG = "AuthCodeHandler";

    /**
     * License获取回调接口
     */
    public interface LicenseCallback {
        /**
         * 授权成功回调
         * @param license 获取到的License
         */
        void onSuccess(String license);

        /**
         * 授权失败回调
         * @param errorCode 错误码
         * @param errorMsg 错误信息
         */
        void onFail(int errorCode, String errorMsg);
    }

    /**
     * 获取License
     * @param context 上下文
     * @param code 授权码
     * @param callback 回调接口，用于接收授权结果
     */
    public static void getLicense(Context context, String code, LicenseCallback callback) {
        Log.d(TAG, "[步骤5] 开始获取License授权，code=" + code);

        // 检查缓存中是否已有 License
        String cachedLicense = SharedPrefsUtil.getLicense(context);
        if (!TextUtils.isEmpty(cachedLicense)) {
            Log.d(TAG, "[步骤5] 缓存中已有License，直接返回");
            if (callback != null) {
                callback.onSuccess(cachedLicense);
            }
            return;
        }

        Log.d(TAG, "[步骤5] 缓存中无License，开始从服务器获取");

        VTBaseSDKManagerExt.getInstance().getLicense(code, new QRCodeAuthCallback() {
            @Override
            public void onQRCodeAuthSuccess(String license) {
                Log.d(TAG, "[步骤6] License授权成功");
                
                // 内部处理：播放成功音乐
                MusicPlayerUtil.playMusic(context, "sys_startup_qrcode_succeed.mp3", false);
                
                // 内部处理：保存授权信息
                SharedPrefsUtil.setAppAuthFlag(context, true);
                SharedPrefsUtil.setLicense(context, license);
                
                // 通知使用层：授权成功
                if (callback != null) {
                    callback.onSuccess(license);
                }
            }

            @Override
            public void onQRCodeAuthFail(int code, String errMsg) {
                Log.e(TAG, "[步骤6] License授权失败，code=" + code + ", errMsg=" + errMsg);
                if (callback != null) {
                    callback.onFail(code, errMsg);
                }
            }
        });
    }

    /**
     * 获取缓存的License
     * @param context 上下文
     * @return License字符串，如果没有缓存则返回null
     */
    public static String getCachedLicense(Context context) {
        return SharedPrefsUtil.getLicense(context);
    }

    /**
     * 清除License缓存
     * @param context 上下文
     */
    public static void clearLicense(Context context) {
        Log.d(TAG, "[步骤] 清除License缓存");
        SharedPrefsUtil.setLicense(context, null);
        SharedPrefsUtil.setAppAuthFlag(context, false);
        Log.d(TAG, "[步骤] License缓存已清除");
    }
}

