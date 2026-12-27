package com.nutsplay.nopagesdk.manager;

import android.app.Activity;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.Purchase;
import com.nutsplay.nopagesdk.beans.InitParameter;
import com.nutsplay.nopagesdk.callback.NetCallBack;
import com.nutsplay.nopagesdk.kernel.SDKManager;
import com.nutsplay.nopagesdk.network.GsonUtils;
import com.nutsplay.nopagesdk.network.NetClient;
import com.nutsplay.nopagesdk.utils.Installations;
import com.nutsplay.nopagesdk.utils.encryption.AESUtils;
import com.nutsplay.nopagesdk.utils.encryption.SHA1Utils;
import com.nutspower.commonlibrary.utils.LogUtils;

import java.io.Serializable;
import java.net.InetAddress;
import java.util.Map;
import java.util.TreeMap;

/**
 * Created by frank-ma on 2019-09-18 19:33
 * Email: frankma9103@gmail.com
 * Desc:
 */
public class ApiManager {

    private final String TAG = getClass().getSimpleName();

    private final String DEVICE_TYPE = "Android";

    private volatile static ApiManager INSTANCE;

    private String mClientID = "", identifier="";

    private String[] domains;

    private String goDomainName1 = "https://go.0egg.com/foo";

    private int index = 0;

    private ApiManager() {
        InitParameter initParameter = SDKManager.getInstance().getInitParameter();
        if (initParameter == null){
            System.out.println("ApiManager construction failed:initParameter is null.");
            return;
        }
        mClientID = initParameter.getClientId();
        identifier = Installations.id(SDKManager.getInstance().getActivity());

//        String goDomainName1 = "https://go.0egg.com/foo";
//        String goDomainName2 = "https://go.0egg.com/foo";
//        domains = new String[]{goDomainName1,goDomainName2};
//        index = new Random().nextInt(domains.length);
    }

    public String getDeviceID(){
        if (identifier == null || identifier.isEmpty()){
            identifier = Installations.id(SDKManager.getInstance().getActivity());
        }
        return identifier;
    }

    public String getClientID(){
        if (SDKManager.getInstance().getInitParameter() == null){
            return mClientID;
        }else {
            if (mClientID == null || mClientID.isEmpty()){
                mClientID = SDKManager.getInstance().getInitParameter().getClientId();
            }
        }
        return mClientID;
    }

    public static ApiManager getInstance() {
        if (INSTANCE == null) {
            synchronized (ApiManager.class) {
                if (null == INSTANCE) {
                    INSTANCE = new ApiManager();
                }
            }
        }
        return INSTANCE;
    }

    private String getDomainName(){
//        if (domains == null || domains.length == 0) return goDomainName1;
        return goDomainName1;
    }

    /**
     * **************************************************************************************************
     */


    /**
     * 获取RSA公钥的接口
     *
     * @param jsonCallback
     */
    public void getRASPublicKey(NetCallBack jsonCallback){
        String url= getDomainName() + "/alpha";
        Map<String, String> headerMap = new TreeMap<>();
        headerMap.put("uniqueid",getDeviceID());
        NetClient.getInstance().clientGet(url, null, headerMap,jsonCallback);
    }

