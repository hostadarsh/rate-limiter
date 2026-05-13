Rate Limiter — Spring Cloud Gateway + Redis + Token Bucket
A production-inspired API rate limiter built with Spring Cloud Gateway, Redis, and a Lua-based Token Bucket algorithm. Limits requests per client IP atomically — no race conditions, no lies.

How It Works
Client Request
     │
     ▼
Spring Cloud Gateway (port 8080)
     │
     ▼
TokenBucketRateLimiterFilter
     │
     ├── isAllowed? ──── Redis (Lua script, atomic)
     │        │
     │      YES → forward to downstream API
     │       NO → 429 Too Many Requests
     ▼
Downstream API (httpbin.org or local)

Every client IP gets its own token bucket in Redis
Each request consumes 1 token
Tokens refill over time based on refill-rate
The entire check-and-decrement is a single atomic Lua script — no race conditions


Project Structure
src/main/java/com/adarsh/ratelimiting/
│
├── RatelimitingApplication.java          # Entry point
│
├── config/
│   ├── GatewayConfig.java                # Route definitions
│   ├── RateLimiterProperties.java        # Config properties binding
│   └── RedisConfig.java                  # Jedis connection pool
│
├── controller/
│   ├── BackendController.java            # Mock backend endpoint
│   ├── StatusController.java             # /status — token info for a client
│   └── TestController.java               # Test endpoints
│
├── filter/
│   └── TokenBucketRateLimiterFilter.java # Core rate limiting filter
│
└── service/
    ├── RateLimiterService.java           # Facade over Redis service
    └── RedisTokenBucketService.java      # Lua script + Redis token bucket logic

src/main/resources/
├── application.properties                # App config
└── scripts/
    └── tokens_bucket.lua                 # Lua script (reference copy)

Prerequisites

Java 17+
Maven
Redis (running on localhost:6379)


Setup & Run
1. Clone the repo
bashgit clone https://github.com/hostadarsh/rate-limiter.git
cd rate-limiter
2. Start Redis
bash# WSL
wsl redis-server

# Or Docker
docker run -d -p 6379:6379 redis
3. Configure application.properties
propertiesspring.application.name=ratelimiting
server.port=8080

spring.redis.host=localhost
spring.redis.port=6379
spring.redis.timeout=2000

rate-limiter.capacity=10
rate-limiter.refill-rate=5
rate-limiter.api-server-url=https://httpbin.org
rate-limiter.timeout=5000
PropertyDescriptionDefaultrate-limiter.capacityMax tokens per client (burst limit)10rate-limiter.refill-rateTokens added per second5rate-limiter.api-server-urlDownstream service to proxy tohttps://httpbin.orgrate-limiter.timeoutRequest timeout in ms5000
4. Run the app
bashmvn spring-boot:run

Testing
Quick test script (12 requests):
bashbash test.sh
Expected output:
Request  1: OK       (200)
Request  2: OK       (200)
...
Request 10: OK       (200)
Request 11: Blocked  (429)
Request 12: Blocked  (429)
Check token status:
bashcurl http://localhost:8080/status
Response:
json{
  "capacity": 10,
  "availableTokens": 4,
  "clientId": "0:0:0:0:0:0:0:1",
  "status": "UP",
  "service": "rate-limiting-gateway"
}

Key Implementation Detail
The token bucket check-and-decrement runs as a single atomic Lua script in Redis:
GET tokens → calculate refill → decrement → SET tokens
All in one operation. This prevents race conditions where two concurrent requests both read "1 token left", both pass, and both decrement — a classic distributed systems bug.

What's Next

Multi-tier rate limits (free = 100 req/min, pro = 1000 req/min)
The exact model used by Stripe, Razorpay, and Amazon


Tech Stack

Spring Boot 3 — application framework
Spring Cloud Gateway — API gateway and routing
Redis — token storage
Jedis — Redis Java client
Lua — atomic server-side scripting
Token Bucket Algorithm — rate limiting strategy