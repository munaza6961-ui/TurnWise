package com.example.turnwise;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class BrowserActivity extends AppCompatActivity {
    private static final String LOCAL_PAGE = "file:///android_asset/turnwise.html";
    private static final String GOOGLE = "https://www.google.com";

    private WebView webView;
    private ProgressBar progress;
    private EditText etUrl;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browser);

        webView = findViewById(R.id.webView);
        progress = findViewById(R.id.progress);
        etUrl = findViewById(R.id.etUrl);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                etUrl.setText(url);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progress.setProgress(newProgress);
                progress.setVisibility(newProgress < 100 ? View.VISIBLE : View.GONE);
            }
        });

        findViewById(R.id.ibBack).setOnClickListener(v -> handleBrowserBack());
        findViewById(R.id.ibForward).setOnClickListener(v -> {
            if (webView.canGoForward()) {
                webView.goForward();
            }
        });
        findViewById(R.id.ibGo).setOnClickListener(v -> loadFromAddressBar());
        findViewById(R.id.btnLocal).setOnClickListener(v ->
                webView.loadUrl(LOCAL_PAGE));
        findViewById(R.id.btnGoogle).setOnClickListener(v ->
                webView.loadUrl(GOOGLE));

        etUrl.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO) {
                loadFromAddressBar();
                return true;
            }
            return false;
        });

        getOnBackPressedDispatcher().addCallback(this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        handleBrowserBack();
                    }
                });

        if (savedInstanceState == null) {
            webView.loadUrl(LOCAL_PAGE);
        }
    }

    private void loadFromAddressBar() {
        String url = etUrl.getText().toString().trim();
        if (url.isEmpty()) {
            return;
        }
        if (!url.startsWith("http://")
                && !url.startsWith("https://")
                && !url.startsWith("file:")) {
            url = "https://" + url;
        }
        webView.loadUrl(url);
    }

    private void handleBrowserBack() {
        String currentUrl = webView.getUrl();
        if (currentUrl != null && currentUrl.startsWith(LOCAL_PAGE)) {
            Intent dashboardIntent = new Intent(this, HomeActivity.class);
            dashboardIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(dashboardIntent);
            finish();
        } else {
            webView.loadUrl(LOCAL_PAGE);
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
