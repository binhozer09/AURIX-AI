package com.aurix.ai;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.ViewGroup;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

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

    // Dez blocos cadastrados pelo proprietário. Um único banner fica visível
    // por sessão; o próximo bloco é selecionado na próxima abertura do app.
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
    private AdView bannerAdView;
    private FrameLayout bannerContainer;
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

        // Um banner ancorado no rodapé mantém o chat visível e evita empilhar
        // anúncios ou colocá-los sobre os controles da conversa.
        bannerContainer = new FrameLayout(this);
        bannerContainer.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        root.addView(bannerContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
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
        // A inicialização do SDK é executada fora da thread principal.
        new Thread(() -> MobileAds.initialize(
                this,
                new InitializationConfig.Builder(ADMOB_APP_ID).build(),
                initializationStatus -> runOnUiThread(this::loadNextBanner)
        )).start();
    }

    private void loadNextBanner() {
        if (isFinishing() || isDestroyed() || BANNER_UNIT_IDS.length == 0) return;

        SharedPreferences preferences = getSharedPreferences("aurix_admob", MODE_PRIVATE);
        int index = preferences.getInt("next_banner_index", 0);
        if (index < 0 || index >= BANNER_UNIT_IDS.length) index = 0;
        String unitId = BANNER_UNIT_IDS[index];
        preferences.edit().putInt("next_banner_index", (index + 1) % BANNER_UNIT_IDS.length).apply();

        bannerAdView = new AdView(this);
        bannerContainer.addView(bannerAdView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER));

        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int widthDp = Math.max(1, (int) (metrics.widthPixels / metrics.density));
        AdSize adSize = AdSize.getLargeAnchoredAdaptiveBannerAdSize(this, widthDp);
        BannerAdRequest request = new BannerAdRequest.Builder(unitId, adSize).build();

        bannerAdView.loadAd(request, new AdLoadCallback<BannerAd>() {
            @Override public void onAdLoaded(BannerAd bannerAd) {
                Log.d(TAG, "Banner carregado: " + unitId);
                bannerContainer.requestLayout();
            }

            @Override public void onAdFailedToLoad(LoadAdError error) {
                Log.w(TAG, "Falha ao carregar banner " + unitId + ": " + error);
                bannerContainer.removeView(bannerAdView);
                bannerAdView.destroy();
                bannerAdView = null;
            }
        });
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
        if (bannerAdView != null) {
            if (bannerAdView.getParent() instanceof ViewGroup) {
                ((ViewGroup) bannerAdView.getParent()).removeView(bannerAdView);
            }
            bannerAdView.destroy();
            bannerAdView = null;
        }
        if (webView != null) { webView.destroy(); webView = null; }
        super.onDestroy();
    }
}
