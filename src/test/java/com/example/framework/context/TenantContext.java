package com.example.framework.context;

import org.testng.ITestContext;
import org.testng.xml.XmlTest;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Thread-local tenant configuration populated from the active TestNG <test> parameters. */
public final class TenantContext {
    private static final ThreadLocal<Tenant> CURRENT = new ThreadLocal<>();
    private static final Map<String, String> TENANT_CONFIG_KEYS = Map.ofEntries(
            Map.entry("api.base.url", "tenant.api.base.url"),
            Map.entry("ui.base.url", "tenant.ui.base.url"),
            Map.entry("oauth.token.url", "tenant.oauth.token.url"),
            Map.entry("oauth.client.id", "tenant.oauth.client.id"),
            Map.entry("oauth.client.secret", "tenant.oauth.client.secret"),
            Map.entry("oauth.scope", "tenant.oauth.scope"),
            Map.entry("oauth.audience", "tenant.oauth.audience"),
            Map.entry("oauth.client.credentials.in.body", "tenant.oauth.client.credentials.in.body"),
            Map.entry("tenant.header.name", "tenant.header.name"),
            Map.entry("tenant.header.value", "tenant.header.value")
    );

    private TenantContext() {}

    public static void initialize(ITestContext testContext) {
        if (testContext == null || testContext.getCurrentXmlTest() == null) {
            CURRENT.set(Tenant.empty());
            return;
        }
        XmlTest xmlTest = testContext.getCurrentXmlTest();
        Map<String, String> params = new LinkedHashMap<>(xmlTest.getAllParameters());
        String tenantId = params.getOrDefault("tenant.id", "").trim();
        String tenantName = params.getOrDefault("tenant.name", tenantId).trim();
        CURRENT.set(new Tenant(tenantId, tenantName, Collections.unmodifiableMap(params)));
    }

    public static String tenantId() { return current().id(); }
    public static String tenantName() { return current().name(); }

    /** Resolves a tenant override for a standard framework property. */
    public static String configValue(String frameworkKey) {
        Tenant tenant = current();
        String xmlKey = TENANT_CONFIG_KEYS.get(frameworkKey);
        if (xmlKey == null) return null;
        String value = tenant.parameters().get(xmlKey);
        if (value == null || value.isBlank()) return null;
        return resolveSecretReference(value.trim());
    }

    public static String parameter(String name) {
        String value = current().parameters().get(name);
        return value == null ? null : resolveSecretReference(value.trim());
    }

    public static void clear() { CURRENT.remove(); }

    private static Tenant current() {
        Tenant tenant = CURRENT.get();
        return tenant == null ? Tenant.empty() : tenant;
    }

    /** Use env:VARIABLE_NAME in suite XML for secrets; never put real secrets in XML. */
    private static String resolveSecretReference(String value) {
        if (value.startsWith("env:")) {
            String envName = value.substring("env:".length());
            String secret = System.getenv(envName);
            if (secret == null || secret.isBlank()) {
                throw new IllegalStateException("Required environment variable is not set: " + envName);
            }
            return secret;
        }
        if (value.startsWith("sys:")) {
            String propertyName = value.substring("sys:".length());
            String secret = System.getProperty(propertyName);
            if (secret == null || secret.isBlank()) {
                throw new IllegalStateException("Required system property is not set: " + propertyName);
            }
            return secret;
        }
        return value;
    }

    private record Tenant(String id, String name, Map<String, String> parameters) {
        private static Tenant empty() { return new Tenant("", "", Map.of()); }
    }
}
