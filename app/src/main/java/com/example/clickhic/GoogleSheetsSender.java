package com.example.clickhic;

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

    private static final String WEB_APP_URL =
            "https://script.google.com/macros/s/AKfycbw0btq2J6CKmN6ggxN6e1_5gTVifl9oo-qaEp1H1g4PIAHv3uu2MAWYIdwegLaOJFc39Q/exec";

    private static final MediaType JSON
            = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient client = new OkHttpClient();

    public void sendData(JSONObject json, SenderCallback callback) {
        RequestBody body = RequestBody.create(json.toString(), JSON);

        Request request = new Request.Builder()
                .url(WEB_APP_URL)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();

        System.out.println(request);
        System.out.println(request.url());
        System.out.println(request.body());
        System.out.println(request.headers());


        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                if (callback != null) {
                    callback.onFailure(e);
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    if (callback != null) {
                        callback.onSuccess();
                    }
                } else {
                    if (callback != null) {
                        System.out.println(response);
                        callback.onFailure(new IOException("Unexpected code " + response));
                    }
                }
                response.close();
            }
        });
    }
}
