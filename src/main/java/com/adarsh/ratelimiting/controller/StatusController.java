package com.adarsh.ratelimiting.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.bind.annotation.RequestMapping;
import com.adarsh.ratelimiting.service.RateLimiterService;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Mono;

import java.net.http.HttpResponse.ResponseInfo;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/gateway")
public class StatusController {

  private final RateLimiterService rateLimiterService;

  public StatusController(RateLimiterService rateLimiterService) {
    this.rateLimiterService = rateLimiterService;
  }

  @GetMapping("/health")
  public Mono<ResponseEntity<Map<String, Object>>> health() {
    return Mono.just(ResponseEntity.ok(Map.of(
        "status", "UP",
        "service", "rate-limiting-gateway")));
  }

  @GetMapping("/rate-limit/status")
  public Mono<ResponseEntity<Map<String, Object>>> getRateLimitStatus(ServerWebExchange exchange) {
    String clientId = getClientId(exchange);
    return Mono.just(ResponseEntity.ok(Map.of(
        "status", "UP",
        "service", "rate-limiting-gateway",
        "clientId", clientId,
        "capacity", rateLimiterService.getCapacity(clientId),
        "availableTokens", rateLimiterService.getAvailableTokens(clientId))));

  }

  private String getClientId(ServerWebExchange exchange) {

    String xForwardFor = exchange.getRequest().getHeaders().getFirst("X-forwarded-For");

    if (xForwardFor != null && !xForwardFor.isEmpty()) {
      return xForwardFor.split(",")[0].trim();
    }

    var remoteAddress = exchange.getRequest().getRemoteAddress();

    if (remoteAddress != null &&
        remoteAddress.getAddress() != null) {

      return remoteAddress.getAddress().getHostAddress();
    }

    return "unknown";
  }
}
