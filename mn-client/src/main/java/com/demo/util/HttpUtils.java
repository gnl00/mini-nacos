package com.demo.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
public class HttpUtils {

    public static OkHttpClient client = new OkHttpClient.Builder().readTimeout(15, TimeUnit.SECONDS).build();

    public static <T> T httpGet(String url, TypeReference<T> typeReference) {
        Request.Builder builder = new Request.Builder();
        Request req = builder.url(url).build();
        try (Response response = client.newCall(req).execute()) {
            String responseStr = response.body().string();
            return JSON.parseObject(responseStr, typeReference);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
