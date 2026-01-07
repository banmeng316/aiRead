package com.ai.airead;

import android.app.Activity;
import android.util.Log;
import com.visiontalk.basesdk.VTBaseSDKManager;
import com.visiontalk.vtbrsdk.VTBRSDKManager;
import com.visiontalk.vtbrsdk.listener.IInitializeListener;
import com.visiontalk.vtbrsdk.listener.IRecognizeListener;
import com.visiontalk.vtbrsdk.listener.IDownloadListener;

/**
 * VTBRSDKManager包装类
 * 负责VTBRSDKManager的创建、初始化和生命周期管理
 */
public class VTBRSDKWrapper {
    private static final String TAG = "AuthCodeHandler";
    private static VTBRSDKManager mVTBRSDKManager = null;
    private static Activity mActivity = null;
    private static IInitializeListener mInitializeListener = null;
    private static IRecognizeListener mRecognizeListener = null;
    private static IDownloadListener mDownloadListener = null;

    /**
     * SDK初始化回调接口
     */
    public interface InitializeCallback {
        /**
         * 初始化成功回调
         */
        void onInitSuccess();

        /**
         * 初始化失败回调
         * @param errCode 错误码
         * @param msg 错误信息
         */
        void onInitFail(int errCode, String msg);
    }

    private static InitializeCallback mInitializeCallback = null;

    /**
     * 创建VTBRSDKManager实例
     * @param activity Activity实例
     */
    public static void create(Activity activity) {
        if (activity == null) {
            Log.e(TAG, "[步骤2] Activity为null，无法创建VTBRSDKManager");
            return;
        }
        try {
            Log.d(TAG, "[步骤2] 开始创建VTBRSDKManager");
            mActivity = activity;
            mVTBRSDKManager = new VTBRSDKManager(activity, 640, 480);
            init();
            Log.d(TAG, "[步骤2] VTBRSDKManager创建成功");
        } catch (Exception e) {
            Log.e(TAG, "[步骤2] VTBRSDKManager创建失败", e);
            mVTBRSDKManager = null;
        }
    }

    /**
     * 初始化VTBRSDKManager
     */
    public static void init() {
        if (mVTBRSDKManager == null) {
            Log.w(TAG, "[步骤3] VTBRSDKManager未创建，请先调用create");
            return;
        }
        try {
            Log.d(TAG, "[步骤3] 开始初始化VTBRSDKManager");
            mVTBRSDKManager.init();
            // 设置监听器
            if (mRecognizeListener != null) {
                mVTBRSDKManager.setRecognizeListener(mRecognizeListener);
            }
            if (mDownloadListener != null) {
                mVTBRSDKManager.setDownloadListener(mDownloadListener);
            }
            Log.d(TAG, "[步骤3] VTBRSDKManager初始化成功，监听器已设置");
        } catch (Exception e) {
            Log.e(TAG, "[步骤3] VTBRSDKManager初始化失败", e);
        }
    }

    /**
     * 使用License初始化VTBRSDKManager
     * @param license License字符串
     */
    public static void initialize(String license) {
        if (mVTBRSDKManager == null) {
            Log.w(TAG, "[步骤7] VTBRSDKManager未创建，请先调用create");
            if (mInitializeCallback != null) {
                mInitializeCallback.onInitFail(-1, "VTBRSDKManager 未创建");
            }
            return;
        }
        Log.d(TAG, "[步骤7] 开始使用License初始化VTBRSDKManager");
        
        // 创建内部初始化监听器
        IInitializeListener listener = new IInitializeListener() {
            @Override
            public void onInitSuccess() {
                Log.d(TAG, "[步骤7] VTBRSDKManager初始化成功");
                if (mInitializeCallback != null) {
                    mInitializeCallback.onInitSuccess();
                }
                if (mInitializeListener != null) {
                    mInitializeListener.onInitSuccess();
                }
            }

            @Override
            public void onInitFail(int errCode, String msg) {
                Log.e(TAG, "[步骤7] VTBRSDKManager初始化失败，code=" + errCode + ", msg=" + msg);
                if (mInitializeCallback != null) {
                    mInitializeCallback.onInitFail(errCode, msg);
                }
                if (mInitializeListener != null) {
                    mInitializeListener.onInitFail(errCode, msg);
                }
            }
        };
        
        mVTBRSDKManager.initialize(license, listener);
    }

    /**
     * 设置初始化回调监听器
     * @param callback 初始化回调接口
     */
    public static void setInitializeCallback(InitializeCallback callback) {
        mInitializeCallback = callback;
    }

    /**
     * 设置识别监听器
     * @param listener 识别监听器
     */
    public static void setRecognizeListener(IRecognizeListener listener) {
        mRecognizeListener = listener;
        if (mVTBRSDKManager != null && listener != null) {
            mVTBRSDKManager.setRecognizeListener(listener);
        }
    }

    /**
     * 设置下载监听器
     * @param listener 下载监听器
     */
    public static void setDownloadListener(IDownloadListener listener) {
        mDownloadListener = listener;
        if (mVTBRSDKManager != null && listener != null) {
            mVTBRSDKManager.setDownloadListener(listener);
        }
    }

    /**
     * 检查VTBRSDKManager是否已创建
     * @return true表示已创建，false表示未创建
     */
    public static boolean isCreated() {
        return mVTBRSDKManager != null;
    }

    /**
     * 获取VTBRSDKManager实例
     * @return VTBRSDKManager实例，如果未创建则返回null
     */
    public static VTBRSDKManager getInstance() {
        return mVTBRSDKManager;
    }

    /**
     * 关闭相机
     */
    public static void closeCamera() {
        if (mVTBRSDKManager == null) {
            Log.w(TAG, "[步骤] VTBRSDKManager未创建，无法关闭相机");
            return;
        }
        Log.d(TAG, "[步骤] 关闭相机");
        mVTBRSDKManager.closeCamera();
    }

    /**
     * 停止所有音频
     */
    public static void stopAllAudio() {
        if (mVTBRSDKManager == null) {
            Log.w(TAG, "stopAllAudio: VTBRSDKManager 未创建，无法停止音频");
            return;
        }
        mVTBRSDKManager.stopAllAudio();
    }

    /**
     * 尝试安全获取设备 ID，避免 SDK 内部弱引用导致的 NPE
     */
    private static String safeGetDeviceId() {
        if (!SDKInitializer.isInitialized()) {
            Log.w(TAG, "safeGetDeviceId: SDK 未初始化");
            return null;
        }
        try {
            return VTBaseSDKManager.getInstance().getDeviceID();
        } catch (Throwable t) {
            Log.w(TAG, "safeGetDeviceId: 获取设备 ID 失败", t);
            return null;
        }
    }

    /**
     * 释放资源
     */
    public static void release() {
        Log.d(TAG, "[步骤] 释放VTBRSDKWrapper资源");
        mVTBRSDKManager = null;
        mActivity = null;
        mInitializeListener = null;
        mRecognizeListener = null;
        mDownloadListener = null;
        mInitializeCallback = null;
        Log.d(TAG, "[步骤] VTBRSDKWrapper资源已释放");
    }
}

