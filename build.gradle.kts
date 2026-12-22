import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

val springVersion = "4.2.1"
val springDocVersion = "3.3.0"
val testContainersVersion = "2.0.5"

plugins {
    id("org.springframework.boot") version "4.2.1"
    id("io.spring.dependency-management") version "1.1.7"
    kotlin("jvm") version "2.5.0"
    kotlin("plugin.spring") version "2.5.0"
    id("org.jetbrains.kotlinx.kover") version "0.9.11"
}

group = "au.kilemon"
// Make sure version matches version defined in MessageQueueApplication
version = "0.5.0"
java.sourceCompatibility = JavaVersion.VERSION_17

repositories {
    mavenCentral()
    maven {
        url = uri("https://jitpack.io")
    }
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web:${springVersion}")
    implementation("org.springframework.boot:spring-boot-starter-validation:${springVersion}")
    implementation("org.springframework.boot:spring-boot-starter-data-redis:${springVersion}")
    // JPA dependency
    implementation("org.springframework.boot:spring-boot-starter-data-jpa:${springVersion}")

    // Memcached
    // https://mvnrepository.com/artifact/com.googlecode.xmemcached/xmemcached
    implementation("com.googlecode.xmemcached:xmemcached:2.4.8")

    // https://mvnrepository.com/artifact/org.springdoc/springdoc-openapi-starter-webmvc-ui
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-api:${springDocVersion}")
    // https://mvnrepository.com/artifact/org.springdoc/springdoc-openapi-starter-webmvc-ui
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:${springDocVersion}")

    implementation("com.google.code.gson:gson:2.13.1")

    // https://mvnrepository.com/artifact/org.jetbrains.kotlin/kotlin-reflect
    runtimeOnly("org.jetbrains.kotlin:kotlin-reflect:2.3.10")

    // Database drivers
    // https://mvnrepository.com/artifact/com.mysql/mysql-connector-j
    implementation("com.mysql:mysql-connector-j:26.10.0")
    // https://mvnrepository.com/artifact/org.postgresql/postgresql
    implementation("org.postgresql:postgresql:42.7.15")
    // https://mvnrepository.com/artifact/com.microsoft.sqlserver/mssql-jdbc
    implementation("com.microsoft.sqlserver:mssql-jdbc:13.6.3.jre11")
    // https://mvnrepository.com/artifact/org.xerial/sqlite-jdbc
    implementation("org.xerial:sqlite-jdbc:3.55.0.0")

    // DB Dialects (Needed for SQLLite)
    // https://mvnrepository.com/artifact/org.hibernate.orm/hibernate-community-dialects
    implementation("org.hibernate.orm:hibernate-community-dialects:7.4.18.Final")

    // No SQL drivers
    // https://mvnrepository.com/artifact/org.springframework.boot/spring-boot-starter-data-mongodb
    implementation("org.springframework.boot:spring-boot-starter-data-mongodb:${springVersion}")

    // JWT token
    // https://mvnrepository.com/artifact/com.auth0/java-jwt
    implementation("com.auth0:java-jwt:4.6.2")

    /* Test dependencies */

    // Need to import this module name as lower case even if the repo is upper case
    // https://jitpack.io/#Kilemonn/Mock-All
    testImplementation("com.github.Kilemonn:mock-all:0.1.5")

    testImplementation("org.springframework.boot:spring-boot-starter-test:${springVersion}")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test:${springVersion}")
    testImplementation("org.springframework.boot:spring-boot-test-autoconfigure:${springVersion}")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test:${springVersion}")
    testImplementation("org.springframework.boot:spring-boot-starter-data-mongodb-test:${springVersion}")
    // Required to mock MultiQueue objects since they apparently override a final 'remove(Object)' method.
    // https://mvnrepository.com/artifact/org.mockito/mockito-core
    testImplementation("org.mockito:mockito-core:5.18.0")

    testImplementation("org.testcontainers:testcontainers:${testContainersVersion}")
    // Update and align version with ${testContainersVersion}
    testImplementation("org.testcontainers:junit-jupiter:1.21.4")
    testImplementation(kotlin("test"))
}

// If we provide a `com.github.X:Artifact:...-SNAPSHOT` dependency this setting will make sure the snapshot
// Is not cached, so we always get the latest
configurations.all {
    resolutionStrategy.cacheChangingModulesFor(0, "seconds")
}

tasks.test {
    useJUnitPlatform()
    jvmArgs(
        "--add-opens", "java.base/java.util=ALL-UNNAMED",
        "--add-opens", "java.base/java.lang=ALL-UNNAMED"
    )
}

tasks.withType<KotlinCompile> {
    compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
}

kover {
    reports {
        filters {
            excludes {
                classes("*.dto.*", "*Generated*")
                annotatedBy("javax.persistence.Entity", "jakarta.persistence.Entity")
            }
        }
        verify {
            rule {
                minBound(80) // Minimum line coverage percentage
            }
        }
    }
}
