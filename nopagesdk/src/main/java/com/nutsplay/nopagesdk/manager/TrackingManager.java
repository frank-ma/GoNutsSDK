package com.nutsplay.nopagesdk.manager;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Handler;

import com.nutsplay.nopagesdk.beans.User;
import com.nutsplay.nopagesdk.kernel.SDKConstant;
import com.nutsplay.nopagesdk.kernel.SDKLangConfig;
import com.nutsplay.nopagesdk.kernel.SDKManager;
import com.nutsplay.nopagesdk.utils.toast.SDKToast;

import net.aihelp.config.UserConfig;

import java.util.Map;

/**
 * Created by frank-ma on 2019/6/29 12:51 PM
 * Email: frankma9103@gmail.com
 * Desc: 追踪管理类，appsflyer和DE都写在这里面
 * 替换appsflyer,以后都改用adjust做广告效果统计
 */
public class TrackingManager {

    /**
     * 事件追踪初始化
     *
     * @param application
     */
    public static void trackingInit(Application application, String afKey) {

        //AF初始化
//        AppsFlyerConversionListener conversionListener = new AppsFlyerConversionListener() {
//            @Override
//            public void onConversionDataSuccess(Map<String, Object> map) {
//                for (String attrName : map.keySet()) {
//                    LogUtils.d("AppsFlyer", "attribute: " + attrName + " = " + map.get(attrName));
//                }
//            }
//
//            @Override
//            public void onConversionDataFail(String s) {
//                LogUtils.d("AppsFlyer", "error getting conversion data: " + s);
//            }
//
//            @Override
//            public void onAppOpenAttribution(Map<String, String> map) {
//                for (String attrName : map.keySet()) {
//                    LogUtils.d("AppsFlyer", "attribute: " + attrName + " = " + map.get(attrName));
//                }
//            }
//
//            @Override
//            public void onAttributionFailure(String s) {
//                LogUtils.d("AppsFlyer", "error onAttributionFailure : " + s);
//            }
//        };
//
//        AppsFlyerLib.getInstance().init(afKey,conversionListener,application.getApplicationContext());
//        AppsFlyerLib.getInstance().startTracking(application);

    }

    /**
     * 注册账号追踪
     *
     * @param user
     */
    public static void registerTracking(User user) {
        SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("registerok"), 1);

//        Map<String, Object> eventValue = new HashMap<>();
//        eventValue.put("accountId", accountId);
//        AppsFlyerLib.getInstance().trackEvent(SDKManager.getInstance().getActivity(), "Register", eventValue);
//        GooglePayHelp.getInstance().queryPurchase(false, SDKConstant.INAPP);
        SDKManager.getInstance().checkLostOrder(SDKManager.getInstance().getActivity());

