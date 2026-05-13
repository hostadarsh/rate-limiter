plugins {
	java
	id("org.springframework.boot") version "2.7.5"  // downgraded as per requirementss
	id("io.spring.dependency-management") version "1.0.15.RELEASE"  // downgraded here also
}

group = "com.adarsh"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)  // Java 17 for Spring Boot 2.x
	}
}

repositories {
	mavenCentral()
}

extra["springCloudVersion"] = "2021.0.5"  // compatible cloud version for Boot 2.7.x

dependencies {
	dependencies {
	implementation("org.springframework.boot:spring-boot-starter-data-redis") {
		exclude(group = "io.lettuce", module = "lettuce-core")  // adding this
	}
	implementation("org.springframework.cloud:spring-cloud-starter-gateway")
	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testCompileOnly("org.projectlombok:lombok")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	testAnnotationProcessor("org.projectlombok:lombok")
	implementation("redis.clients:jedis:3.9.0")  // keeping this here
}
}

dependencyManagement {
	imports {
		mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
	}
}

tasks.withType<Test> {
	useJUnitPlatform()
}