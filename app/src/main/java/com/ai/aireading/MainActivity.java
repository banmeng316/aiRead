package com.ai.aireading;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ai.aireading.activity.ScanActivity;
import com.ai.aireading.activity.MainU3dActivity;
import com.ai.airead.AuthCodeHandler;
import com.ai.airead.utils.SharedPrefsUtil;
import android.text.TextUtils;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        AuthCodeHandler.initialize(this);
        // 进入首页时初始化 AiRead 模块
        Log.d(TAG, "onCreate: 初始化 AiRead 模块");
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 检查是否已有授权，如果有则直接跳转到阅读页面
        checkAuthAndNavigate();

        // 添加启动二维码扫描的按钮
        Button scanButton = findViewById(R.id.scan_button);
        if (scanButton != null) {
            scanButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "用户点击扫描按钮，启动ScanActivity");
                    Intent intent = new Intent(MainActivity.this, ScanActivity.class);
                    startActivity(intent);
                }
            });
        } else {
            Log.w(TAG, "扫描按钮未找到");
        }
    }

    /**
     * 检查授权状态，如果已有授权则直接跳转到阅读页面
     */
    private void checkAuthAndNavigate() {
        boolean hasAuthFlag = SharedPrefsUtil.getAppAuthFlag(this);
        String license = SharedPrefsUtil.getLicense(this);
        
        Log.d(TAG, "checkAuthAndNavigate: 检查授权状态");
        Log.d(TAG, "授权标志: " + hasAuthFlag);
        Log.d(TAG, "授权码是否存在: " + (!TextUtils.isEmpty(license)));
        
        // 如果已有授权标志且授权码不为空，直接跳转到阅读页面
        if (hasAuthFlag && !TextUtils.isEmpty(license)) {
            Log.d(TAG, "checkAuthAndNavigate: 检测到已有授权，直接跳转到阅读页面");
            Intent intent = new Intent(MainActivity.this, MainU3dActivity.class);
            startActivity(intent);
            // 关闭当前首页，避免用户按返回键回到首页
            finish();
        } else {
            Log.d(TAG, "checkAuthAndNavigate: 未检测到授权，停留在首页等待用户扫码");
        }
    }
}