        //adjust注册账号追踪
        AdjustTraceManager.getInstance().adjustRegister(SDKManager.getInstance().getActivity());
        //热云追踪
//        ReYunTraceManager.getInstance().registerTrack(SDKConstant.TYPE_ACCOUNT,"success");
        //注册追踪
//        FirebaseManager.getInstance().registerEvent(user);
    }

    /**
     * 登录追踪
     *
     * @param user
     */
    public static void loginTracking(User user) {

        try {
            SDKManager.getInstance().setLogin(true);
            SDKManager.getInstance().setAutoLogin(true);
//            SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("loginok"), 1);


//            Map<String, Object> eventValue = new HashMap<>();
//            eventValue.put("accountId", accountId);
//            AppsFlyerLib.getInstance().trackEvent(SDKManager.getInstance().getActivity(), "Login", eventValue);

            //adjust追踪
            AdjustTraceManager.getInstance().adjustLogin(SDKManager.getInstance().getActivity());
            //热云追踪
//            ReYunTraceManager.getInstance().loginTrack(user.getUserId(), user.getSdkmemberType(), "success");

            //登录成功之后传递用户ID给客服系统
            UserConfig userConfig = new UserConfig.Builder()
                    .setUserId(user.getUserId())
                    .setUserTags("login")
                    .build();
            AIHelpManager.getInstance().updateUserInfo(userConfig);

            //Firebase追踪
//            FirebaseManager.getInstance().setUserID(user.getUserId());
//            FirebaseManager.getInstance().loginEvent(user);

            //登录成功之后检查掉单
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    SDKManager.getInstance().checkLostOrder(SDKManager.getInstance().getActivity());
                }
            }, 5000);


        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * 创建角色追踪
     *
     * @param context
     * @param serverId
     * @param roleId
     * @param roleName
     */
    public static void createRoleTracking(Context context, String serverId, String roleId, String roleName) {
        try {
//            Map<String, Object> eventValue = new HashMap<>();
//            eventValue.put("Game_ServiceId", serverId);
//            eventValue.put("Game_RoleId", roleId);
//            eventValue.put("Game_RoleName", roleName);

//            AppsFlyerLib.getInstance().trackEvent(context, "create_role", eventValue);
            //DE注意：自定义效果点必须先在平台上创建,每个APP只支持15个自定义效果点。创建方法：登录广告效果监测平台,进入对应的APP,在菜单 投放管理->效果点管理 中创建。
//            DCTrackingPoint.setEffectPoint("create_role",eventValue);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 用户产生订单时上报
     *
     * @param revenue
     * @param currency
     * @param orderId
     */
    public static void makeOrderTrack(double revenue, String currency, String orderId, String orderState) {
//        ReYunTraceManager.getInstance().makeOrderTrack(revenue,currency,orderId,orderState);
    }

    /**
     * 支付追踪
     *
     * @param accountId
     * @param orderId
     * @param currencyAmount
     * @param currencyType
     * @param payType
     */
    public static void purchaseTracking(Context context, String itemType, String accountId, String orderId, double currencyAmount, String currencyType, String payType) {

        //AF追踪
//        Map<String, Object> eventValues = new HashMap<>();
//        eventValues.put(AFInAppEventParameterName.REVENUE, currencyAmount);
//        eventValues.put(AFInAppEventParameterName.CURRENCY, currencyType);
//        eventValues.put(AFInAppEventParameterName.CONTENT_ID, orderId);
//        eventValues.put(AFInAppEventParameterName.CONTENT_TYPE, payType);
//        AppsFlyerLib.getInstance().trackEvent(context, AFInAppEventType.PURCHASE, eventValues);
//        AppsFlyerLib.getInstance().trackEvent(context, "NutsGooglePay", eventValues);
        //dataEye追踪
//        DCTrackingPoint.paymentSuccess(accountId, orderId, currencyAmount, currencyType, payType);
        //热云追踪
//        ReYunTraceManager.getInstance().googleIapTrack(currencyAmount,currencyType,orderId,"","");



        //Adjust追踪，注释掉 SDK 内部的追踪，改为暴露接口让游戏方调用的方式
        if (itemType.equals(SDKConstant.INAPP)) {
            AdjustTraceManager.getInstance().googleIap((Activity) context, currencyAmount, currencyType, orderId);
        } else if (itemType.equalsIgnoreCase("web")){
            AdjustTraceManager.getInstance().webStoreCheckOut((Activity) context, currencyAmount, currencyType, orderId);
        }

    }

    /**
     * 公共的事件追踪方法
     *
     * @param context
     * @param eventType
     * @param eventValue
     */
    public static void EventTracking(Context context, String eventType, Map<String, Object> eventValue) {
        try {
//            if (context!=null && eventType!=null && eventValue!=null){
//                AppsFlyerLib.getInstance().trackEvent(context.getApplicationContext(), eventType, eventValue);
            //DE注意：自定义效果点必须先在平台上创建,每个APP只支持15个自定义效果点。创建方法：登录广告效果监测平台,进入对应的APP,在菜单 投放管理->效果点管理 中创建。
//                DCTrackingPoint.setEffectPoint(eventType,eventValue);
//            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //登出，注销用户 ID
    public static void logout() {
        ReYunTraceManager.getInstance().logout();
        //客服系统退出登录
//        AIHelpSupport.logout();
    }
}
