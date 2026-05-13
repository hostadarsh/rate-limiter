package com.adarsh.ratelimiting.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

@Component
@Data
@ConfigurationProperties(prefix = "spring.redis")
public class RedisConfig {

    private String host = "localhost";
    private int port = 6379;
    private int timeout = 2000;

    @Bean
    public JedisPool getJedisPool() {
        JedisPoolConfig poolConfig = new JedisPoolConfig();

        poolConfig.setMaxTotal(50);
        poolConfig.setMaxIdle(10);
        poolConfig.setMinIdle(5);
        poolConfig.setTestOnBorrow(true);
        poolConfig.setTestOnReturn(true);

        return new JedisPool(poolConfig, host, port, timeout);
    }
}






// Package Declaration
// javapackage com.adarsh.ratelimiting.config;

// This tells Java where this file lives in your project structure
// Think of it like a folder address → com/adarsh/ratelimiting/config/
// config means this is a configuration-related class


// Imports
// javaimport lombok.Data;

// Lombok is a helper library that auto-generates boilerplate code
// @Data will automatically generate getters, setters, toString, equals etc for you
// Without Lombok you'd have to write all of these manually

// javaimport org.springframework.boot.context.properties.ConfigurationProperties;

// This allows Spring to automatically read values from application.properties or application.yml
// Maps property file values directly into your class fields

// javaimport org.springframework.context.annotation.Bean;

// @Bean tells Spring → "hey, manage this object for me"
// Spring will create it once and reuse it wherever needed (Singleton by default)

// javaimport org.springframework.stereotype.Component;

// Marks this class so Spring automatically detects and registers it
// Spring scans your project and finds all @Component classes on startup

// javaimport redis.clients.jedis.JedisPool;
// import redis.clients.jedis.JedisPoolConfig;

// These are Jedis library classes
// JedisPool → a pool of Redis connections (like a connection manager)
// JedisPoolConfig → configuration settings for that pool


// Class Declaration
// java@Component
// @Data
// @ConfigurationProperties(prefix = "spring.redis")
// public class RedisConfig {

// @Component → tells Spring to pick up this class automatically
// @Data → Lombok generates all getters/setters for fields below
// @ConfigurationProperties(prefix = "spring.redis") → reads values from your properties file that start with spring.redis like:

// propertiesspring.redis.host=localhost
// spring.redis.port=6379

// public class RedisConfig → this is your configuration class


// Fields
// javaprivate String host = "localhost";
// private int port = 6379;
// private int timeout = 2000;

// These are default values if nothing is defined in application.properties
// host → address where Redis is running (localhost means your own machine)
// port → Redis listens on port 6379 by default
// timeout → how long (in milliseconds) to wait before giving up on a Redis connection → 2000ms = 2 seconds
// @ConfigurationProperties will override these defaults if values are found in your properties file


// Bean Method
// java@Bean
// public JedisPool getJedisPool() {

// @Bean → Spring will call this method once and store the returned JedisPool object
// Anywhere in your project where you need a JedisPool, Spring will inject this same object
// This is called Dependency Injection — one of Spring's core concepts


// Pool Configuration
// javaJedisPoolConfig poolConfig = new JedisPoolConfig();

// Creates a config object to define rules for your connection pool
// Think of a connection pool like a pool of workers — instead of creating a new Redis connection every time (expensive), you reuse existing ones

// javapoolConfig.setMaxTotal(50);

// Maximum 50 connections can exist in the pool at once
// If 50 are already in use, new requests will wait

// javapoolConfig.setMaxIdle(10);

// Maximum 10 connections can sit idle (unused but open) at a time
// Idle connections are ready to be used immediately without creating a new one

// javapoolConfig.setMinIdle(5);

// Always keep at least 5 connections open and ready even if nobody is using them
// Ensures fast response time for sudden traffic

// javapoolConfig.setTestOnBorrow(true);

// Before giving a connection to your code, test if it's still alive
// Prevents your code from getting a broken/dead connection

// javapoolConfig.setTestOnReturn(true);

// When a connection is returned to the pool, test if it's still healthy
// Keeps the pool clean from dead connections


// Creating the JedisPool
// javareturn new JedisPool(poolConfig, host, port, timeout);

// Creates the actual JedisPool with:

// poolConfig → the rules we just defined
// host → where Redis is (localhost)
// port → which port (6379)
// timeout → how long to wait (2000ms)


// This pool is returned and managed by Spring as a Bean


// Big Picture — How it all connects:
// application.properties
//         ↓
//    (spring.redis.host, port, timeout)
//         ↓
//     RedisConfig.java
//         ↓
//    (creates JedisPool with those values)
//         ↓
//     JedisPool Bean
//         ↓
//    (injected wherever Redis is needed in your app)

// Simple analogy 💡
// Think of JedisPool like a taxi company:

// MaxTotal(50) → company has 50 taxis total
// MaxIdle(10) → max 10 taxis parked waiting at stand
// MinIdle(5) → always keep at least 5 taxis ready at the stand
// TestOnBorrow → check if taxi works before sending it to a customer
// TestOnReturn → check if taxi is okay when it comes back

// Instead of calling a new taxi every time (expensive), you manage a pool of taxis and reuse them efficiently! 🚕