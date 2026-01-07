package com.ai.airead;

import com.visiontalk.basesdk.api.mode.VTBRBookDataModel;
import com.visiontalk.basesdk.service.basecloud.entity.BookInfoEntity;
import com.visiontalk.vtbrsdk.audio.base.PageAudio;

/**
 * AiRead模块回调接口定义
 * 包含所有模块状态回调接口
 */
public class AiReadCallbacks {

    // ============ License授权相关 ============

    /**
     * License获取回调接口
     */
    public interface LicenseCallback {
        /**
         * 授权成功回调
         * @param license 获取到的License
         */
        void onSuccess(String license);

        /**
         * 授权失败回调
         * @param errorCode 错误码
         * @param errorMsg 错误信息
         */
        void onFail(int errorCode, String errorMsg);
    }

    // ============ SDK初始化相关 ============

    /**
     * SDK初始化回调接口
     */
    public interface InitializeCallback {
        /**
         * 初始化成功回调
         */
        void onInitSuccess();

        /**
         * 初始化失败回调
         * @param errCode 错误码
         * @param msg 错误信息
         */
        void onInitFail(int errCode, String msg);
    }

    // ============ 识别相关 ============

    /**
     * 识别回调接口
     */
    public interface RecognizeCallback {
        /**
         * 识别成功回调
         * @param data 书籍数据模型
         * @return true表示已处理不需要后续处理，false表示继续后续处理
         */
        boolean onRecognizeSuccess(VTBRBookDataModel data);

        /**
         * 识别失败回调
         * @param code 错误码
         * @param baseBookId 书籍ID
         * @param msg 错误信息
         */
        void onRecognizeFail(int code, int baseBookId, String msg);

        /**
         * 获取书籍信息成功回调
         * @param bookInfoEntity 书籍信息实体
         * @param b 是否成功
         * @return true表示已处理，false表示未处理
         */
        boolean onGetBookInfoSuccess(BookInfoEntity bookInfoEntity, boolean b);

        /**
         * 获取书籍信息失败回调
         * @param code 错误码
         * @param msg 错误信息
         */
        void onGetBookInfoFail(int code, String msg);

        /**
         * 获取页面音频回调
         * @param pageAudio 页面音频
         * @return true表示已处理不需要SDK自动播放，false表示让SDK自动播放
         */
        boolean onGetPageAudio(PageAudio pageAudio);
    }

    // ============ 下载相关 ============

    /**
     * 下载回调接口
     */
    public interface DownloadCallback {
        /**
         * 下载准备回调
         * @param downloadId 下载ID
         * @param isForeground 是否在前台
         */
        void onDownloadPrepare(int downloadId, boolean isForeground);

        /**
         * 下载开始回调
         * @param downloadId 下载ID
         * @param isForeground 是否在前台
         */
        void onDownloadStart(int downloadId, boolean isForeground);

        /**
         * 下载中回调
         * @param progress 下载进度（百分比）
         * @param downloadId 下载ID
         * @param isForeground 是否在前台
         */
        void onDownloading(int progress, int downloadId, boolean isForeground);

        /**
         * 下载完成回调
         * @param downloadId 下载ID
         * @param isForeground 是否在前台
         */
        void onDownloadEnd(int downloadId, boolean isForeground);

        /**
         * 下载失败回调
         * @param downloadId 下载ID
         * @param isForeground 是否在前台
         */
        void onDownloadFail(int downloadId, boolean isForeground);

        /**
         * 解压开始回调
         * @param downloadId 下载ID
         * @param isForeground 是否在前台
         */
        void onUnzipStart(int downloadId, boolean isForeground);

        /**
         * 解压完成回调
         * @param downloadId 下载ID
         * @param isForeground 是否在前台
         * @return true表示已处理不需要后续处理，false表示继续后续处理
         */
        boolean onUnzipComplete(int downloadId, boolean isForeground);

        /**
         * 解压失败回调
         * @param code 错误码
         * @param msg 错误信息
         * @param isForeground 是否在前台
         */
        void onUnzipError(int code, String msg, boolean isForeground);
    }

    // ============ 音乐播放相关 ============

    /**
     * 音乐播放完成回调接口
     */
    public interface MusicPlayCompleteCallback {
        /**
         * 音频播放完成时调用
         * @param fileName 播放完成的音频文件名
         */
        void onPlayComplete(String fileName);
    }
}

