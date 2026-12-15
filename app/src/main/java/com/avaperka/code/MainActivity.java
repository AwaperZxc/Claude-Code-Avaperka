package com.avaperka.code;

import android.Manifest;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Environment;
import android.provider.MediaStore;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;
import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private SpeechRecognizer recognizer;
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
        web.addJavascriptInterface(new PhoneBridge(this), "AndroidPhone");
        web.addJavascriptInterface(new SaveBridge(), "AndroidBridge");
        web.loadUrl("file:///android_asset/index.html");

        requestPermissionsNow();
    }

    private void requestPermissionsNow() {
        ArrayList<String> need = new ArrayList<>();
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            need.add(Manifest.permission.RECORD_AUDIO);
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                need.add(Manifest.permission.POST_NOTIFICATIONS);
            if (checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED)
                need.add(Manifest.permission.READ_MEDIA_IMAGES);
        } else if (Build.VERSION.SDK_INT >= 29) {
            if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)
                need.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        } else {
            if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)
                need.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)
                need.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
        if (!need.isEmpty())
            requestPermissions(need.toArray(new String[0]), 100);
    }

    private void jsOn(String script) {
        web.post(() -> web.evaluateJavascript(script, null));
    }

    private void stopRecognizer() {
        if (recognizer != null) {
            recognizer.destroy();
            recognizer = null;
        }
    }

    @Override
    protected void onDestroy() {
        stopRecognizer();
        super.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        if (code != 100) return;
        for (int i = 0; i < perms.length; i++) {
            if (results[i] != PackageManager.PERMISSION_GRANTED && perms[i].equals(Manifest.permission.RECORD_AUDIO)) {
                // отказались от микрофона: голос просто не заработает, приложение живёт без него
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

    /* ===== Сохранение файлов из игры/кода в «Загрузки» ===== */

    private class SaveBridge {
        @JavascriptInterface
        public void saveFile(final String name, final String base64, final String mime) {
            new Thread(() -> saveToDownloads(name, base64, mime)).start();
        }
    }

    private static String guessMime(String name) {
        String n = name == null ? "" : name.toLowerCase();
        if (n.endsWith(".html") || n.endsWith(".htm")) return "text/html";
        if (n.endsWith(".js")) return "text/javascript";
        if (n.endsWith(".css")) return "text/css";
        if (n.endsWith(".json")) return "application/json";
        if (n.endsWith(".md")) return "text/markdown";
        return "text/plain";
    }

    private void saveToDownloads(String name, String base64, String mime) {
        String fileName = (name == null || name.trim().isEmpty()) ? "файл.html" : name.trim();
        String type = (mime == null || mime.trim().isEmpty()) ? guessMime(fileName) : mime.trim();
        try {
            final byte[] bytes = Base64.decode(base64 == null ? "" : base64, Base64.DEFAULT);
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                cv.put(MediaStore.Downloads.MIME_TYPE, type);
                cv.put(MediaStore.Downloads.IS_PENDING, 1);
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) throw new IllegalStateException("система не дала создать файл");
                try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                    if (os == null) throw new IllegalStateException("не открыть поток записи");
                    os.write(bytes);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.Downloads.IS_PENDING, 0);
                getContentResolver().update(uri, done, null, null);
            } else {
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!dir.exists()) dir.mkdirs();
                File f = new File(dir, fileName);
                int n = 1;
                while (f.exists()) {
                    String base = fileName;
                    int dot = fileName.lastIndexOf('.');
                    String stem = dot > 0 ? fileName.substring(0, dot) : fileName;
                    String ext = dot > 0 ? fileName.substring(dot) : "";
                    f = new File(dir, stem + "-" + (n++) + ext);
                }
                try (FileOutputStream fo = new FileOutputStream(f)) {
                    fo.write(bytes);
                }
            }
            String ok = "Файл сохранён в «Загрузки»: " + fileName;
            runOnUiThread(() -> Toast.makeText(MainActivity.this, ok, Toast.LENGTH_LONG).show());
            jsOn("window.onAndroidSaved(" + JSONObject.quote(fileName) + ")");
        } catch (Exception e) {
            final String msg = e.getMessage() != null ? e.getMessage() : String.valueOf(e);
            final String err = "Не удалось сохранить: " + msg;
            runOnUiThread(() -> Toast.makeText(MainActivity.this, err, Toast.LENGTH_LONG).show());
            jsOn("window.onAndroidSaveError(" + JSONObject.quote(msg) + ")");
        }
    }

    /* ===== Вход через Google ===== */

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

        @JavascriptInterface
        public void startVoice() {
            runOnUiThread(() -> {
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 102);
                    jsOn("window.onVoiceError(" + JSONObject.quote("Разреши доступ к микрофону и нажми ещё раз") + ")");
                    return;
                }
                if (!SpeechRecognizer.isRecognitionAvailable(MainActivity.this)) {
                    jsOn("window.onVoiceError(" + JSONObject.quote("Распознавание речи недоступно на этом устройстве") + ")");
                    return;
                }
                stopRecognizer();
                recognizer = SpeechRecognizer.createSpeechRecognizer(MainActivity.this);
                recognizer.setRecognitionListener(new RecognitionListener() {
                    @Override public void onReadyForSpeech(Bundle params) {}
                    @Override public void onBeginningOfSpeech() {}
                    @Override public void onRmsChanged(float rmsdB) {}
                    @Override public void onBufferReceived(byte[] buffer) {}
                    @Override public void onEndOfSpeech() {}
                    @Override public void onError(int error) {
                        String m = (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT)
                                ? "Не расслышал, попробуй ещё раз" : "Микрофон недоступен";
                        jsOn("window.onVoiceError(" + JSONObject.quote(m) + ")");
                    }
                    @Override public void onResults(Bundle results) {
                        ArrayList<String> list = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                        String text = list != null && !list.isEmpty() ? list.get(0) : "";
                        jsOn("window.onVoiceFinal(" + JSONObject.quote(text) + ")");
                    }
                    @Override public void onPartialResults(Bundle partialResults) {
                        ArrayList<String> list = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                        if (list != null && !list.isEmpty())
                            jsOn("window.onVoicePartial(" + JSONObject.quote(list.get(0)) + ")");
                    }
                    @Override public void onEvent(int eventType, Bundle params) {}
                });
                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU");
                intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
                recognizer.startListening(intent);
            });
        }

        @JavascriptInterface
        public void stopVoice() {
            runOnUiThread(this::stopRecognizer2);
        }

        private void stopRecognizer2() {
            stopRecognizer();
        }
    }
}
