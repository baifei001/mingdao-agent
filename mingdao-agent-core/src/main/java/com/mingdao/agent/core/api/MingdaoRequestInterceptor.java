package com.mingdao.agent.core.api;

import com.mingdao.agent.common.constant.MingdaoApiConst;
import com.mingdao.agent.core.config.MingdaoAgentProperties;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

/**
 * OkHttp 请求拦截器 — 注入 HAP-Appkey 和 HAP-Sign 认证头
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
        Request.Builder builder = original.newBuilder()
                .header(MingdaoApiConst.APP_KEY_HEADER, properties.getAppKey())
                .header(MingdaoApiConst.SIGN_HEADER, properties.getAppSecret())
                .header("Content-Type", "application/json");

        log.debug("发送请求: {} {}", original.method(), original.url());
        Response response = chain.proceed(builder.build());
        log.debug("收到响应: {} {} (耗时 {}ms)", original.method(), original.url(),
                response.receivedResponseAtMillis() - response.sentRequestAtMillis());
        return response;
    }
}
