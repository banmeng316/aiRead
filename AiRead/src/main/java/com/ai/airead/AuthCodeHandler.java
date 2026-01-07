package com.ai.airead;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.SurfaceHolder;
import com.ai.airead.camera.CameraCtrl;
import com.visiontalk.vtbrsdk.VTBRSDKManager;

/**
 * 二维码授权码处理器（门面类）
 * 提供统一的接口，内部委托给各个功能类处理
 */
public class AuthCodeHandler {
    
    private static final String TAG = "AuthCodeHandler";

    // ============ SDK初始化相关 ============

    /**
     * 初始化 VTBaseSDK
     * @param activity Activity 实例，用于初始化 SDK
     */
    public static void initialize(Activity activity) {
        Log.d(TAG, "[步骤1] 开始初始化VTBaseSDK");
        SDKInitializer.initialize(activity);
    }

    // ============ License授权相关 ============

    /**
     * 获取License
     * @param context 上下文
     * @param code 授权码
     * @param callback 回调接口，用于接收授权结果
     */
    public static void getLicense(Context context, String code, AiReadCallbacks.LicenseCallback callback) {
        Log.d(TAG, "[步骤5] 开始获取License授权");
        LicenseManager.getLicense(context, code, new LicenseManager.LicenseCallback() {
            @Override
            public void onSuccess(String license) {
                Log.d(TAG, "[步骤6] License授权成功回调");
                if (callback != null) {
                    callback.onSuccess(license);
                }
            }

            @Override
            public void onFail(int errorCode, String errorMsg) {
                Log.e(TAG, "[步骤6] License授权失败回调，code=" + errorCode + ", msg=" + errorMsg);
                if (callback != null) {
                    callback.onFail(errorCode, errorMsg);
                }
            }
        });
    }

    // ============ VTBRSDKManager相关 ============

    /**
     * 创建VTBRSDKManager实例
     * @param activity Activity实例
     */
    public static void createVTBRSDKManager(Activity activity) {
        Log.d(TAG, "[步骤2] 开始创建VTBRSDKManager");
        VTBRSDKWrapper.create(activity);
        // 设置VTBRSDKManager到BookPageManager
        BookPageManager.setVTBRSDKManager(VTBRSDKWrapper.getInstance());
        // 设置监听器
        VTBRSDKWrapper.setRecognizeListener(RecognizeController.createRecognizeListener());
        VTBRSDKWrapper.setDownloadListener(DownloadListenerManager.createDownloadListener());
        Log.d(TAG, "[步骤2] VTBRSDKManager创建完成，监听器已设置");
    }

    /**
     * 初始化VTBRSDKManager
     */
    public static void initVTBRSDKManager() {
        Log.d(TAG, "[步骤3] 开始初始化VTBRSDKManager");
        VTBRSDKWrapper.init();
    }

    /**
     * 设置初始化回调监听器
     * @param callback 初始化回调接口
     */
    public static void setInitializeCallback(AiReadCallbacks.InitializeCallback callback) {
        VTBRSDKWrapper.setInitializeCallback(new VTBRSDKWrapper.InitializeCallback() {
            @Override
            public void onInitSuccess() {
                if (callback != null) {
                    callback.onInitSuccess();
                }
            }

            @Override
            public void onInitFail(int errCode, String msg) {
                if (callback != null) {
                    callback.onInitFail(errCode, msg);
                }
            }
        });
    }

    /**
     * 使用License初始化VTBRSDKManager
     * @param license License字符串
     */
    public static void initializeVTBRSDKManager(String license) {
        Log.d(TAG, "[步骤7] 开始使用License初始化VTBRSDKManager");
        VTBRSDKWrapper.initialize(license);
    }

    /**
     * 检查VTBRSDKManager是否已创建
     * @return true表示已创建，false表示未创建
     */
    public static boolean isVTBRSDKManagerCreated() {
        return VTBRSDKWrapper.isCreated();
    }

    /**
     * 获取VTBRSDKManager实例
     * @return VTBRSDKManager实例，如果未创建则返回null
     */
    public static VTBRSDKManager getVTBRSDKManager() {
        return VTBRSDKWrapper.getInstance();
    }

    // ============ 相机相关 ============


    /**
     * 创建CameraCtrl实例
     * @param context 上下文
     */
    public static void createCameraCtrl(Context context) {
        Log.d(TAG, "[步骤8] 开始创建CameraCtrl");
        CameraManager.createCameraCtrl(context);
    }

    /**
     * 获取CameraCtrl实例
     * @return CameraCtrl实例，如果未创建则返回null
     */
    public static CameraCtrl getCameraCtrl() {
        return CameraManager.getCameraCtrl();
    }

    /**
     * 检查CameraCtrl是否已创建
     * @return true表示已创建，false表示未创建
     */
    public static boolean isCameraCtrlCreated() {
        return CameraManager.isCameraCtrlCreated();
    }

    /**
     * 设置CameraCtrl的SurfaceHolder
     * @param holder SurfaceHolder实例
     */
    public static void setCameraCtrlSurfaceHolder(SurfaceHolder holder) {
        Log.d(TAG, "[步骤9] 开始设置CameraCtrl的SurfaceHolder");
        CameraManager.setCameraCtrlSurfaceHolder(holder);
    }

    /**
     * 打开相机（使用内部管理的CameraCtrl）
     */
    public static void openCamera() {
        Log.d(TAG, "[步骤10] 开始打开相机");
        CameraManager.openCamera();
    }

