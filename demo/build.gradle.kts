plugins {
    kotlin("multiplatform")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

kotlin {
    jvmToolchain(21)
    jvm("desktop")

    sourceSets {
        val desktopMain by getting {
            dependencies {
                implementation(project(":liquidbar"))
                implementation(compose.desktop.currentOs)
                implementation(compose.material3)
                implementation(compose.materialIconsExtended)
            }
        }
    }
}

compose.desktop {
    application {
        mainClass = "demo.MainKt"
        // 无 GPU 的 Linux 机器上走软件渲染，普通桌面可删掉这两行
        jvmArgs("-Dskiko.renderApi=SOFTWARE")
        jvmArgs("-Dfile.encoding=UTF-8")
        nativeDistributions {
            targetFormats(org.jetbrains.compose.desktop.application.dsl.TargetFormat.Deb)
            packageName = "LiquidBottomBarDemo"
            packageVersion = "1.0.0"
        }
    }
}
