package com.shopstream.orderservice.config;

import com.shopstream.orderservice.exception.DownstreamHttpException;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Locale;

@Configuration
public class FeignConfig {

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
