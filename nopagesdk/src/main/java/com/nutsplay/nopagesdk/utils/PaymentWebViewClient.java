package com.nutsplay.nopagesdk.utils;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.net.URISyntaxException;

/**
 * 支付场景专用 WebViewClient。
 *
 * 1. 可选接入 {@link AlipayH5Interceptor}：把支付宝手机网站支付 URL 转为 Native 支付，
 *    使取消支付能返回宿主 App，而不跳到外部浏览器；
 * 2. 拦截 alipays://、weixin://、intent:// 等自定义 scheme，转交系统调起外部 App，
 *    避免 WebView 报 net::ERR_UNKNOWN_URL_SCHEME。
 *
 * 注意：targetSdkVersion >= 30 时必须在 AndroidManifest.xml 声明 <queries>，
 * 否则包可见性限制会导致 resolveActivity / startActivity 失败。
 */
public class PaymentWebViewClient extends WebViewClient {

    private static final String TAG = "PaymentWebViewClient";

    private OnExternalAppNotFoundListener listener;
    private OnExternalAppLaunchedListener launchedListener;
    private AlipayH5Interceptor alipayH5Interceptor;

    public interface OnExternalAppNotFoundListener {
        /**
         * 目标 App 未安装或无法调起时回调。
         *
         * @return true 表示宿主已自行处理（如跳应用商店），SDK 不再弹默认提示
         */
        boolean onExternalAppNotFound(Context context, String url, String scheme);
    }

    public interface OnExternalAppLaunchedListener {
        /** 已成功调起外部支付 App（如支付宝）时回调，用于返回前台后恢复订单状态。 */
        void onExternalAppLaunched(Context context, String url, String scheme);
    }

    public PaymentWebViewClient() {
    }

    public PaymentWebViewClient(OnExternalAppNotFoundListener listener) {
        this.listener = listener;
    }

    public void setOnExternalAppNotFoundListener(OnExternalAppNotFoundListener listener) {
        this.listener = listener;
    }

    public PaymentWebViewClient setOnExternalAppLaunchedListener(OnExternalAppLaunchedListener listener) {
        this.launchedListener = listener;
        return this;
    }

    /** 配置支付宝 H5 转 Native 拦截器；不设置时行为与之前完全一致。 */
    public PaymentWebViewClient setAlipayH5Interceptor(AlipayH5Interceptor interceptor) {
        this.alipayH5Interceptor = interceptor;
        return this;
    }

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        return handleUrl(view, request.getUrl().toString());
    }

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, String url) {
        return handleUrl(view, url);
    }

    private boolean handleUrl(WebView view, String url) {
        if (url == null || url.length() == 0) {
            return false;
        }
        if (url.startsWith("http://") || url.startsWith("https://")) {
            // 优先尝试支付宝 H5 转 Native；接管后 WebView 不得再加载该 URL
            if (alipayH5Interceptor != null
                    && alipayH5Interceptor.intercept(view, view.getContext(), url)) {
                return true;
            }
            return false;
        }

        Context context = view.getContext();
        try {
            if (url.startsWith("intent://")) {
                handleIntentUrl(view, context, url);
            } else {
                Uri uri = Uri.parse(url);
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                if (canResolve(context, intent)) {
                    context.startActivity(intent);
                    notifyLaunched(context, url, uri.getScheme());
                } else {
                    notifyNotFound(context, url, uri.getScheme());
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "handleUrl failed: " + url, e);
            notifyNotFound(context, url, extractScheme(url));
        }
        // 消费掉该 URL，阻止 WebView 继续加载自定义 scheme
        return true;
    }

    private void handleIntentUrl(WebView view, Context context, String url) throws URISyntaxException {
        Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        String fallbackUrl = intent.getStringExtra("browser_fallback_url");
        if (canResolve(context, intent)) {
            context.startActivity(intent);
            notifyLaunched(context, url, extractScheme(url));
        } else if (fallbackUrl != null && fallbackUrl.length() > 0) {
            view.loadUrl(fallbackUrl);
        } else {
            notifyNotFound(context, url, extractScheme(url));
        }
    }

    private boolean canResolve(Context context, Intent intent) {
        PackageManager pm = context.getPackageManager();
        return intent.resolveActivity(pm) != null;
    }

    private void notifyLaunched(Context context, String url, String scheme) {
        if (launchedListener != null) {
            launchedListener.onExternalAppLaunched(context, url, scheme);
        }
    }

    private void notifyNotFound(Context context, String url, String scheme) {
        boolean handled = listener != null
                && listener.onExternalAppNotFound(context, url, scheme);
        if (!handled) {
            Toast.makeText(context, "请先安装" + getAppName(scheme), Toast.LENGTH_SHORT).show();
        }
    }

    private static String getAppName(String scheme) {
        if ("alipays".equalsIgnoreCase(scheme)) {
            return "支付宝";
        }
        if ("weixin".equalsIgnoreCase(scheme)) {
            return "微信";
        }
        return "对应应用";
    }

    private static String extractScheme(String url) {
        int index = url.indexOf(':');
        return index > 0 ? url.substring(0, index) : "";
    }

    /** 宿主可在未安装回调中调用，跳转到应用商店安装指定应用。 */
    public static void openAppStore(Context context, String packageName) {
        try {
            Intent market = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + packageName));
            market.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(market);
        } catch (Exception e) {
            Intent web = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + packageName));
            web.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(web);
        }
    }
}
