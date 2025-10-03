dependencies {
    implementation(project(":bank-domain"))
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("ch.qos.logback:logback-classic:1.4.14")
    implementation("org.springframework.retry:spring-retry")
}