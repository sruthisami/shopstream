package com.shopstream.orderservice.config;

import com.shopstream.orderservice.exception.DownstreamHttpException;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Locale;

@Configuration
@EnableConfigurationProperties(InternalApiProperties.class)
public class FeignConfig {

    // Every downstream call identifies the Order Service with the shared internal key.
    @Bean
    public RequestInterceptor internalKeyInterceptor(InternalApiProperties internalApi) {
        return template -> template.header("X-Internal-Key", internalApi.apiKey());
    }

    @Bean
    public ErrorDecoder downstreamErrorDecoder() {
        return (methodKey, response) -> new DownstreamHttpException(serviceOf(methodKey), response.status());
    }

    // methodKey looks like "ProductClient#getProduct(Long)"
    private static String serviceOf(String methodKey) {
        int hash = methodKey.indexOf('#');
        String client = hash > 0 ? methodKey.substring(0, hash) : methodKey;
        return client.replace("Client", "").toLowerCase(Locale.ROOT);
    }
}
