package com.ai.airead;

import android.util.Log;
import com.visiontalk.vtbrsdk.VTBRSDKManager;
import com.visiontalk.vtbrsdk.audio.base.PageAudio;
import com.visiontalk.basesdk.service.basecloud.entity.BookInfoEntity;
import com.visiontalk.basesdk.api.mode.VTBRBookDataModel;

/**
 * 书籍页面管理器
 * 负责书籍页面状态管理、页面切换检测和音频播放
 */
public class BookPageManager {
    private static final String TAG = "AuthCodeHandler";
    
    // 当前BookId
    private static int mCurBookId = -1;
    // 当前PageId
    private static int mCurPageId = -1;
    // 当前Page类型
    private static int mCurPageType = -1;
    
    private static VTBRSDKManager mVTBRSDKManager = null;

    /**
     * 设置VTBRSDKManager实例
     * @param manager VTBRSDKManager实例
     */
    public static void setVTBRSDKManager(VTBRSDKManager manager) {
        mVTBRSDKManager = manager;
    }

    /**
     * 设置当前书籍信息
     * @param data 书籍数据模型
     */
    public static void setCurBookInfo(VTBRBookDataModel data) {
        if (data == null) {
            Log.w(TAG, "[步骤13] 书籍数据为null");
            return;
        }
        mCurBookId = data.bookId;
        mCurPageId = data.pageId;
        mCurPageType = data.pageType;
        Log.d(TAG, "[步骤13] 设置当前书籍信息，bookId=" + mCurBookId + ", pageId=" + mCurPageId + ", pageType=" + mCurPageType);
    }
    
    /**
     * 判断是否是新书
     * @param bookId 书籍ID
     * @return true表示是新书，false表示不是新书
     */
    public static boolean isNewBook(int bookId) {
        return mCurBookId != bookId;
    }
    
    /**
     * 判断是否是新页
     * @param pageId 页面ID
     * @return true表示是新页，false表示不是新页
     */
    public static boolean isNewPage(int pageId) {
        return mCurPageId != pageId;
    }
    
    /**
     * 处理新页
     */
    public static void handleNewPage() {
        Log.d(TAG, "[步骤14] 处理新页");
    }
    
    /**
     * 播放页面音频
     */
    public static void playPageAudio() {
        if (mVTBRSDKManager == null) {
            Log.w(TAG, "[步骤15] VTBRSDKManager未设置，无法播放页面音频");
            return;
        }
        if (mCurBookId == -1 || mCurPageId == -1) {
            Log.w(TAG, "[步骤15] 书籍或页面信息不完整，无法播放");
            return;
        }
        try {
            Log.d(TAG, "[步骤15] 开始播放页面音频，bookId=" + mCurBookId + ", pageId=" + mCurPageId + ", pageType=" + mCurPageType);
            mVTBRSDKManager.playPageAudio(mCurBookId, mCurPageId, mCurPageType);
            Log.d(TAG, "[步骤15] 页面音频播放成功");
        } catch (Exception e) {
            Log.e(TAG, "[步骤15] 页面音频播放失败", e);
        }
    }

    /**
     * 处理识别成功的数据
     * @param data 书籍数据模型
     * @return true表示需要停止后续处理，false表示继续处理
     */
    public static boolean handleRecognizeSuccess(VTBRBookDataModel data) {
        if (data == null) {
            return false;
        }
        
        boolean isNew = isNewBook(data.bookId) || isNewPage(data.pageId);
        setCurBookInfo(data);
        
        // 如果是新书或新页，处理新页逻辑
        if (isNew) {
            if (isNewBook(data.bookId)) {
                Log.d(TAG, "[步骤13] 识别到新书");
                // 新书处理：停止所有音频
                if (mVTBRSDKManager != null) {
                    mVTBRSDKManager.stopAllAudio();
                }
            } else if (isNewPage(data.pageId)) {
                Log.d(TAG, "[步骤13] 识别到新页");
                handleNewPage();
            }
            
            // 播放页面音频
            playPageAudio();
        }
        
        // 返回false表示不阻止后续处理
        return false;
    }

    /**
     * 处理解压完成事件
     * @param isForeground 是否在前台
     */
    public static boolean handleUnzipComplete(boolean isForeground) {
        Log.d(TAG, "[步骤] 解压完成，isForeground=" + isForeground);
        if (isForeground && mCurBookId != -1 && mCurPageId != -1) {
            // 停止所有音频
            if (mVTBRSDKManager != null) {
                mVTBRSDKManager.stopAllAudio();
            }
            // 播放页面音频
            playPageAudio();
        }
        return false;
    }

    /**
     * 处理获取页面音频事件
     * @param pageAudio 页面音频
     * @return true表示已处理不需要SDK自动播放，false表示让SDK自动播放
     */
    public static boolean handleGetPageAudio(PageAudio pageAudio) {
        Log.d(TAG, "[步骤] 获取页面音频");
        return false;
    }

    /**
     * 获取当前书籍ID
     * @return 当前书籍ID
     */
    public static int getCurBookId() {
        return mCurBookId;
    }

    /**
     * 获取当前页面ID
     * @return 当前页面ID
     */
    public static int getCurPageId() {
        return mCurPageId;
    }

    /**
     * 获取当前页面类型
     * @return 当前页面类型
     */
    public static int getCurPageType() {
        return mCurPageType;
    }

    /**
     * 重置当前书籍和页面信息
     */
    public static void reset() {
        Log.d(TAG, "[步骤] 重置书籍和页面信息");
        mCurBookId = -1;
        mCurPageId = -1;
        mCurPageType = -1;
        Log.d(TAG, "[步骤] 书籍和页面信息已重置");
    }
}

