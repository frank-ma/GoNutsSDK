package com.nutsplay.nopagesdk.kernel;

import android.Manifest;
import android.app.Activity;
import android.app.backup.BackupManager;
import android.app.backup.RestoreObserver;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.Log;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingResult;
import com.facebook.FacebookSdk;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.nutsplay.nopagesdk.api.FbLoginListener;
import com.nutsplay.nopagesdk.api.GoogleLoginListener;
import com.nutsplay.nopagesdk.beans.InitParameter;
import com.nutsplay.nopagesdk.beans.PayResult;
import com.nutsplay.nopagesdk.beans.SDKInitModel;
import com.nutsplay.nopagesdk.beans.SDKLoginModel;
import com.nutsplay.nopagesdk.beans.SDKOrderModel;
import com.nutsplay.nopagesdk.beans.SDKResult;
import com.nutsplay.nopagesdk.beans.User;
import com.nutsplay.nopagesdk.beans.UserBindInfo;
import com.nutsplay.nopagesdk.beans.VerifyCodeResult;
import com.nutsplay.nopagesdk.callback.AgreementCallBack;
import com.nutsplay.nopagesdk.callback.BindFBCallback;
import com.nutsplay.nopagesdk.callback.BindGoogleCallback;
import com.nutsplay.nopagesdk.callback.BindResultCallBack;
import com.nutsplay.nopagesdk.callback.BindStatusCallBack;
import com.nutsplay.nopagesdk.callback.InitCallBack;
import com.nutsplay.nopagesdk.callback.InstallCallBack;
import com.nutsplay.nopagesdk.callback.LogOutCallBack;
import com.nutsplay.nopagesdk.callback.LoginCallBack;
import com.nutsplay.nopagesdk.callback.NetCallBack;
import com.nutsplay.nopagesdk.callback.PurchaseCallBack;
import com.nutsplay.nopagesdk.callback.RegisterCallBack;
import com.nutsplay.nopagesdk.callback.ResultCallBack;
import com.nutsplay.nopagesdk.callback.SDKGetSkuDetailsCallback;
import com.nutsplay.nopagesdk.callback.ShareResultCallBack;
import com.nutsplay.nopagesdk.callback.SocialBindCallBack;
import com.nutsplay.nopagesdk.facebook.FacebookUser;
import com.nutsplay.nopagesdk.manager.AIHelpManager;
import com.nutsplay.nopagesdk.manager.ApiManager;
import com.nutsplay.nopagesdk.manager.AppManager;
import com.nutsplay.nopagesdk.manager.GooglePayHelp;
import com.nutsplay.nopagesdk.manager.HelpShiftManager;
import com.nutsplay.nopagesdk.manager.InstallManager;
import com.nutsplay.nopagesdk.manager.NutsLoginManager;
import com.nutsplay.nopagesdk.manager.TrackingManager;
import com.nutsplay.nopagesdk.network.GsonUtils;
import com.nutsplay.nopagesdk.network.NetUtils;
import com.nutsplay.nopagesdk.ui.BindAccountDialog;
import com.nutsplay.nopagesdk.ui.BindEmailDialog;
import com.nutsplay.nopagesdk.ui.BindTipDialog;
import com.nutsplay.nopagesdk.ui.FBAppRequestActivity;
import com.nutsplay.nopagesdk.ui.FBLoginActivity;
import com.nutsplay.nopagesdk.ui.LoginOptionsDialog;
import com.nutsplay.nopagesdk.ui.PayWebActivity;
import com.nutsplay.nopagesdk.ui.ScreenShotActivity;
import com.nutsplay.nopagesdk.ui.UserAgreementDialog;
import com.nutsplay.nopagesdk.ui.UserCenterDialog;
import com.nutsplay.nopagesdk.utils.DeviceUtils;
import com.nutsplay.nopagesdk.utils.Installations;
import com.nutsplay.nopagesdk.utils.SDKGameUtils;
import com.nutsplay.nopagesdk.utils.encryption.AESUtils;
import com.nutsplay.nopagesdk.utils.encryption.RSAUtils;
import com.nutsplay.nopagesdk.utils.sputil.SPKey;
import com.nutsplay.nopagesdk.utils.sputil.SPManager;
import com.nutsplay.nopagesdk.utils.toast.SDKToast;
import com.nutsplay.nopagesdk.view.SDKProgressDialog;
import com.nutsplay.nopagesdk.view.SDKProgressEmptyDialog;
import com.nutspower.commonlibrary.utils.LogUtils;
import com.nutspower.commonlibrary.utils.StringUtils;

import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Created by frank-ma on 2019-09-19 10:05
 * Email: frankma9103@gmail.com
 * Desc:
 */
public class SDKManager {

    private static String TAG = "SDKManager";

    private volatile static SDKManager INSTANCE;

    private InitParameter initParameter;

    private Activity activity;

    private LoginCallBack loginCallBack;

    private PurchaseCallBack purchaseCallBack;

    private ShareResultCallBack shareResultCallBack;

    private ResultCallBack appRequestCallback;

    private SDKProgressDialog progressDialog;
    private SDKProgressEmptyDialog emptyDialog;

    private boolean initStatus = false;
    private boolean aiHelpInitStatus = false;
    private boolean isLogin = false;
    private BindResultCallBack bindResultCallBack;

    public static SDKManager getInstance() {
        if (INSTANCE == null) {
            synchronized (SDKManager.class) {
                if (null == INSTANCE) {
                    INSTANCE = new SDKManager();
                }
            }
        }
        return INSTANCE;
    }

    public BindResultCallBack getBindResultCallBack() {
        return bindResultCallBack;
    }

    public void setBindResultCallBack(BindResultCallBack bindResultCallBack) {
        this.bindResultCallBack = bindResultCallBack;
    }

    public InitParameter getInitParameter() {
        return initParameter;
    }

    public void setInitParameter(InitParameter initParameter) {
        this.initParameter = initParameter;
    }

    public LoginCallBack getLoginCallBack() {
        return loginCallBack;
    }

    public void setLoginCallBack(LoginCallBack loginCallBack) {
        this.loginCallBack = loginCallBack;
    }

    public Activity getActivity() {
        return activity;
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
    }

    public PurchaseCallBack getPurchaseCallBack() {
        return purchaseCallBack;
    }

    public void setPurchaseCallBack(PurchaseCallBack purchaseCallBack) {
        this.purchaseCallBack = purchaseCallBack;
    }

    public ShareResultCallBack getShareResultCallBack() {
        return shareResultCallBack;
    }

    public void setShareResultCallBack(ShareResultCallBack shareResultCallBack) {
        this.shareResultCallBack = shareResultCallBack;
    }

    public void setAutoLogin(boolean auto) {
        SPManager.getInstance(getActivity()).putBoolean(SPKey.key_sdk_auto, auto);
    }

    public boolean isAutoLogin() {
        return SPManager.getInstance(getActivity()).getBoolean(SPKey.key_sdk_auto, false);
    }

    public void setGuestLoginCount(int count) {
        SPManager.getInstance(getActivity()).putInt(SPKey.key_sdk_auto_guest_count, count);
    }

    public int getGuestLoginCount() {
        return SPManager.getInstance(getActivity()).getInt(SPKey.key_sdk_auto_guest_count, 0);
    }

    public User getUser() {
        return (User) SPManager.getInstance(getActivity()).getBean(SPKey.key_bean_data_user);
    }

    public void setUser(User user) {
        try {
            SPManager.getInstance(getActivity()).putBean(SPKey.key_bean_data_user, user);
            //通知备份管理器数据改变
            BackupManager backupManager = new BackupManager(getActivity());
            backupManager.dataChanged();

            //设置客服语言
            HelpShiftManager.setUser(user);

//            String codeStr = user.getSdkmemberType() + "|" + user.getTicket() + "|" + user.getUserName() + "|" + user.getUserId();
//            FileUtils.write2File(activity, NutsBase64.encode(codeStr));
//            FileUtils.write2File(activity, GsonUtils.tojsonString(user));
        } catch (Exception e) {
            //e.printStackTrace();
        }
    }

    public User getTempUser() {
        return (User) SPManager.getInstance(getActivity()).getBean(SPKey.key_bean_data_user_temp);
    }

    public void setTempUser(User token) {
        SPManager.getInstance(getActivity()).putBean(SPKey.key_bean_data_user_temp, token);
    }

    //备份用户信息
    public void backupUser() {
        if (getUser() != null) {
            setTempUser(getUser());
        }
    }

    //恢复用户信息
    public void restoreUser() {
        if (getTempUser() != null) {
            setLogin(true);
            setUser(getTempUser());
        }
    }

    public void restoreUserInfo() {
        BackupManager manager = new BackupManager(getActivity());
        manager.requestRestore(new RestoreObserver() {
            @Override
            public void restoreStarting(int numPackages) {
                super.restoreStarting(numPackages);
            }

            @Override
            public void onUpdate(int nowBeingRestored, String currentPackage) {
                super.onUpdate(nowBeingRestored, currentPackage);
            }

            @Override
            public void restoreFinished(int error) {
                super.restoreFinished(error);
            }
        });
    }

    public boolean isLogin() {
        return isLogin;
    }

    public void setLogin(boolean login) {
        isLogin = login;
    }

    public boolean isInitStatus() {
        return initStatus;
    }

    public void setInitStatus(boolean initStatus) {
        this.initStatus = initStatus;
    }

    public void showProgress(Activity activity) {
//        try {
//            if (null == progressDialog)
//                progressDialog = SDKProgressDialog.createProgressDialog(activity, "");
//            if (null != progressDialog && !progressDialog.isShowing()) {
//                progressDialog.show();
//                progressDialog.setCancelable(true);
//            }
//        } catch (Exception e) {
//            SDKManager.getInstance().sdkUploadLog("3", e.getMessage());
//            e.printStackTrace();
//        } finally {
//            SDKManager.getInstance().sdkUploadLog("4", "showProgress()");
//        }
    }

