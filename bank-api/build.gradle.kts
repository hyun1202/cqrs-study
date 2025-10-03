dependencies {
    implementation(project(":bank-core"))
    implementation(project(":bank-domain"))
    implementation(project(":bank-event"))
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.3.0")
    implementation("ch.qos.logback:logback-classic:1.4.14")
    implementation("org.springframework.boot:spring-boot-starter-web")
}