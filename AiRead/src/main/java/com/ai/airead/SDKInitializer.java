package com.ai.airead;

import android.app.Activity;
import android.util.Log;
import com.ai.airead.BuildConfig;
import com.visiontalk.basesdk.VTBaseSDKManagerExt;
import com.visiontalk.vtbrsdk.VTBRConfigure;
import com.visiontalk.vtloginsdk.utils.UdidType;

/**
 * SDK初始化器
 * 负责VTBaseSDK的初始化配置
 */
public class SDKInitializer {
    private static final String TAG = "AuthCodeHandler";
    private static boolean isInitialized = false;

    /**
     * 初始化 VTBaseSDK
     * @param activity Activity 实例，用于初始化 SDK
     */
    public static void initialize(Activity activity) {
        if (activity == null) {
            Log.w(TAG, "[步骤1] Activity为null，跳过SDK初始化");
            return;
        }
        try {
            Log.d(TAG, "[步骤1] 开始初始化VTBaseSDK");
            
            // 配置 UDID 类型（参考旧工程逻辑）
            UdidType udidType = UdidType.valueOf(BuildConfig.UDID_TYPE);
            VTBRConfigure.setUdidType(udidType);

            VTBaseSDKManagerExt.getInstance().initialize(activity);
            isInitialized = true;
            Log.d(TAG, "[步骤1] VTBaseSDK初始化成功");
        } catch (Exception e) {
            Log.e(TAG, "[步骤1] VTBaseSDK初始化失败", e);
            isInitialized = false;
        }
    }

    /**
     * 检查SDK是否已初始化
     * @return true表示已初始化，false表示未初始化
     */
    public static boolean isInitialized() {
        return isInitialized;
    }
}

