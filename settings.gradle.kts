plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}
rootProject.name = "multi-module-lecture"

include("bank-api")
include("bank-domain")
include("bank-core")
include("bank-event")
include("bank-monitoring")

// 플러그인 저장소 세팅 가능..
//pluginManagement {
//    plugins {
//        id("org.springframework.boot") version "2.23"
//    }
//    repositories {
//        gradlePluginPortal()
//        mavenCentral()
//    }
//}