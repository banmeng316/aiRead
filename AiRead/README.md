# AiRead 模块使用说明

AiRead 是基于 VisionTalk VTBR SDK 的阅读识别封装模块，提供授权、SDK 初始化、相机控制、识别回调、下载回调以及音频播放等一站式接口，主要入口类为 `AuthCodeHandler`，回调接口集中在 `AiReadCallbacks`。

## 集成方式
- `settings.gradle` 中已包含 `:AiRead`；在主工程依赖 `implementation project(":AiRead")`（示例见 `app/build.gradle`）。
- 模块默认 `compileSdk=36`，`minSdk=22`，如需修改自行在 `AiRead/build.gradle` 调整。
- 内部依赖的 AAR 位于 `AiRead/libs/`，编译时自动引用；无需额外仓库配置。
- 需要的权限：相机（扫码/取景），网络（拉取授权/资源），音频播放使用系统权限即可。

## 快速使用流程
1) **初始化基础 SDK**  
   在应用入口（如 `Application` 或首页 Activity）调用：  
   ```java
   AuthCodeHandler.initialize(activity);
   ```

2) **获取 License（扫码后的授权码）**  
   扫码得到 `authCode` 后调用：  
   ```java
   AuthCodeHandler.getLicense(context, authCode, new AiReadCallbacks.LicenseCallback() {
       @Override public void onSuccess(String license) { /* 跳转阅读页 */ }
       @Override public void onFail(int code, String msg) { /* 提示重试 */ }
   });
   ```
   成功后模块会自动缓存授权标记与 license。

3) **初始化阅读页所需组件**（参考 `app/src/main/java/com/ai/aireading/activity/MainU3dActivity`）
   ```java
   // 创建 SDK 与相机
   AuthCodeHandler.createVTBRSDKManager(this);
   AuthCodeHandler.createCameraCtrl(this);

   // 可选：设置初始化/识别/下载/音频回调
   AuthCodeHandler.setInitializeCallback(new AiReadCallbacks.InitializeCallback() { ... });
   AuthCodeHandler.setRecognizeCallback(new AiReadCallbacks.RecognizeCallback() { ... });
   AuthCodeHandler.setDownloadCallback(new AiReadCallbacks.DownloadCallback() { ... });
   AuthCodeHandler.setMusicPlayCompleteCallback(fileName -> { ... });

   // 使用缓存的 license 完成 SDK 初始化
   AuthCodeHandler.initializeVTBRSDKManager(license);
   ```

4) **绑定相机预览 Surface 并启动识别**  
   在预览控件的 `SurfaceHolder` 创建后：  
   ```java
   AuthCodeHandler.setCameraCtrlSurfaceHolder(holder);
   AuthCodeHandler.openCamera();       // 打开相机
   AuthCodeHandler.startRecognize();   // 开始码识别与播音
   ```
   Surface 销毁时调用 `AuthCodeHandler.setCameraCtrlSurfaceHolder(null);` 并关闭相机。

5) **页面生命周期清理**  
   - `onPause()` 调用 `AuthCodeHandler.pause();`（停止识别、关闭相机、停止音频）。  
   - `onDestroy()` 调用 `AuthCodeHandler.releaseAll();` 彻底释放资源。

## 常用回调提示
- 识别流程：实现 `AiReadCallbacks.RecognizeCallback`，可在 `onRecognizeSuccess`、`onGetBookInfoSuccess`、`onGetPageAudio` 中接管默认行为（返回 `true` 表示已处理）。
- 下载流程：实现 `AiReadCallbacks.DownloadCallback` 监控下载与解压，若在 `onUnzipComplete` 返回 `true` 则阻止模块默认的自动播音。
- 音频播放：`AiReadCallbacks.MusicPlayCompleteCallback` 可获知 assets 音频播放完毕事件。

## 关键入口一览
- 授权与初始化：`AuthCodeHandler.initialize(...)`、`AuthCodeHandler.getLicense(...)`、`AuthCodeHandler.initializeVTBRSDKManager(...)`
- 相机与识别：`AuthCodeHandler.createCameraCtrl(...)`、`setCameraCtrlSurfaceHolder(...)`、`openCamera()`、`startRecognize()`
- 资源管理：`AuthCodeHandler.pause()`、`AuthCodeHandler.releaseAll()`

如需更详细的调用范例，可直接参考示例页面 `MainU3dActivity` 与 `ScanActivity` 的实现。

