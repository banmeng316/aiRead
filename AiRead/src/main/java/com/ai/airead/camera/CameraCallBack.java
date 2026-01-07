package com.ai.airead.camera;

import android.app.Activity;
import android.content.Context;
import android.graphics.ImageFormat;
import android.graphics.SurfaceTexture;
import android.hardware.Camera;
import android.os.Handler;
import android.os.HandlerThread;
import android.view.Surface;
import android.view.SurfaceHolder;

import com.visiontalk.vtbrsdk.base.AbstractVTCameraCtrl;

import java.io.IOException;
import java.util.List;

/**
 * Author: star
 * Time: 2021/4/16    8:30 PM
 * Description: CameraCallBack
 */
public class CameraCallBack implements Camera.PreviewCallback {

    private static final String TAG = CameraCallBack.class.getSimpleName();

    public static final int MAGIC_TEXTURE_ID = 10;

    private Context mContext;
    private SurfaceHolder mSurfaceHolder;
    private Camera mCamera;
    private int mCameraId;
    private SurfaceTexture mSurfaceTexture;
    private AbstractVTCameraCtrl.ICameraPreviewCallback mICameraPreviewCb;
    private CameraHandlerThread mCameraThread;
    private byte[] mPreviewBuff;
    private int mPreviewWidth, mPreviewHeight;
    public CameraCallBack(Context context) {
        this.mContext = context;
    }

    public boolean openCamera(int cameraId, int previewWidth, int previewHeight,
                              AbstractVTCameraCtrl.ICameraPreviewCallback previewCallback,
                              SurfaceTexture surfaceTexture) {
        mICameraPreviewCb = previewCallback;
        mSurfaceTexture = surfaceTexture;
        return open(cameraId, previewWidth, previewHeight);
    }

    public boolean openCamera(int cameraId, int previewWidth, int previewHeight,
                              AbstractVTCameraCtrl.ICameraPreviewCallback previewCallback,
                              SurfaceHolder surfaceHolder) {
        mICameraPreviewCb = previewCallback;
        mSurfaceHolder = surfaceHolder;
        return open(cameraId, previewWidth, previewHeight);
    }

    private boolean open(int cameraId, int previewWidth, int previewHeight) {
        mCameraThread = new CameraHandlerThread("Camera open thread");
        synchronized (mCameraThread) {
            long time = System.currentTimeMillis();
            int cameranum = Camera.getNumberOfCameras();
            if (cameranum == 1) {
                cameraId = 0;
            }
            mCameraId = cameraId;
            mPreviewWidth = previewWidth;
            mPreviewHeight = previewHeight;

            mCameraThread.openCamera(cameraId);

        }

        boolean result = initializeCamera(previewWidth, previewHeight, this);
        return result;
    }

    public void closeCamera() {

        if (mCamera != null) {
            try {
                mCamera.stopPreview();
                mCamera.setPreviewCallback(null);
                mCamera.release();
                mCamera = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (mCameraThread != null) {
            mCameraThread.quitSafely();
            mCameraThread = null;
        }
    }

    @Override
    public void onPreviewFrame(byte[] frame, Camera camera) {
        if (mICameraPreviewCb != null)
            mICameraPreviewCb.onPreview(frame, mPreviewWidth, mPreviewHeight);
        if (mCamera != null)
            mCamera.addCallbackBuffer(mPreviewBuff);
    }

    private class CameraHandlerThread extends HandlerThread {
        private Handler mHandler;

        public CameraHandlerThread(String name) {
            super(name);
            start();
            mHandler = new Handler(getLooper());
        }

        private synchronized void notifyCameraOpened() {
            notify();
        }

        void openCamera(int cameraId) {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    mCamera = Camera.open(cameraId);
                    notifyCameraOpened();
                }
            });
            try {
                wait();
            } catch (InterruptedException e) {

            }
        }
    }

    private boolean initializeCamera(int previewWidth, int previewHeight,
                                     Camera.PreviewCallback previewCallback) {

        if (mCamera == null) {
            return false;
        }
        /* Set camera parameters */
        Camera.Parameters params = mCamera.getParameters();
        params.setPreviewSize(previewWidth, previewHeight);
        params.setPreviewFormat(ImageFormat.NV21);
        List<String> FocusModes = params.getSupportedFocusModes();
        if (FocusModes != null
                && FocusModes.contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO)) {
            params.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO);
        }
        mCamera.setParameters(params);


        mPreviewBuff = new byte[previewWidth * previewHeight * ImageFormat.getBitsPerPixel(params.getPreviewFormat()) / 8];

        try {
            if (mSurfaceHolder != null) {
                mCamera.setPreviewDisplay(mSurfaceHolder);
            } else {
                mCamera.setPreviewTexture(mSurfaceTexture);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }


        /* Finally we are ready to start the preview */

        setCameraDisplayOrientation((Activity) mContext, mCameraId, mCamera);

        mCamera.addCallbackBuffer(mPreviewBuff);
        mCamera.setPreviewCallbackWithBuffer(previewCallback);
        try{
            mCamera.startPreview();
        } catch (RuntimeException e) {
            e.printStackTrace();
            return false;
        }

        return true;
    }



    public static void setCameraDisplayOrientation(Activity activity,
                                                   int cameraId, Camera camera) {
        Camera.CameraInfo info = new Camera.CameraInfo();
        Camera.getCameraInfo(cameraId, info);
        int rotation = activity.getWindowManager().getDefaultDisplay().getRotation();
        int degrees = 0;
        switch (rotation) {
            case Surface.ROTATION_0:
                degrees = 0;
                break;
            case Surface.ROTATION_90:
                degrees = 90;
                break;
            case Surface.ROTATION_180:
                degrees = 180;
                break;
            case Surface.ROTATION_270:
                degrees = 270;
                break;
        }

        int result;
        if (info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
            result = (info.orientation + degrees) % 360;
            result = (360 - result) % 360;  // compensate the mirror
        } else {  // back-facing
            result = (info.orientation - degrees + 360) % 360;
        }

        camera.setDisplayOrientation(result);
    }

}

