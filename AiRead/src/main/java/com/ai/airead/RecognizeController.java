package com.ai.airead;

import android.util.Log;
import com.visiontalk.vtbrsdk.VTBRSDKManager;
import com.visiontalk.vtbrsdk.listener.IRecognizeListener;
import com.visiontalk.basesdk.api.mode.VTBRBookDataModel;
import com.visiontalk.basesdk.service.basecloud.entity.BookInfoEntity;
import com.visiontalk.vtbrsdk.audio.base.PageAudio;

/**
 * 识别控制器
 * 负责识别功能的启动、停止和监听处理
 */
public class RecognizeController {
    private static final String TAG = "AuthCodeHandler";
    private static IRecognizeListener mInternalRecognizeListener = null;
    private static AiReadCallbacks.RecognizeCallback mExternalCallback = null;

    /**
     * 设置外部回调监听器
     * @param callback 外部回调接口
     */
    public static void setExternalCallback(AiReadCallbacks.RecognizeCallback callback) {
        mExternalCallback = callback;
    }

    /**
     * 创建内部识别监听器
     * @return IRecognizeListener实例
     */
    public static IRecognizeListener createRecognizeListener() {
        if (mInternalRecognizeListener == null) {
            mInternalRecognizeListener = new IRecognizeListener() {
                @Override
                public boolean onRecognizeSuccess(VTBRBookDataModel data) {
                    Log.d(TAG, "[步骤12] 识别成功");
                    // 先调用外部回调
                    boolean handled = false;
                    if (mExternalCallback != null) {
                        handled = mExternalCallback.onRecognizeSuccess(data);
                    }
                    // 如果外部回调返回true表示已处理，则不继续内部处理
                    if (!handled) {
                        return BookPageManager.handleRecognizeSuccess(data);
                    }
                    return handled;
                }

                @Override
                public void onRecognizeFail(int code, int baseBookId, String msg) {
                    Log.w(TAG, "[步骤12] 识别失败，code=" + code + ", baseBookId=" + baseBookId + ", msg=" + msg);
                    // 调用外部回调
                    if (mExternalCallback != null) {
                        mExternalCallback.onRecognizeFail(code, baseBookId, msg);
                    }
                }

                @Override
                public boolean onGetBookInfoSuccess(BookInfoEntity bookInfoEntity, boolean b) {
                    // 先调用外部回调
                    if (mExternalCallback != null) {
                        return mExternalCallback.onGetBookInfoSuccess(bookInfoEntity, b);
                    }
                    return false;
                }

                @Override
                public void onGetBookInfoFail(int code, String msg) {
                    Log.w(TAG, "onGetBookInfoFail: 获取书籍信息失败, code=" + code + ", msg=" + msg);
                    // 调用外部回调
                    if (mExternalCallback != null) {
                        mExternalCallback.onGetBookInfoFail(code, msg);
                    }
                }

                @Override
                public boolean onGetPageAudio(PageAudio pageAudio) {
                    // 先调用外部回调
                    boolean handled = false;
                    if (mExternalCallback != null) {
                        handled = mExternalCallback.onGetPageAudio(pageAudio);
                    }
                    // 如果外部回调返回true表示已处理，则不继续内部处理
                    if (!handled) {
                        return BookPageManager.handleGetPageAudio(pageAudio);
                    }
                    return handled;
                }
            };
        }
        return mInternalRecognizeListener;
    }

    /**
     * 开始识别码
     */
    public static void startRecognize() {
        VTBRSDKManager manager = VTBRSDKWrapper.getInstance();
        if (manager == null) {
            Log.w(TAG, "[步骤11] VTBRSDKManager未创建，无法开始识别");
            return;
        }
        try {
            Log.d(TAG, "[步骤11] 开始识别码");
            manager.startRecognize();
            Log.d(TAG, "[步骤11] 识别码启动成功");
        } catch (Exception e) {
            Log.e(TAG, "[步骤11] 识别码启动失败", e);
        }
    }

    /**
     * 停止识别码
     */
    public static void stopRecognize() {
        VTBRSDKManager manager = VTBRSDKWrapper.getInstance();
        if (manager == null) {
            Log.w(TAG, "[步骤] VTBRSDKManager未创建，无法停止识别");
            return;
        }
        try {
            Log.d(TAG, "[步骤] 停止识别码");
            manager.stopRecognize();
            Log.d(TAG, "[步骤] 识别码停止成功");
        } catch (Exception e) {
            Log.e(TAG, "[步骤] 识别码停止失败", e);
        }
    }
}

