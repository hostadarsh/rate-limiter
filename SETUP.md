# Developer Setup Guide

Everything you need to run this project from scratch.

---

## 1. Prerequisites

Make sure you have these installed:

| Tool | Version | Check |
|---|---|---|
| Java | 17+ | `java -version` |
| Maven | 3.6+ | `mvn -version` |
| Redis | Any | `redis-cli ping` |
| Git | Any | `git --version` |

---

## 2. Clone the Repository

```bash
git clone https://github.com/hostadarsh/rate-limiter.git
cd rate-limiter
```

---

## 3. Install & Start Redis

Redis must be running before you start the app.

**Option A — WSL (Windows):**
```bash
wsl redis-server
```

**Option B — Docker:**
```bash
docker run -d -p 6379:6379 redis
```

**Option C — Linux/Mac:**
```bash
sudo apt install redis   # Ubuntu/Debian
brew install redis       # Mac

redis-server
```

**Verify Redis is running:**
```bash
redis-cli ping
# Expected output: PONG
```

---

## 4. Configure `application.properties`

Located at: `src/main/resources/application.properties`

```properties
spring.application.name=ratelimiting
server.port=8080

# Redis connection — must match your Redis setup
spring.redis.host=localhost
spring.redis.port=6379
spring.redis.timeout=2000

# Rate limiter settings — see section 5 for tuning
rate-limiter.capacity=10
rate-limiter.refill-rate=0
rate-limiter.api-server-url=https://httpbin.org
rate-limiter.timeout=5000
```

---

## 5. Tuning the Rate Limiter

These are the two most important properties to understand:

### `rate-limiter.capacity`
Maximum number of tokens per client (i.e. burst limit).

```properties
rate-limiter.capacity=10   # client can make 10 requests before getting blocked
```

### `rate-limiter.refill-rate`
How many tokens are added back **per second**.

```properties
rate-limiter.refill-rate=0   # no refill — good for testing (tokens don't come back)
rate-limiter.refill-rate=5   # 5 tokens/sec — production-like behaviour
```

> **Note:** `refill-rate=0` is intentionally set for testing so tokens don't refill
> between requests and you can clearly see the 429 responses kick in.
> Change it to `5` or higher when testing real-world throttling behaviour.

These values are bound from `application.properties` into `RateLimiterProperties.java`:

```java
@ConfigurationProperties(prefix = "rate-limiter")
public class RateLimiterProperties {
    private long capacity = 10;
    private long refillRate = 0;   // change this to enable token refill
    private String apiServerUrl = "forward:/";
    private int timeout = 5000;
}
```

---

## 6. Redis Connection Pool

The Jedis connection pool is configured in `RedisConfig.java` and reads from `application.properties`:

```properties
spring.redis.host=localhost   # change if Redis is on a different host
spring.redis.port=6379        # change if Redis is on a different port
spring.redis.timeout=2000     # connection timeout in ms
```

Pool settings (in `RedisConfig.java`):

| Setting | Value | Meaning |
|---|---|---|
| `maxTotal` | 50 | Max total connections in pool |
| `maxIdle` | 10 | Max idle connections kept alive |
| `minIdle` | 5 | Min idle connections always ready |
| `testOnBorrow` | true | Validate connection before use |
| `testOnReturn` | true | Validate connection on return |

You generally don't need to change these unless you're running under very high load.

---

## 7. Run the App

```bash
mvn spring-boot:run
```

You should see in the console:
```
Lua script loaded into Redis. SHA1: <some hash>
Started RatelimitingApplication on port 8080
```

---

## 8. Test It

**Run the quick test script (12 requests):**
```bash
bash test.sh
```

Expected output with `refill-rate=0` and `capacity=10`:
```
Request  1: OK       (200)
Request  2: OK       (200)
...
Request 10: OK       (200)
Request 11: Blocked  (429)
Request 12: Blocked  (429)
```

**Check token status for your client:**
```bash
curl http://localhost:8080/status
```

```json
{
  "capacity": 10,
  "availableTokens": 0,
  "clientId": "0:0:0:0:0:0:0:1",
  "status": "UP",
  "service": "rate-limiting-gateway"
}
```

**Reset Redis state between test runs:**
```bash
redis-cli FLUSHALL
```

> Always flush Redis before a fresh test run, otherwise old token counts
> from previous runs will affect your results.

---

## 9. Common Issues

| Problem | Cause | Fix |
|---|---|---|
| `500` on all requests | Redis not running | Run `redis-cli ping`, start Redis |
| `500` on all requests | Wrong cast in Jedis | Make sure you're on the latest code |
| Tokens not resetting | Old Redis state | Run `redis-cli FLUSHALL` |
| `Connection refused` on push | Wrong downstream URL | Check `rate-limiter.api-server-url` in properties |
| App won't start | Redis unreachable | Lua script load fails at `@PostConstruct` — start Redis first |

---

## 10. Downstream API

By default the gateway proxies to `https://httpbin.org`. Any request to:
```
http://localhost:8080/api/get
```
gets rewritten and forwarded to:
```
https://httpbin.org/get
```

To use a local mock instead, change:
```properties
rate-limiter.api-server-url=http://localhost:8081
```
And start a local server:
```bash
# Python
python -m http.server 8081
```