    public void showEmptyProgress(Activity activity) {
        try {
            if (null == emptyDialog) {
                emptyDialog = SDKProgressEmptyDialog.createProgrssDialog(activity);
            }
            if (null != emptyDialog && !emptyDialog.isShowing()) {
                emptyDialog.show();
                emptyDialog.setCancelable(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showProgress(Activity activity, String msg) {
        try {
            if (null == progressDialog) {
                progressDialog = SDKProgressDialog.createProgressDialog(activity, msg);
            }
            if (null != progressDialog && !progressDialog.isShowing()) {
                progressDialog.show();
                progressDialog.setCancelable(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void hideProgress() {
//        if (null != progressDialog && progressDialog.getWindow() != null) {
//            progressDialog.dismiss();
//            progressDialog = null;
//        }
    }

    public void hideEmptyProgress() {
        if (null != emptyDialog && emptyDialog.getWindow() != null) {
            emptyDialog.dismiss();
            emptyDialog = null;
        }
    }

    public void hideAllProgress() {
        hideProgress();
        hideEmptyProgress();
    }

    /**
     * 是不是通用UI版本
     *
     * @return
     */
    public int getUIVersion() {
//        if (getInitParameter() == null) return true;
//        return getInitParameter().getUIVersion() == 0;
        return getInitParameter().getUIVersion();
    }

    //*******************************************SDK接口*********************************************

    /**
     * 注册未读消息回调接口
     * @param onMessageArrivedCallback
     */
//    public void beforeInitSDK(ELvaChatServiceSdk.OnMessageArrivedCallback onMessageArrivedCallback){
//        try {
//            ELvaChatServiceSdk.setOnInitializedCallback(new ELvaChatServiceSdk.OnInitializationCallback() {
//                @Override
//                public void onInitialized() {
//                    //初始化完成
//                    System.out.println("AIHelp初始化完成");
//                }
//            });
//
//            if (onMessageArrivedCallback == null) return;
//            ELvaChatServiceSdk.setOnMessageArrivedCallback(onMessageArrivedCallback);
//        }catch (Exception e){
//            e.printStackTrace();
//        }
//    }


    /**
     * 初始化接口
     *
     * @param activity
     * @param initParameter
     * @param initCallBack
     */
    public void initSDK(Activity activity, InitParameter initParameter, InitCallBack initCallBack) {
        try {
            //注意：开始初始化了啊

            if (initCallBack == null) {
                System.out.println("initSDK failed:InitCallBack is null.");
                sdkUploadLog("1", "initSDK failed:InitCallBack is null.");
                return;
            }
            if (activity == null || initParameter == null) {
                sdkUploadLog("2", "activity == null || initParameter == null");
                initCallBack.onFailure(SDKConstant.ERROR, "activity == null || initParameter == null");
                return;
            }
            //初始化Firebase
//            FirebaseManager.getInstance().init(activity);
            //设置参数
            setActivity(activity);
            setInitParameter(initParameter);
            //开启Loading
//            showProgress(activity);
            //配置debug模式
            LogUtils.setIsDeBug(initParameter.isDebug());
            //向用户申请读取手机信息的权限
            DeviceUtils.checkPermission(activity);
            //初始化bugly
//            CrashReport.initCrashReport(activity.getApplicationContext(), initParameter.getBuglyId(), false);
//            if (initParameter.getBuglyChannel() != null && !initParameter.getBuglyChannel().isEmpty()) {
//                CrashReport.setAppChannel(activity.getApplicationContext(), initParameter.getBuglyChannel());
//            }
            //获取keyHash
            SDKGameUtils.getKeyHash(activity);
            //初始化客服系统
            AIHelpManager.initAiHelp(activity, initParameter);
            HelpShiftManager.setHelpShiftLan(initParameter.getLanguage());
            //初始化热云追踪
//            ReYunTraceManager.getInstance().init(activity,initParameter.getReyunAppID(),initParameter.isDebug());
            //获取公钥
            getPublicKey(activity, initCallBack);
        } catch (Exception e) {
            sdkUploadLog("11", e.getMessage());
            if (initCallBack != null)
                initCallBack.onFailure(SDKConstant.init_error, e.getMessage());
            hideProgress();
            e.printStackTrace();
        }
    }

    /**
     * 初始化AiHelp客服系统
     */
//    public void initAiHelp(final Activity activity, final InitParameter parameters, final ResultCallBack resultCallBack) {
//
//        try {
//            AIHelpSupport.init(
//                    activity,
//                    parameters.getAihelpAppkey(),
//                    parameters.getAihelpDomain(),
//                    parameters.getAihelpAppID(),
//                    SDKGameUtils.getAIHelpLanguage(parameters.getLanguage()));
//            AIHelpSupport.setOnAIHelpInitializedCallback(new OnAIHelpInitializedCallback() {
//                @Override
//                public void onAIHelpInitialized() {
//
//                    aiHelpInitStatus = true;
//                    Log.e("AIHelp", "AiHelp初始化成功,v"+AIHelpSupport.getSDKVersion());
//                    if (resultCallBack != null) resultCallBack.onSuccess();
//                }
//            });
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    /**
     * 获取公钥
     *
     * @param activity
     * @param initCallBack
     */
    private void getPublicKey(final Activity activity, final InitCallBack initCallBack) {
        try {
            ApiManager.getInstance().getRASPublicKey(new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    sdkUploadLog("15", "getRASPublicKey_alpha");

                    if (result == null || result.isEmpty()) {
                        hideProgress();
                        initCallBack.onFailure(SDKConstant.get_public_key_null, "response null");
                        sdkUploadLog("16", "getRASPublicKey_alpha" + "result==null");
                        return;
                    }
                    SDKResult sdkResult = (SDKResult) GsonUtils.json2Bean(result, SDKResult.class);
                    if (sdkResult == null) {
                        hideProgress();
                        initCallBack.onFailure(SDKConstant.get_public_key_format_error, "sdkResult is null：json解析格式错误");
                        sdkUploadLog("17", "getRASPublicKey_alpha" + "sdkResult==null");
                        return;
                    }
                    if (sdkResult.getCode() == 1) {
                        sdkUploadLog("18", "getRASPublicKey_alpha" + " success");
                        String publickey = NetUtils.decode(sdkResult.getData());
                        publickey = publickey.replace("-----BEGIN PUBLIC KEY-----", "").replace("-----END PUBLIC KEY-----", "");
                        SPManager.getInstance(activity).putString(SPKey.PUBLIC_KEY, publickey);

                        //初始化接口go
                        doSdkInit(activity, initCallBack);
                    } else {
                        SDKGameUtils.showServiceInfo(sdkResult.getCode(), sdkResult.getMessage());
                        initCallBack.onFailure(SDKConstant.get_public_key_other_code, "code:" + sdkResult.getCode() + " msg:" + sdkResult.getMessage());
                        sdkUploadLog("19", "getRASPublicKey_alpha" + "resultCode-" + sdkResult.getCode() + " msg:" + sdkResult.getMessage());
                        hideProgress();
                    }
                }

                @Override
                public void onFailure(String errorMsg) {
                    initCallBack.onFailure(SDKConstant.get_public_key_net_error, errorMsg);
                    sdkUploadLog("14", "getRASPublicKey_alpha" + errorMsg);

                    hideProgress();
                    LogUtils.e("getRASPublicKey", "onFailure----" + errorMsg);

                    //用AF统计失败事件
                    Map<String, Object> map = new HashMap<>();
                    map.put("msg", errorMsg);
                    TrackingManager.EventTracking(activity, "get_public_key_net_error", map);
                }
            });

        } catch (Exception e) {
            initCallBack.onFailure(SDKConstant.get_public_key_net_error, e.getMessage());
            sdkUploadLog("12", e.getMessage());
            hideProgress();
            e.printStackTrace();
        } finally {
            sdkUploadLog("13", "getRASPublicKey()");
        }
    }

    /**
     * 打开用户协议界面
     *
     * @param activity
     */
    private void openUserAgreement(final Activity activity, final InitCallBack initCallBack) {
        if (!getInitParameter().isShowUserAgreement()) {
            doCallback(initCallBack);
            return;
        }
        boolean isFirstOpen = SPManager.getInstance(activity).getBoolean(SPKey.key_first_open, true);
        if (isFirstOpen) {
            UserAgreementDialog.Builder builder = new UserAgreementDialog.Builder(activity, new AgreementCallBack() {
                @Override
                public void onSuccess() {
                    doCallback(initCallBack);
                }

                @Override
                public void onFail(int code, String msg) {
                    setInitStatus(false);
                    initCallBack.onFailure(SDKConstant.refuse_protocol, msg);
                    sdkUploadLog("28", "userAgreement fail " + code + msg);
                }

                @Override
                public void onCancel() {
                    setInitStatus(false);
                    initCallBack.onFailure(SDKConstant.refuse_protocol, "user refuse protocol");
                    sdkUploadLog("29", "userAgreement cancel.");
                }
            }, false);
            builder.create().show();

        } else {
            doCallback(initCallBack);
        }
    }

    private void doCallback(InitCallBack initCallBack) {
        setInitStatus(true);
        //获取当前登录的用户信息
//        if (getUser() == null || StringUtils.isBlank(getUser().getUserId()) || StringUtils.isBlank(getUser().getTicket())) {
//            initCallBack.onSuccess(null);
//        } else {
//            initCallBack.onSuccess(getUser());
//        }
        initCallBack.onSuccess();
        sdkUploadLog("27", "initCallBack.onSuccess() ");
    }

    /**
     * 展示用户协议
     *
     * @param activity
     */
    public void showUserAgreement(Activity activity, AgreementCallBack callBack) {
        if (!isInitStatus()) {
            System.out.println("请先初始化SDK");
            return;
        }
        if (callBack == null) return;
        if (!getInitParameter().isShowUserAgreement()) return;
        UserAgreementDialog.Builder builder = new UserAgreementDialog.Builder(activity, callBack, true);
        builder.create().show();
    }

    /**
     * 初始化接口go语言
     */
    private void doSdkInit(final Activity activity, final InitCallBack initCallBackListener) {

        try {
            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));

            ApiManager.getInstance().SDKInitGo(aesKey, ivParameter, aesKey16byRSA, new NetCallBack() {

                @Override
                public void onSuccess(String result) {
                    sdkUploadLog("20", "SDKInitGo_epsilon" + result);

//                    hideProgress();
                    if (result == null || result.isEmpty()) {
                        initCallBackListener.onFailure(SDKConstant.init_response_null, "server response is empty.");
                        return;
                    }

//                    LogUtils.d(TAG, "SDKInitGo---" + aesKey + "|" + result);
                    String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                    //LogUtils.e(TAG,"初始化返回结果："+decodeData);
                    SDKInitModel initgoBean = (SDKInitModel) GsonUtils.json2Bean(decodeData, SDKInitModel.class);
                    if (initgoBean == null) {
                        initCallBackListener.onFailure(SDKConstant.init_initgoBean_null, "InitGoBean is null.");
                        sdkUploadLog("21", "SDKInitGo_epsilon" + decodeData);
                        return;
                    }
                    if (initgoBean.getCode() == 1) {
                        sdkUploadLog("22", "SDKInitGo_epsilon code == 1");
                        LogUtils.d(TAG, "SDKInitGo成功 " + initgoBean.toString());
                        setInitData(initgoBean);

                        doCallback(initCallBackListener);
//                        openUserAgreement(activity, initCallBackListener);
                    } else if (initgoBean.getCode() == SDKConstant.STATUS_TICKET_INVALID) {
                        //STATUS_TICKET_INVALID,可能封号或修改密码或另一台手机登录或绑定账号成功，ticket重新生成了
//                        LogUtils.d(TAG, "code:" + initgoBean.getCode() + "  msg:" + initgoBean.getMessage());
//                        handleLogout(activity);
//                        SDKGameUtils.showServiceInfo(initgoBean.getCode(), initgoBean.getMessage());
//                        initCallBackListener.onFailure(initgoBean.getCode(), initgoBean.getMessage());
//                        doCallback(initCallBackListener);
//                        sdkUploadLog("23", "SDKInitGo_epsilon " + "resultCode-" + initgoBean.getCode() + " msg:" + initgoBean.getMessage());


                        //其实是初始化成功的
                        sdkUploadLog("22", "SDKInitGo_epsilon code == 1");
                        LogUtils.d(TAG, "SDKInitGo成功 " + initgoBean.getMessage());
                        setInitData(initgoBean);
                        doCallback(initCallBackListener);
                        //重新生成ticket
                        handleLogout(activity);
                    } else {
                        LogUtils.d(TAG, "code:" + initgoBean.getCode() + "  msg:" + initgoBean.getMessage());
                        SDKGameUtils.showServiceInfo(initgoBean.getCode(), initgoBean.getMessage());
                        initCallBackListener.onFailure(initgoBean.getCode(), initgoBean.getMessage());
                        sdkUploadLog("24", "SDKInitGo_epsilon " + "resultCode-" + initgoBean.getCode() + " msg:" + initgoBean.getMessage());
                    }
                }

                @Override
                public void onFailure(String errorMsg) {
//                    hideProgress();
                    LogUtils.e(TAG, "SDKInitGo---onFailure:" + errorMsg);
                    initCallBackListener.onFailure(SDKConstant.init_net_error, errorMsg);
                    sdkUploadLog("25", "SDKInitGo_epsilon" + errorMsg);
                    //用AF统计失败事件
                    Map<String, Object> map = new HashMap<>();
                    map.put("msg", errorMsg);
                    TrackingManager.EventTracking(activity, "init_net_error", map);
                }
            });
        } catch (Exception e) {
            initCallBackListener.onFailure(SDKConstant.init_net_error, e.getMessage());
            sdkUploadLog("26", e.getMessage());
//            hideProgress();
            e.printStackTrace();
        }

    }

    private void setInitData(SDKInitModel initGoBean) {
        if (initGoBean == null) return;
        SPManager.getInstance(getActivity()).putBean(SPKey.key_bean_data_init, initGoBean);
    }

    public SDKInitModel getInitData(){
        return (SDKInitModel) SPManager.getInstance(getActivity()).getBean(SPKey.key_bean_data_init);
    }

    /**
     * 无UI
     *
     * @param activity
     * @param userName
     * @param pwd
     * @param registerCallBack
     */
    public void sdkRegister(final Activity activity, final String userName, final String pwd, final RegisterCallBack registerCallBack) {

        try {
            if (activity == null) {
                System.out.println("sdkRegister failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (registerCallBack == null) {
                System.out.println("sdkRegister failed:registerCallBack is null.");
                return;
            }

            //账号检查
            if (!SDKGameUtils.matchAccount(userName) || !SDKGameUtils.matchPw(pwd)) {
                return;
            }

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                registerCallBack.onFailure("The SDK is not initialized.");
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));

            showProgress(activity);
            ApiManager.getInstance().SDKRegisterAccount(aesKey, ivParameter, aesKey16byRSA, userName, pwd, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    hideProgress();

                    LogUtils.e(TAG, "SDKRegisterAccount---onSuccess:" + aesKey + "|" + result);
                    if (result == null || result.isEmpty()) {
                        registerCallBack.onFailure("result is null.");
                        return;
                    }
                    try {
                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        SDKLoginModel loginModel = (SDKLoginModel) GsonUtils.json2Bean(decodeData, SDKLoginModel.class);
                        if (loginModel == null) {
                            registerCallBack.onFailure("loginModel is null.");
                            return;
                        }
                        if (loginModel.getCode() == 1) {
                            User user = new User();
                            user.setUserId(loginModel.getData().getPassportId());
                            user.setTicket(loginModel.getData().getTicket());
                            user.setSdkmemberType(SDKConstant.TYPE_ACCOUNT);
                            user.setUserName(userName);
                            registerCallBack.onSuccess(user);
                            //记住账号密码
                            SPManager.getInstance(activity).putString(SPKey.key_user_name_last_login, userName);
                            SPManager.getInstance(activity).putString(SPKey.key_pwd_last_login, pwd);

                            //注册追踪
                            TrackingManager.registerTracking(user);
                        } else {
                            LogUtils.e(TAG, "SDKRegisterAccount---onSuccess:" + loginModel.getMessage());
                            SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                            registerCallBack.onFailure(loginModel.getMessage());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(String errorMsg) {
                    hideProgress();
                    LogUtils.e(TAG, "SDKRegisterAccount---onFailure:" + errorMsg);
//                    sdkUploadLog(activity, "SDKRegisterAccount interface error", errorMsg);
                    registerCallBack.onFailure(errorMsg);
                }
            });

        } catch (Exception e) {
            hideProgress();
            e.printStackTrace();
        }
    }

    /**
     * 无UI
     *
     * @param activity
     * @param userName
     * @param pwd
     * @param loginCallBack
     */
    public void sdkRegister2Dialog(final Activity activity, final String userName, final String pwd, final LoginCallBack loginCallBack, final ResultCallBack resultCallBack) {

        try {
//            if (activity == null) {
//                System.out.println("sdkRegister failed:Activity is null.");
//                return;
//            }
//            setActivity(activity);
//
//            if (registerCallBack == null) {
//                System.out.println("sdkRegister failed:registerCallBack is null.");
//                return;
//            }
//
//            //账号检查
//            if (!SDKGameUtils.matchAccount(userName) || !SDKGameUtils.matchPw(pwd)) {
//                return;
//            }
//
//            if (!isInitStatus()) {
//                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
//                registerCallBack.onFailure("The SDK is not initialized.");
//                return;
//            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));

            showProgress(activity);
            ApiManager.getInstance().SDKRegisterAccount(aesKey, ivParameter, aesKey16byRSA, userName, pwd, new NetCallBack() {
                @Override
                public void onSuccess(String result) {


                    LogUtils.e(TAG, "SDKRegisterAccount---onSuccess:" + aesKey + "|" + result);
                    if (result == null || result.isEmpty()) {
                        loginCallBack.onFailure(SDKConstant.STATUS_SERVER_INVALID, "result is null.");
                        return;
                    }
                    try {
                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        SDKLoginModel loginModel = (SDKLoginModel) GsonUtils.json2Bean(decodeData, SDKLoginModel.class);
                        if (loginModel == null) {
                            loginCallBack.onFailure(SDKConstant.STATUS_SERVER_INVALID, "loginModel is null.");
                            return;
                        }
                        if (loginModel.getCode() == 1) {
                            //保存用户信息
                            User user = new User();
                            user.setUserId(loginModel.getData().getPassportId());
                            user.setTicket(loginModel.getData().getTicket());
                            user.setSdkmemberType(SDKConstant.TYPE_ACCOUNT);
                            user.setUserName(userName);
                            //记住账号密码
                            SPManager.getInstance(activity).putString(SPKey.key_user_name_last_login, userName);
                            SPManager.getInstance(activity).putString(SPKey.key_pwd_last_login, pwd);


                            //注册追踪
                            TrackingManager.registerTracking(user);
//                            //注册成功的新账号，第一次不弹出绑定提示
                            SDKGameUtils.getInstance().setFirstAccountLogin(activity, true);
                            //用注册成功的账号自动登录
                            sdkLogin2Dialog(activity, userName, pwd, loginCallBack, resultCallBack);
//                            callBack.onSuccess();

                        } else {
                            hideProgress();
                            LogUtils.e(TAG, "SDKRegisterAccount---onSuccess:" + loginModel.getMessage());
                            SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                            loginCallBack.onFailure(loginModel.getCode(), loginModel.getMessage());
                        }
                    } catch (Exception e) {
                        hideProgress();
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(String errorMsg) {
                    hideProgress();
                    LogUtils.e(TAG, "SDKRegisterAccount---onFailure:" + errorMsg);
                    loginCallBack.onFailure(SDKConstant.network_error, errorMsg);
                }
            });

        } catch (Exception e) {
            hideProgress();
            e.printStackTrace();
        }
    }

    /**
     * SDK登陆接口,有UI的
     *
     * @param activity
     * @param loginCallBack
     */
    public void sdkLogin(final Activity activity, final LoginCallBack loginCallBack) {

        try {
            if (activity == null) {
                System.out.println("sdkLogin failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (loginCallBack == null) {
                System.out.println("sdkLogin failed:loginCallBack is null.");
                return;
            }
            SDKManager.getInstance().setLoginCallBack(loginCallBack);

            //未初始化则重新初始化一次
            if (!isInitStatus()) {
                initSDK(activity, getInitParameter(), new InitCallBack() {
                    @Override
                    public void onSuccess() {
                        sdkLogin(activity, loginCallBack);
                    }

                    @Override
                    public void onFailure(int code, String msg) {
                        loginCallBack.onFailure(code, msg);
                    }
                });
                return;
            }

            //判断本地是否存有用户信息
            if (getUser() != null && StringUtils.isNotBlank(getUser().getTicket())) {
                //有用户信息，自动登录
                loginCallBack.onSuccess(getUser().getTicket(), getUser().getSdkmemberType());
                TrackingManager.loginTracking(getUser());
            }else {
                //本地没有保存用户信息，默认游客登录
                NutsLoginManager.getInstance().visitorLogin(activity, loginCallBack, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


//    public void sdkLogin(final Activity activity, final LoginCallBack loginCallBack, final boolean isLogin) {
//
//        try {
//            if (activity == null) {
//                System.out.println("sdkLogin failed:Activity is null.");
//                return;
//            }
//            setActivity(activity);
//
//            if (loginCallBack == null) {
//                System.out.println("sdkLogin failed:loginCallBack is null.");
//                return;
//            }
//            SDKManager.getInstance().setLoginCallBack(loginCallBack);
//
//            //未初始化则重新初始化一次
//            if (!isInitStatus()) {
//                Log.e(TAG, "The SDK is not initialized.");
//                initSDK(activity, getInitParameter(), new InitCallBack() {
//                    @Override
//                    public void onSuccess() {
//                        sdkLogin(activity, loginCallBack, isLogin);
//                    }
//
//                    @Override
//                    public void onFailure(int code, String msg) {
//                        loginCallBack.onFailure(code, msg);
//                    }
//                });
//                return;
//            }
//
//            //新用户第一次安装
//            if (AppManager.isFirstRun(activity)) {
//                NutsLoginManager.getInstance().visitorLogin(activity, loginCallBack, null);
//            } else {
//                //否则自动登录
//                if (isAutoLogin()) {
//                    if (getUser() != null && StringUtils.isNotBlank(getUser().getTicket())) {
//                        //对游客账号进行绑定提醒
//                        //guestTip(activity, getUser());
//                        //有登录信息，直接登录
//                        loginCallBack.onSuccess(getUser().getTicket(), getUser().getSdkmemberType());
//                        TrackingManager.loginTracking(getUser());
//                    } else {
//                        //ToDo 修改逻辑：休闲类游戏默认游客登录，让玩家无感进入游戏状态
////                        LoginOptionsDialog.Builder builder = new LoginOptionsDialog.Builder(activity, loginCallBack, isLogin);
////                        builder.create().show();
//                        NutsLoginManager.getInstance().visitorLogin(activity, loginCallBack, null);
//                    }
//                } else {
//                    //不是自动登录，即退出登录状态，重新选择登录方式
////                    LoginOptionsDialog.Builder builder = new LoginOptionsDialog.Builder(activity, loginCallBack, isLogin);
////                    builder.create().show();
//                    //ToDo 修改逻辑：休闲类游戏默认游客登录，让玩家无感进入游戏状态
//                    NutsLoginManager.getInstance().visitorLogin(activity, loginCallBack, null);
//                }
//            }
//        } catch (Exception e) {
//            hideProgress();
//            e.printStackTrace();
//        }
//    }


    private void guestTip(Activity activity, User user) {
        boolean hasBind = SPManager.getInstance(activity).getBoolean(SPKey.guest_has_bind_account, false);
        if (SDKConstant.TYPE_GUEST.equals(user.getSdkmemberType()) && !hasBind) {
            if (SDKManager.getInstance().getGuestLoginCount() >= 5) {
                BindTipDialog.Builder builder = new BindTipDialog.Builder(activity, loginCallBack);
                builder.create().show();
            } else {
                SDKManager.getInstance().setGuestLoginCount(SDKManager.getInstance().getGuestLoginCount() + 1);
            }
        }
    }


//    public void sdkLogin(final Activity activity, final LoginCallBack loginCallBack, final boolean isLogin) {
//
//        try {
//            if (activity == null) {
//                System.out.println("sdkLogin failed:Activity is null.");
//                return;
//            }
//            setActivity(activity);
//
//            if (loginCallBack == null) {
//                System.out.println("sdkLogin failed:loginCallBack is null.");
//                return;
//            }
//            SDKManager.getInstance().setLoginCallBack(loginCallBack);
//
//            //未初始化则重新初始化一次
//            if (!isInitStatus()) {
//                Log.e(TAG,"The SDK is not initialized.");
//                initSDK(activity, getInitParameter(), new InitCallBack() {
//                    @Override
//                    public void onSuccess() {
//                        sdkLogin(activity,loginCallBack,isLogin);
//                    }
//
//                    @Override
//                    public void onFailure(int code,String msg) {
//                        loginCallBack.onFailure(code,msg);
//                    }
//                });
//                return;
//            }
//
//            if (AppManager.isFirstRun(activity)) {
//
//            }
//
//            if (!isLogin() && !isAuto()) {
//                //退出登录后，重新选择登录方式
//                LoginOptionsDialog.Builder builder = new LoginOptionsDialog.Builder(activity, loginCallBack,isLogin);
//                builder.create().show();
//                return;
//            }
//
//            //自动登录
//            if (isAuto()) {
//                if (getUser() != null && StringUtils.isNotBlank(getUser().getTicket())) {
//
//                    boolean hasBind = SPManager.getInstance(activity).getBoolean(SPKey.guest_has_bind_account,false);
//                    if (SDKConstant.TYPE_GUEST.equals(getUser().getSdkmemberType()) && !hasBind) {
//
//                        if (SDKManager.getInstance().getGuestLoginCount() >= 5) {
//
//                            BindTipDialog.Builder builder = new BindTipDialog.Builder(activity, loginCallBack);
//                            builder.create().show();
//                            return;
//                        } else {
//                            SDKManager.getInstance().setGuestLoginCount(SDKManager.getInstance().getGuestLoginCount() + 1);
//                        }
//
//                    }
//                    showProgress(activity);
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            hideProgress();
//                            loginCallBack.onSuccess(getUser().getTicket(),getUser().getSdkmemberType());
//                            //登录追踪
//                            TrackingManager.loginTracking(getUser().getUserId());
//                        }
//                    }, 1000);
//                    return;
//
//                }
//            }
//
//            //刚安装第一次登录
////            String lastLoginMsg = NutsBase64.decode(FileUtils.readFile(activity));
////            String lastLoginMsg = FileUtils.readFile(activity);
//            //MyPrefsBackupAgent类会自动备份SP
//
//            String lastLoginMsg = SPManager.getInstance(activity).getString(SPKey.Last_login,"");
//            User lastUser = (User) GsonUtils.json2Bean(lastLoginMsg, User.class);
//            if (lastUser == null || lastUser.getUserId().isEmpty()){
//                //文件中没有登录信息，默认游客登录
//                NutsLoginManager.getInstance().visitorLogin(activity, loginCallBack,null);
//            }else {
//                //有登录信息
////                hideProgress();
//                SDKManager.getInstance().setUser(lastUser);
//                //提取到本地存储的登录信息
//                loginCallBack.onSuccess(getUser().getTicket(),getUser().getSdkmemberType());
//                TrackingManager.loginTracking(getUser().getUserId());
//            }
////            int len = lastLoginMsg.split("\\|").length;
////            if (lastLoginMsg.isEmpty() || len == 0){
////                //文件中没有登录信息，登录选择
////                LoginOptionsDialog.Builder builder = new LoginOptionsDialog.Builder(activity, loginCallBack,isLogin);
////                builder.create().show();
////            }else {
////                //有登录信息
////                hideProgress();
////                if (len >= 3){
////                    String[] split = lastLoginMsg.split("\\|");
////                    User user = new User();
////                    user.setSdkmemberType(split[0]);
////                    user.setTicket(split[1]);
////                    user.setUserName(split[2]);
////                    if (len == 4){
////                        user.setUserId(split[3]);
////                    }
////                    SDKManager.getInstance().setUser(user);
////                }
////
////                //提取到本地存储的登录信息
////                loginCallBack.onSuccess(getUser().getTicket(),getUser().getSdkmemberType());
////                TrackingManager.loginTracking(getUser().getUserId());
////            }
//
//        } catch (Exception e) {
//            hideProgress();
//            e.printStackTrace();
//        }
//    }

    /**
     * 默认游客登录，自动初始化
     *
     * @param activity
     * @param loginCallBack
     */
    public void sdkDefaultLogin(final Activity activity, InitParameter initParameter, final LoginCallBack loginCallBack) {

        try {

            if (loginCallBack == null) {
                System.out.println("sdkDefaultLogin failed:loginCallBack is null.");
                return;
            }
            SDKManager.getInstance().setLoginCallBack(loginCallBack);
            if (activity == null) {
                System.out.println("initSDK failed:Activity is null.");
                return;
            }
            if (isInitStatus()) {
                NutsLoginManager.getInstance().visitorLogin(activity, loginCallBack, null);
                return;
            }
            initSDK(activity, initParameter, new InitCallBack() {
                @Override
                public void onSuccess() {
                    NutsLoginManager.getInstance().visitorLogin(activity, loginCallBack, null);
                }

                @Override
                public void onFailure(int code, String msg) {
                    loginCallBack.onFailure(code, msg);
                }
            });

        } catch (Exception e) {
            hideProgress();
            e.printStackTrace();
        }
    }

    /**
     * SDK登陆接口 无UI
     *
     * @param activity
     * @param loginCallBack
     */
    public void sdkLoginNoUI(final Activity activity, final String userName, final String pwd, final LoginCallBack loginCallBack) {

        try {
            if (activity == null) {
                System.out.println("sdkLogin failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (loginCallBack == null) {
                System.out.println("sdkLogin failed:loginCallBack is null.");
                return;
            }

            if (StringUtils.isBlank(userName) || StringUtils.isBlank(pwd)) {
                SDKToast.getInstance().ToastShow("UserName or password can't be empty.", 3);
                return;
            }

            //账号检查
            if (!SDKGameUtils.matchAccount(userName) || !SDKGameUtils.matchPw(pwd)) {
                return;
            }

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                return;
            }

            //自动登录
            if (isAutoLogin()) {
                if (getUser() != null) {
                    showProgress(activity);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            hideProgress();
                            loginCallBack.onSuccess(getUser().getTicket(), getUser().getSdkmemberType());
                            //登录追踪
                            TrackingManager.loginTracking(getUser());
                        }
                    }, 1000);
                    return;
                }
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));

            showProgress(activity);
            ApiManager.getInstance().SDKLoginGo(aesKey, ivParameter, aesKey16byRSA, userName, pwd, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    hideProgress();

                    LogUtils.e(TAG, "SDKLoginGo---onSuccess:" + result);
                    if (result == null || result.isEmpty()) {
                        SDKToast.getInstance().ToastShow("SDKLoginGo:result is null", 3);
                        return;
                    }
                    try {
                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        LogUtils.e(TAG, "SDKLoginGo---onSuccess:" + decodeData);
                        SDKLoginModel loginModel = (SDKLoginModel) GsonUtils.json2Bean(decodeData, SDKLoginModel.class);
                        if (loginModel == null) {
                            SDKToast.getInstance().ToastShow("SDKLoginGo:loginModel is null", 3);
                            return;
                        }
                        if (loginModel.getCode() == 1) {
                            User user = new User();
                            user.setUserId(loginModel.getData().getPassportId());
                            user.setTicket(loginModel.getData().getTicket());
                            user.setSdkmemberType(SDKConstant.TYPE_ACCOUNT);
                            user.setUserName(userName);
                            user.setBindEmail(loginModel.getData().getBindEmail());
                            setUser(user);
                            loginCallBack.onSuccess(user.getTicket(), user.getSdkmemberType());

                            //记住账号密码
                            SPManager.getInstance(activity).putString(SPKey.key_user_name_last_login, userName);
                            SPManager.getInstance(activity).putString(SPKey.key_pwd_last_login, pwd);

                            //登录追踪
                            TrackingManager.loginTracking(user);

                        } else {
                            LogUtils.e(TAG, "SDKLoginGo---onSuccess:" + loginModel.getMessage());
                            SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(String errorMsg) {
                    hideProgress();
                    LogUtils.e(TAG, "SDKLoginGo---onFailure:" + errorMsg);
                    loginCallBack.onFailure(SDKConstant.network_error, errorMsg);
                }
            });

        } catch (Exception e) {
            hideProgress();
            e.printStackTrace();
        }
    }

    /**
     * 切换账号 UI
     *
     * @param activity
     * @param loginCallBack
     */
    public void sdkSwitchAccount(Activity activity, LoginCallBack loginCallBack) {

        if (activity == null) {
            System.out.println("sdkSwitchAccount failed:Activity is null.");
            return;
        }
        setActivity(activity);

        if (loginCallBack == null) {
            System.out.println("sdkSwitchAccount failed:loginCallBack is null.");
            return;
        }
        SDKManager.getInstance().setLoginCallBack(loginCallBack);

        if (!isInitStatus()) {
            SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
            return;
        }

        //登出操作
//        handleLogout(activity);

        //登录操作
//        sdkLogin(activity, loginCallBack,false);
        LoginOptionsDialog.Builder builder = new LoginOptionsDialog.Builder(activity, loginCallBack, false);
        builder.create().show();
    }

    /**
     * 切换账号 无UI
     *
     * @param activity
     * @param loginCallBack
     */
    public void sdkSwitchAccountNoUI(Activity activity, String userName, String pwd, LoginCallBack loginCallBack) {

        if (activity == null) {
            System.out.println("sdkSwitchAccount failed:Activity is null.");
            return;
        }
        setActivity(activity);

        if (loginCallBack == null) {
            System.out.println("sdkSwitchAccount failed:loginCallBack is null.");
            return;
        }

        if (!isInitStatus()) {
            SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
            return;
        }

        //登出操作
        handleLogout(activity);

        //登录操作
        sdkLoginNoUI(activity, userName, pwd, loginCallBack);
    }

    public void sdkLogin2Dialog(final Activity activity, final String userName, final String pwd,
                                final LoginCallBack loginCallBack,
                                final ResultCallBack resultCallBack) {

        try {
            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                resultCallBack.onFailure("The SDK is not initialized.");
                return;
            }

            if (loginCallBack == null || resultCallBack == null) return;
            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));

            ApiManager.getInstance().SDKLoginGo(aesKey, ivParameter, aesKey16byRSA, userName, pwd, new NetCallBack() {
                @Override
                public void onSuccess(String result) {


                    LogUtils.e(TAG, "SDKLoginGo---onSuccess:" + result);
                    if (result == null || result.isEmpty()) {
                        loginCallBack.onFailure(SDKConstant.STATUS_SERVER_INVALID, "result is null");
                        resultCallBack.onFailure("result is null.");
                        return;
                    }

                    String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                    LogUtils.e(TAG, "SDKLoginGo---onSuccess:" + decodeData);
                    SDKLoginModel loginModel = (SDKLoginModel) GsonUtils.json2Bean(decodeData, SDKLoginModel.class);
                    if (loginModel == null) {
                        loginCallBack.onFailure(SDKConstant.STATUS_SERVER_INVALID, "loginModel is null");
                        resultCallBack.onFailure("loginModel is null.");
                        return;
                    }
                    if (loginModel.getCode() == 1) {
                        User user = new User();
                        user.setUserId(loginModel.getData().getPassportId());
                        user.setTicket(loginModel.getData().getTicket());
                        user.setUserName(userName);
                        user.setPwd(pwd);
                        user.setBindEmail(loginModel.getData().getBindEmail());
                        setUser(user);

                        //记住账号密码
                        SPManager.getInstance(activity).putString(SPKey.key_user_name_last_login, userName);
                        SPManager.getInstance(activity).putString(SPKey.key_pwd_last_login, pwd);

                        //提示绑定邮箱
//                        if (StringUtils.isEmpty(user.getBindEmail())) {
//                            String content = SDKLangConfig.getInstance().findMessage("bind_email_tips");
//                            SDKToast.getInstance().ToastShow(content, 1);
//                        }

                        //登录追踪
                        TrackingManager.loginTracking(user);

                        handleLoginSuccess(activity,SDKConstant.TYPE_ACCOUNT,loginCallBack,resultCallBack);
                    } else {
                        LogUtils.e(TAG, "SDKLoginGo---onSuccess:" + loginModel.getMessage());
                        SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                        loginCallBack.onFailure(loginModel.getCode(), loginModel.getMessage());
                        resultCallBack.onFailure(loginModel.getMessage());
                    }
                }

                @Override
                public void onFailure(String errorMsg) {
                    LogUtils.e(TAG, "SDKLoginGo---onFailure:" + errorMsg);
                    loginCallBack.onFailure(SDKConstant.network_error, errorMsg);
                    resultCallBack.onFailure(errorMsg);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            if (resultCallBack != null) resultCallBack.onFailure(e.getMessage());
        }
    }

    /**
     * 用Facebook社交账号登录
     *
     * @param activity
     * @param loginCallBack
     */
    public void sdkLoginWithFacebook(Activity activity, LoginCallBack loginCallBack) {

        if (activity == null) {
            System.out.println("sdkLoginWithFacebook failed:Activity is null.");
            return;
        }

        if (loginCallBack == null) {
            System.out.println("sdkLoginWithGoogle failed:loginCallBack is null.");
            return;
        }

        if (!isInitStatus()) {
            SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
            loginCallBack.onFailure(SDKConstant.developer_error,"The SDK is not initialized.");
            return;
        }

        NutsLoginManager.getInstance().getFacebookId(activity, new FbLoginListener() {
            @Override
            public void onSuccess(FacebookUser user) {
                LogUtils.d(TAG, "FBId:" + user.getId());
                SDKManager.getInstance().sdkLoginThirdAccount(activity, user.getId(), user.getName(), SDKConstant.TYPE_FACEBOOK, loginCallBack, null);
            }

            @Override
            public void onFailure(int code, String msg) {
                loginCallBack.onFailure(code, msg);
            }

            @Override
            public void onCancel() {
                loginCallBack.onCancel();
            }
        });
    }

    /**
     * 用Google社交账号登录
     *
     * @param activity
     * @param loginCallBack
     */
    public void sdkLoginWithGoogle(Activity activity, LoginCallBack loginCallBack) {

        if (activity == null) {
            System.out.println("sdkLoginWithGoogle failed:Activity is null.");
            return;
        }

        if (loginCallBack == null) {
            System.out.println("sdkLoginWithGoogle failed:loginCallBack is null.");
            return;
        }

        if (!isInitStatus()) {
            SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
            return;
        }

        NutsLoginManager.getInstance().googleLogin(activity, new GoogleLoginListener() {
            @Override
            public void onSuccess(String googleId, String displayName) {
                LogUtils.d(TAG, "googleId:" + googleId + "  displayName: " + displayName);
                SDKManager.getInstance().sdkLoginThirdAccount(activity, googleId, displayName, SDKConstant.TYPE_GOOGLE, loginCallBack, null);
            }

            @Override
            public void onFailure(int code, String msg) {
                loginCallBack.onFailure(code, msg);
            }
        });
    }

    /**
     * 游客登录
     *
     * @param activity
     * @param loginCallBack
     */
    public void sdkLoginWithVisitor(Activity activity, LoginCallBack loginCallBack) {

        if (activity == null) {
            System.out.println("sdkLoginWithVisitor failed:Activity is null.");
            return;
        }
        setActivity(activity);

        if (loginCallBack == null) {
            System.out.println("sdkLoginWithVisitor failed:loginCallBack is null.");
            return;
        }

        if (!isInitStatus()) {
            SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
            return;
        }
        NutsLoginManager.getInstance().visitorLogin(activity, loginCallBack, null);

    }

    /**
     * SDK三方账户登录接口
     *
     * @param activity
     * @param loginCallBack
     */
    public void sdkLoginThirdAccount(Activity activity, final String oauthId, final String thirdName, final String oauthSource, final LoginCallBack loginCallBack, final ResultCallBack resultCallBack) {

        try {
            if (activity == null) {
                System.out.println("sdkLoginThirdAccount failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (loginCallBack == null) {
                System.out.println("sdkLoginThirdAccount failed:loginCallBack is null.");
                return;
            }

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                if (resultCallBack != null) resultCallBack.onFailure("The SDK is not initialized.");
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));

            ApiManager.getInstance().SDKLoginThird(aesKey, ivParameter, aesKey16byRSA, oauthId, oauthSource, new NetCallBack() {
                @Override
                public void onSuccess(String result) {

//                    LogUtils.e(TAG, "sdkLoginThirdAccount---onSuccess:" + aesKey + "|" + result);
                    if (result == null || result.isEmpty()) {
                        if (resultCallBack != null) resultCallBack.onFailure("SDKLoginThird:result is null");
                        return;
                    }
                    try {
                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        SDKLoginModel loginModel = (SDKLoginModel) GsonUtils.json2Bean(decodeData, SDKLoginModel.class);
                        if (loginModel == null) {
                            SDKGameUtils.showServiceInfo(SDKConstant.model_is_null, "SDKLoginThird:loginModel is null");
                            //应该自己处理，不用返回给CP
                            SDKToast.getInstance().ToastShow("SDKLoginThird:loginModel is null", 3);
                            if (resultCallBack != null) resultCallBack.onFailure("SDKLoginThird:loginModel is null");
                            return;
                        }
                        if (loginModel.getCode() == 1) {
                            User user = new User();
                            user.setUserId(loginModel.getData().getPassportId());
                            user.setTicket(loginModel.getData().getTicket());
                            user.setUserName(thirdName.isEmpty() ? "" : thirdName);
                            setUser(user);
                            //游客登录追踪
                            TrackingManager.loginTracking(user);
                            handleLoginSuccess(activity,SDKConstant.TYPE_GUEST,loginCallBack,resultCallBack);
                        } else {
                            LogUtils.e(TAG, "sdkLoginThirdAccount---onSuccess:" + loginModel.getMessage());
                            SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                            loginCallBack.onFailure(loginModel.getCode(), loginModel.getMessage());
                        }
                    } catch (Exception e) {
                        hideProgress();
                        hideEmptyProgress();
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(String errorMsg) {
                    hideProgress();
                    hideEmptyProgress();
                    LogUtils.e(TAG, "sdkLoginThirdAccount---onFailure:" + errorMsg);
                    loginCallBack.onFailure(SDKConstant.network_error, errorMsg);
                }
            });

        } catch (Exception e) {
            hideProgress();
            hideEmptyProgress();
            e.printStackTrace();
        }
    }

    /**
     * 处理回调前用户类型查询
     * @param activity
     * @param defaultMemberType
     * @param loginCallBack
     * @param resultCallBack
     */
    private void handleLoginSuccess(Activity activity, String defaultMemberType, LoginCallBack loginCallBack, ResultCallBack resultCallBack) {
        QueryBindStatus(activity, new BindStatusCallBack() {
            @Override
            public void onSuccess(boolean isBind, String BindType) {
                String memberType = defaultMemberType;
                if (isBind){
                    memberType = BindType;
                }
                User user = getUser();
                user.setSdkmemberType(memberType);
                setUser(user);
                loginCallBack.onSuccess(user.getTicket(), user.getSdkmemberType());
                if (resultCallBack != null) resultCallBack.onSuccess();
            }

            @Override
            public void onFailure(int code, String msg) {
                if (resultCallBack != null) resultCallBack.onFailure(msg);
                loginCallBack.onFailure(code,msg);
            }
        });
    }


    /**
     * SDK三方账户登录接口
     * Facebook
     *
     * @param activity
     * @param loginCallBack
     */
    public void sdkLoginThirdAccount(Activity activity, final FacebookUser facebookUser, final String oauthSource, final LoginCallBack loginCallBack, final ResultCallBack resultCallBack) {

        try {
            if (activity == null) {
                System.out.println("sdkLoginThirdAccount failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (loginCallBack == null) {
                System.out.println("sdkLoginThirdAccount failed:loginCallBack is null.");
                return;
            }

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                resultCallBack.onFailure("The SDK is not initialized.");
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));


            ApiManager.getInstance().SDKLoginThird(aesKey, ivParameter, aesKey16byRSA, facebookUser.getId(), oauthSource, new NetCallBack() {
                @Override
                public void onSuccess(String result) {

                    LogUtils.e(TAG, "sdkLoginThirdAccount---onSuccess:" + result);
                    if (result == null || result.isEmpty()) {
                        resultCallBack.onFailure("result is null.");
                        return;
                    }
                    try {
                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        SDKLoginModel loginModel = (SDKLoginModel) GsonUtils.json2Bean(decodeData, SDKLoginModel.class);
                        if (loginModel == null) {
                            SDKToast.getInstance().ToastShow("SDKLoginThird:loginModel is null", 3);
                            resultCallBack.onFailure("loginModel is null");
                            return;
                        }
                        if (loginModel.getCode() == 1) {
                            User user = new User();
                            user.setUserId(loginModel.getData().getPassportId());
                            user.setTicket(loginModel.getData().getTicket());
                            user.setSdkmemberType(oauthSource);
                            user.setUserName(facebookUser.getName());

                            user.setFacebookPortrait(facebookUser.getPicture().toString());
                            user.setFacebookName(facebookUser.getName());
                            user.setFacebookId(facebookUser.getId());
                            user.setFacebookEmail(facebookUser.getEmail());

                            setUser(user);
                            loginCallBack.onSuccess(user.getTicket(), user.getSdkmemberType());

                            if (resultCallBack != null) resultCallBack.onSuccess();

                            //游客登录追踪
                            TrackingManager.loginTracking(user);

                        } else {
                            LogUtils.e(TAG, "sdkLoginThirdAccount---onSuccess:" + loginModel.getMessage());
                            SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                            //应该自己处理，不用返回给CP
                            loginCallBack.onFailure(loginModel.getCode(), loginModel.getMessage());
                        }
                    } catch (Exception e) {
                        hideProgress();
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(String errorMsg) {
                    hideProgress();
                    LogUtils.e(TAG, "sdkLoginThirdAccount---onFailure:" + errorMsg);
                    loginCallBack.onFailure(SDKConstant.network_error, errorMsg);
                }
            });

        } catch (Exception e) {
            hideProgress();
            e.printStackTrace();
        }
    }


    /**
     * 打点日志上传
     *
     * @param activity
     */
//    public void sdkUploadLog(Activity activity, String title, String content) {
//
//        try {
//            if (activity == null) {
//                System.out.println("sdkUploadLog failed:Activity is null.");
//                return;
//            }
//            setActivity(activity);
//
//            final String aesKey = AESUtils.generate16SecretKey();
//            final String ivParameter = AESUtils.generate16SecretKey();
//            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
//            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));
//            ApiManager.getInstance().SDKUploadLog(activity, aesKey, ivParameter,aesKey16byRSA, title, content, new NetCallBack() {
//                @Override
//                public void onSuccess(String result) {
//
//                    LogUtils.e(TAG, "SDKUploadLog---onSuccess:" + aesKey+"|"+result);
//                    if (result == null || result.isEmpty()) {
//                        return;
//                    }
//                    try {
//                        String decodeData = AESUtils.decrypt(result, aesKey,ivParameter);
//                        SDKResult sdkResult = (SDKResult) GsonUtils.json2Bean(decodeData, SDKResult.class);
//                        if (sdkResult == null) {
//                            return;
//                        }
//                        if (sdkResult.getCode() == 1) {
//                            LogUtils.e(TAG, "SDKUploadLog---onSuccess");
//                        } else {
//                            LogUtils.e(TAG, "SDKUploadLog---" + sdkResult.getCode()+"---"+sdkResult.getMessage());
//                        }
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                }
//
//                @Override
//                public void onFailure(String errorMsg) {
//                    LogUtils.e(TAG, "SDKUploadLog---onFailure:" + errorMsg);
//                }
//            });
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    /**
     * 上传日志，返回结果是404，不用管返回结果
     *
     * @param title
     * @param content
     */
    public void sdkUploadLog(String title, String content) {
        try {
            if (SDKManager.getInstance().getInitParameter().getPushLogUrl().trim().isEmpty()) {
                return;
            }

            //坚果日志上报，目前接口无法访问
            ApiManager.getInstance().pushLog(title, content, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    LogUtils.e(TAG, "SDKUploadLog---onSuccess:" + result);
                }

                @Override
                public void onFailure(String msg) {
                    LogUtils.e(TAG, "SDKUploadLog---onFailure:" + msg);
                }
            });


            //上传日志到游戏BI后台
            ApiManager.getInstance().gameBIPushLog(getActivity(), title, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    LogUtils.e(TAG, "gameBIPushLog---onSuccess:" + result);
                }

                @Override
                public void onFailure(String msg) {
                    LogUtils.e(TAG, "gameBIPushLog---onFailure:" + msg);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 注销账号
     *
     * @param activity
     * @param logOutCallBack
     */
    public void sdkLogout(Activity activity, LogOutCallBack logOutCallBack) {

        if (activity == null) {
            System.out.println("sdkLogout failed:Activity is null.");
            return;
        }
        if (!isInitStatus()) {
            System.out.println("未初始化");
            return;
        }
        setActivity(activity);

        if (logOutCallBack == null) {
            System.out.println("logOutCallBack is null.");
            return;
        }

        handleLogout(activity);

        logOutCallBack.onSuccess();
    }


    /**
     * 第三方社交平台账号退出登录
     */
    private void socialLogout() {
        //FB登出
        if (FacebookSdk.isInitialized()) {
            com.facebook.login.LoginManager.getInstance().logOut();
        }
        //Google登出
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build();
        GoogleSignInClient client = GoogleSignIn.getClient(activity, gso);
        client.signOut();
    }

    /**
     * 登出公共操作
     */
    public void handleLogout(Activity activity) {
        try {
            User user = new User();
            setUser(user);
            SDKManager.getInstance().setAutoLogin(false);
            SDKManager.getInstance().setLogin(false);
            //第三方社交平台账号登录
            socialLogout();

            //客服登出
            HelpShiftManager.logout();

            //客服登出
            AIHelpManager.getInstance().resetUserInfo();

            //第三方追踪登出
            TrackingManager.logout();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * SDK下单接口
     *
     * @param activity
     * @param purchaseCallBack
     */
    public void sdkPurchase(final Activity activity, String serverId, final String referenceId, String gameExt, final PurchaseCallBack purchaseCallBack) {

        try {
            if (activity == null) {
                System.out.println("sdkMakeOrder failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (purchaseCallBack == null) {
                System.out.println("sdkMakeOrder failed:purchaseCallBack is null.");
                return;
            }

            setPurchaseCallBack(purchaseCallBack);

            if (serverId == null || referenceId == null || gameExt == null) {
                purchaseCallBack.onFailure(SDKConstant.parameter_is_null, "serverId or referenceId or gameExt is null");
                return;
            }

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                return;
            }

            if (getUser() == null || StringUtils.isBlank(getUser().getTicket())) {
                SDKToast.getInstance().ToastShow("Please login first.", 3);
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));

            showProgress(activity);
            ApiManager.getInstance().SDKMakeOrder(aesKey, ivParameter, aesKey16byRSA, serverId, referenceId, gameExt, new NetCallBack() {
                @Override
                public void onSuccess(String result) {

                    LogUtils.e(TAG, "sdkMakeOrder---onSuccess:" + aesKey + "|" + result);
                    if (result == null || result.isEmpty()) {
                        purchaseCallBack.onFailure(SDKConstant.result_is_null, "Make Order:result is null.");
                        return;
                    }
                    try {
                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        LogUtils.d(TAG, "下单:" + decodeData);
                        SDKOrderModel orderModel = (SDKOrderModel) GsonUtils.json2Bean(decodeData, SDKOrderModel.class);
                        if (orderModel == null) {
                            purchaseCallBack.onFailure(SDKConstant.model_is_null, "Make Order:orderModel is null.");
                            return;
                        }
                        if (orderModel.getCode() == 1) {
                            //创建订单成功
                            String transactionId = orderModel.getData().getTransactionId();//订单号

                            //下单追踪
                            TrackingManager.makeOrderTrack(orderModel.getData().getPrice(), "USD", transactionId, "success");

                            //DB插入数据
//                            PurchaseRecord purchaseRecord = new PurchaseRecord();
//                            purchaseRecord.setTransactionId(transactionId);
//                            purchaseRecord.setSkuId(referenceId);
//                            purchaseRecord.setStatus(0);
//                            DBManager.getInstance().insertOrReplace(purchaseRecord);


                            String payUrl = orderModel.getData().getPayUrl();
                            String channelCode = orderModel.getData().getChannelCode();
                            LogUtils.d(TAG, "payurl:" + payUrl + "    " + channelCode);
                            if ("WEBPAY".equals(channelCode) && StringUtils.isNotBlank(payUrl)) {
                                //使用WebPay
                                AppManager.startActivityWithData(PayWebActivity.class, payUrl, transactionId);
                            } else {
                                //使用Google内购一次性商品
                                LogUtils.d(TAG, "发起Google内购一次性商品");
                                GooglePayHelp.getInstance().initGoogleIAP(activity, referenceId, transactionId, BillingClient.ProductType.INAPP);
                                //小米国际版支付
//                                MiPayManager.getInstance().initMiPay(activity,referenceId,transactionId);
                            }

                        } else {
                            hideProgress();
                            LogUtils.e(TAG, "sdkMakeOrder---onSuccess:" + orderModel.getMessage());
                            SDKGameUtils.showServiceInfo(orderModel.getCode(), orderModel.getMessage());
                            purchaseCallBack.onFailure(orderModel.getCode(), orderModel.getMessage());
                        }


                    } catch (Exception e) {
                        hideProgress();
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(String errorMsg) {
                    hideProgress();
                    LogUtils.e(TAG, "sdkMakeOrder---onFailure:" + errorMsg);
                    purchaseCallBack.onFailure(SDKConstant.network_error, errorMsg);
                }
            });

        } catch (Exception e) {
            hideProgress();
            e.printStackTrace();
        }
    }

    /**
     * SDK Xsolla下单接口
     *
     * @param activity
     * @param purchaseCallBack
     */
    public void payByXsolla(final Activity activity, String serverId, final String referenceId, String gameExt, final PurchaseCallBack purchaseCallBack) {

        try {
            if (activity == null) {
                System.out.println("sdkMakeOrder failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (purchaseCallBack == null) {
                System.out.println("sdkMakeOrder failed:purchaseCallBack is null.");
                return;
            }

            setPurchaseCallBack(purchaseCallBack);

            if (serverId == null || referenceId == null || gameExt == null) {
                purchaseCallBack.onFailure(SDKConstant.parameter_is_null, "serverId or referenceId or gameExt is null");
                return;
            }

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                return;
            }

            if (getUser() == null || StringUtils.isBlank(getUser().getTicket())) {
                SDKToast.getInstance().ToastShow("Please login first.", 3);
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));

            showProgress(activity);
            ApiManager.getInstance().SDKXsollaMakeOrder(aesKey, ivParameter, aesKey16byRSA, serverId, referenceId, gameExt, new NetCallBack() {
                @Override
                public void onSuccess(String result) {

                    LogUtils.e(TAG, "sdkMakeOrder---onSuccess:" + aesKey + "|" + result);
                    if (result == null || result.isEmpty()) {
                        purchaseCallBack.onFailure(SDKConstant.result_is_null, "Make Order:result is null.");
                        return;
                    }
                    try {
                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        LogUtils.d(TAG, "下单:" + decodeData);
                        SDKOrderModel orderModel = (SDKOrderModel) GsonUtils.json2Bean(decodeData, SDKOrderModel.class);
                        if (orderModel == null) {
                            purchaseCallBack.onFailure(SDKConstant.model_is_null, "Make Order:orderModel is null.");
                            return;
                        }
                        if (orderModel.getCode() == 1) {
                            //创建订单成功
                            String transactionId = orderModel.getData().getTransactionId();//订单号

                            //下单追踪
                            TrackingManager.makeOrderTrack(orderModel.getData().getPrice(), "USD", transactionId, "success");

                            String payUrl = orderModel.getData().getPayUrl();
                            String channelCode = orderModel.getData().getChannelCode();
                            LogUtils.d(TAG, "payurl:" + payUrl + "    " + channelCode);
                            if (StringUtils.isNotBlank(payUrl)) {
                                //使用WebPay
                                AppManager.startActivityWithData(PayWebActivity.class, payUrl, transactionId,"Xsolla");
                            } else {
                                purchaseCallBack.onFailure(NutsCode.ERROR, "Xsolla payUrl is empty");
                            }

                        } else {
                            hideProgress();
                            LogUtils.e(TAG, "sdkMakeOrder---onSuccess:" + orderModel.getMessage());
                            SDKGameUtils.showServiceInfo(orderModel.getCode(), orderModel.getMessage());
                            purchaseCallBack.onFailure(orderModel.getCode(), orderModel.getMessage());
                        }
                    } catch (Exception e) {
                        hideProgress();
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(String errorMsg) {
                    hideProgress();
                    LogUtils.e(TAG, "sdkMakeOrder---onFailure:" + errorMsg);
                    purchaseCallBack.onFailure(SDKConstant.network_error, errorMsg);
                }
            });

        } catch (Exception e) {
            hideProgress();
            e.printStackTrace();
        }
    }

    /**
     * SDK Aghanim下单接口
     *
     * @param activity
     * @param purchaseCallBack
     */
    public void payByAghanim(final Activity activity, String serverId, final String referenceId, String gameExt, final PurchaseCallBack purchaseCallBack) {

        try {
            if (activity == null) {
                System.out.println("sdkMakeOrder failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (purchaseCallBack == null) {
                System.out.println("sdkMakeOrder failed:purchaseCallBack is null.");
                return;
            }

            setPurchaseCallBack(purchaseCallBack);

            if (serverId == null || referenceId == null || gameExt == null) {
                purchaseCallBack.onFailure(SDKConstant.parameter_is_null, "serverId or referenceId or gameExt is null");
                return;
            }

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                return;
            }

            if (getUser() == null || StringUtils.isBlank(getUser().getTicket())) {
                SDKToast.getInstance().ToastShow("Please login first.", 3);
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));

            showProgress(activity);
            ApiManager.getInstance().SDKAghanimMakeOrder(aesKey, ivParameter, aesKey16byRSA, serverId, referenceId, gameExt, new NetCallBack() {
                @Override
                public void onSuccess(String result) {

                    LogUtils.e(TAG, "sdkMakeOrder---onSuccess:" + aesKey + "|" + result);
                    if (result == null || result.isEmpty()) {
                        purchaseCallBack.onFailure(SDKConstant.result_is_null, "Make Order:result is null.");
                        return;
                    }
                    try {
                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        LogUtils.d(TAG, "下单:" + decodeData);
                        SDKOrderModel orderModel = (SDKOrderModel) GsonUtils.json2Bean(decodeData, SDKOrderModel.class);
                        if (orderModel == null) {
                            purchaseCallBack.onFailure(SDKConstant.model_is_null, "Make Order:orderModel is null.");
                            return;
                        }
                        if (orderModel.getCode() == 1) {
                            //创建订单成功
                            String transactionId = orderModel.getData().getTransactionId();//订单号

                            //下单追踪
                            TrackingManager.makeOrderTrack(orderModel.getData().getPrice(), "USD", transactionId, "success");

                            String payUrl = orderModel.getData().getPayUrl();
                            String channelCode = orderModel.getData().getChannelCode();
                            LogUtils.d(TAG, "payurl:" + payUrl + "    " + channelCode);
                            if (StringUtils.isNotBlank(payUrl)) {
                                //使用WebPay
                                AppManager.startActivityWithData(PayWebActivity.class, payUrl, transactionId,"Aghanim");
                            } else {
                                purchaseCallBack.onFailure(NutsCode.ERROR, "Aghanim payUrl is empty");
                            }

                        } else {
                            hideProgress();
                            LogUtils.e(TAG, "sdkMakeOrder---onSuccess:" + orderModel.getMessage());
                            SDKGameUtils.showServiceInfo(orderModel.getCode(), orderModel.getMessage());
                            purchaseCallBack.onFailure(orderModel.getCode(), orderModel.getMessage());
                        }
                    } catch (Exception e) {
                        hideProgress();
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(String errorMsg) {
                    hideProgress();
                    LogUtils.e(TAG, "sdkMakeOrder---onFailure:" + errorMsg);
                    purchaseCallBack.onFailure(SDKConstant.network_error, errorMsg);
                }
            });

        } catch (Exception e) {
            hideProgress();
            e.printStackTrace();
        }
    }


    /**
     * SDK订阅商品接口
     *
     * @param activity
     * @param purchaseCallBack
     */
    public void sdkSubscription(final Activity activity, String serverId, final String referenceId, String gameExt, final PurchaseCallBack purchaseCallBack) {

        try {
            if (activity == null) {
                System.out.println("sdkMakeOrder failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (purchaseCallBack == null) {
                System.out.println("sdkMakeOrder failed:purchaseCallBack is null.");
                return;
            }

            setPurchaseCallBack(purchaseCallBack);

            if (serverId == null || referenceId == null || gameExt == null) {
                purchaseCallBack.onFailure(SDKConstant.parameter_is_null, "serverId or referenceId or gameExt is null");
                return;
            }

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                return;
            }

            if (getUser() == null || StringUtils.isBlank(getUser().getTicket())) {
                SDKToast.getInstance().ToastShow("Please login first.", 3);
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));

            showProgress(activity);
            ApiManager.getInstance().SDKMakeOrder(aesKey, ivParameter, aesKey16byRSA, serverId, referenceId, gameExt, new NetCallBack() {
                @Override
                public void onSuccess(String result) {

                    LogUtils.e(TAG, "sdkMakeOrder---onSuccess:" + aesKey + "|" + result);
                    if (result == null || result.isEmpty()) {
                        SDKToast.getInstance().ToastShow("Make order result is null.", 3);
                        return;
                    }
                    try {
                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        LogUtils.d(TAG, "下单:" + decodeData);
                        SDKOrderModel orderModel = (SDKOrderModel) GsonUtils.json2Bean(decodeData, SDKOrderModel.class);
                        if (orderModel == null) {
                            SDKToast.getInstance().ToastShow("Make order orderModel is null.", 3);
                            return;
                        }
                        if (orderModel.getCode() == 1) {
                            //创建订单成功
                            String transactionId = orderModel.getData().getTransactionId();//订单号

                            //DB插入数据
//                            PurchaseRecord purchaseRecord = new PurchaseRecord();
//                            purchaseRecord.setTransactionId(transactionId);
//                            purchaseRecord.setSkuId(referenceId);
//                            purchaseRecord.setStatus(0);
//                            DBManager.getInstance().insertOrReplace(purchaseRecord);


                            //使用Google订阅
                            LogUtils.d(TAG, "发起Google订阅");
                            GooglePayHelp.getInstance().initGoogleIAP(activity, referenceId, transactionId, BillingClient.ProductType.SUBS);

                        } else {
                            hideProgress();
                            LogUtils.e(TAG, "sdkMakeOrder---onSuccess:" + orderModel.getMessage());
                            SDKGameUtils.showServiceInfo(orderModel.getCode(), orderModel.getMessage());
                            purchaseCallBack.onFailure(orderModel.getCode(), orderModel.getMessage());
                        }
                    } catch (Exception e) {
                        hideProgress();
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(String errorMsg) {
                    hideProgress();
                    LogUtils.e(TAG, "sdkMakeOrder---onFailure:" + errorMsg);
                    purchaseCallBack.onFailure(SDKConstant.network_error, errorMsg);
                }
            });

        } catch (Exception e) {
            hideProgress();
            e.printStackTrace();
        }
    }

    /**
     * 查询内购商品的本地价格
     *
     * @param activity
     * @param skuList
     * @param callback
     */
    public void sdkQuerySkuLocalPrice(Activity activity, final List<String> skuList, String skuType, final SDKGetSkuDetailsCallback callback) {

        if (activity == null) {
            System.out.println("sdkQuerySkuLocalPrice failed:Activity is null.");
            return;
        }
        setActivity(activity);

        if (callback == null) {
            System.out.println("SDKGetSkuDetailsCallback == null");
            return;
        }

        if (skuList == null || skuList.size() == 0) {
            callback.onFailure(SDKConstant.parameter_is_null, "skuList is null or skuList.size() == 0");
            return;
        }
        if (!isInitStatus()) {
            SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
            return;
        }

        GooglePayHelp.getInstance().querySkuDetails(skuList, skuType, callback);
        //改用小米国际版支付系统
//        MiPayManager.getInstance().querySkuDetails(activity,skuList,BillingClient.SkuType.INAPP,callback);
    }

    /**
     * 创角色追踪
     *
     * @param activity
     * @param serverId
     * @param roleId
     * @param roleName
     */
    public void sdkCreateRoleTracking(Activity activity, String serverId, String roleId, String roleName) {
        if (activity == null) {
            System.out.println("activity is null.");
            return;
        }
        setActivity(activity);

        if (serverId == null || roleId == null || roleName == null) {
            System.out.println("parameter is null.");
            return;
        }
        if (!isInitStatus()) {
            SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
            System.out.println("The SDK is not initialized.");
            return;
        }
        TrackingManager.createRoleTracking(activity, serverId, roleId, roleName);
    }

    /**
     * 切换SDK语言
     *
     * @param language
     */
    public void sdkUpdateLanguage(String language) {

        if (language == null || language.isEmpty()) {
            System.out.println("language is null.");
            return;
        }
        if (!isInitStatus()) {
            System.out.println("The SDK is not initialized.");
            return;
        }
        SDKManager.getInstance().getInitParameter().setLanguage(language);
        //设置客服语言
        HelpShiftManager.setHelpShiftLan(language);
        AIHelpManager.getInstance().updateSDKLanguage(SDKGameUtils.getAIHelpLanguageAlia(language));
    }


    /**
     * 在activity的onResume()方法中调用
     */
    public void sdkOnRestart(Activity activity) {

        if (activity == null) {
            System.out.println("sdkOnResume():activity == null");
            return;
        }

        if (!isInitStatus()) return;
        checkLostOrder(activity);
    }

    /**
     * 检查是否掉单
     *
     * @param activity
     */
    public void checkLostOrder(Activity activity) {
        GooglePayHelp.getInstance().initGoogleIAP(activity, new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(@NotNull BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    GooglePayHelp.getInstance().setConnected(true);
                    GooglePayHelp.getInstance().queryPurchase(activity, false, SDKConstant.INAPP, "");
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                Log.i(TAG, "line1240-onBillingServiceDisconnected()");
            }
        });

//        MiPayManager.getInstance().initMiPay(activity, new com.xiaomi.billingclient.api.BillingClientStateListener() {
//            @Override
//            public void onBillingServiceDisconnected() {
//                Log.i(TAG, "line1240-onBillingServiceDisconnected()");
//            }
//
//            @Override
//            public void onBillingSetupFinished(com.xiaomi.billingclient.api.BillingResult billingResult) {
//                if (billingResult.getResponseCode() == com.xiaomi.billingclient.api.BillingClient.BillingResponseCode.OK){
//                    MiPayManager.getInstance().setConnected(true);
//                    MiPayManager.getInstance().queryLostOrder();
//                }
//            }
//        });
    }


    /**
     * 在activity的onDestroy()方法中调用
     */
    public void sdkOnDestroy() {

//        if (!isInitStatus()) return;
        SDKToast.getInstance().toastCancel();
    }

    /**
     * 修改密码
     *
     * @param activity
     * @param account
     * @param oldPwd
     * @param newPwd
     * @param callback
     */
    public void sdkResetPwd(Activity activity, final String account, String oldPwd, String newPwd, final ResultCallBack callback) {

        try {

            if (activity == null) {
                System.out.println("sdkResetPwd failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (callback == null) {
                System.out.println("ResetPwdCallBack == null");
                return;
            }

            if (StringUtils.isBlank(account) || StringUtils.isBlank(oldPwd) || StringUtils.isBlank(newPwd)) {
                SDKToast.getInstance().ToastShow("Account,oldPwd and newPwd can't be empty.", 3);
                callback.onFailure("ic_account||oldPwd||newPwd is null.");
                return;
            }

            //账号检查
            if (!SDKGameUtils.matchAccount(account) || !SDKGameUtils.matchPw(oldPwd) || !SDKGameUtils.matchPw(newPwd)) {
                return;
            }

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                callback.onFailure("The SDK is not initialized.");
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));

            showProgress(activity);
            ApiManager.getInstance().SDKResetPwd(aesKey, ivParameter, aesKey16byRSA, account, oldPwd, newPwd, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    hideProgress();
                    if (result == null || result.isEmpty()) {
                        callback.onFailure("result is null.");
                        return;
                    }
                    try {

                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        LogUtils.d(TAG, "重置密码:" + decodeData);
                        SDKLoginModel loginModel = (SDKLoginModel) GsonUtils.json2Bean(decodeData, SDKLoginModel.class);
                        if (loginModel == null) {
                            callback.onFailure("sdkLoginModel is null.");
                            return;
                        }

                        if (loginModel.getCode() == 1) {
                            //修改密码成功
                            User user = new User();
                            user.setUserId(loginModel.getData().getPassportId());
                            user.setTicket(loginModel.getData().getTicket());
                            user.setSdkmemberType(SDKConstant.TYPE_ACCOUNT);
                            user.setUserName(account);
                            user.setBindEmail(loginModel.getData().getBindEmail());
                            setUser(user);
                            callback.onSuccess();

                            SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("resetPwdOk"), 1);
                        } else {
                            SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                            callback.onFailure(loginModel.getMessage());
                            LogUtils.e(TAG, "sdkResetPwd---onFailure:" + loginModel.getMessage());
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        callback.onFailure(e.getMessage());
                    }
                }

                @Override
                public void onFailure(String msg) {
                    hideProgress();
                    callback.onFailure(msg);
                    LogUtils.e(TAG, "sdkResetPwd---onFailure:" + msg);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * 第三方账号绑定账号密码
     *
     * @param activity
     * @param oauthid     第三方账号ID
     * @param oauthsource 第三方账号来源
     * @param account     账号
     * @param second      密码
     * @param callback
     */
    public void sdkBindAccount2Dialog(Activity activity, String oauthid, String oauthsource, final String account, String second, final ResultCallBack callback) {

        try {

            if (activity == null) {
                System.out.println("sdkResetPwd failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (callback == null) {
                System.out.println("ResultCallBack == null");
                return;
            }

            if (StringUtils.isBlank(account) || StringUtils.isBlank(second) || StringUtils.isBlank(oauthid) || StringUtils.isBlank(oauthsource)) {
                SDKToast.getInstance().ToastShow("Account,password and oauthId can't be empty.", 3);
                callback.onFailure("account||second||oauthId||oauthSource is null.");
                return;
            }

            //账号检查
            if (!SDKGameUtils.matchAccount(account) || !SDKGameUtils.matchPw(second)) {
                return;
            }

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                callback.onFailure("The SDK is not initialized.");
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));

            showProgress(activity);
            ApiManager.getInstance().SDKBindAccount(aesKey, ivParameter, aesKey16byRSA, oauthid, oauthsource, account, second, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    hideProgress();
                    if (result == null || result.isEmpty()) {
                        callback.onFailure("result is null.");
                        return;
                    }
                    try {

                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        LogUtils.d(TAG, "绑定账号data:" + decodeData);
                        SDKLoginModel loginModel = (SDKLoginModel) GsonUtils.json2Bean(decodeData, SDKLoginModel.class);
                        if (loginModel == null) {
                            callback.onFailure("sdkLoginModel is null.");
                            return;
                        }

                        if (loginModel.getCode() == 1) {
                            //绑定账号成功

                            SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("bindSucess"), 1);
                            //ticket重新生成了，保存ticket
                            User user = new User();
                            user.setUserId(loginModel.getData().getPassportId());
                            user.setTicket(loginModel.getData().getTicket());
                            user.setSdkmemberType(SDKConstant.TYPE_ACCOUNT);
                            user.setUserName(account);
                            user.setBindEmail(loginModel.getData().getBindEmail());
                            SDKManager.getInstance().setUser(user);

                            callback.onSuccess();

                        } else if (loginModel.getCode() == -8) {
                            //游客账号已绑定
                            User user = getUser();
                            user.setSdkmemberType(SDKConstant.TYPE_ACCOUNT);
                            SDKManager.getInstance().setUser(user);

                            SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                            callback.onSuccess();
                        } else {
                            SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                            callback.onFailure(loginModel.getMessage());
                            LogUtils.e(TAG, "sdkBindAccount---onFailure:" + loginModel.getMessage());
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        callback.onFailure(e.getMessage());
                    }
                }

                @Override
                public void onFailure(String msg) {
                    hideProgress();
                    callback.onFailure(msg);
                    LogUtils.e(TAG, "sdkBindAccount---onFailure:" + msg);
                }
            });

        } catch (Exception e) {
            if (callback != null) callback.onFailure(e.getMessage());
            e.printStackTrace();
        }

    }


    /**
     * 第三方账号绑定账号密码
     *
     * @param activity
     * @param oauthId     第三方账号ID
     * @param oauthSource 第三方账号来源
     * @param account     账号
     * @param second      密码
     * @param callback
     */
    public void sdkSocialBindAccount(Activity activity, String oauthId, String oauthSource, final String account, String second, final SocialBindCallBack callback) {

        try {

            if (activity == null) {
                System.out.println("sdkResetPwd failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (callback == null) {
                System.out.println("ResultCallBack == null");
                return;
            }

            if (StringUtils.isBlank(account) || StringUtils.isBlank(second) || StringUtils.isBlank(oauthId) || StringUtils.isBlank(oauthSource)) {
                SDKToast.getInstance().ToastShow("Account,password and oauthId can't be empty.", 3);
                callback.onFailure(SDKConstant.developer_error, "account||second||oauthId||oauthSource is null.");
                return;
            }

            //账号检查
            if (!SDKGameUtils.matchAccount(account) || !SDKGameUtils.matchPw(second)) {
                return;
            }

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                callback.onFailure(SDKConstant.not_init, "The SDK is not initialized.");
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));

            showProgress(activity);
            ApiManager.getInstance().AccountBindSocial(aesKey, ivParameter, aesKey16byRSA, account, second, oauthId, oauthSource, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    hideProgress();
                    if (result == null || result.isEmpty()) {
                        callback.onFailure(SDKConstant.developer_error, "result is null.");
                        return;
                    }
                    try {

                        LogUtils.d(TAG, "绑定账号data:" + aesKey + "|" + result);
                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        SDKLoginModel loginModel = (SDKLoginModel) GsonUtils.json2Bean(decodeData, SDKLoginModel.class);
                        if (loginModel == null) {
                            callback.onFailure(SDKConstant.developer_error, "sdkLoginModel is null.");
                            return;
                        }

                        if (loginModel.getCode() == 1) {
                            //绑定账号成功

                            SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("bindSucess"), 1);
                            //ticket改变了，重新保存User
                            User user = getUser();
                            user.setUserId(loginModel.getData().getPassportId());
                            user.setTicket(loginModel.getData().getTicket());
                            user.setSdkmemberType(oauthSource);
                            user.setUserName(account);
                            user.setBindEmail(loginModel.getData().getBindEmail());
                            SDKManager.getInstance().setUser(user);

                            callback.onSuccess(oauthSource, user.getTicket());
                        } else if (loginModel.getCode() == SDKConstant.STATUS_THIRD_ACCOUNT_USED) {
                            //想要绑定到的社交账号已经被占用
                            SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                            callback.onFailure(SDKConstant.CONFLICT, "STATUS_THIRD_ACCOUNT_USED");
                        } else if (loginModel.getCode() == SDKConstant.STATUS_ACCOUNT_BOUND) {
                            //-8 坚果账号已绑定
                            User user = getUser();
                            user.setSdkmemberType(oauthSource);
                            SDKManager.getInstance().setUser(user);

                            SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                            callback.onSuccess(oauthSource, user.getTicket());
                        } else {
                            SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                            callback.onFailure(loginModel.getCode(), loginModel.getMessage());
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        callback.onFailure(SDKConstant.other_error, e.getMessage());
                    }
                }

                @Override
                public void onFailure(String msg) {
                    hideProgress();
                    callback.onFailure(SDKConstant.network_error, msg);
                    LogUtils.e(TAG, "sdkBindAccount---onFailure:" + msg);
                }
            });

        } catch (Exception e) {
            if (callback != null) callback.onFailure(SDKConstant.other_error, e.getMessage());
            e.printStackTrace();
        }

    }

    /**
     * 游客绑定FB账户
     *
     * @param activity
     * @param callBack
     */
    public void sdkGuestBindFB(final Activity activity, final SocialBindCallBack callBack) {

        if (activity == null) {
            System.out.println("activity is null");
            return;
        }
        if (!isInitStatus()) {
            System.out.println("The SDK is not initialized.");
            return;
        }
        NutsLoginManager.getInstance().getFacebookId(activity, new FbLoginListener() {
            @Override
            public void onSuccess(FacebookUser fbUser) {
                LogUtils.d(TAG, "FBId:" + fbUser.getId());
                sdkGuestBindThirdAccount(activity, fbUser.getId(), SDKConstant.TYPE_FACEBOOK, callBack);
            }

            @Override
            public void onFailure(int code, String msg) {
                callBack.onFailure(code, msg);
            }

            @Override
            public void onCancel() {
                callBack.onCancel();
            }
        });

    }

    /**
     * 游客绑定Google账户
     *
     * @param activity
     * @param callBack
     */
    public void sdkGuestBindGoogle(final Activity activity, final SocialBindCallBack callBack) {

        if (activity == null || callBack == null) {
            System.out.println("activity is null or ResultCallBack is null.");
            return;
        }
        if (!isInitStatus()) {
            System.out.println("The SDK is not initialized.");
            return;
        }
        NutsLoginManager.getInstance().googleLogin(activity, new GoogleLoginListener() {
            @Override
            public void onSuccess(String googleId, String displayName) {
                LogUtils.d(TAG, "GoogleId: " + googleId);
                sdkGuestBindThirdAccount(activity, googleId, SDKConstant.TYPE_GOOGLE, callBack);
            }

            @Override
            public void onFailure(int code, String msg) {
                callBack.onFailure(code, msg);
            }
        });
    }

    /**
     * 游客绑定第三方账户
     *
     * @param activity
     * @param thirdId     第三方账号ID
     * @param thirdSource 第三方账号来源
     * @param callback
     */
    private void sdkGuestBindThirdAccount(Activity activity, final String thirdId, final String thirdSource, final SocialBindCallBack callback) {

        try {

            if (activity == null) {
                System.out.println("sdkGuestBindThirdAccount failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (callback == null) {
                System.out.println("ResultCallBack == null");
                return;
            }

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                callback.onFailure(SDKConstant.not_init, "The SDK is not initialized.");
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));

            String oauthId = Installations.id(activity);
            showProgress(activity);
            ApiManager.getInstance().SDKGuestBindThirdAccount(aesKey, ivParameter, aesKey16byRSA, oauthId, thirdId, thirdSource, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    hideProgress();
                    if (result == null || result.isEmpty()) {
                        callback.onFailure(SDKConstant.developer_error, "result is null.");
                        return;
                    }
                    try {

                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        LogUtils.d(TAG, "游客绑定三方data:" + decodeData);
                        SDKLoginModel loginModel = (SDKLoginModel) GsonUtils.json2Bean(decodeData, SDKLoginModel.class);
                        if (loginModel == null) {
                            callback.onFailure(SDKConstant.developer_error, "sdkLoginModel is null.");
                            return;
                        }

                        if (loginModel.getCode() == 1) {
                            //绑定账号成功

                            SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("bindSucess"), 1);
                            //ticket改变了，重新保存User
                            User user = new User();
                            user.setUserId(loginModel.getData().getPassportId());
                            user.setTicket(loginModel.getData().getTicket());
                            user.setSdkmemberType(thirdSource);//绑定成功后，用户类型变成了第三方类型
                            user.setUserName(thirdId);
                            SDKManager.getInstance().setUser(user);

                            callback.onSuccess(thirdSource, user.getTicket());
                        } else if (loginModel.getCode() == SDKConstant.STATUS_ACCOUNT_BOUND) {
                            //-8 游客账号已绑定
                            User user = getUser();
                            user.setSdkmemberType(thirdSource);//绑定成功后，用户类型变成了第三方类型
                            SDKManager.getInstance().setUser(user);

                            SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                            callback.onSuccess(thirdSource, user.getTicket());
                        } else if (loginModel.getCode() == SDKConstant.STATUS_THIRD_ACCOUNT_USED) {
                            //-29 社交平台账号已被绑定
                            SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                            callback.onFailure(SDKConstant.CONFLICT, "STATUS_THIRD_ACCOUNT_USED");
                        } else {
                            SDKGameUtils.showServiceInfo(loginModel.getCode(), loginModel.getMessage());
                            callback.onFailure(loginModel.getCode(), loginModel.getMessage());
                            LogUtils.e(TAG, "sdkGuestBindThirdAccount---onFailure:" + loginModel.getMessage());
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        callback.onFailure(SDKConstant.other_error, e.getMessage());
                    }
                }

                @Override
                public void onFailure(String msg) {
                    hideProgress();
                    callback.onFailure(SDKConstant.network_error, msg);
                    LogUtils.e(TAG, "sdkGuestBindThirdAccount---onFailure:" + msg);
                }
            });

        } catch (Exception e) {
            if (callback != null) callback.onFailure(SDKConstant.other_error, e.getMessage());
            e.printStackTrace();
        }

    }


    /**
     * 用户中心：坚果账号绑定邮箱
     *
     * @param activity
     * @param email    邮箱
     */
    public void sdkUserBindEmailSendCode(Activity activity, String email, final ResultCallBack resultCallBack) {

        try {

            if (resultCallBack == null) return;
            if (activity == null) {
                System.out.println("sdkUserBindEmailSendCode failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));


            if (SDKManager.getInstance().getUser() == null) return;
            String ticket = SDKManager.getInstance().getUser().getTicket();
            showProgress(activity);
            ApiManager.getInstance().SDKRequestBindEmail(aesKey, ivParameter, aesKey16byRSA, ticket, email, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    hideProgress();
                    if (result == null || result.isEmpty()) return;
                    try {

                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        LogUtils.d(TAG, "发送邮箱验证码data:" + decodeData);
                        VerifyCodeResult verifyCodeResult = (VerifyCodeResult) GsonUtils.json2Bean(decodeData, VerifyCodeResult.class);
                        if (verifyCodeResult == null) return;

                        if (verifyCodeResult.getCode() == 1) {
                            //发送邮箱验证码成功
                            SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("sendVerifySuccess"), 1);
                            resultCallBack.onSuccess();
                        } else {
                            SDKGameUtils.showServiceInfo(verifyCodeResult.getCode(), verifyCodeResult.getMessage());
                            LogUtils.e(TAG, "sdkUserBindEmailSendCode---onFailure:" + verifyCodeResult.getMessage());
                            resultCallBack.onFailure(verifyCodeResult.getMessage());
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        resultCallBack.onFailure(e.getMessage());
                    }
                }

                @Override
                public void onFailure(String msg) {
                    hideProgress();
                    LogUtils.e(TAG, "sdkUserBindEmailSendCode---onFailure:" + msg);
                    SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("Send VerifyCode Failed:" + msg), 3);
                    resultCallBack.onFailure(msg);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    /**
     * 坚果账号绑定邮箱
     *
     * @param activity
     * @param email      邮箱
     * @param verifyCode 邮箱验证码
     */
    public void sdkUserBindEmail(Activity activity, String email, String verifyCode, final ResultCallBack resultCallBack) {

        try {

            if (resultCallBack == null) return;
            if (activity == null) {
                System.out.println("sdkUserBindEmail failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));


            if (SDKManager.getInstance().getUser() == null) return;
            String ticket = SDKManager.getInstance().getUser().getTicket();
            showProgress(activity);
            ApiManager.getInstance().SDKBindEmailConfirm(aesKey, ivParameter, aesKey16byRSA, ticket, email, verifyCode, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    hideProgress();
                    if (result == null || result.isEmpty()) {
                        return;
                    }
                    try {

                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        LogUtils.d(TAG, "账号绑定邮箱data:" + decodeData);
                        VerifyCodeResult sdkResult = (VerifyCodeResult) GsonUtils.json2Bean(decodeData, VerifyCodeResult.class);
                        if (sdkResult == null) return;
                        if (sdkResult.getCode() == 1) {
                            //绑定账号成功
                            User user = getUser();
                            user.setBindEmail(sdkResult.getData().getEmail_address());
                            setUser(user);
                            SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("bindEmailSuccess"), 1);
                            resultCallBack.onSuccess();
                        } else {
                            SDKGameUtils.showServiceInfo(sdkResult.getCode(), sdkResult.getMessage());
                            LogUtils.e(TAG, "SDKBindEmailConfirm---onFailure:" + sdkResult.getMessage());
                            resultCallBack.onFailure(sdkResult.getMessage());
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        resultCallBack.onFailure(e.getMessage());
                    }
                }

                @Override
                public void onFailure(String msg) {
                    hideProgress();
                    LogUtils.e(TAG, "SDKBindEmailConfirm---onFailure:" + msg);
                    SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("Bind Email Failed:" + msg), 2);
                    resultCallBack.onFailure(msg);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * 重置密码：发送验证码
     *
     * @param activity
     * @param account  用户的账号（需要绑定邮箱）
     */
    public void sdkResetPwdSendCode(Activity activity, String account, final ResultCallBack resultCallBack) {

        try {

            if (resultCallBack == null) return;
            if (activity == null) {
                System.out.println("sdkResetPwdSendCode failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));


            if (SDKManager.getInstance().getUser() == null) return;
            showProgress(activity);
            ApiManager.getInstance().SDKRequestResetPwd(aesKey, ivParameter, aesKey16byRSA, account, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    hideProgress();
                    if (result == null || result.isEmpty()) return;

                    try {
                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        LogUtils.d(TAG, "重置密码发送验证码data:" + decodeData);
                        VerifyCodeResult codeResult = (VerifyCodeResult) GsonUtils.json2Bean(decodeData, VerifyCodeResult.class);
                        if (codeResult == null) return;

                        if (codeResult.getCode() == 1) {
                            //发送邮箱验证码成功
                            SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("sendVerifySuccess"), 1);
                            resultCallBack.onSuccess();
                        } else {
                            SDKGameUtils.showServiceInfo(codeResult.getCode(), codeResult.getMessage());
                            LogUtils.e(TAG, "SDKRequestResetPwd---onFailure:" + codeResult.getMessage());
                            resultCallBack.onFailure(codeResult.getMessage());
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        resultCallBack.onFailure(e.getMessage());
                    }
                }

                @Override
                public void onFailure(String msg) {
                    hideProgress();
                    SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("Send VerifyCode Failed:" + msg), 3);
                    LogUtils.e(TAG, "SDKRequestResetPwd---onFailure:" + msg);
                    resultCallBack.onFailure(msg);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    /**
     * 重置密码
     *
     * @param activity
     * @param account    邮箱
     * @param verifyCode 邮箱验证码
     * @param newPwd     新密码
     */
    public void sdkResetPwdByCode(final Activity activity, String account, String verifyCode, String newPwd, final ResultCallBack resultCallBack) {

        try {

            if (resultCallBack == null) return;
            if (activity == null) {
                System.out.println("sdkResetPwdByCode failed:Activity is null.");
                return;
            }
            setActivity(activity);

            if (!isInitStatus()) {
                SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
                return;
            }

            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));


            if (SDKManager.getInstance().getUser() == null) return;
            showProgress(activity);
            ApiManager.getInstance().SDKResetPwdByVerifycode(aesKey, ivParameter, aesKey16byRSA, account, verifyCode, newPwd, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    hideProgress();
                    if (result == null || result.isEmpty()) return;
                    try {

                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        LogUtils.d(TAG, "请求账号绑定邮箱data:" + decodeData);
                        VerifyCodeResult sdkResult = (VerifyCodeResult) GsonUtils.json2Bean(decodeData, VerifyCodeResult.class);
                        if (sdkResult == null) return;
                        if (sdkResult.getCode() == 1) {
                            //绑定账号成功
                            SDKManager.getInstance().handleLogout(activity);
                            SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("resetPwdSuccess"), 1);
                            resultCallBack.onSuccess();
                        } else {
                            SDKGameUtils.showServiceInfo(sdkResult.getCode(), sdkResult.getMessage());
                            LogUtils.e(TAG, "SDKResetPwdByVerifyCode---onFailure:" + sdkResult.getMessage());
                            resultCallBack.onFailure(sdkResult.getMessage());
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        resultCallBack.onFailure(e.getMessage());
                    }
                }

                @Override
                public void onFailure(String msg) {
                    hideProgress();
                    LogUtils.e(TAG, "SDKResetPwdByVerifyCode---onFailure:" + msg);
                    SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("Reset Password Failed:" + msg), 3);
                    resultCallBack.onFailure(msg);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * 打开用户中心
     */
    public void openUserCenter(Activity activity) {

        if (activity == null) return;
        setActivity(activity);

        if (!isInitStatus()) {
            SDKToast.getInstance().ToastShow("The SDK is not initialized.", 3);
            return;
        }

        if (getUser() == null || StringUtils.isBlank(getUser().getTicket())) {
            SDKToast.getInstance().ToastShow("Please login first.", 3);
            return;
        }

        UserCenterDialog.Builder builder = new UserCenterDialog.Builder(activity);
        builder.create().show();

    }

    /**
     * 截图保存
     *
     * @param activity
     */
    public void saveShot(Activity activity) {

        if (activity == null) return;
        AppManager.startActivity(ScreenShotActivity.class);


    }


    /**
     * 获取FB用户信息
     *
     * @param activity
     * @param resultCallBack
     */
    public void sdkGetFbUserInfo(Activity activity, ResultCallBack resultCallBack) {

        if (activity == null || resultCallBack == null) return;
        AppManager.startActivity(FBLoginActivity.class);
    }

    public void facebookGameLogin(FbLoginListener fbLoginListener) {

        if (fbLoginListener == null) return;
        AppManager.startActivity(FBLoginActivity.class);
        NutsLoginManager.getInstance().setFBLoginListener(fbLoginListener);
    }

    public void facebookFriendFinder() {
        AppManager.startActivity(FBLoginActivity.class);
    }

    public void facebookShareLink(Activity activity, String url, ShareResultCallBack callBack) {

        if (activity == null) {
            System.out.println("parameter is null");
            return;
        }
        if (callBack == null) {
            System.out.println("ShareResultCallBack is null");
            return;
        }
        setShareResultCallBack(callBack);
        Intent intent = new Intent(activity, FBLoginActivity.class);
        intent.putExtra(SDKConstant.openType, 1);
        intent.putExtra(SDKConstant.share_url, url);
        AppManager.startActivityWithData(activity, intent);
    }

    /**
     * 在线客服系统
     * AIHelp
     */
//    public void customerSupport(final Activity activity,final InitParameter initParameter,final String userName, final String userTags,final String serverId, final HashMap<String, Object> customData) {
//        try {
//            if (activity == null || initParameter == null) {
//                System.out.println("parameter is null");
//                return;
//            }
//            //防止快速点击
//            long currentTime = System.currentTimeMillis();
//            if (currentTime - lastTime < 2000) {
//                return;
//            } else {
//                lastTime = currentTime;
//            }
//
//            if (aiHelpInitStatus) {
//                String nutsId = "";
//                if (SDKManager.getInstance().getUser() != null && SDKManager.getInstance().getUser().getUserId() != null) {
//                    nutsId = SDKManager.getInstance().getUser().getUserId();
//                }
//                Log.e(TAG, "userName:" + userName + " nutsId:" + nutsId + " serverId:" + serverId);
//
//                ELvaChatServiceSdk.showElva(userName, nutsId, serverId, "1", customData);
//
//
//                ConversationConfig.Builder builder = new ConversationConfig.Builder();
//                builder.setAlwaysShowHumanSupportButtonInBotPage(true);
//                AIHelpSupport.showConversation(builder.build());
//                //设置用户信息
//                net.aihelp.config.UserConfig userConfig = new net.aihelp.config.UserConfig.Builder()
//                        .setServerId(serverId)
//                        .setUserName(userName)
//                        .setUserId(nutsId)
//                        .setUserTags(userTags)
//                        .setCustomData(customData.toString())
//                        .build();
//                AIHelpSupport.updateUserInfo(userConfig);
//            } else {
//                showProgress(activity);
//                initAiHelp(activity, initParameter, new ResultCallBack() {
//                    @Override
//                    public void onSuccess() {
//                        hideProgress();
//                        lastTime = 0;
//                        customerSupport(activity,initParameter,userName,userTags,serverId,customData);
//                    }
//
//                    @Override
//                    public void onFailure(String msg) {
//
//                    }
//                });
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    /**
     * 打开客服聊天界面
     * AiHelp
     */
    public void customerSupport(String playerName, String serverId, String userTags, JSONObject customData, boolean showRobot) {
//        AIHelpManager.customerSupport(playerName,serverId,userTags,customData,showRobot);
    }

    public void showFAQs(String userName, String serverId, String userTags, JSONObject customData, boolean showRobot) {
//        AIHelpManager.showFAQs(userName,serverId,userTags,customData,showRobot);
    }

    /**
     * 获取AIhelp未读消息数
     * @param callback
     */
//    public void fetchUnreadMessages(OnMessageCountArrivedCallback callback){
//        AIHelpSupport.startUnreadMessageCountPolling(callback);
//    }

    /**
     * 角色升级
     * @param activity
     * @param character 角色信息
     * @param level
     */
//    private static FirebaseAnalytics firebaseAnalytics;
//    public void fireBaseTrackingLevelUp(Activity activity, String character, long level) {
//        try {
//            if (activity==null)return;
//            Bundle bundle = new Bundle();
//            bundle.putString(FirebaseAnalytics.Param.CHARACTER, character);
//            bundle.putLong(FirebaseAnalytics.Param.LEVEL, level);
//            if (firebaseAnalytics == null){
//                firebaseAnalytics = FirebaseAnalytics.getInstance(activity);
//            }
//            firebaseAnalytics.logEvent(FirebaseAnalytics.Event.LEVEL_UP, bundle);
//        }catch (Exception e){
//            e.printStackTrace();
//        }
//    }

//    /**
//     * 教学开始
//     * @param activity
//     */
//    public void fireBaseTrackingTutorialBegin(Activity activity) {
//        try {
//            if (activity==null)return;
//            if (firebaseAnalytics == null){
//                firebaseAnalytics = FirebaseAnalytics.getInstance(activity);
//            }
//            firebaseAnalytics.logEvent(FirebaseAnalytics.Event.TUTORIAL_BEGIN, null);
//        }catch (Exception e){
//            e.printStackTrace();
//        }
//    }
//
//    /**
//     * 教学结束
//     * @param activity
//     */
//    public void fireBaseTrackingTutorialComplete(Activity activity) {
//        try {
//            if (activity==null)return;
//            if (firebaseAnalytics == null){
//                firebaseAnalytics = FirebaseAnalytics.getInstance(activity);
//            }
//            firebaseAnalytics.logEvent(FirebaseAnalytics.Event.TUTORIAL_COMPLETE, null);
//        }catch (Exception e){
//            e.printStackTrace();
//        }
//    }

    /**
     * 获取用户安装归因
     *
     * @param activity
     * @param installCallBack
     */
    public void installReferrer(Activity activity, InstallCallBack installCallBack) {
        if (!isInitStatus()) {
            System.out.println("请先初始化SDK");
            return;
        }
        InstallManager.getInstance().getInstallReferrer(activity, installCallBack);
    }

    /**
     * 系统原生的分享功能
     *
     * @param activity
     */
    public void systemSharePhoto(Activity activity, Uri uri) {
        if (activity == null) {
            Log.e("systemSharePhoto", "activity == null");
            return;
        }
        if (uri == null) {
            Log.e("systemSharePhoto", "uri == null");
            return;
        }
        Log.e("systemSharePhoto", uri.toString());
        Intent imageIntent = new Intent(Intent.ACTION_SEND);
        imageIntent.setType("image/*");
        imageIntent.putExtra(Intent.EXTRA_STREAM, uri);
        activity.startActivityForResult(Intent.createChooser(imageIntent, "SHARE VIA"), SDKConstant.SHARE_PHOTO_REQUEST_CODE);
    }

    /**
     * 系统原生分享图片功能
     *
     * @param activity
     * @param filePath
     */
    public void systemSharePhoto(Activity activity, String filePath) {
        if (activity == null) {
            Log.e("systemSharePhoto", "activity == null");
            return;
        }
        if (filePath == null) {
            Log.e("systemSharePhoto", "filePath == null");
            return;
        }
        if (!checkPermission(activity)) {
            SDKToast.getInstance().ToastShow("请先授予文件权限", 3);
            return;
        }
        FileInputStream fs = null;
        try {
            fs = new FileInputStream(filePath);
            Bitmap bitmap = BitmapFactory.decodeStream(fs);
            Uri imageUri = Uri.parse(MediaStore.Images.Media.insertImage(activity.getContentResolver(), bitmap, null, null));

            Log.e("systemSharePhoto", "path---" + filePath);
            Intent imageIntent = new Intent(Intent.ACTION_SEND);
            imageIntent.setType("image/*");
            imageIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
            activity.startActivityForResult(Intent.createChooser(imageIntent, "SHARE VIA"), SDKConstant.SHARE_PHOTO_REQUEST_CODE);
        } catch (Exception e) {
            if (e instanceof FileNotFoundException) {
                Log.e("NutsSDK", "文件未找到");
            }
            e.printStackTrace();
        } finally {
            try {
                if (fs != null) fs.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }

    public static final int REQUEST_CODE_READ_PHONE_STATE = 0x7;

    public static boolean checkPermission(Activity context) {
        if (context == null) return false;
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(context, new String[]{
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    Manifest.permission.READ_EXTERNAL_STORAGE
            }, REQUEST_CODE_READ_PHONE_STATE);
            return false;
        } else {
            LogUtils.e("the permission of '" + Manifest.permission.WRITE_EXTERNAL_STORAGE + "' is enable.");
            return true;
        }
    }

    /**
     * FB游戏请求功能
     * FB通过好友列表发送消息给好友
     *
     * @param activity
     * @param message
     */
    public void facebookAppRequest(Activity activity, String message, ResultCallBack callBack) {
        if (callBack == null) return;
        setAppRequestCallback(callBack);
        Intent intent = new Intent(activity, FBAppRequestActivity.class);
        intent.putExtra("message", message);
        AppManager.startActivityWithData(activity, intent);
    }

    public ResultCallBack getAppRequestCallback() {
        return appRequestCallback;
    }

    public void setAppRequestCallback(ResultCallBack appRequestCallback) {
        this.appRequestCallback = appRequestCallback;
    }


    /**
     * ==========================================新增2个接口==========================================
     * 1.绑定邮箱
     * 2.是否绑定FB接口
     */

    /**
     * 检查账号是否绑定FB
     *
     * @param activity
     * @param callback
     */
    public void isBindFacebook(Activity activity, BindFBCallback callback) {
        if (activity == null || callback == null) return;
        if (!SDKManager.getInstance().isInitStatus()) {
            callback.onFail(SDKConstant.Error, "请先初始化SDK");
            return;
        }
        try {
            User user = SDKManager.getInstance().getUser();
            if (user == null || StringUtils.isBlank(user.getTicket())) {
                callback.onFail(SDKConstant.ERROR, "Please Login first.");
                return;
            }
//            if (user.getSdkmemberType().equals(SDKConstant.TYPE_FACEBOOK)) {
//                callback.onSuccess(true);
//            } else {
            //修复一个 bug：
            //修复在坚果后台给账号解绑Google，客户端仍然显示已绑定状态，状态没有更新的 bug
            //每次调用接口都去服务器端查询一次
            String ticket = user.getTicket();
            String aesKey = AESUtils.generate16SecretKey();
            String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));
            ApiManager.getInstance().queryUserInfo(aesKey, ivParameter, aesKey16byRSA, ticket, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    if (StringUtils.isEmpty(result)) return;
                    String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                    if (StringUtils.isEmpty(decodeData)) return;
                    UserBindInfo userBindInfo = (UserBindInfo) GsonUtils.json2Bean(decodeData, UserBindInfo.class);
                    System.out.println(userBindInfo.toString());

                    if (userBindInfo.getCode() == SDKConstant.SUCCESS) {
                        UserBindInfo.DataBean data = userBindInfo.getData();
                        if (data == null) return;
                        callback.onSuccess(data.isBindFacebook());
                    } else {
                        callback.onFail(userBindInfo.getCode(), userBindInfo.getMessage());
                        SDKGameUtils.showServiceInfo(userBindInfo.getCode(), userBindInfo.getMessage());
                    }
                }

                @Override
                public void onFailure(String msg) {
                    callback.onFail(SDKConstant.ERROR, msg);
                    System.out.println(msg);
                }
            });
//            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 检查账号是否绑定Google
     *
     * @param activity
     * @param callback
     */
    public void isBindGoogle(Activity activity, BindGoogleCallback callback) {
        if (activity == null || callback == null) return;
        if (!SDKManager.getInstance().isInitStatus()) {
            callback.onFail(SDKConstant.Error, "请先初始化SDK");
            return;
        }
        try {
            User user = SDKManager.getInstance().getUser();
            if (user == null || StringUtils.isBlank(user.getTicket())) {
                callback.onFail(SDKConstant.ERROR, "Please Login first.");
                return;
            }
//            if (user.getSdkmemberType().equals(SDKConstant.TYPE_GOOGLE)) {
//                callback.onSuccess(true);
//            } else {
            //直接去坚果服务器查询，有一种情况是服务器端直接解绑，需要同步服务器端状态
            String ticket = user.getTicket();
            String aesKey = AESUtils.generate16SecretKey();
            String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));
            ApiManager.getInstance().queryUserInfo(aesKey, ivParameter, aesKey16byRSA, ticket, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    if (StringUtils.isEmpty(result)) return;
                    String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                    if (StringUtils.isEmpty(decodeData)) return;
                    UserBindInfo userBindInfo = (UserBindInfo) GsonUtils.json2Bean(decodeData, UserBindInfo.class);
                    System.out.println(userBindInfo.toString());

                    if (userBindInfo.getCode() == SDKConstant.SUCCESS) {
                        UserBindInfo.DataBean data = userBindInfo.getData();
                        if (data == null) return;
                        callback.onSuccess(data.isBindGoogle());
                    } else {
                        callback.onFail(userBindInfo.getCode(), userBindInfo.getMessage());
                        SDKGameUtils.showServiceInfo(userBindInfo.getCode(), userBindInfo.getMessage());
                    }
                }

                @Override
                public void onFailure(String msg) {
                    callback.onFail(SDKConstant.ERROR, msg);
                    System.out.println(msg);
                }
            });
//            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 绑定邮箱
     * 坚果账号登录才能绑定邮箱，绑定邮箱是为了找回密码
     * 游客得先绑定坚果账号才能绑定邮箱
     *
     * @param activity
     * @param callback
     */
    public void bindEmail(Activity activity, BindResultCallBack callback) {
        if (activity == null || callback == null) return;
        SDKManager.getInstance().setBindResultCallBack(callback);

        if (!SDKManager.getInstance().isInitStatus()) {
            callback.onFail(SDKConstant.Error, "请先初始化SDK");
            return;
        }
        User user = SDKManager.getInstance().getUser();
        if (user == null) {
            callback.onFail(SDKConstant.Error, "请先登录");
            return;
        }
        if (user.getSdkmemberType() != null && user.getSdkmemberType().equalsIgnoreCase(SDKConstant.TYPE_GUEST)) {
            //游客账号，先提示绑定
            SDKGameUtils.showServiceInfo(0, SDKLangConfig.getInstance().findMessage("30"));
            //先绑定账号
            BindAccountDialog.Builder builder = new BindAccountDialog.Builder(activity, new LoginCallBack() {
                @Override
                public void onSuccess(String ticket, String sdkMemberType) {
                    LogUtils.d(TAG, "绑定邮箱:账号登录成功");
                    bindEmail(activity, callback);
                }

                @Override
                public void onCancel() {
                    callback.onFail(SDKConstant.ERROR, "User cancel");
                }

                @Override
                public void onFailure(int code, String msg) {
                    callback.onFail(code, msg);
                }
            });
            builder.create().show();
        } else {
            //非游客账号
            BindEmailDialog.Builder builder = new BindEmailDialog.Builder(activity, new ResultCallBack() {
                @Override
                public void onSuccess() {
                    LogUtils.e(TAG, "绑定邮箱成功");
                    callback.onSuccess();
                }

                @Override
                public void onFailure(String msg) {
                    callback.onFail(SDKConstant.ERROR, msg);
                }
            });
            builder.create().show();
        }
    }

    /**
     * =============================================================================================
     * =============================================================================================
     *  拆分接口，无UI，UI留给游戏端适配
     * =============================================================================================
     * =============================================================================================
     */
    /**
     * 社交平台账号登录
     *
     * @param activity
     * @param loginType
     * @param loginCallBack
     */
    public void LoginBySocial(Activity activity, String loginType, LoginCallBack loginCallBack) {
        if (activity == null || loginType == null || loginCallBack == null) return;
        if (loginType.equalsIgnoreCase(SDKConstant.TYPE_FACEBOOK)) {
            //Facebook登录
            sdkLoginWithFacebook(activity, loginCallBack);
        } else {
            //Google登录
            sdkLoginWithGoogle(activity, loginCallBack);
        }
    }

    /**
     * 坚果账号登录
     *
     * @param activity
     * @param userName
     * @param pwd
     * @param loginCallBack
     */
    public void LoginByNuts(Activity activity, String userName, String pwd, LoginCallBack loginCallBack) {
        if (loginCallBack == null) return;
        if (activity == null || userName == null || pwd == null) {
            loginCallBack.onFailure(SDKConstant.STATUS_PARAMETER_ERROR,"STATUS_PARAMETER_ERROR");
            return;
        }
        if (!SDKGameUtils.matchAccount(userName)) {
            loginCallBack.onFailure(SDKConstant.STATUS_PARAMETER_ERROR,"用户名必须是6-14位字母或数字");
            return;
        }
        if (!SDKGameUtils.matchPw(pwd)){
            loginCallBack.onFailure(SDKConstant.STATUS_PARAMETER_ERROR,"密码必须是6-14位字母或数字");
            return;
        }
        //坚果账号登录
//        SDKManager.getInstance().showEmptyProgress(activity);
        SDKManager.getInstance().sdkLogin2Dialog(activity, userName, pwd, loginCallBack, new ResultCallBack() {
            @Override
            public void onSuccess() {
//                SDKManager.getInstance().hideEmptyProgress();
            }

            @Override
            public void onFailure(String msg) {
//                SDKManager.getInstance().hideEmptyProgress();
            }
        });

    }

    /**
     * 社交平台绑定接口
     *
     * @param activity           上下文
     * @param type               社交平台类型
     * @param conflict           是否发生登录冲突，true：第三方社交平台账号已被绑定，false：第三方平台账号没有被绑定
     * @param socialBindCallBack 回调接口
     */
    public void BindBySocial(Activity activity, String type, boolean conflict, SocialBindCallBack socialBindCallBack) {
        if (activity == null || type == null || socialBindCallBack == null) return;
        if (!SDKManager.getInstance().isLogin()) {
            socialBindCallBack.onFailure(SDKConstant.ERROR, "Please Login first.");
            return;
        }
        //冲突状态下，需要切换第三方社交平台账号重新绑定,只有Google登录可以切换账号，Facebook账号不能切换，只能登录FB APP已经登录的账号。
        if (conflict) socialLogout();
        QueryBindStatus(activity, new BindStatusCallBack() {
            @Override
            public void onSuccess(boolean isBind, String bindType) {
                User user = SDKManager.getInstance().getUser();
                if (isBind) {
                    //已绑定
                    socialBindCallBack.onFailure(SDKConstant.STATUS_ACCOUNT_BOUND, "STATUS_ACCOUNT_BOUND,user type:"+bindType);
                } else {
                    //未绑定
                    if (user.getSdkmemberType().equalsIgnoreCase(SDKConstant.TYPE_GUEST)) {
                        if (type.equalsIgnoreCase(SDKConstant.TYPE_GOOGLE)) {
                            sdkGuestBindGoogle(activity, socialBindCallBack);
                        } else if (type.equalsIgnoreCase(SDKConstant.TYPE_FACEBOOK)) {
                            sdkGuestBindFB(activity, socialBindCallBack);
                        }
                    } else if (user.getSdkmemberType().equalsIgnoreCase(SDKConstant.TYPE_ACCOUNT)) {
                        if (type.equalsIgnoreCase(SDKConstant.TYPE_GOOGLE)) {
                            googleBindAccount(activity, user.getUserName(), user.getPwd(), socialBindCallBack);
                        } else if (type.equalsIgnoreCase(SDKConstant.TYPE_FACEBOOK)) {
                            facebookBindAccount(activity, user.getUserName(), user.getPwd(), socialBindCallBack);
                        }
                    } else {
                        socialBindCallBack.onFailure(SDKConstant.STATUS_ACCOUNT_BOUND, "The account has bound.");
                    }
                }
            }

            @Override
            public void onFailure(int code, String msg) {
                socialBindCallBack.onFailure(code, msg);
            }
        });
    }

    /**
     * Google账号绑定坚果账号
     *
     * @param activity
     * @param account
     * @param pwd
     * @param callBack
     */
    public void googleBindAccount(Activity activity, String account, String pwd, SocialBindCallBack callBack) {
        if (activity == null || callBack == null) {
            System.out.println("activity is null or ResultCallBack is null.");
            return;
        }
        if (!isInitStatus()) {
            System.out.println("The SDK is not initialized.");
            return;
        }
        NutsLoginManager.getInstance().googleLogin(activity, new GoogleLoginListener() {
            @Override
            public void onSuccess(String googleId, String displayName) {
                LogUtils.d(TAG, "GoogleId: " + googleId);
                sdkSocialBindAccount(activity, googleId, SDKConstant.TYPE_GOOGLE, account, pwd, callBack);
            }

            @Override
            public void onFailure(int code, String msg) {
                callBack.onFailure(code, msg);
            }
        });
    }

    /**
     * FB账号绑定坚果账号
     *
     * @param activity
     * @param account
     * @param pwd
     * @param callBack
     */
    public void facebookBindAccount(Activity activity, String account, String pwd, SocialBindCallBack callBack) {
        if (activity == null || callBack == null) {
            System.out.println("activity is null or ResultCallBack is null.");
            return;
        }
        if (!isInitStatus()) {
            System.out.println("The SDK is not initialized.");
            return;
        }
        NutsLoginManager.getInstance().getFacebookId(activity, new FbLoginListener() {
            @Override
            public void onSuccess(FacebookUser fbUser) {
                LogUtils.d(TAG, "FBId:" + fbUser.getId());
                sdkSocialBindAccount(activity, fbUser.getId(), SDKConstant.TYPE_FACEBOOK, account, pwd, callBack);
            }

            @Override
            public void onFailure(int code, String msg) {
                callBack.onFailure(code, msg);
            }

            @Override
            public void onCancel() {
                callBack.onCancel();
            }
        });
    }

    /**
     * 查询绑定状态
     * 除了FB和Google，都认为是游客（包括游客和坚果账号用户）
     *
     * @param activity
     * @param callback
     */
    public void QueryBindStatus(Activity activity, BindStatusCallBack callback) {
        if (activity == null || callback == null) return;
        if (!SDKManager.getInstance().isInitStatus()) {
            callback.onFailure(SDKConstant.Error, "请先初始化SDK");
            return;
        }
        try {
            User user = SDKManager.getInstance().getUser();
            if (user == null || user.getTicket().isEmpty()) {
                callback.onFailure(SDKConstant.ERROR, "Please Login first.");
                return;
            }
            LogUtils.e(TAG,"用户类型："+user.getSdkmemberType());

            if (user.getSdkmemberType().equals(SDKConstant.TYPE_GOOGLE)) {
                callback.onSuccess(true, SDKConstant.TYPE_GOOGLE);
            } else if (user.getSdkmemberType().equals(SDKConstant.TYPE_FACEBOOK)) {
                callback.onSuccess(true, SDKConstant.TYPE_FACEBOOK);
            } else {
                String ticket = user.getTicket();
                if (StringUtils.isEmpty(ticket)) return;
                String aesKey = AESUtils.generate16SecretKey();
                String ivParameter = AESUtils.generate16SecretKey();
                String publicKey = SPManager.getInstance(activity).getString(SPKey.PUBLIC_KEY);
                String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));
                ApiManager.getInstance().queryUserInfo(aesKey, ivParameter, aesKey16byRSA, ticket, new NetCallBack() {
                    @Override
                    public void onSuccess(String result) {
                        if (StringUtils.isEmpty(result)) return;
                        String decodeData = AESUtils.decrypt(result, aesKey, ivParameter);
                        if (StringUtils.isEmpty(decodeData)) return;
                        UserBindInfo userBindInfo = (UserBindInfo) GsonUtils.json2Bean(decodeData, UserBindInfo.class);
                        System.out.println(userBindInfo.toString());

                        if (userBindInfo.getCode() == SDKConstant.SUCCESS) {
                            UserBindInfo.DataBean data = userBindInfo.getData();
                            if (data == null) {
                                callback.onFailure(userBindInfo.getCode(), "data == null");
                                return;
                            }
                            if (data.isBindFacebook()) {
                                callback.onSuccess(true, SDKConstant.TYPE_FACEBOOK);
                            } else if (data.isBindGoogle()) {
                                callback.onSuccess(true, SDKConstant.TYPE_GOOGLE);
                            } else {
                                callback.onSuccess(false, "");
                            }
                        } else {
                            callback.onFailure(userBindInfo.getCode(), userBindInfo.getMessage());
                        }
                    }

                    @Override
                    public void onFailure(String msg) {
                        callback.onFailure(SDKConstant.ERROR, msg);
                        System.out.println(msg);
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * 这一步是告诉游戏客户端，当前适用哪些支付方式
     * @param activity
     * @param callback
     */
    public void getPaymentOptions(Activity activity, NetCallBack callback) {
        if (callback == null) return;
        try {
            List<String> paymentOptions = new ArrayList<>();
            paymentOptions.add("native");
            SDKGameUtils.getUserRegions(activity, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    if (result.equalsIgnoreCase("RUS")){
                        result = "RU";
                    }
                    String userRegions = result.toUpperCase();//当前用户的国家或地区
                    LogUtils.e(TAG,"用户所在国家："+userRegions);
                    // 获取初始化时下发的支付渠道
                    List<SDKInitModel.DataBean.PaymentChannelsBean> paymentChannels = SDKManager.getInstance().getInitData().getData().getPayment_channels();

                    if (paymentChannels != null && paymentChannels.size() > 0) {
                        for (SDKInitModel.DataBean.PaymentChannelsBean paymentChannel : paymentChannels) {
                            //先判断地区是否匹配，再处理独占逻辑，未命中当前地区的规则直接跳过
                            if (paymentChannel.getRegions().contains(userRegions)){
                                if (paymentChannel.isExclusive()){
                                    //独占渠道
                                    paymentOptions.clear();
                                    if (paymentChannel.isEnabled()){
                                        //独占渠道可用，不可用直接返回[]
                                        if (!paymentOptions.contains(paymentChannel.getChannel())){
                                            paymentOptions.add(paymentChannel.getChannel());
                                        }
                                    }
                                }else {
                                    //非独占渠道
                                    if (paymentChannel.isEnabled()){
                                        if (!paymentOptions.contains(paymentChannel.getChannel())){
                                            paymentOptions.add(paymentChannel.getChannel());
                                        }
                                    }
                                }
                            }
                        }
                    }
                    //回调游戏客户端
                    String jsonStr = GsonUtils.tojsonString(paymentOptions);
                    callback.onSuccess(jsonStr);
                }

                @Override
                public void onFailure(String msg) {
                    callback.onFailure(msg);
                }
            });

        } catch (Exception e) {
            callback.onFailure(e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 这一步是告诉游戏客户端，当前适用哪些支付方式
     * @param activity
     * @param callback
     */
//    public void getPaymentOptions(Activity activity, NetCallBack callback) {
//        if (callback == null) return;
//        try {
//            List<String> paymentOptions = new ArrayList<>();
//            paymentOptions.add("native");
//            String userRegions = SDKGameUtils.getUserRegions(activity).toUpperCase();//当前用户的国家或地区
//            // 获取初始化时下发的支付渠道
//            List<SDKInitModel.DataBean.PaymentChannelsBean> paymentChannels = SDKManager.getInstance().getInitData().getData().getPayment_channels();
//
//            if (paymentChannels != null && paymentChannels.size() > 0) {
//                for (SDKInitModel.DataBean.PaymentChannelsBean paymentChannel : paymentChannels) {
//                    //先判断地区是否匹配，再处理独占逻辑，未命中当前地区的规则直接跳过
//                    if (paymentChannel.getRegions().contains(userRegions)){
//                        if (paymentChannel.isExclusive() && paymentChannel.isEnabled()){
//                            paymentOptions.clear();
//                        }
//                        paymentOptions.add(paymentChannel.getChannel());
//                    }
//                }
//            }
//
//
//            //回调游戏客户端
//            String jsonStr = GsonUtils.tojsonString(paymentOptions);
//            callback.onSuccess(jsonStr);
//        } catch (Exception e) {
//            callback.onFailure(e.getMessage());
//            e.printStackTrace();
//        }
//    }

    /**
     * 按不同渠道（原生支付，Xsolla，Aghanim）发起支付
     * @param activity
     * @param serverId
     * @param referenceId
     * @param gameExt
     * @param channel 支付渠道
     * @param netCallBack
     */
    public void sdkPurchaseWithChannel(final Activity activity, String serverId, final String referenceId, String gameExt, String channel,final NetCallBack netCallBack) {
        if (netCallBack == null) return;
        if (activity == null || serverId == null || referenceId == null || gameExt == null || channel == null) {
            netCallBack.onFailure("invalid parameters");
            return;
        }
        if (!isInitStatus() || getUser() == null || StringUtils.isBlank(getUser().getTicket())){
            netCallBack.onFailure("invalid state,you must login first");
            return;
        }
        channel = StringUtils.isBlank(channel) ? "native" : channel.trim().toLowerCase(Locale.ROOT);
        if (StringUtils.isNotBlank(channel)&& channel.equalsIgnoreCase("native")){
            SDKManager.getInstance().sdkPurchase(activity, serverId, referenceId, gameExt, new PurchaseCallBack() {
                @Override
                public void onSuccess(PayResult payResult) {
                    netCallBack.onSuccess(SDKConstant.PAID);
                }

                @Override
                public void onCancel() {
                    netCallBack.onSuccess(SDKConstant.FAILED);
                }

                @Override
                public void onFailure(int code, String msg) {
                    netCallBack.onFailure(msg);
                }
            });
        }else if (StringUtils.isNotBlank(channel) && channel.equalsIgnoreCase("xsolla")){
            SDKManager.getInstance().payByXsolla(activity, serverId, referenceId, gameExt, new PurchaseCallBack() {
                @Override
                public void onSuccess(PayResult payResult) {
                    netCallBack.onSuccess(SDKConstant.PAID);
                }

                @Override
                public void onCancel() {
                    netCallBack.onSuccess(SDKConstant.FAILED);
                }

                @Override
                public void onFailure(int code, String msg) {
                    netCallBack.onFailure(msg);
                }
            });
        }else if (StringUtils.isNotBlank(channel) && channel.equalsIgnoreCase("aghanim")){
            SDKManager.getInstance().payByAghanim(activity, serverId, referenceId, gameExt, new PurchaseCallBack() {
                @Override
                public void onSuccess(PayResult payResult) {
                    netCallBack.onSuccess(SDKConstant.PAID);
                }

                @Override
                public void onCancel() {
                    netCallBack.onSuccess(SDKConstant.FAILED);
                }

                @Override
                public void onFailure(int code, String msg) {
                    netCallBack.onFailure(msg);
                }
            });
        }else {
            netCallBack.onFailure("unsupported channel:" + channel);
        }
    }
}
