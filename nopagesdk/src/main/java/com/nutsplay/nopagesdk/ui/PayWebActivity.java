package com.nutsplay.nopagesdk.ui;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.annotation.Nullable;

import com.nutsplay.nopagesdk.beans.PayResult;
import com.nutsplay.nopagesdk.beans.SDKOrderModel;
import com.nutsplay.nopagesdk.callback.NetCallBack;
import com.nutsplay.nopagesdk.kernel.SDKConstant;
import com.nutsplay.nopagesdk.kernel.SDKLangConfig;
import com.nutsplay.nopagesdk.kernel.SDKManager;
import com.nutsplay.nopagesdk.manager.ApiManager;
import com.nutsplay.nopagesdk.manager.TrackingManager;
import com.nutsplay.nopagesdk.network.GsonUtils;
import com.nutsplay.nopagesdk.utils.AlipayH5Interceptor;
import com.nutsplay.nopagesdk.utils.PaymentWebViewClient;
import com.nutsplay.nopagesdk.utils.SDKResUtils;
import com.nutsplay.nopagesdk.utils.encryption.AESUtils;
import com.nutsplay.nopagesdk.utils.encryption.RSAUtils;
import com.nutsplay.nopagesdk.utils.sputil.SPKey;
import com.nutsplay.nopagesdk.utils.sputil.SPManager;
import com.nutsplay.nopagesdk.utils.toast.SDKToast;
import com.nutspower.commonlibrary.utils.LogUtils;
import com.nutspower.commonlibrary.utils.StringUtils;

import org.xutils.common.util.LogUtil;

/**
 * Created by frankma on 2019-09-24 16:19
 * Email: frankma9103@gmail.com
 * Desc: 第三方网页支付，Xsolla等
 * 流程是这样：
 * 你先在后台找一个测试的游戏, 配置充值方法为webpay
 * 调用下单接口
 * 服务器端这里会返回给你一个url, 这个是appcharge的url, 通过webview打开.
 * 充值完成后他会回调回去, 但这个你不做验证, 他只会告诉你是成功或者失败, 你按照提示就行了, 实际上的回调是他发到我服务器的
 */
public class PayWebActivity extends BaseActivity {

