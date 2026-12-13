package com.avaperka.code;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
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

import java.util.ArrayList;

public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private static final int FILE_REQUEST = 101;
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
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                fileCallback = callback;
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "text/*"});
                startActivityForResult(Intent.createChooser(intent, "Выбрать файл"), FILE_REQUEST);
                return true;
            }
        });
        web.addJavascriptInterface(new Bridge(), "AndroidAuth");
        web.loadUrl("file:///android_asset/index.html");

        requestPermissionsNow();
    }

    private void requestPermissionsNow() {
        ArrayList<String> need = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                need.add(Manifest.permission.POST_NOTIFICATIONS);
            if (checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED)
                need.add(Manifest.permission.READ_MEDIA_IMAGES);
        } else {
            if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)
                need.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
        if (!need.isEmpty())
            requestPermissions(need.toArray(new String[0]), 100);
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        if (code != 100) return;
        for (int i = 0; i < perms.length; i++) {
            if (results[i] != PackageManager.PERMISSION_GRANTED && perms[i].equals(Manifest.permission.POST_NOTIFICATIONS)) {
                // пользователь отказался: не дожимаем, приложение работает и без уведомлений
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != FILE_REQUEST) return;
        if (fileCallback == null) return;
        fileCallback.onReceiveValue(resultCode == RESULT_OK && data != null
                ? new Uri[]{data.getData()} : null);
        fileCallback = null;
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
