package com.adarsh.ratelimiting.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BackendController {
  @GetMapping("/api/test")
  public Map<String, String> test() {
    return Map.of("message", "Hello from backend!", "status", "ok");
  }
}
