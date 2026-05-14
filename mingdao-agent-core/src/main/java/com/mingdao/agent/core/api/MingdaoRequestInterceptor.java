package com.mingdao.agent.core.api;

import com.mingdao.agent.common.constant.MingdaoApiConst;
import com.mingdao.agent.core.config.MingdaoAgentProperties;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

/**
 * OkHttp 请求拦截器 — 注入 API Token 和日志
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
                .header(MingdaoApiConst.API_TOKEN_HEADER, properties.getApiToken())
                .header("Content-Type", "application/json");

        log.debug("发送请求: {} {}", original.method(), original.url());
        Response response = chain.proceed(builder.build());
        log.debug("收到响应: {} {} (耗时 {}ms)", original.method(), original.url(),
                response.receivedResponseAtMillis() - response.sentRequestAtMillis());
        return response;
    }
}
