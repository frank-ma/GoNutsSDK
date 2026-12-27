package com.nutsplay.nopagesdk.utils;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.text.TextUtils;
import android.util.Log;
import android.webkit.WebView;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * 可配置的支付宝「手机网站支付转 Native 支付」拦截器。
 *
 * 通过反射调用支付宝 SDK 的 PayTask.payInterceptorWithUrl，因此本 SDK 不硬依赖支付宝 SDK：
 * - 宿主已集成支付宝 SDK：把 H5 支付 URL 转为 Native 支付，取消支付可通过回调拿到 6001 并停留在宿主 App，
 *   避免跳转 Chrome 等外部浏览器；
 * - 宿主未集成支付宝 SDK：intercept() 返回 false，自动降级为普通 H5 流程。
 *
 * 注意：若宿主对支付宝 SDK 做了混淆，需保留
 * com.alipay.sdk.app.PayTask、com.alipay.sdk.app.H5PayCallback、com.alipay.sdk.app.H5PayResultModel。
 */
public class AlipayH5Interceptor {

    private static final String TAG = "AlipayH5Interceptor";

    public interface PayResultCallback {
        /**
         * 支付结束回调（已切回主线程）。
         *
         * @param resultCode 9000 成功 / 6001 用户取消 / 4000 失败 / 8000 处理中 / 5000 重复请求 / 6002 网络错误
         * @param returnUrl  支付宝返回的应跳转地址，可能为空
         */
        void onPayResult(Activity activity, WebView view, String resultCode, String returnUrl);
    }

    private boolean enabled = true;
    private boolean showPayLoading = true;
    private PayResultCallback callback;

    public AlipayH5Interceptor() {
    }

    public AlipayH5Interceptor(PayResultCallback callback) {
        this.callback = callback;
    }

    public AlipayH5Interceptor setEnabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public AlipayH5Interceptor setShowPayLoading(boolean showPayLoading) {
        this.showPayLoading = showPayLoading;
        return this;
    }

    public AlipayH5Interceptor setPayResultCallback(PayResultCallback callback) {
        this.callback = callback;
        return this;
    }

    /**
     * 尝试把支付宝手机网站支付 URL 交给支付宝 SDK 转为 Native 支付。
     *
     * @return true 表示支付宝 SDK 已接管，WebView 不得再加载该 URL
     */
    public boolean intercept(final WebView view, Context context, String url) {
        if (!enabled || view == null || context == null || TextUtils.isEmpty(url)) {
            return false;
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return false;
        }
        final Activity activity = findActivity(context);
        if (activity == null) {
            Log.w(TAG, "cannot find Activity from WebView context");
            return false;
        }
        try {
            Class<?> payTaskClass = Class.forName("com.alipay.sdk.app.PayTask");
            Constructor<?> ctor = findConstructor(payTaskClass, activity);
            Object payTask = ctor.newInstance(activity);

            Class<?> callbackClass = Class.forName("com.alipay.sdk.app.H5PayCallback");
            Object h5Callback = Proxy.newProxyInstance(
                    callbackClass.getClassLoader(),
                    new Class<?>[]{callbackClass},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            String name = method.getName();
                            if ("onPayResult".equals(name) && args != null && args.length == 1) {
                                final String code = invokeStringGetter(args[0], "getResultCode");
                                final String returnUrl = invokeStringGetter(args[0], "getReturnUrl");
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        dispatchResult(activity, view, code, returnUrl);
                                    }
                                });
                                return null;
                            }
                            if ("hashCode".equals(name)) {
                                return System.identityHashCode(proxy);
                            }
                            if ("equals".equals(name)) {
                                return proxy == args[0];
                            }
                            if ("toString".equals(name)) {
                                return "AlipayH5InterceptorCallback";
                            }
                            return null;
                        }
                    });

            Method interceptMethod = payTaskClass.getMethod(
                    "payInterceptorWithUrl", String.class, boolean.class, callbackClass);
            Object result = interceptMethod.invoke(payTask, url, showPayLoading, h5Callback);
            return Boolean.TRUE.equals(result);
        } catch (Throwable t) {
            Log.w(TAG, "alipay sdk unavailable or intercept failed, fallback to H5: "
                    + t.getMessage());
            return false;
        }
    }

    private void dispatchResult(Activity activity, WebView view, String code, String returnUrl) {
        if (callback != null) {
            callback.onPayResult(activity, view, code, returnUrl);
        } else if (!TextUtils.isEmpty(returnUrl)) {
            view.loadUrl(returnUrl);
        }
    }

    private static Constructor<?> findConstructor(Class<?> payTaskClass, Activity activity)
            throws NoSuchMethodException {
        try {
            return payTaskClass.getConstructor(Activity.class);
        } catch (NoSuchMethodException ignored) {
            return payTaskClass.getConstructor(Context.class);
        }
    }

    private static String invokeStringGetter(Object target, String methodName) {
        if (target == null) {
            return null;
        }
        try {
            Method m = target.getClass().getMethod(methodName);
            Object value = m.invoke(target);
            return value == null ? null : value.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }
}
