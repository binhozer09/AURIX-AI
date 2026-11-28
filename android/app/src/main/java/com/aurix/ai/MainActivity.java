package com.aurix.ai;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import java.util.ArrayList;
import java.util.List;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.libraries.ads.mobile.sdk.MobileAds;
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig;
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize;
import com.google.android.libraries.ads.mobile.sdk.banner.AdView;
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd;
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest;
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback;
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError;

public class MainActivity extends Activity {
    private static final String TAG = "AURIX_ADS";
    private static final int FILE_CHOOSER_REQUEST = 101;
    private static final int MEDIA_PERMISSION_REQUEST = 102;
    private static final String APP_URL = "https://aurix-msaz9oaz9-binhozer09-2720.vercel.app/";
    private static final String ADMOB_APP_ID = "ca-app-pub-8405817513918262~5280213305";

    // Dez unidades de anúncio carregadas simultaneamente na tela principal.
    private static final String[] BANNER_UNIT_IDS = {
        "ca-app-pub-8405817513918262/8780153817",
        "ca-app-pub-8405817513918262/4132276451",
        "ca-app-pub-8405817513918262/8676212038",
        "ca-app-pub-8405817513918262/3967131636",
        "ca-app-pub-8405817513918262/2654049966",
        "ca-app-pub-8405817513918262/2984901651",
        "ca-app-pub-8405817513918262/2793329961",
        "ca-app-pub-8405817513918262/7879949773",
        "ca-app-pub-8405817513918262/4840908800",
        "ca-app-pub-8405817513918262/3479725678"
    };

    private WebView webView;
    private final List<AdView> bannerAdViews = new ArrayList<>();
    private LinearLayout bannerContainer;
    private ValueCallback<Uri[]> fileCallback;
    private PermissionRequest pendingWebPermission;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(android.graphics.Color.rgb(23, 8, 46));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(23, 8, 46));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        webView = new WebView(this);
        root.addView(webView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Os dez espaços ficam na tela principal, em uma coluna rolável.
        ScrollView adsScroll = new ScrollView(this);
        adsScroll.setFillViewport(false);
        bannerContainer = new LinearLayout(this);
        bannerContainer.setOrientation(LinearLayout.VERTICAL);
        bannerContainer.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        adsScroll.addView(bannerContainer, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(adsScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setDatabaseEnabled(true);
        webView.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri != null && ("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()))) {
                    String host = uri.getHost();
                    if (host != null && (host.equals("aurix-msaz9oaz9-binhozer09-2720.vercel.app") || host.endsWith("vercel.app"))) return false;
                    try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); } catch (ActivityNotFoundException ignored) {}
                    return true;
                }
                return false;
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent intent = params.createIntent();
                try { startActivityForResult(intent, FILE_CHOOSER_REQUEST); }
                catch (ActivityNotFoundException e) { fileCallback = null; return false; }
                return true;
            }
            @Override public void onPermissionRequest(PermissionRequest request) {
                runOnUiThread(() -> {
                    boolean needsAudio = false, needsCamera = false;
                    for (String resource : request.getResources()) {
                        if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)) needsAudio = true;
                        if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource)) needsCamera = true;
                    }
                    boolean audioOk = !needsAudio || ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
                    boolean cameraOk = !needsCamera || ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
                    if (audioOk && cameraOk) request.grant(request.getResources());
                    else {
                        pendingWebPermission = request;
                        java.util.ArrayList<String> permissions = new java.util.ArrayList<>();
                        if (needsAudio && !audioOk) permissions.add(Manifest.permission.RECORD_AUDIO);
                        if (needsCamera && !cameraOk) permissions.add(Manifest.permission.CAMERA);
                        ActivityCompat.requestPermissions(MainActivity.this, permissions.toArray(new String[0]), MEDIA_PERMISSION_REQUEST);
                    }
                });
            }
        });
        webView.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (ActivityNotFoundException ignored) {}
        });

        if (savedInstanceState == null) webView.loadUrl(APP_URL);
        else webView.restoreState(savedInstanceState);

        initializeAds();
    }

    private void initializeAds() {
        // Inicializa o SDK na thread principal do Android.
        MobileAds.initialize(
                this,
                new InitializationConfig.Builder(ADMOB_APP_ID).build(),
                initializationStatus -> loadAllBanners()
        );
    }

    private void loadAllBanners() {
        if (isFinishing() || isDestroyed()) return;

        int widthDp = Math.max(1, (int) (getResources().getDisplayMetrics().widthPixels
                / getResources().getDisplayMetrics().density));
        AdSize adSize = AdSize.getLargeAnchoredAdaptiveBannerAdSize(this, widthDp);

        for (String unitId : BANNER_UNIT_IDS) {
            final AdView adView = new AdView(this);
            bannerAdViews.add(adView);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = (int) (4 * getResources().getDisplayMetrics().density);
            bannerContainer.addView(adView, params);

            BannerAdRequest request = new BannerAdRequest.Builder(unitId, adSize).build();
            adView.loadAd(request, new AdLoadCallback<BannerAd>() {
                @Override public void onAdLoaded(BannerAd bannerAd) {
                    Log.d(TAG, "Banner carregado: " + unitId);
                    runOnUiThread(() -> {
                        if (!isFinishing() && !isDestroyed() && bannerContainer != null) {
                            bannerContainer.requestLayout();
                        }
                    });
                }

                @Override public void onAdFailedToLoad(LoadAdError error) {
                    Log.w(TAG, "Falha ao carregar banner " + unitId + ": " + error);
                    runOnUiThread(() -> {
                        if (!isFinishing() && !isDestroyed()) {
                            adView.setVisibility(android.view.View.GONE);
                            if (bannerContainer != null) bannerContainer.requestLayout();
                        }
                    });
                }
            });
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == MEDIA_PERMISSION_REQUEST && pendingWebPermission != null) {
            boolean granted = true;
            for (int result : grantResults) if (result != PackageManager.PERMISSION_GRANTED) granted = false;
            if (granted) pendingWebPermission.grant(pendingWebPermission.getResources());
            else pendingWebPermission.deny();
            pendingWebPermission = null;
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_CHOOSER_REQUEST && fileCallback != null) {
            Uri[] result = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
            fileCallback.onReceiveValue(result);
            fileCallback = null;
        }
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) webView.saveState(outState);
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        for (AdView adView : bannerAdViews) {
            if (adView.getParent() instanceof ViewGroup) {
                ((ViewGroup) adView.getParent()).removeView(adView);
            }
            adView.destroy();
        }
        bannerAdViews.clear();
        if (webView != null) { webView.destroy(); webView = null; }
        super.onDestroy();
    }
}
