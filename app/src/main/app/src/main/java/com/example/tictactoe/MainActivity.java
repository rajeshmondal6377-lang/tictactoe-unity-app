package com.example.tictactoe;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;

import androidx.appcompat.app.AppCompatActivity;

import com.unity3d.ads.IUnityAdsInitializationListener;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;
import com.unity3d.ads.UnityAds;
import com.unity3d.ads.UnityAdsShowOptions;

public class MainActivity extends AppCompatActivity {
    private WebView webView;
    private final String unityGameId = "800557544";
    private final String adUnitId = "BP_Rewarded_Android";
    private boolean isAdLoaded = false;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        webView.addJavascriptInterface(new AdBridge(), "UnityBridge");
        webView.loadUrl("file:///android_asset/tictactoe/index.html");

        UnityAds.initialize(getApplicationContext(), unityGameId, true, new IUnityAdsInitializationListener() {
            @Override
            public void onInitializationComplete() {
                loadRewardedAd();
            }

            @Override
            public void onInitializationFailed(UnityAds.UnityAdsInitializationError error, String message) {
            }
        });
    }

    private void loadRewardedAd() {
        isAdLoaded = false;
        UnityAds.load(adUnitId, new IUnityAdsLoadListener() {
            @Override
            public void onUnityAdsAdLoaded(String placementId) {
                isAdLoaded = true;
            }

            @Override
            public void onUnityAdsFailedToLoad(String placementId, UnityAds.UnityAdsLoadError error, String message) {
                isAdLoaded = false;
            }
        });
    }

    public class AdBridge {
        @JavascriptInterface
        public void showRewardedAd() {
            runOnUiThread(() -> {
                if (!isAdLoaded) {
                    loadRewardedAd();
                    return;
                }
                UnityAds.show(MainActivity.this, adUnitId, new UnityAdsShowOptions(), new IUnityAdsShowListener() {
                    @Override
                    public void onUnityAdsShowStart(String placementId) {
                    }

                    @Override
                    public void onUnityAdsShowClick(String placementId) {
                    }

                    @Override
                    public void onUnityAdsShowFailure(String placementId, UnityAds.UnityAdsShowError error, String message) {
                        loadRewardedAd();
                    }

                    @Override
                    public void onUnityAdsShowComplete(String placementId, UnityAds.UnityAdsShowCompletionState state) {
                        boolean completed = state == UnityAds.UnityAdsShowCompletionState.COMPLETED;
                        webView.evaluateJavascript("window.onUnityRewardResult(" + completed + ");", null);
                        loadRewardedAd();
                    }
                });
            });
        }
    }
}
