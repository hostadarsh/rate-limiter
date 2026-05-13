package com.adarsh.ratelimiting.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "rate-limiter")
public class RateLimiterProperties {

  private long capacity = 10;
  private long refillRate = 0;    // currently using is to 0 for testing purpose

  private String apiServerUrl = "forward:/";

  private int timeout = 5000;

}
