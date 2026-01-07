package com.ai.aireading.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.ai.airead.AiReadCallbacks;
import com.ai.airead.AuthCodeHandler;
import com.ai.aireading.R;
import com.ai.aireading.view.zxing.ZXingView;
import com.ai.aireading.view.zxing.core.BarcodeType;
import com.ai.aireading.view.zxing.core.BGAQRCodeUtil;
import com.ai.aireading.view.zxing.core.QRCodeView;

public class ScanActivity extends AppCompatActivity implements QRCodeView.Delegate {

    private static final String TAG = "ScanActivity";
    private static final int REQUEST_CODE_CHOOSE_QRCODE_FROM_GALLERY = 666;

    public static final int REQUEST_CODE_SCAN = 0X01;

    private ZXingView viewfinderView;
    private ImageView iv_photo;
    private ImageView iv_back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: 初始化扫描Activity");
        
        // 启用二维码扫描的调试日志
        BGAQRCodeUtil.setDebug(true);
        Log.d(TAG, "已启用二维码扫描调试模式");
        
        setContentView(R.layout.activity_scan);

        initUI();
        checkCameraPermissions();
    }

    private void initUI() {
        Log.d(TAG, "initUI: 初始化UI组件");
        viewfinderView = findViewById(R.id.viewfinderView);
        iv_photo = findViewById(R.id.iv_photo);
        iv_back = findViewById(R.id.iv_back);

        iv_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "用户点击返回按钮");
                finish();
            }
        });

        viewfinderView.setDelegate(this);
        viewfinderView.getScanBoxView().setOnlyDecodeScanBoxArea(false);
        viewfinderView.setType(BarcodeType.TWO_DIMENSION, null);
        AuthCodeHandler.createVTBRSDKManager(this);

        iv_photo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "用户点击相册按钮");
                // TODO: 实现从相册选择图片功能
                Toast.makeText(ScanActivity.this, "从相册选择功能待实现", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static final int REQUEST_CAMERA_PERMISSION = 100;

    /**
     * 检测拍摄权限
     */
    private void checkCameraPermissions() {
        Log.d(TAG, "checkCameraPermissions: 检查相机权限");
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            // 权限未授予，请求权限
            Log.d(TAG, "checkCameraPermissions: 相机权限未授予，请求权限");
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
        } else {
            // 权限已授予，开始扫描
            Log.d(TAG, "checkCameraPermissions: 相机权限已授予，开始扫描");
            viewfinderView.startSpot();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // 权限已授予
                Log.d(TAG, "onRequestPermissionsResult: 相机权限已授予");
                viewfinderView.startSpot();
            } else {
                // 权限被拒绝
                Log.w(TAG, "onRequestPermissionsResult: 相机权限被拒绝");
                Toast.makeText(this, "拒绝相机权限，相机打开失败", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Activity恢复，启动扫描");
        new Thread(() -> {
            Log.d(TAG, "onResume: 在后台线程启动扫描");
            viewfinderView.startSpot();
        }).start();
        viewfinderView.showScanRect();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: Activity暂停，停止扫描");
        // 停止相机
        viewfinderView.stopCamera();
        viewfinderView.stopSpot();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Activity销毁，释放资源");
        viewfinderView.onDestroy(); // 销毁二维码扫描控件
    }

    @Override
    public void onScanQRCodeSuccess(String result) {
        Log.d(TAG, "========== 扫描成功 ==========");
        Log.d(TAG, "onScanQRCodeSuccess: 收到扫描结果");
        Log.d(TAG, "扫描结果内容: " + result);
        Log.d(TAG, "扫描结果长度: " + (result != null ? result.length() : 0));
        Log.d(TAG, "扫描结果是否为空: " + TextUtils.isEmpty(result));
        
        viewfinderView.stopSpot();
        
        if (TextUtils.isEmpty(result)) {
            Log.w(TAG, "onScanQRCodeSuccess: 扫描结果为空，重新开始扫描");
            viewfinderView.startSpot();
            return;
        }

        // 处理扫描结果
        handleScanResult(result);
    }

    private void handleScanResult(String result) {
        Log.d(TAG, "handleScanResult: 开始处理扫描结果");
        Log.d(TAG, "原始扫描结果: " + result);
        
        // 提取授权码：从 qrcode= 后面提取
        String authCode = extractAuthCode(result);
        
        if (TextUtils.isEmpty(authCode)) {
            Log.w(TAG, "handleScanResult: 未能提取到授权码，使用原始结果");
            authCode = result;
        } else {
            Log.d(TAG, "提取到的授权码: " + authCode);
        }
        
        // 直接调用 getLicense 获取授权码，成功后跳转到主页面
        getLicense(authCode);
    }
    
    /**
     * 获取授权码（参考参考项目的 ScanActivity.getLicense 方法）
     * @param code 授权码
     */
    private void getLicense(String code) {
        Log.d(TAG, "getLicense: 开始获取授权码，code=" + code);
        
        AuthCodeHandler.getLicense(this, code, new AiReadCallbacks.LicenseCallback() {
            @Override
            public void onSuccess(String license) {
                Log.d(TAG, "getLicense: 授权成功，license=" + license);
                // 授权成功后跳转到主页面
                runOnUiThread(() -> {
                    Intent intent = new Intent(ScanActivity.this, MainU3dActivity.class);
                    startActivity(intent);
                    // 关闭当前扫描页面和之前的页面
                    finish();
                });
            }

            @Override
            public void onFail(int errorCode, String errorMsg) {
                Log.e(TAG, "getLicense: 授权失败 - code=" + errorCode + ", msg=" + errorMsg);
                // 授权失败，显示错误提示，继续扫描
                runOnUiThread(() -> {
                    Toast.makeText(ScanActivity.this, "授权失败：" + errorMsg, Toast.LENGTH_LONG).show();
                    // 重新开始扫描
                    viewfinderView.startSpot();
                });
            }
        });
    }

    /**
     * 从扫描结果中提取授权码
     * 支持格式：http://weixin.qq.com/r/xxx?qrcode=授权码
     * 或者直接包含 qrcode=授权码 的字符串
     * 
     * @param scanResult 扫描结果
     * @return 授权码，如果提取失败返回null
     */
    private String extractAuthCode(String scanResult) {
        if (TextUtils.isEmpty(scanResult)) {
            Log.w(TAG, "extractAuthCode: 扫描结果为空");
            return null;
        }

        Log.d(TAG, "extractAuthCode: 开始提取授权码，原始内容: " + scanResult);
        
        // 方法1: 查找 qrcode= 参数
        String qrcodeParam = "qrcode=";
        int qrcodeIndex = scanResult.indexOf(qrcodeParam);
        if (qrcodeIndex >= 0) {
            int startIndex = qrcodeIndex + qrcodeParam.length();
            // 查找参数结束位置（可能是&、#或字符串结尾）
            int endIndex = scanResult.length();
            int andIndex = scanResult.indexOf("&", startIndex);
            int hashIndex = scanResult.indexOf("#", startIndex);
            
            if (andIndex > 0 && andIndex < endIndex) {
                endIndex = andIndex;
            }
            if (hashIndex > 0 && hashIndex < endIndex) {
                endIndex = hashIndex;
            }
            
            String authCode = scanResult.substring(startIndex, endIndex);
            Log.d(TAG, "extractAuthCode: 从qrcode参数提取到授权码: " + authCode);
            return authCode;
        }
        
        // 方法2: 如果包含 = 号，取最后一个 = 后面的内容（兼容参考代码的逻辑）
        if (scanResult.contains("=")) {
            String[] split = scanResult.split("=");
            if (split.length > 1) {
                String authCode = split[split.length - 1];
                // 移除可能的URL片段标识符
                if (authCode.contains("#")) {
                    authCode = authCode.substring(0, authCode.indexOf("#"));
                }
                if (authCode.contains("&")) {
                    authCode = authCode.substring(0, authCode.indexOf("&"));
                }
                Log.d(TAG, "extractAuthCode: 从=号分割提取到授权码: " + authCode);
                return authCode;
            }
        }
        
        Log.w(TAG, "extractAuthCode: 未能提取到授权码");
        return null;
    }

    @Override
    public void onCameraAmbientBrightnessChanged(boolean isDark) {
        // 环境亮度变化回调
        Log.d(TAG, "onCameraAmbientBrightnessChanged: 环境亮度变化，是否变暗=" + isDark);
    }

    @Override
    public void onScanQRCodeOpenCameraError() {
        Log.e(TAG, "onScanQRCodeOpenCameraError: 打开相机失败");
        Toast.makeText(this, "打开相机失败", Toast.LENGTH_SHORT).show();
    }
}

