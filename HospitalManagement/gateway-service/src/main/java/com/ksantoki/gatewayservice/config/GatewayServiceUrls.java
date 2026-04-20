package com.ksantoki.gatewayservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GatewayServiceUrls {

    private final String identityBaseUrl;
    private final String inventoryBaseUrl;
    private final String medicalBaseUrl;

    public GatewayServiceUrls(
            @Value("${gateway.services.identity-base-url:http://localhost:8081}") String identityBaseUrl,
            @Value("${gateway.services.inventory-base-url:http://localhost:8083}") String inventoryBaseUrl,
            @Value("${gateway.services.medical-base-url:http://localhost:8082}") String medicalBaseUrl
    ) {
        this.identityBaseUrl = trimTrailingSlash(identityBaseUrl);
        this.inventoryBaseUrl = trimTrailingSlash(inventoryBaseUrl);
        this.medicalBaseUrl = trimTrailingSlash(medicalBaseUrl);
    }

    private static String trimTrailingSlash(String url) {
        if (url != null && url.endsWith("/")) {
            return url.substring(0, url.length() - 1);
        }
        return url;
    }

    public String identity() {
        return identityBaseUrl;
    }

    public String inventory() {
        return inventoryBaseUrl;
    }

    public String medical() {
        return medicalBaseUrl;
    }
}
