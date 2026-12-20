package com.example.framework.api;

import com.example.framework.config.*;
import com.example.framework.context.TenantContext;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public final class ApiSpecFactory {
    private ApiSpecFactory() {}

    public static RequestSpecification baseSpec() {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(ConfigManager.get("api.base.url"))
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new SecretMaskingFilter());

        String tenantId = TenantContext.tenantId();
        if (tenantId != null && !tenantId.isBlank()) {
            String headerName = ConfigManager.get("tenant.header.name", "X-Tenant-ID");
            String headerValue = ConfigManager.get("tenant.header.value", tenantId);
            builder.addHeader(headerName, headerValue);
        }
        return builder.build();
    }

    public static RequestSpecification authenticated(String token) {
        return new RequestSpecBuilder()
                .addRequestSpecification(baseSpec())
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }
}
