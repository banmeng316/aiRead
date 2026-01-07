package com.ai.aireading.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.SurfaceHolder;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ai.airead.AuthCodeHandler;
import com.ai.airead.utils.SharedPrefsUtil;
import com.ai.aireading.R;
import com.ai.airead.camera.CameraPreview;
import com.ai.airead.AiReadCallbacks.InitializeCallback;

/**
 * 授权成功后的主页面
 * 参考参考项目的 VTBRU3dActivity 实现
 */
public class MainU3dActivity extends AppCompatActivity {

    private static final String TAG = "MainU3dActivity";
    private TextView tvStatus;
    
    // 相机相关
    private CameraPreview cameraPreview;
    private boolean mSurfaceCreateFlag = false;
    private boolean mInitFlag = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_u3d);
        
        Log.d(TAG, "onCreate: 主页面创建");
        
        initViews();
        
        // 获取保存的授权码并初始化 SDK
        String license = SharedPrefsUtil.getLicense(this);
        if (license != null && !license.isEmpty()) {
            Log.d(TAG, "onCreate: 开始使用保存的授权码初始化SDK");
            initializeLicense(license);
        } else {
            Log.e(TAG, "onCreate: 未找到保存的授权码");
            tvStatus.setText("未找到授权码，请重新扫描");
            Toast.makeText(this, "未找到授权码，请重新扫描", Toast.LENGTH_LONG).show();
        }
    }

    private void initViews() {
        tvStatus = findViewById(R.id.tv_status);
        tvStatus.setText("正在初始化...");
        
        // 初始化相机预览
        cameraPreview = (CameraPreview) findViewById(R.id.camera_preview);
        if (cameraPreview != null) {
            // 设置 Surface 状态回调
            cameraPreview.setSurfaceStateCallback(mSurfaceStateCallback);
        }
        
        // 通过模块创建相机控制器
        AuthCodeHandler.createCameraCtrl(this);
    }

    /**
     * 使用授权码初始化 SDK
     */
    private void initializeLicense(String license) {
        Log.d(TAG, "initializeLicense: license=" + license);
        tvStatus.setText("正在初始化SDK...");
        
        // 设置初始化回调
        AuthCodeHandler.setInitializeCallback(new InitializeCallback() {
            @Override
            public void onInitSuccess() {
                Log.d(TAG, "initializeLicense: SDK初始化成功回调");
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mInitFlag = true;
                        tvStatus.setText("SDK初始化成功");
                        Log.d(TAG, "initializeLicense: mInitFlag设置为true，mSurfaceCreateFlag=" + mSurfaceCreateFlag);
                        // 如果 Surface 已创建，则打开相机
                        if (mSurfaceCreateFlag) {
                            openCamera();
                        }
                    }
                });
            }

            @Override
            public void onInitFail(int errCode, String msg) {
                Log.e(TAG, "initializeLicense: SDK初始化失败回调 - code=" + errCode + ", msg=" + msg);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mInitFlag = false;
                        tvStatus.setText("SDK初始化失败: " + msg);
                        Toast.makeText(MainU3dActivity.this, "SDK初始化失败: " + msg, Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
        
        // 检查 VTBRSDKManager 是否已创建，如果没有则创建
        if (!AuthCodeHandler.isVTBRSDKManagerCreated()) {
            Log.d(TAG, "initializeLicense: VTBRSDKManager 不存在，创建新实例");
            AuthCodeHandler.createVTBRSDKManager(this);
        }
        
        // 再次检查是否创建成功
        if (AuthCodeHandler.isVTBRSDKManagerCreated()) {
            Log.d(TAG, "initializeLicense: 开始调用 AuthCodeHandler.initializeVTBRSDKManager");
            // 使用模块提供的接口，内部会自动适配为SDK接口
            AuthCodeHandler.initializeVTBRSDKManager(license);
        } else {
            Log.e(TAG, "initializeLicense: VTBRSDKManager 创建失败");
            tvStatus.setText("SDK初始化失败");
            Toast.makeText(this, "SDK初始化失败", Toast.LENGTH_LONG).show();
        }
    }



    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
        // 如果已经初始化且 Surface 已创建，则打开相机
        if (mInitFlag && mSurfaceCreateFlag) {
            openCamera();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
        // 页面切入后台时，清理资源（停止识别、关闭相机、停止音频）
        AuthCodeHandler.pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        // 统一释放所有资源
        AuthCodeHandler.releaseAll();
        // 清理初始化回调，避免内存泄漏
        AuthCodeHandler.setInitializeCallback(null);
    }
    
    /**
     * Camera SurfaceView 状态监听
     */
    private CameraPreview.SurfaceStateCallback mSurfaceStateCallback = new CameraPreview.SurfaceStateCallback() {
        @Override
        public void onSurfaceCreated(SurfaceHolder holder) {
            Log.d(TAG, "onSurfaceCreated");
            mSurfaceCreateFlag = true;
            // 通过模块将 SurfaceHolder 设置给相机控制器
            AuthCodeHandler.setCameraCtrlSurfaceHolder(holder);
            // 如果已经初始化，则打开相机
            if (mInitFlag) {
                openCamera();
            }
        }

        @Override
        public void onSurfaceChanged() {
            Log.d(TAG, "onSurfaceChanged");
            // Surface 尺寸变化时的处理
        }

        @Override
        public void onSurfaceDestroyed() {
            Log.d(TAG, "onSurfaceDestroyed");
            mSurfaceCreateFlag = false;
            // 通过模块清除 SurfaceHolder
            AuthCodeHandler.setCameraCtrlSurfaceHolder(null);
            // 关闭相机
            closeCamera();
        }
    };
    
    /**
     * 打开相机
     */
    private void openCamera() {
        if (mSurfaceCreateFlag && mInitFlag) {
            Log.d(TAG, "openCamera: 开始打开相机");
            // 通过模块打开相机（使用内部管理的CameraCtrl）
            AuthCodeHandler.openCamera();
            tvStatus.setText("相机已打开");
            // 相机打开后开始识别码
            Log.d(TAG, "openCamera: 开始识别码");
            AuthCodeHandler.startRecognize();
            tvStatus.setText("相机已打开，识别中...");
        } else {
            Log.w(TAG, "openCamera: 条件不满足 - mSurfaceCreateFlag=" + mSurfaceCreateFlag 
                    + ", mInitFlag=" + mInitFlag);
        }
    }
    
    /**
     * 关闭相机
     */
    private void closeCamera() {
        Log.d(TAG, "closeCamera: 关闭相机");
        // 先停止识别码
        AuthCodeHandler.stopRecognize();
        // 再关闭相机
        AuthCodeHandler.closeCamera();
    }
}

