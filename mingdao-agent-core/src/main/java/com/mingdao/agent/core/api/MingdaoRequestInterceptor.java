package com.mingdao.agent.core.api;

import com.mingdao.agent.common.constant.MingdaoApiConst;
import com.mingdao.agent.core.config.MingdaoAgentProperties;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * OkHttp 请求拦截器 — 注入 AppKey、Timestamp 和 Sign 签名
 */
@Slf4j
public class MingdaoRequestInterceptor implements Interceptor {

    private final MingdaoAgentProperties properties;

    public MingdaoRequestInterceptor(MingdaoAgentProperties properties) {
        this.properties = properties;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request original = chain.request();
        String timestamp = String.valueOf(System.currentTimeMillis());
        String sign = generateSign(properties.getAppSecret(), timestamp);

        Request.Builder builder = original.newBuilder()
                .header(MingdaoApiConst.APP_KEY_HEADER, properties.getAppKey())
                .header(MingdaoApiConst.TIMESTAMP_HEADER, timestamp)
                .header(MingdaoApiConst.SIGN_HEADER, sign)
                .header("Content-Type", "application/json");

        log.debug("发送请求: {} {}", original.method(), original.url());
        Response response = chain.proceed(builder.build());
        log.debug("收到响应: {} {} (耗时 {}ms)", original.method(), original.url(),
                response.receivedResponseAtMillis() - response.sentRequestAtMillis());
        return response;
    }

    /**
     * 生成 HMAC-SHA1 签名
     * 签名算法: HMAC-SHA1(appSecret, timestamp)
     */
    private String generateSign(String appSecret, String timestamp) {
        if (appSecret == null || appSecret.isEmpty()) {
            return "";
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    appSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA1");
            mac.init(secretKeySpec);
            byte[] signBytes = mac.doFinal(timestamp.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signBytes);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            log.error("签名生成失败", e);
            return "";
        }
    }
}