    /**
     * 初始化
     *
     * @param callBack
     */
    public void SDKInitGo(String aesKey16, String ivParameter,String aesKey16byRSA, NetCallBack callBack) {

        try {
            String url = getDomainName() + "/epsilon";

            Init initBean = new Init();
            initBean.setClientID(getClientID());
//            initBean.setDevice(DEVICE_TYPE);
            if (SDKManager.getInstance() != null && SDKManager.getInstance().getUser() != null) {
                initBean.setTicket(SDKManager.getInstance().getUser().getTicket()); //当前用户的ticket
            } else {
                initBean.setTicket("");
            }
            String jsonData = GsonUtils.tojsonString(initBean);
            LogUtils.d(TAG,"InitGobody："+jsonData);


            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 注册账号
     * @param aesKey16
     * @param aesKey16byRSA
     * @param callBack
     */
    public void SDKRegisterAccount(String aesKey16, String ivParameter,String aesKey16byRSA, String userName, String pwd,NetCallBack callBack){

        try {
            String url = getDomainName() + "/iota";

            AccountLogin registerAccount = new AccountLogin();
            registerAccount.setClientID(getClientID());
            registerAccount.setAccount(userName);
            registerAccount.setSecond(SHA1Utils.sha1UpperCase(pwd));
            String jsonData = GsonUtils.tojsonString(registerAccount);
//            LogUtils.d("注册",jsonData);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 登录接口
     * 为了避免这个接口被用来暴力探测账号是否存在, 于是服务器这边不会返回账号是否存在, 而是直接就返回密码错误
     * 账号不存在时返回的是-3密码错误，提示时提示：账号或密码错误
     *
     * @param userName
     * @param pwd
     * @param callBack
     */
    public void SDKLoginGo(String aesKey16, String ivParameter,String aesKey16byRSA,String userName, String pwd, NetCallBack callBack){

        try {
            String url = getDomainName() + "/sigma";

            AccountLogin accountLogin = new AccountLogin();
            accountLogin.setClientID(getClientID());
            accountLogin.setAccount(userName);
            accountLogin.setSecond(SHA1Utils.sha1UpperCase(pwd));
            String jsonData = GsonUtils.tojsonString(accountLogin);
//            LogUtils.d("登录",jsonData);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 第三方类型的登录（游客登录，FB登录，谷歌登录）
     * @param aesKey16
     * @param aesKey16byRSA
     * @param oauthsource
     * @param callBack
     */
    public void SDKLoginThird(String aesKey16, String ivParameter,String aesKey16byRSA,String oauthId,String oauthsource, NetCallBack callBack){
        try {
            String url = getDomainName() + "/omega";

            ThirdLogin thirdLogin = new ThirdLogin();
            thirdLogin.setClientID(getClientID());
            thirdLogin.setOauthId(oauthId);
            thirdLogin.setOauthSource(oauthsource);
            String jsonData = GsonUtils.tojsonString(thirdLogin);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    /**
     * 充值-下单
     * @param aesKey16
     * @param aesKey16byRSA
     * @param callBack
     */
    public void SDKMakeOrder(String aesKey16,String ivParameter, String aesKey16byRSA,String serverId,String referenceId,String gameExt, NetCallBack callBack){
        try {
            String url = getDomainName() + "/delta";

            MakeOrder makeOrder = new MakeOrder();
            makeOrder.setClientID(getClientID());
            makeOrder.setServerID(serverId);
            makeOrder.setUserID(SDKManager.getInstance().getUser().getUserId());
            makeOrder.setDevice(DEVICE_TYPE);
            makeOrder.setReferenceId(referenceId);
            makeOrder.setGameExt(gameExt);
            String jsonData = GsonUtils.tojsonString(makeOrder);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * Xsolla
     * 第三方支付充值-下单
     * @param aesKey16
     * @param aesKey16byRSA
     * @param callBack
     */
    public void SDKXsollaMakeOrder(String aesKey16,String ivParameter, String aesKey16byRSA,String serverId,String referenceId,String gameExt, NetCallBack callBack){
        try {
            String url = getDomainName() + "/alps";

            MakeOrder makeOrder = new MakeOrder();
            makeOrder.setClientID(getClientID());
            makeOrder.setServerID(serverId);
            makeOrder.setUserID(SDKManager.getInstance().getUser().getUserId());
            makeOrder.setDevice(DEVICE_TYPE);
            makeOrder.setReferenceId(referenceId);
            makeOrder.setGameExt(gameExt);
            String jsonData = GsonUtils.tojsonString(makeOrder);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * Aghanim
     * 第三方Aghanim支付充值-下单
     * @param aesKey16
     * @param aesKey16byRSA
     * @param callBack
     */
    public void SDKAghanimMakeOrder(String aesKey16,String ivParameter, String aesKey16byRSA,String serverId,String referenceId,String gameExt, NetCallBack callBack){
        try {
            String url = getDomainName() + "/aghanim";

            MakeOrder makeOrder = new MakeOrder();
            makeOrder.setClientID(getClientID());
            makeOrder.setServerID(serverId);
            makeOrder.setUserID(SDKManager.getInstance().getUser().getUserId());
            makeOrder.setDevice(DEVICE_TYPE);
            makeOrder.setReferenceId(referenceId);
            makeOrder.setGameExt(gameExt);
            String jsonData = GsonUtils.tojsonString(makeOrder);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    /**
     * 充值-回调接口
     * @param aesKey16
     * @param aesKey16byRSA
     * @param callBack
     */
    public void SDKPurchaseNotify(String type,String aesKey16, String ivParameter,String aesKey16byRSA, Purchase purchase, NetCallBack callBack){
        try {
            String url = getDomainName() + "/phi";
            if (BillingClient.ProductType.SUBS.equals(type)){
                url = getDomainName() + "/psk";
            }

            if (purchase == null) return;
            String transactionId = purchase.getAccountIdentifiers() == null ? "" : purchase.getAccountIdentifiers().getObfuscatedAccountId();
            Notify notify = new Notify();
            notify.setClientID(getClientID());
            notify.setTransactionId(transactionId);
            notify.setChannelCode("GOOGLE");
            String purchaseData = purchase.getOriginalJson();

            notify.setPurchase(purchaseData);
            String jsonData = GsonUtils.tojsonString(notify);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * 小米国际版充值-回调接口
     * @param aesKey16
     * @param aesKey16byRSA
     * @param callBack
     */
//    public void SDKPurchaseNotifyMiPay(String aesKey16, String ivParameter, String aesKey16byRSA, com.xiaomi.billingclient.api.Purchase purchase, NetCallBack callBack){
//        try {
//            String url = getDomainName() + "/phi";
//
//            if (purchase == null) return;
//            String transactionId = purchase.getObfuscatedProfileId();
//            Notify notify = new Notify();
//            notify.setClientID(getClientID());
//            notify.setTransactionId(transactionId);
//            notify.setChannelCode("XIAOMI");
//            String purchaseData = purchase.getPurchaseToken();
//
//            notify.setPurchase(purchaseData);
//            String jsonData = GsonUtils.tojsonString(notify);
//
//            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
//            Map<String, String> data = new TreeMap<>();
//            data.put("asong", encryptJsonData);
//
//            Map<String, String> headerMap = new TreeMap<>();
//            headerMap.put("uniqueid",getID());
//            headerMap.put("rak",aesKey16byRSA);
//            headerMap.put("siv",ivParameter);
//            NetClient.getInstance().clientPost(url, data, headerMap,callBack);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//    }


    /**
     * 第三方充值完成后查询订单状态接口
     * @param aesKey16
     * @param aesKey16byRSA
     * @param callBack
     */
    public void SDKQueryOrderStatus(String aesKey16, String ivParameter,String aesKey16byRSA,String transactionId, NetCallBack callBack){
        try {
            String url = getDomainName() + "/psi";

            QueryOrder queryOrder = new QueryOrder();
            queryOrder.setClientID(getClientID());
            queryOrder.setTransactionId(transactionId);
            String jsonData = GsonUtils.tojsonString(queryOrder);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 修改密码
     *
     * @param aesKey16
     * @param aesKey16byRSA
     * @param account
     * @param oldPwd
     * @param newPwd
     * @param callBack
     */
    public void SDKResetPwd(String aesKey16, String ivParameter,String aesKey16byRSA,String account,String oldPwd,String newPwd, NetCallBack callBack){

        try {
            String url = getDomainName() + "/zeta";

            ResetPwd resetPwd = new ResetPwd();
            resetPwd.setClientID(getClientID());
            resetPwd.setAccount(account);
            resetPwd.setSecond(SHA1Utils.sha1UpperCase(oldPwd));
            resetPwd.setNewsecond(SHA1Utils.sha1UpperCase(newPwd));
            String jsonData = GsonUtils.tojsonString(resetPwd);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    /**
     * 游客绑定注册账号
     *
     * @param aesKey16
     * @param aesKey16byRSA
     * @param oauthid 用户唯一标识
     * @param oauthSource 第三方来源
     * @param account 账号
     * @param second SHA1加密后大写的密码
     * @param callBack
     */
    public void SDKBindAccount(String aesKey16,String ivParameter, String aesKey16byRSA,String oauthid,String oauthSource,String account,String second, NetCallBack callBack){

        try {
            String url = getDomainName() + "/rho";

            BindAccount bindAccount = new BindAccount();
            bindAccount.setClientID(getClientID());
            bindAccount.setOauthid(oauthid);
            bindAccount.setOauthsource(oauthSource);
            bindAccount.setAccount(account);
            bindAccount.setSecond(SHA1Utils.sha1UpperCase(second));
            String jsonData = GsonUtils.tojsonString(bindAccount);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    //已注册的自定义账号, 绑定社交平台账号

    /**
     接口/sau
     功能: 已注册的自定义账号, 绑定社交平台账号
     参数:
     account 当前账号
     second  当前密码
     oauthSource 社交平台类型 如: facebook, apple, google等枚举值
     oauthId 社交平台的用户id 如:9ju1a9d8f20ad0


     返回值:
     成功:
     则返回一个含有ticket对象的成功结构体
     失败错误码:

     -3 STATUS_PASSWORD_ERROR 密码错误
     -15 STATUS_ACCOUNT_FORMAT_INVALID 旧账号格式错误

     -10 STATUS_USER_FROZEN 本账号属于被冻结状态
     -29 STATUS_THIRD_ACCOUNT_USED 想要绑定到的社交账号已经被占用


     -1 STATUS_FAIL 其他错误
     -5 STATUS_PARAMETER_ERROR 其他参数错误
     * @param aesKey16
     * @param ivParameter
     * @param aesKey16byRSA
     * @param account 当前账号
     * @param second 当前密码
     * @param oauthSource 社交平台类型 如: facebook, apple, google等枚举值
     * @param oauthId 社交平台的用户id 如:9ju1a9d8f20ad0
     * @param callBack
     */
    public void AccountBindSocial(String aesKey16,String ivParameter, String aesKey16byRSA,String account,String second,String oauthId,String oauthSource,NetCallBack callBack){

        try {
            String url = getDomainName() + "/sau";

            AccountBindSocial bindAccount = new AccountBindSocial();
            bindAccount.setClientID(getClientID());
            bindAccount.setAccount(account);
            bindAccount.setSecond(SHA1Utils.sha1UpperCase(second));
            bindAccount.setOauthId(oauthId);
            bindAccount.setOauthSource(oauthSource);
            String jsonData = GsonUtils.tojsonString(bindAccount);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * 游客绑定第三方社交平台账号

     接口/tau
     功能: 游客账号绑定社交平台账号,注意绑定社交账号并不清空以前的游客账号, 两个方式都可以进入同一个passport.甚至一个游客账号可以绑定多个社交平台账号
     参数:
     oauthSource 当前游客类型 如: android, ios, vistor 这样的枚举值
     oauthId 当前游客用户id 如:fff4264b-ee6a-3ecb-88e0-68e69bae1c49

     newoauthSource 想要绑定的社交平台类型,如: facebook, apple, google等枚举值
     newoauthId 想要绑定的社交平台用户id 如:9989113257845874


     返回值:
     成功:
     则返回一个含有ticket对象的成功结构体
     失败错误码:

     -3 STATUS_PASSWORD_ERROR 密码错误
     -2 STATUS_ACCOUNT_DO_NOT_EXIST 游客账号并不存在
     -15 STATUS_ACCOUNT_FORMAT_INVALID 旧账号格式错误

     -10 STATUS_USER_FROZEN 本账号属于被冻结状态
     -29 STATUS_THIRD_ACCOUNT_USED 想要绑定到的社交账号已经被占用


     -1 STATUS_FAIL 其他错误
     -5 STATUS_PARAMETER_ERROR 其他参数错误

     * @param aesKey16
     * @param aesKey16byRSA
     * @param oauthId 用户唯一标识
     * @param thirdId 第三方账号id
     * @param thirdSource 第三方账号来源
     * @param callBack
     */
    public void SDKGuestBindThirdAccount(String aesKey16, String ivParameter,String aesKey16byRSA,String oauthId,String thirdId,String thirdSource, NetCallBack callBack){

        try {
            String url = getDomainName() + "/tau";

            GuestBindThird guestBind = new GuestBindThird();
            guestBind.setClientID(getClientID());
            guestBind.setOauthId(oauthId);
            guestBind.setOauthSource("android");
            guestBind.setNewoauthId(thirdId);
            guestBind.setNewoauthSource(thirdSource);
            String jsonData = GsonUtils.tojsonString(guestBind);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);
        }catch (Exception e){
            e.printStackTrace();
        }
    }


    /**
     * 申请绑定邮箱验证码接口
     * 注意：
     * 1.想要绑定邮箱，必须是一个自定义注册账号的用户或者是其他登录方式但绑定了自定义账号的用户
     * 2.一个邮箱可以给多个账号绑定，但找回的时候，必须用户手动提供自定义账号是多少
     * 2.验证码有效期20分钟
     *
     * @param aesKey16
     * @param aesKey16byRSA
     * @param ticket 用户本地ticket
     * @param email 要绑定的邮箱
     * @param callBack
     */
    public void SDKRequestBindEmail(String aesKey16, String ivParameter,String aesKey16byRSA,String ticket,String email, NetCallBack callBack){

        try {
            String url = getDomainName() + "/adam";

            BindEmail bindEmail = new BindEmail();
            bindEmail.setClientID(getClientID());
            bindEmail.setTicket(ticket);
            bindEmail.setEmail(email);
            String jsonData = GsonUtils.tojsonString(bindEmail);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * 确认绑定邮箱验证码接口
     *
     * 注意：绑定的邮箱必须和之前申请验证码的邮箱相同
     *
     * @param aesKey16
     * @param aesKey16byRSA
     * @param ticket
     * @param email
     * @param verifyCode 邮箱收到的验证码
     * @param callBack
     */
    public void SDKBindEmailConfirm(String aesKey16, String ivParameter,String aesKey16byRSA,String ticket,String email,String verifyCode, NetCallBack callBack){

        try {
            String url = getDomainName() + "/mojo";

            BindEmailConfirm bindEmail = new BindEmailConfirm();
            bindEmail.setClientID(getClientID());
            bindEmail.setTicket(ticket);
            bindEmail.setEmail(email);
            bindEmail.setVerifyCode(verifyCode);
            String jsonData = GsonUtils.tojsonString(bindEmail);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);
        }catch (Exception e){
            e.printStackTrace();
        }
    }


    /**
     *
     * 申请通过邮箱验证码重置密码
     *
     * 注意：
     * 1.用户提供的是自定义账号，但系统会往用户账号的绑定邮箱内发送验证码邮件
     * 2.返回结果中会包含用户邮箱信息，应该进行部分信息屏蔽，提示ma******12@gmail.com此类信息
     * 3.验证码有效期20分钟
     *
     * @param aesKey16
     * @param aesKey16byRSA
     * @param account
     * @param callBack
     */
    public void SDKRequestResetPwd(String aesKey16, String ivParameter,String aesKey16byRSA,String account, NetCallBack callBack){

        try {
            String url = getDomainName() + "/rush";

            RequestResetPwd resetPwd = new RequestResetPwd();
            resetPwd.setClientID(getClientID());
            resetPwd.setAccount(account);
            String jsonData = GsonUtils.tojsonString(resetPwd);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * 通过邮箱验证码重置密码确认接口
     *
     * 注意：
     * 用户提供的密码必须进行一致性验证，保证两次相同，且second是加密的结果，加密格式同注册接口
     *
     * @param aesKey16
     * @param aesKey16byRSA
     * @param account 用户的自定义账号
     * @param newSecond 新密码
     * @param verifyCode 邮箱收到的验证码
     * @param callBack
     */
    public void SDKResetPwdByVerifycode(String aesKey16, String ivParameter,String aesKey16byRSA,String account,String verifyCode,String newSecond, NetCallBack callBack){

        try {
            String url = getDomainName() + "/swift";

            ResetPwdByEmail resetPwdByEmail = new ResetPwdByEmail();
            resetPwdByEmail.setClientID(getClientID());
            resetPwdByEmail.setAccount(account);
            resetPwdByEmail.setVerifycode(verifyCode);
            resetPwdByEmail.setNewsecond(SHA1Utils.sha1UpperCase(newSecond));
            String jsonData = GsonUtils.tojsonString(resetPwdByEmail);

            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);
        }catch (Exception e){
            e.printStackTrace();
        }
    }


    /**
     * 客户端上传报错日志接口
     *
     * @param aesKey16
     * @param aesKey16byRSA
     *  ticket 有则传，这样可以跟踪到单个用户，没有传空
     * @param title 报错日志标题
     * @param content 报错日志内容
     * @param callBack
     */
//    public void SDKUploadLog(Context context,String aesKey16,String ivParameter, String aesKey16byRSA,String title,String content, NetCallBack callBack){
//
//        try {
//            String url = getDomainName() + "/crash";
//
//            UploadLog uploadLog = new UploadLog();
//            uploadLog.setClientID(getClientID());
//            if (SDKManager.getInstance() != null && SDKManager.getInstance().getUser() != null && StringUtils.isNotBlank(SDKManager.getInstance().getUser().getTicket())){
//                uploadLog.setTicket(SDKManager.getInstance().getUser().getTicket()); //当前用户的ticket
//            }
//            uploadLog.setPackageName(context.getPackageName());
//            uploadLog.setCrashTitle(title);
//            uploadLog.setCrashContent(content);
//            uploadLog.setDeviceID(getID());
//            String jsonData = GsonUtils.tojsonString(uploadLog);
//
//            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);
//            Map<String, String> data = new TreeMap<>();
//            data.put("asong", encryptJsonData);
//
//            Map<String, String> headerMap = new TreeMap<>();
//            headerMap.put("uniqueid",getID());
//            headerMap.put("rak",aesKey16byRSA);
//            headerMap.put("siv",ivParameter);
//            NetClient.getInstance().clientPost(url, data, headerMap,callBack);
//        }catch (Exception e){
//            e.printStackTrace();
//        }
//    }

    /**
     * java服务器的push方法，防止一个服务器有问题，push日志不上
     */
    public void pushLog(String title, String content, NetCallBack netCallBack) {
        content += "_clientID_" + getClientID();
        content += "_clientType_" + "android";
        ping(title,content,"go.0egg.com",netCallBack);
    }

    /**
     * Ping方法
     * @param webAddress
     * @return
     */
    public void ping(String title, String content,String webAddress,NetCallBack netCallBack){

        new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        String pingResult = "";
                        if (title.equals("14") || title.equals("25")){
                            //获取公钥接口失败或初始化接口失败，才Ping接口
                            InetAddress inetAddress = InetAddress.getByName(webAddress);
                            boolean reachable = inetAddress.isReachable(5000);
                            LogUtils.e(TAG,"Ping结果："+reachable);
                            if (reachable) {
                                pingResult += "_Ping "+webAddress +" success";
                            } else {
                                pingResult += "_Ping "+webAddress +" fail";
                            }
                        }
                        String url = "http://logcat.0egg.com/crashlog?title=" + title + "&content=" + content + pingResult;
                        NetClient.getInstance().clientGetLog(url, null, null, netCallBack);
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }
            }).start();
    }

    /**
     * post请求地址：http://52.87.240.108:8081/api/reports/user_step_records
     * post参数：
     * step=                                    步骤编号，从游戏调用sdkinit开始，每个打点一个编号
     * step_type=4                         步骤类型，固定为4，表示sdk上报日志
     * time=0                                 上报时间戳，秒，默认为0则用BI服务器收到上报的时间
     * version=0.10.0.16                客户端资源版本号，sdk取不到的话就和app_version一致就行
     * app_version=0.10.0.16        客户端安装包版本号
     * user_id=0                             用户id，为0即可
     * device_id=                           设备号，游戏内是用unity生成的唯一标识，sdk可能没法获取，只用sdk上报记录同一个设备唯一即可
     *
     * //String url = "http://52.87.240.108:8081/api/reports/user_step_records";
     *
     */
    public void gameBIPushLog(Activity activity,String step,NetCallBack netCallBack){
        try {
            String url = "";
            if (SDKManager.getInstance().getInitParameter().getPushLogUrl().trim().isEmpty()) {
                return;
            }else {
                url = SDKManager.getInstance().getInitParameter().getPushLogUrl();
            }
            GameLog gameLog = new GameLog();
            gameLog.setStep(step);
            gameLog.setStep_type("4");
            gameLog.setTime(System.currentTimeMillis()/1000);
            gameLog.setVersion(AppManager.getVersionName(activity));
            gameLog.setApp_version(AppManager.getVersionName(activity));
            gameLog.setUser_id(0);
            gameLog.setDevice_id(getDeviceID());
//            gameLog.setIp(SDKGameUtils.getPublicIPAddress());
            String jsonData = GsonUtils.tojsonString(gameLog);

            Map<String, String> data = new TreeMap<>();
            data.put("asong", jsonData);

            NetClient.getInstance().clientPostLog(url, data, null,netCallBack);
        }catch (Exception e){
            e.printStackTrace();
        }
    }



    /**
     * 查询用户绑定信息接口
     * @param aesKey16
     * @param ivParameter
     * @param aesKey16byRSA
     * @param ticket
     */
    public void queryUserInfo(String aesKey16, String ivParameter,String aesKey16byRSA,String ticket,NetCallBack callBack){
        try {
            String url = getDomainName() + "/pyrenees";

            UserInfo userInfo = new UserInfo();
            userInfo.setClientID(getClientID());
            userInfo.setTicket(ticket);
            String jsonData = GsonUtils.tojsonString(userInfo);
            String encryptJsonData = AESUtils.encrypt(jsonData, aesKey16,ivParameter);

            Map<String, String> data = new TreeMap<>();
            data.put("asong", encryptJsonData);

            Map<String, String> headerMap = new TreeMap<>();
            headerMap.put("uniqueid", getDeviceID());
            headerMap.put("rak",aesKey16byRSA);
            headerMap.put("siv",ivParameter);
            NetClient.getInstance().clientPost(url, data, headerMap,callBack);
        }catch (Exception e){
            e.printStackTrace();
        }
    }



/**
 * **************************************************************************************************
 */

    /**
     * 时间戳
     *
     * @return
     */
    private String currentTime() {
        return System.currentTimeMillis() / 1000 + "";
    }

    private class Bean implements Serializable{

        private String clientID;

        public void setClientID(String clientID) {
            this.clientID = clientID;
        }
    }

    private class Init extends Bean implements Serializable{

        private String ticket = "";
        private String device = "";

        public void setTicket(String ticket) {
            this.ticket = ticket;
        }

        public void setDevice(String device) {
            this.device = device;
        }
    }

    private class ThirdLogin extends Bean implements Serializable {

        private String oauthId;
        private String oauthSource;

        public void setOauthId(String oauthId) {
            this.oauthId = oauthId;
        }

        public void setOauthSource(String oauthSource) {
            this.oauthSource = oauthSource;
        }
    }

    private class AccountLogin extends Bean implements Serializable{

        private String account;
        private String second;

        public void setAccount(String account) {
            this.account = account;
        }

        public void setSecond(String second) {
            this.second = second;
        }
    }

    private class MakeOrder extends Bean implements Serializable{

        private String serverID;
        private String userID;
        private String device;
        private String referenceId;
        private String gameExt;

        public void setServerID(String serverID) {
            this.serverID = serverID;
        }

        public void setUserID(String userID) {
            this.userID = userID;
        }

        public void setDevice(String device) {
            this.device = device;
        }

        public void setReferenceId(String referenceId) {
            this.referenceId = referenceId;
        }

        public void setGameExt(String gameExt) {
            this.gameExt = gameExt;
        }
    }

    private class Notify extends Bean implements Serializable{

        private String transactionId;
        private String purchase;
        private String channelCode;

        public void setTransactionId(String transactionId) {
            this.transactionId = transactionId;
        }

        public void setPurchase(String purchaseJson) {
            this.purchase = purchaseJson;
        }

        public void setChannelCode(String channelCode) {
            this.channelCode = channelCode;
        }
    }

    private class QueryOrder extends Bean implements Serializable{

        private String transactionId;

        public void setTransactionId(String transactionId) {
            this.transactionId = transactionId;
        }
    }

    private class ResetPwd extends Bean implements Serializable{

        private String account;

        private String second;

        private String newsecond;

        public void setAccount(String account) {
            this.account = account;
        }

        public void setSecond(String second) {
            this.second = second;
        }

        public void setNewsecond(String newsecond) {
            this.newsecond = newsecond;
        }
    }

    private class BindAccount extends Bean implements Serializable{

        private String oauthid;
        private String oauthsource;
        private String account;
        private String second;

        public void setOauthid(String oauthid) {
            this.oauthid = oauthid;
        }

        public void setOauthsource(String oauthsource) {
            this.oauthsource = oauthsource;
        }

        public void setAccount(String account) {
            this.account = account;
        }

        public void setSecond(String second) {
            this.second = second;
        }
    }
    private class AccountBindSocial extends Bean implements Serializable{
        private String account;
        private String second;
        private String oauthId;
        private String oauthSource;

        public String getAccount() {
            return account;
        }

        public void setAccount(String account) {
            this.account = account;
        }

        public String getSecond() {
            return second;
        }

        public void setSecond(String second) {
            this.second = second;
        }

        public String getOauthId() {
            return oauthId;
        }

        public void setOauthId(String oauthId) {
            this.oauthId = oauthId;
        }

        public String getOauthSource() {
            return oauthSource;
        }

        public void setOauthSource(String oauthSource) {
            this.oauthSource = oauthSource;
        }
    }

    private class GuestBindThird extends Bean implements Serializable{

        /**
         *      oauthSource 当前游客类型 如: android, ios, vistor 这样的枚举值
         *      oauthId 当前游客用户id 如:fff4264b-ee6a-3ecb-88e0-68e69bae1c49
         *
         *      newoauthSource 想要绑定的社交平台类型,如: facebook, apple, google等枚举值
         *      newoauthId 想要绑定的社交平台用户id 如:9989113257845874
         */
        private String oauthId;//当前游客用户id 如:fff4264b-ee6a-3ecb-88e0-68e69bae1c49
        private String oauthSource;//当前游客类型 如: android, ios, vistor 这样的枚举值
        private String newoauthId;//想要绑定的社交平台用户id 如:9989113257845874
        private String newoauthSource;//想要绑定的社交平台类型,如: facebook, apple, google等枚举值

        public void setOauthId(String oauthId) {
            this.oauthId = oauthId;
        }

        public void setOauthSource(String oauthSource) {
            this.oauthSource = oauthSource;
        }

        public void setNewoauthId(String newoauthId) {
            this.newoauthId = newoauthId;
        }

        public void setNewoauthSource(String newoauthSource) {
            this.newoauthSource = newoauthSource;
        }
    }

    private class BindEmail extends Bean implements Serializable{

        private String ticket;
        private String email;

        public void setTicket(String ticket) {
            this.ticket = ticket;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    private class BindEmailConfirm extends Bean implements Serializable{

        private String ticket;
        private String email;
        private String verifyCode;

        public void setTicket(String ticket) {
            this.ticket = ticket;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public void setVerifyCode(String verifyCode) {
            this.verifyCode = verifyCode;
        }
    }

    private class RequestResetPwd extends Bean implements Serializable{

        private String account;

        public void setAccount(String account) {
            this.account = account;
        }
    }

    private class ResetPwdByEmail extends Bean implements Serializable{

        private String account;
        private String verifycode;
        private String newsecond;

        public void setAccount(String account) {
            this.account = account;
        }

        public void setVerifycode(String verifycode) {
            this.verifycode = verifycode;
        }

        public void setNewsecond(String newsecond) {
            this.newsecond = newsecond;
        }
    }

    private class UploadLog extends Bean implements Serializable{

        private String ticket;
        private String crashTitle;
        private String crashContent;
        private String packageName;
        private String deviceID;

        public void setTicket(String ticket) {
            this.ticket = ticket;
        }

        public void setCrashTitle(String crashTitle) {
            this.crashTitle = crashTitle;
        }

        public void setCrashContent(String crashContent) {
            this.crashContent = crashContent;
        }

        public void setPackageName(String packageName) {
            this.packageName = packageName;
        }

        public void setDeviceID(String deviceID) {
            this.deviceID = deviceID;
        }
    }

    private class UserInfo extends Bean implements Serializable{
        private String ticket;

        public void setTicket(String ticket) {
            this.ticket = ticket;
        }
    }
    private class GameLog extends Bean implements Serializable{
        private String step;
        private String step_type;
        private long time;
        private String version;
        private int user_id;

        private String device_id;
        private String app_version;
        private String ip;

        public void setStep(String step) {
            this.step = step;
        }

        public void setStep_type(String step_type) {
            this.step_type = step_type;
        }

        public void setTime(long time) {
            this.time = time;
        }

        public void setVersion(String version) {
            this.version = version;
        }

        public void setUser_id(int user_id) {
            this.user_id = user_id;
        }

        public void setDevice_id(String device_id) {
            this.device_id = device_id;
        }

        public void setApp_version(String app_version) {
            this.app_version = app_version;
        }

        public void setIp(String ip) {
            this.ip = ip;
        }
    }

}
