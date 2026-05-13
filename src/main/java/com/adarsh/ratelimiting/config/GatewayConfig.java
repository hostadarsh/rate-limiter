package com.adarsh.ratelimiting.config;

import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cloud.gateway.route.RouteLocator;

import com.adarsh.ratelimiting.filter.TokenBucketRateLimiterFilter;

// defined how spring cloud gateway routes the incoming requests.
// client -> Backend Service

@Configuration
public class GatewayConfig {

    private final RateLimiterProperties rateLimiterProperties;
    private final TokenBucketRateLimiterFilter tokenBucketRateLimiterFilter;

    public GatewayConfig(
            RateLimiterProperties rateLimiterProperties,
            TokenBucketRateLimiterFilter tokenBucketRateLimiterFilter) {

        this.rateLimiterProperties = rateLimiterProperties;
        this.tokenBucketRateLimiterFilter = tokenBucketRateLimiterFilter;
    }

    @Bean
public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
    return builder.routes()
            .route("api-route", r -> r
                    .path("/api/**")
                    .filters(f -> f
                            .rewritePath("/api/(?<segment>.*)", "/${segment}")
                            .filter(tokenBucketRateLimiterFilter.apply(
                                    new TokenBucketRateLimiterFilter.Config())))
                    .uri(rateLimiterProperties.getApiServerUrl()))
            .build();
}
}

// Request Arrives -> stripePrefix(1) -> remove /api/prefix -> TokenBucketRateLimiterFilter -> api-server-url

