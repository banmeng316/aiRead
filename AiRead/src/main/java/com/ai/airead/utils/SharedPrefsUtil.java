package com.ai.airead.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPreferences工具类
 * 用于统一管理应用中的本地数据存储，包括授权信息、用户配置、设备信息等
 * 
 * Author: liyixing
 * Time: 2019-05-28    17:53
 */
public class SharedPrefsUtil {

    // SharedPreferences文件名
    private static final String FILE_NAME = "AuthCodeHandler";

    // 各种配置项的Key
    private static final String KEY_TIME_MILLIS = "timeMillis";
    private static final String KEY_LICENSE = "license";
    private static final String KEY_U_DEVICEID = "u_deviceid";
    private static final String KEY_REGIST_QRCOD = "RegistQRCod";
    private static final String KEY_APP_AUTH_FLAG = "appAuth";
    private static final String KEY_CODE = "code";
    private static final String KEY_TOKEN = "token";
    private static final String IS_Bind_DEVICE = "is_bind_device";
    private static final String KEY_ACCESSTOKEN = "accessToken";


    // ================ License相关 ======================

    /**
     * 保存授权许可证（License）
     * 用于存储应用的授权许可证字符串，通常通过二维码扫描获取
     *
     * @param context 上下文对象
     * @param license 授权许可证字符串
     */
    public static void setLicense(Context context, String license) {
        putString(context, KEY_LICENSE, license);
    }

    /**
     * 获取授权许可证（License）
     * 返回之前保存的授权许可证，如果不存在则返回空字符串
     *
     * @param context 上下文对象
     * @return 授权许可证字符串，不存在时返回空字符串
     */
    public static String getLicense(Context context) {
        return getString(context, KEY_LICENSE, "");
    }

    // ================ 设备ID相关 ======================

    /**
     * 保存用户设备ID
     * 用于存储用户的唯一设备标识符
     *
     * @param context 上下文对象
     * @param u_deviceid 用户设备ID字符串
     */
    public static void setUDeviceid(Context context, String u_deviceid) {
        putString(context, KEY_U_DEVICEID, u_deviceid);
    }

    /**
     * 获取用户设备ID
     * 返回之前保存的用户设备ID，如果不存在则返回空字符串
     *
     * @param context 上下文对象
     * @return 用户设备ID字符串，不存在时返回空字符串
     */
    public static String getUDeviceid(Context context) {
        return getString(context, KEY_U_DEVICEID, "");
    }

    // ================ Token相关 ======================

    /**
     * 保存Token
     * 用于存储应用的认证令牌
     *
     * @param context 上下文对象
     * @param token Token字符串
     */
    public static void setToken(Context context, String token) {
        putString(context, KEY_TOKEN, token);
    }

    /**
     * 获取Token
     * 返回之前保存的Token，如果不存在则返回空字符串
     *
     * @param context 上下文对象
     * @return Token字符串，不存在时返回空字符串
     */
    public static String getToken(Context context) {
        return getString(context, KEY_TOKEN, "");
    }

    /**
     * 保存访问令牌（AccessToken）
     * 用于存储API访问令牌，通常用于网络请求认证
     *
     * @param context 上下文对象
     * @param token 访问令牌字符串
     */
    public static void setAccessToken(Context context, String token) {
        putString(context, KEY_ACCESSTOKEN, token);
    }

    /**
     * 获取访问令牌（AccessToken）
     * 返回之前保存的访问令牌，如果不存在则返回空字符串
     *
     * @param context 上下文对象
     * @return 访问令牌字符串，不存在时返回空字符串
     */
    public static String getAccessToken(Context context) {
        return getString(context, KEY_ACCESSTOKEN, "");
    }

    // ================ 二维码注册相关 ======================

    /**
     * 保存注册二维码
     * 用于存储设备注册时使用的二维码信息
     *
     * @param context 上下文对象
     * @param qrcode 二维码字符串
     */
    public static void setRegistQRCode(Context context, String qrcode) {
        putString(context, KEY_REGIST_QRCOD, qrcode);
    }

    /**
     * 获取注册二维码
     * 返回之前保存的注册二维码，如果不存在则返回空字符串
     *
     * @param context 上下文对象
     * @return 注册二维码字符串，不存在时返回空字符串
     */
    public static String getRegistQRCod(Context context) {
        return getString(context, KEY_REGIST_QRCOD, "");
    }

    // ================ 授权码相关 ======================

    /**
     * 获取授权码
     * 返回之前保存的授权码，如果不存在则返回空字符串
     *
     * @param context 上下文对象
     * @return 授权码字符串，不存在时返回空字符串
     */
    public static String getCode(Context context) {
        return getString(context, KEY_CODE, "");
    }

    /**
     * 保存授权码
     * 用于存储二维码扫描或其他方式获取的授权码
     *
     * @param context 上下文对象
     * @param code 授权码字符串
     */
    public static void setCode(Context context, String code) {
        putString(context, KEY_CODE, code);
    }

    // ================ 应用授权标志相关 ======================

    /**
     * 获取应用授权标志
     * 返回应用是否已通过授权验证，默认为false（未授权）
     *
     * @param context 上下文对象
     * @return true表示已授权，false表示未授权（默认值）
     */
    public static boolean getAppAuthFlag(Context context) {
        return getBoolean(context, KEY_APP_AUTH_FLAG, false);
    }