    /**
     * 打开相机（使用外部传入的CameraCtrl）
     * @param cameraCtrl 相机控制器实例
     * @deprecated 建议使用 openCamera() 方法，使用内部管理的CameraCtrl
     */
    @Deprecated
    public static void openCamera(CameraCtrl cameraCtrl) {
        CameraManager.openCamera(cameraCtrl);
    }

    /**
     * 关闭相机
     */
    public static void closeCamera() {
        Log.d(TAG, "[步骤] 开始关闭相机");
        CameraManager.closeCamera();
    }
    
    /**
     * 释放CameraCtrl资源
     */
    public static void releaseCameraCtrl() {
        Log.d(TAG, "[步骤] 开始释放CameraCtrl资源");
        CameraManager.releaseCameraCtrl();
    }

    // ============ 识别相关 ============

    /**
     * 设置识别回调监听器
     * @param callback 识别回调接口
     */
    public static void setRecognizeCallback(AiReadCallbacks.RecognizeCallback callback) {
        RecognizeController.setExternalCallback(callback);
    }

    /**
     * 开始识别码
     */
    public static void startRecognize() {
        Log.d(TAG, "[步骤11] 开始识别码");
        RecognizeController.startRecognize();
    }

    /**
     * 停止识别码
     */
    public static void stopRecognize() {
        Log.d(TAG, "[步骤] 开始停止识别码");
        RecognizeController.stopRecognize();
    }

    // ============ 下载相关 ============

    /**
     * 设置下载回调监听器
     * @param callback 下载回调接口
     */
    public static void setDownloadCallback(AiReadCallbacks.DownloadCallback callback) {
        DownloadListenerManager.setExternalCallback(callback);
    }

    // ============ 音乐播放相关 ============

    /**
     * 设置音乐播放完成回调监听器
     * @param callback 音乐播放完成回调接口
     */
    public static void setMusicPlayCompleteCallback(AiReadCallbacks.MusicPlayCompleteCallback callback) {
        com.ai.airead.utils.MusicPlayerUtil.setExternalCallback(callback);
    }

    // ============ 资源清理相关 ============

    /**
     * 页面切入后台时的清理操作
     * 在Activity的onPause()方法中调用此方法，用于：
     * - 停止识别
     * - 关闭相机
     * - 停止所有音频（SDK音频和MediaPlayer音频）
     * 
     * 注意：此方法不会释放资源，因为页面可能还会回来（onResume）
     * 如果需要完全释放资源，请调用 releaseAll() 方法
     */
    public static void pause() {
        Log.d(TAG, "[暂停] 页面切入后台，开始清理");
        
        // 1. 停止识别
        try {
            stopRecognize();
        } catch (Exception e) {
            Log.e(TAG, "[暂停] 停止识别失败", e);
        }
        
        // 2. 关闭相机
        try {
            closeCamera();
        } catch (Exception e) {
            Log.e(TAG, "[暂停] 关闭相机失败", e);
        }
        
        // 3. 停止所有SDK音频
        try {
            VTBRSDKWrapper.stopAllAudio();
        } catch (Exception e) {
            Log.e(TAG, "[暂停] 停止SDK音频失败", e);
        }
        
        // 4. 停止MediaPlayer音频（如果正在播放）
        try {
            if (com.ai.airead.utils.MusicPlayerUtil.isPlaying()) {
                com.ai.airead.utils.MusicPlayerUtil.releaseMediaPlayer();
            }
        } catch (Exception e) {
            Log.e(TAG, "[暂停] 停止MediaPlayer音频失败", e);
        }
        
        Log.d(TAG, "[暂停] 页面切入后台清理完成");
    }

    /**
     * 统一释放所有资源
     * 在离开页面时调用此方法，可以关闭所有已打开的资源，包括：
     * - 停止识别
     * - 关闭相机
     * - 释放相机资源
     * - 停止所有音频
     * - 释放媒体播放器
     * - 释放VTBRSDKManager资源
     */
    public static void releaseAll() {
        Log.d(TAG, "[清理] 开始统一释放所有资源");
        
        // 1. 停止识别
        try {
            stopRecognize();
        } catch (Exception e) {
            Log.e(TAG, "[清理] 停止识别失败", e);
        }
        
        // 2. 关闭相机
        try {
            closeCamera();
        } catch (Exception e) {
            Log.e(TAG, "[清理] 关闭相机失败", e);
        }
        
        // 3. 释放相机资源
        try {
            releaseCameraCtrl();
        } catch (Exception e) {
            Log.e(TAG, "[清理] 释放相机资源失败", e);
        }
        
        // 4. 停止所有音频
        try {
            VTBRSDKWrapper.stopAllAudio();
        } catch (Exception e) {
            Log.e(TAG, "[清理] 停止所有音频失败", e);
        }
        
        // 5. 释放媒体播放器
        try {
            com.ai.airead.utils.MusicPlayerUtil.releaseMediaPlayer();
        } catch (Exception e) {
            Log.e(TAG, "[清理] 释放媒体播放器失败", e);
        }
        
        // 6. 释放VTBRSDKManager资源
        try {
            VTBRSDKWrapper.release();
        } catch (Exception e) {
            Log.e(TAG, "[清理] 释放VTBRSDKManager资源失败", e);
        }
        
        Log.d(TAG, "[清理] 所有资源释放完成");
    }
}
