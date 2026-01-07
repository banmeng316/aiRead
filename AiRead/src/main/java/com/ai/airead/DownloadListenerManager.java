package com.ai.airead;

import android.util.Log;
import com.visiontalk.vtbrsdk.listener.IDownloadListener;

/**
 * 下载监听器管理器
 * 负责创建和管理下载监听器
 */
public class DownloadListenerManager {
    private static final String TAG = "AuthCodeHandler";
    private static AiReadCallbacks.DownloadCallback mExternalCallback = null;
    private static IDownloadListener mInternalDownloadListener = null;

    /**
     * 设置外部回调监听器
     * @param callback 外部回调接口
     */
    public static void setExternalCallback(AiReadCallbacks.DownloadCallback callback) {
        mExternalCallback = callback;
    }

    /**
     * 创建内部下载监听器
     * @return IDownloadListener实例
     */
    public static IDownloadListener createDownloadListener() {
        if (mInternalDownloadListener == null) {
            mInternalDownloadListener = new IDownloadListener() {
                @Override
                public void onDownloadPrepare(int downloadId, boolean isForeground) {
                    Log.d(TAG, "[步骤] 下载准备，downloadId=" + downloadId);
                    // 调用外部回调
                    if (mExternalCallback != null) {
                        mExternalCallback.onDownloadPrepare(downloadId, isForeground);
                    }
                }

                @Override
                public void onDownloadStart(int downloadId, boolean isForeground) {
                    Log.d(TAG, "[步骤] 下载开始，downloadId=" + downloadId);
                    // 调用外部回调
                    if (mExternalCallback != null) {
                        mExternalCallback.onDownloadStart(downloadId, isForeground);
                    }
                }

                @Override
                public void onDownloading(int progress, int downloadId, boolean isForeground) {
                    Log.d(TAG, "[步骤] 下载中，progress=" + progress + "%, downloadId=" + downloadId);
                    // 调用外部回调
                    if (mExternalCallback != null) {
                        mExternalCallback.onDownloading(progress, downloadId, isForeground);
                    }
                }

                @Override
                public void onDownloadEnd(int downloadId, boolean isForeground) {
                    Log.d(TAG, "[步骤] 下载完成，downloadId=" + downloadId);
                    // 调用外部回调
                    if (mExternalCallback != null) {
                        mExternalCallback.onDownloadEnd(downloadId, isForeground);
                    }
                }

                @Override
                public void onDownloadFail(int downloadId, boolean isForeground) {
                    Log.w(TAG, "[步骤] 下载失败，downloadId=" + downloadId);
                    // 调用外部回调
                    if (mExternalCallback != null) {
                        mExternalCallback.onDownloadFail(downloadId, isForeground);
                    }
                }

                @Override
                public void onUnzipStart(int downloadId, boolean isForeground) {
                    Log.d(TAG, "[步骤] 解压开始，downloadId=" + downloadId);
                    // 调用外部回调
                    if (mExternalCallback != null) {
                        mExternalCallback.onUnzipStart(downloadId, isForeground);
                    }
                }

                @Override
                public boolean onUnzipComplete(int downloadId, boolean isForeground) {
                    Log.d(TAG, "[步骤] 解压完成，downloadId=" + downloadId);
                    // 先调用外部回调
                    boolean handled = false;
                    if (mExternalCallback != null) {
                        handled = mExternalCallback.onUnzipComplete(downloadId, isForeground);
                    }
                    // 如果外部回调返回true表示已处理，则不继续内部处理
                    if (!handled) {
                        return BookPageManager.handleUnzipComplete(isForeground);
                    }
                    return handled;
                }

                @Override
                public void onUnzipError(int i, String s, boolean b) {
                    Log.w(TAG, "[步骤] 解压失败，code=" + i + ", msg=" + s);
                    // 调用外部回调
                    if (mExternalCallback != null) {
                        mExternalCallback.onUnzipError(i, s, b);
                    }
                }
            };
        }
        return mInternalDownloadListener;
    }
}

