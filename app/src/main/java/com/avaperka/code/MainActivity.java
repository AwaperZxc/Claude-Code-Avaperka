package com.avaperka.code;

import android.app.Activity;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;
import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;
    private static final String WEB_CLIENT_ID = "533841258025-qtr8jh9uiu6eag8uo1uonf75f2r8kcjg.apps.googleusercontent.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowUniversalAccessFromFileURLs(true);

        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "AndroidAuth");
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    private void jsOn(String script) {
        web.post(() -> web.evaluateJavascript(script, null));
    }

    private class Bridge {
        @JavascriptInterface
        public void signIn() {
            // CredentialManager работает только с главного потока
            runOnUiThread(() -> {
                try {
                    CredentialManager cm = CredentialManager.create(MainActivity.this);
                    GetGoogleIdOption option = new GetGoogleIdOption.Builder()
                            .setServerClientId(WEB_CLIENT_ID)
                            .setFilterByAuthorizedAccounts(false)
                            .build();
                    GetCredentialRequest request = new GetCredentialRequest.Builder()
                            .addCredentialOption(option)
                            .build();
                    cm.getCredentialAsync(MainActivity.this, request, new CancellationSignal(), Runnable::run,
                            new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                                @Override
                                public void onResult(GetCredentialResponse result) {
                                    GoogleIdTokenCredential cred = GoogleIdTokenCredential.createFrom(result.getCredential().getData());
                                    String name = cred.getDisplayName() != null ? cred.getDisplayName() : "";
                                    String email = cred.getId();
                                    jsOn("window.onGoogleAuth(" + JSONObject.quote(name) + "," + JSONObject.quote(email) + ")");
                                }
                                @Override
                                public void onError(GetCredentialException e) {
                                    String msg = e.getMessage() != null ? e.getMessage() : "вход отменён";
                                    jsOn("window.onGoogleFail(" + JSONObject.quote(msg) + ")");
                                }
                            });
                } catch (Exception ex) {
                    String msg = ex.getMessage() != null ? ex.getMessage() : String.valueOf(ex);
                    jsOn("window.onGoogleFail(" + JSONObject.quote(msg) + ")");
                }
            });
        }
    }
}
