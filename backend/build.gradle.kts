plugins {
    java
    `java-test-fixtures`
    id("org.openapi.generator") version "7.28.0"
    id("org.springframework.boot") version "4.2.0"
}

group = "io.github.mavarazo"

version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    annotationProcessor(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))
    implementation(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))
    testAnnotationProcessor(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))
    testFixturesCompileOnly(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))

    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    implementation("org.projectlombok:lombok-mapstruct-binding:0.2.0")

    implementation("org.mapstruct:mapstruct:1.6.3")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")

    implementation("com.github.ben-manes.caffeine:caffeine")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-liquibase")
    implementation("org.springframework.boot:spring-boot-starter-restclient")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    runtimeOnly("org.postgresql:postgresql")

    testImplementation("com.approvaltests:approvaltests:32.2.0")
    testImplementation("io.rest-assured:rest-assured:7.0.0")
    testImplementation("io.rest-assured:json-path-gpath:7.0.0")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-liquibase-test")
    testImplementation("org.springframework.boot:spring-boot-starter-restclient-test")
    testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.wiremock.integrations:wiremock-spring-boot:4.0.9")

    testCompileOnly("org.projectlombok:lombok")
    testAnnotationProcessor("org.projectlombok:lombok")

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testFixturesApi("org.instancio:instancio-core:6.2.2")
    testFixturesCompileOnly("com.fasterxml.jackson.core:jackson-annotations")
    testFixturesCompileOnly("jakarta.persistence:jakarta.persistence-api")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

val openApiSpec = layout.projectDirectory.file("../openapi/lookout-contract.yaml")
val openApiOutputDir = layout.buildDirectory.dir("generated/openapi")

openApiGenerate {
    generatorName.set("spring")
    library.set("spring-boot")
    inputSpec.set(openApiSpec.asFile.absolutePath)
    outputDir.set(openApiOutputDir.get().asFile.absolutePath)

    apiPackage.set("io.github.mavarazo.lookout.api")
    modelNameSuffix.set("Dto")
    modelPackage.set("io.github.mavarazo.lookout.api.model")

    configOptions.set(
        mapOf(
            "configPackage" to "io.github.mavarazo.lookout.api.config",
            "dateLibrary" to "java8",

            // API separation by OpenAPI tags
            "useTags" to "true",

            // Generate interfaces only; controllers stay handwritten
            "interfaceOnly" to "true",
            "skipDefaultInterface" to "true",
            "useSpringController" to "false",
            "requestMappingMode" to "none",

            // Spring Boot 4 + Jackson 3 + Java records
            "useSpringBoot4" to "true",
            "useJackson3" to "true",
            "useRecords" to "true",
            "useResponseEntity" to "true",
            "useBeanValidation" to "true",
            "useSpringBuiltInValidation" to "true",

            // Keep explicit nullable T | null instead of JsonNullable<T>
            "openApiNullable" to "false",

            // Contract YAML is the source of truth; no springdoc/swagger annotations needed
            "annotationLibrary" to "none",
            "documentationProvider" to "none",
            "useSwaggerUI" to "false",

            // Match existing enum converters / deterministic generation
            "useEnumCaseInsensitive" to "true",
            "hideGenerationTimestamp" to "true",
            "disallowAdditionalPropertiesIfNotPresent" to "false",
        )
    )

    generateApiTests.set(false)
    generateModelTests.set(false)
    generateApiDocumentation.set(false)
    generateModelDocumentation.set(false)
    cleanupOutput.set(true)
}

sourceSets {
    main {
        java.srcDir(openApiOutputDir.map { it.dir("src/main/java") })
    }
}

tasks.named("compileJava") {
    dependsOn(tasks.named("openApiGenerate"))
}
