package com.example.framework.api;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.regex.Pattern;

/** Logs request metadata without dumping credentials, cookies or payloads. */
public class SecretMaskingFilter implements Filter {
    private static final Logger LOG = LoggerFactory.getLogger(SecretMaskingFilter.class);
    private static final Pattern BEARER =
            Pattern.compile("(?i)(Bearer\\s+)[A-Za-z0-9._~+/=-]+");

    @Override
    public Response filter(FilterableRequestSpecification request,
                           FilterableResponseSpecification responseSpec,
                           FilterContext context) {
        String auth = request.getHeaders().getValue("Authorization");
        String safeAuth = auth == null ? "<none>" :
                BEARER.matcher(auth).replaceAll("$1***");
        LOG.info("API request: {} {} | Authorization: {}",
                request.getMethod(), request.getURI(), safeAuth);

        Response response = context.next(request, responseSpec);
        LOG.info("API response: {} {} | status={} | elapsed={}ms",
                request.getMethod(), request.getURI(),
                response.statusCode(), response.time());
        return response;
    }
}
