package com.adarsh.ratelimiting.service;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RateLimiterService {
  
  private final RedisTokenBucketService redisTokenBucketService;

  public boolean isAllowed(String clientId){
    return redisTokenBucketService.isAllowed(clientId);
  }

  public long getCapacity(String clientId){
    return redisTokenBucketService.getCapacity(clientId);
  }

  public long getAvailableTokens(String clientId){
    return redisTokenBucketService.getAvailableTokens(clientId);
  }
}

// Client Request -> GatewayFilter (intercepts request) -> Check Rate Limit

// Global Filter -> Applied to all routes 
// Route Filter  -> Applied to specific Routes
// Custom Filter -> Your own implementation of filter

// We will use Custom Filter which is Token Bucket Rate Limiter