    private String TAG = "PayWebActivity";
    private WebView webView;
    private ProgressBar progressBar;
    private ImageView closeView;
    private String transactionId = "", payChannel = "";
    /** 已调起支付宝等外部支付 App，切回前台时关闭支付页并触发查单 */
    private boolean waitingPayResult = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(SDKResUtils.getResId(PayWebActivity.this, "sdk_activity_payweb", "layout"));
        initView();
    }

    private void initView() {
        webView = findViewById(SDKResUtils.getResId(this, "web", "id"));
        progressBar = findViewById(SDKResUtils.getResId(this, "progress", "id"));
        closeView = findViewById(SDKResUtils.getResId(this, "close", "id"));
        initWebView();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void initWebView() {
        if (webView == null) return;
//        webView.setWebViewClient(new WebViewClient() {
//            @Override
//            public boolean shouldOverrideUrlLoading(WebView view, String url) {
//                LogUtils.e(TAG, "payweburl---------" + url);
//                return super.shouldOverrideUrlLoading(view, url);
//            }
//        });

        AlipayH5Interceptor alipayInterceptor = new AlipayH5Interceptor((activity, webView, resultCode, returnUrl) -> {
            if ("6001".equals(resultCode)) {
                // 用户取消支付，直接回到自己的订单页 / 关闭支付页
//                webView.goBack(); // 或 finish() / 加载订单页
                finish();
            } else if ("9000".equals(resultCode)) {
                // 客户端提示成功，最终状态仍以服务端查单为准
                if (!TextUtils.isEmpty(returnUrl)) webView.loadUrl(returnUrl);
            }
        });

        webView.setWebViewClient(new PaymentWebViewClient()
                .setAlipayH5Interceptor(alipayInterceptor)
                .setOnExternalAppLaunchedListener((context, url, scheme) -> {
                    LogUtils.e(TAG, "launched external pay app: " + scheme + " | " + url);
                    waitingPayResult = true;
                }));
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (progressBar == null) return;
                if (newProgress == 100) {
                    progressBar.setVisibility(View.GONE);
                } else {
                    progressBar.setProgress(newProgress);
                }
            }
        });
        WebSettings ws = webView.getSettings();
        ws.setCacheMode(WebSettings.LOAD_NO_CACHE);
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        webView.addJavascriptInterface(new JSInterface(), "android");


        //加载内容
        String payUrl = getIntent().getStringExtra("OpenData0");
        if (StringUtils.isNotBlank(payUrl)) {
            webView.loadUrl(payUrl);
        }
        transactionId = getIntent().getStringExtra("OpenData1");
        payChannel = getIntent().getStringExtra("PayChannel");

        //关闭按钮
        closeView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    /**
     * 接收支付宝取消/完成支付后的外部回跳（Manifest 中声明的 nopaysdk://pay 与 https://qr.alipay.com）。
     * 收到后直接关闭页面，由 onDestroy 中的 queryOrderStatus 向服务端确认订单状态。
     */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        LogUtils.e(TAG, "onNewIntent: " + (intent == null ? "" : intent.getData()));
        waitingPayResult = false;
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 用户未走 intent-filter 而是手动切回 App 时的兜底
        if (waitingPayResult) {
            waitingPayResult = false;
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        // 支付页返回时统一关闭并查单，避免 goBack 回到唤起支付的中间页导致重复支付
        finish();
    }

    @Override
    protected void onDestroy() {
        //查询订单支付状态
        queryOrderStatus(transactionId,payChannel);
        super.onDestroy();
    }

    /**
     * 页面关闭的时候，查询订单支付状态，
     * 以免玩家非常规操作直接关闭支付成功的页面，统计不到数据
     */
    private void queryOrderStatus(String transactionId,String payChannel) {
        try {
            final String aesKey = AESUtils.generate16SecretKey();
            final String ivParameter = AESUtils.generate16SecretKey();
            String publicKey = SPManager.getInstance(this).getString(SPKey.PUBLIC_KEY);
            String aesKey16byRSA = RSAUtils.encryptData(aesKey.getBytes(), RSAUtils.loadPublicKey(publicKey));
            ApiManager.getInstance().SDKQueryOrderStatus(aesKey,ivParameter, aesKey16byRSA, transactionId, new NetCallBack() {
                @Override
                public void onSuccess(String result) {
                    LogUtils.d(TAG, "查询订单成功：" + aesKey+"|"+result);
                    if (result == null || result.isEmpty()) {
                        SDKManager.getInstance().getPurchaseCallBack().onFailure(SDKConstant.result_is_null,"SDKQueryOrderStatus:result is null.");
                        return;
                    }
                    try {
                        String decodeData = AESUtils.decrypt(result, aesKey,ivParameter);
                        SDKOrderModel orderModel = (SDKOrderModel) GsonUtils.json2Bean(decodeData, SDKOrderModel.class);
                        if (orderModel == null) {
                            SDKManager.getInstance().getPurchaseCallBack().onFailure(SDKConstant.model_is_null,"orderModel is null.");
                            return;
                        }
                        if (orderModel.getCode() == 1) {

                            String orderId = orderModel.getData().getTransactionId();
                            double price = orderModel.getData().getPrice();
                            String currency = orderModel.getData().getCurrency();

                            handleAfterPurchaseSuccess(orderId, String.valueOf(price), currency, payChannel);

                        } else {
                            LogUtils.e(TAG, "SDKQueryOrderStatus---onSuccess:" + orderModel.getMessage());
//                            SDKGameUtils.showServiceInfo(orderModel.getCode(),orderModel.getMessage());
                            SDKManager.getInstance().getPurchaseCallBack().onFailure(orderModel.getCode(),orderModel.getMessage());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(String msg) {
                    LogUtils.d(TAG, "查询订单失败：" + msg);
                    SDKManager.getInstance().getPurchaseCallBack().onFailure(SDKConstant.Error,msg);
                }
            });
        } catch (Exception e) {
            SDKManager.getInstance().getPurchaseCallBack().onFailure(SDKConstant.Error,e.getMessage());
            e.printStackTrace();
        }

    }

    /**
     * 支付成功之后的处理
     * @param orderId
     * @param price
     * @param currency
     * @param type
     */
    private void handleAfterPurchaseSuccess(String orderId, String price, String currency, String type) {
        LogUtils.e("第三方支付成功success_story: orderid-" + orderId + "  type-" + currency + " price-" + price + " type2-" + type);
        SDKToast.getInstance().ToastShow(SDKLangConfig.getInstance().findMessage("19"), 1);
        //支付追踪
        TrackingManager.purchaseTracking(PayWebActivity.this, "web",SDKManager.getInstance().getUser().getUserId(), orderId, Double.valueOf(price), currency, type);

        //回调接口
        PayResult payParams = new PayResult();
        payParams.setCurrency(currency);
        payParams.setOrderid(orderId);
        payParams.setReferenceId(orderId);
        payParams.setSuc(true);
        payParams.setPrice(price);
        payParams.setPayType(type);
        payParams.setMessage("success_story");

        if (SDKManager.getInstance().getPurchaseCallBack() != null) {
            SDKManager.getInstance().getPurchaseCallBack().onSuccess(payParams);
        }
    }

    class JSInterface {
        @JavascriptInterface
        public void fail_story() {
            LogUtil.e("第三方支付失败-----fail_story()");
            try {
                if (SDKManager.getInstance().getPurchaseCallBack() != null) {
                    SDKManager.getInstance().getPurchaseCallBack().onFailure(SDKConstant.third_pay_failed,"third pay failed");
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                finish();
            }
        }

        @JavascriptInterface
        public void success_story(String orderid, String type, String price, String type2) {
            //type:CNY  price:0.990000 type2:XSOLLA
            try {
                handleAfterPurchaseSuccess(orderid,price,type,type2);

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                finish();
            }
        }
    }
}
