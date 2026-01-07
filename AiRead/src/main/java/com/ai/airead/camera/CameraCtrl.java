package com.ai.airead.camera;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.view.SurfaceHolder;

import com.visiontalk.vtbrsdk.base.AbstractVTCameraCtrl;

/**
 * Author: star
 * Time: 2021/4/16    8:31 PM
 * Description: CameraCtrl
 */
public class CameraCtrl extends AbstractVTCameraCtrl {

    private static final String TAG = CameraCtrl.class.getSimpleName();

    private static final Object lock = new Object();

    private CameraCallBack mCamera1;

    private SurfaceTexture mSurfaceTexture = new SurfaceTexture(10);
    private SurfaceHolder mSurfaceHolder;

    public CameraCtrl(Context context) {
        mCamera1 = new CameraCallBack(context);
    }

    public void setSurfaceTexture(SurfaceTexture mSurfaceTexture) {
        this.mSurfaceTexture = mSurfaceTexture;
    }

    public void setSurfaceHolder(SurfaceHolder holder) {
        this.mSurfaceHolder = holder;
    }

    @Override
    public void openCamera(int cameraId, int previewWidth, int previewHeight, ICameraPreviewCallback previewCallback) {
        synchronized (lock) {
            if (mSurfaceHolder != null) {
                mCamera1.openCamera(cameraId, previewWidth, previewHeight,
                        previewCallback, mSurfaceHolder);
            } else {
                mCamera1.openCamera(cameraId, previewWidth, previewHeight,
                        previewCallback, mSurfaceTexture);
            }
        }
    }

    @Override
    public int getCustomPreviewWidth() {
        return 0;
    }

    @Override
    public int getCustomPreviewHeight() {
        return 0;
    }

    @Override
    public void closeCamera() {
        synchronized (lock) {
            mCamera1.closeCamera();
        }
    }
}

