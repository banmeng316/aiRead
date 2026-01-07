package com.ai.airead;

import android.content.Context;
import android.util.Log;
import com.ai.airead.camera.CameraCtrl;
import com.visiontalk.vtbrsdk.VTBRSDKManager;

/**
 * 相机管理器
 * 负责相机控制相关的功能，包括创建、打开、关闭和释放相机
 */
public class CameraManager {
    private static final String TAG = "AuthCodeHandler";
    private static CameraCtrl mCameraCtrl = null;

    /**
     * 创建CameraCtrl实例
     * @param context 上下文
     */
    public static void createCameraCtrl(Context context) {
        if (context == null) {
            Log.w(TAG, "[步骤8] Context为null，无法创建CameraCtrl");
            return;
        }
        if (mCameraCtrl != null) {
            Log.w(TAG, "[步骤8] CameraCtrl已存在，跳过创建");
            return;
        }
        try {
            Log.d(TAG, "[步骤8] 开始创建CameraCtrl");
            mCameraCtrl = new CameraCtrl(context);
            Log.d(TAG, "[步骤8] CameraCtrl创建成功");
        } catch (Exception e) {
            Log.e(TAG, "[步骤8] CameraCtrl创建失败", e);
            mCameraCtrl = null;
        }
    }

    /**
     * 获取CameraCtrl实例
     * @return CameraCtrl实例，如果未创建则返回null
     */
    public static CameraCtrl getCameraCtrl() {
        return mCameraCtrl;
    }

    /**
     * 检查CameraCtrl是否已创建
     * @return true表示已创建，false表示未创建
     */
    public static boolean isCameraCtrlCreated() {
        return mCameraCtrl != null;
    }

    /**
     * 设置CameraCtrl的SurfaceHolder
     * @param holder SurfaceHolder实例
     */
    public static void setCameraCtrlSurfaceHolder(android.view.SurfaceHolder holder) {
        if (mCameraCtrl == null) {
            Log.w(TAG, "[步骤9] CameraCtrl未创建，请先调用createCameraCtrl");
            return;
        }
        Log.d(TAG, "[步骤9] 设置CameraCtrl的SurfaceHolder");
        mCameraCtrl.setSurfaceHolder(holder);
        Log.d(TAG, "[步骤9] SurfaceHolder设置成功");
    }

    /**
     * 打开相机（使用内部管理的CameraCtrl）
     */
    public static void openCamera() {
        VTBRSDKManager manager = VTBRSDKWrapper.getInstance();
        if (manager == null) {
            Log.w(TAG, "[步骤10] VTBRSDKManager未创建，无法打开相机");
            return;
        }
        if (mCameraCtrl == null) {
            Log.w(TAG, "[步骤10] CameraCtrl未创建，请先调用createCameraCtrl");
            return;
        }
        Log.d(TAG, "[步骤10] 开始打开相机");
        manager.openCamera(mCameraCtrl);
        Log.d(TAG, "[步骤10] 相机打开成功");
    }

    /**
     * 打开相机（使用外部传入的CameraCtrl）
     * @param cameraCtrl 相机控制器实例
     * @deprecated 建议使用 openCamera() 方法，使用内部管理的CameraCtrl
     */
    @Deprecated
    public static void openCamera(CameraCtrl cameraCtrl) {
        VTBRSDKManager manager = VTBRSDKWrapper.getInstance();
        if (manager == null) {
            Log.w(TAG, "openCamera: VTBRSDKManager 未创建，无法打开相机");
            return;
        }
        if (cameraCtrl == null) {
            Log.w(TAG, "openCamera: CameraCtrl 为 null，无法打开相机");
            return;
        }
        manager.openCamera(cameraCtrl);
    }

    /**
     * 关闭相机
     */
    public static void closeCamera() {
        VTBRSDKWrapper.closeCamera();
    }

    /**
     * 释放CameraCtrl资源
     */
    public static void releaseCameraCtrl() {
        if (mCameraCtrl != null) {
            Log.d(TAG, "[步骤] 释放CameraCtrl资源");
            mCameraCtrl = null;
            Log.d(TAG, "[步骤] CameraCtrl已释放");
        }
    }
}

