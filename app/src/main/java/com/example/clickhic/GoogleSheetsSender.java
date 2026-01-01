package com.example.clickhic;

import androidx.annotation.NonNull;
import org.json.JSONObject;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GoogleSheetsSender {

    public interface SenderCallback {
        void onSuccess();
        void onFailure(Exception e);
    }

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    // Use a single, shared OkHttpClient instance
    private static final OkHttpClient client = new OkHttpClient();

    public void sendData(String webAppUrl, JSONObject json, SenderCallback callback) {
        if (webAppUrl == null || webAppUrl.isEmpty()) {
            if (callback != null) {
                callback.onFailure(new IOException("URL скрипта не настроен"));
            }
            return;
        }

        System.out.println(json.toString());
        RequestBody body = RequestBody.create(json.toString(), JSON);

        Request request = new Request.Builder()
                .url(webAppUrl)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                if (callback != null) {
                    callback.onFailure(e);
                }
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                if (response.isSuccessful()) {
                    if (callback != null) {
                        callback.onSuccess();
                    }
                } else {
                    if (callback != null) {
                        callback.onFailure(new IOException("Unexpected code " + response));
                    }
                }
                response.close();
            }
        });
    }
}