    /**
     * 保存应用授权标志
     * 设置应用是否已通过授权验证
     *
     * @param context 上下文对象
     * @param value true表示已授权，false表示未授权
     */
    public static void setAppAuthFlag(Context context, boolean value) {
        putBoolean(context, KEY_APP_AUTH_FLAG, value);
    }

  
    // ================ 时间相关 ======================

    /**
     * 保存时间戳（毫秒）
     * 用于记录某个特定时间点，例如上次使用时间、上次同步时间等
     *
     * @param context 上下文对象
     * @param todayTimeMillis 时间戳（毫秒）
     */
    public static void setTimeMillis(Context context, long todayTimeMillis) {
        putLong(context, KEY_TIME_MILLIS, todayTimeMillis);
    }

    /**
     * 获取时间戳（毫秒）
     * 返回之前保存的时间戳，如果不存在则返回默认值1543200000
     *
     * @param context 上下文对象
     * @return 时间戳（毫秒），不存在时返回默认值1543200000
     */
    public static long getTimeMillis(Context context) {
        return getLong(context, KEY_TIME_MILLIS, 1543200000);
    }

    // ================ 设备绑定相关 ======================

    /**
     * 获取设备绑定状态
     * 返回设备是否已绑定，默认为false（未绑定）
     *
     * @param context 上下文对象
     * @return true表示已绑定设备，false表示未绑定（默认值）
     */
    public static boolean getIsBindDevice(Context context) {
        return getBoolean(context, IS_Bind_DEVICE, false);
    }

    /**
     * 保存设备绑定状态
     * 设置设备是否已绑定
     *
     * @param context 上下文对象
     * @param agreement true表示已绑定，false表示未绑定
     */
    public static void setIsBindDevice(Context context, boolean agreement) {
        putBoolean(context, IS_Bind_DEVICE, agreement);
    }


    // ================ 内部工具方法 ======================

    /**
     * 获取String类型的数据
     * 
     * @param context 上下文对象
     * @param key 存储的键名
     * @param defValue 默认值
     * @return 存储的字符串值，不存在时返回默认值
     */
    private static String getString(Context context, String key, String defValue) {
        SharedPreferences sharedPrefs = context.getApplicationContext().getSharedPreferences(
                FILE_NAME, Context.MODE_PRIVATE);
        return sharedPrefs.getString(key, defValue);
    }

    /**
     * 保存String类型的数据
     * 
     * @param context 上下文对象
     * @param key 存储的键名
     * @param value 要保存的字符串值
     */
    private static void putString(Context context, String key, String value) {
        SharedPreferences sharedPrefs = context.getApplicationContext().getSharedPreferences(
                FILE_NAME, Context.MODE_PRIVATE);
        sharedPrefs.edit()
                .putString(key, value)
                .apply();
    }

    /**
     * 获取Boolean类型的数据
     * 
     * @param context 上下文对象
     * @param key 存储的键名
     * @param defValue 默认值
     * @return 存储的布尔值，不存在时返回默认值
     */
    private static boolean getBoolean(Context context, String key, boolean defValue) {
        SharedPreferences sharedPrefs = context.getApplicationContext().getSharedPreferences(
                FILE_NAME, Context.MODE_PRIVATE);
        return sharedPrefs.getBoolean(key, defValue);
    }

    /**
     * 保存Boolean类型的数据
     * 
     * @param context 上下文对象
     * @param key 存储的键名
     * @param value 要保存的布尔值
     */
    private static void putBoolean(Context context, String key, boolean value) {
        SharedPreferences sharedPrefs = context.getApplicationContext().getSharedPreferences(
                FILE_NAME, Context.MODE_PRIVATE);
        sharedPrefs.edit()
                .putBoolean(key, value)
                .apply();
    }

    /**
     * 获取Int类型的数据
     * 
     * @param context 上下文对象
     * @param key 存储的键名
     * @param defValue 默认值
     * @return 存储的整数值，不存在时返回默认值
     */
    private static int getInt(Context context, String key, int defValue) {
        SharedPreferences sharedPrefs = context.getApplicationContext().getSharedPreferences(
                FILE_NAME, Context.MODE_PRIVATE);
        return sharedPrefs.getInt(key, defValue);
    }

    /**
     * 保存Int类型的数据
     * 
     * @param context 上下文对象
     * @param key 存储的键名
     * @param value 要保存的整数值
     */
    private static void putInt(Context context, String key, int value) {
        SharedPreferences sharedPrefs = context.getApplicationContext().getSharedPreferences(
                FILE_NAME, Context.MODE_PRIVATE);
        sharedPrefs.edit()
                .putInt(key, value)
                .apply();
    }

    /**
     * 获取Long类型的数据
     * 
     * @param context 上下文对象
     * @param key 存储的键名
     * @param defValue 默认值
     * @return 存储的长整数值，不存在时返回默认值
     */
    private static long getLong(Context context, String key, long defValue) {
        SharedPreferences sharedPrefs = context.getApplicationContext().getSharedPreferences(
                FILE_NAME, Context.MODE_PRIVATE);
        return sharedPrefs.getLong(key, defValue);
    }

    /**
     * 保存Long类型的数据
     * 
     * @param context 上下文对象
     * @param key 存储的键名
     * @param value 要保存的长整数值
     */
    private static void putLong(Context context, String key, long value) {
        SharedPreferences sharedPrefs = context.getApplicationContext().getSharedPreferences(
                FILE_NAME, Context.MODE_PRIVATE);
        sharedPrefs.edit()
                .putLong(key, value)
                .apply();
    }
}
