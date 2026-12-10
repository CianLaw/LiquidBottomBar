plugins {
    kotlin("multiplatform")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

kotlin {
    jvmToolchain(21)
    jvm("desktop")

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(compose.foundation)
                implementation(compose.runtime)
                implementation(compose.ui)
                implementation(compose.animation)
                // 玻璃模糊、高光、倾斜感应都来自 MIUIX 的公开 Maven 构件
                api("top.yukonga.miuix.kmp:miuix-blur:0.9.4-rc01")
                implementation("top.yukonga.miuix.kmp:miuix-ui:0.9.4-rc01")
            }
        }
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
            }
        }
    }
}
