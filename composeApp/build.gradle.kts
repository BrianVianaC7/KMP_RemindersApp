import java.util.Properties
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.room)
    alias(libs.plugins.ksp)
}

val geminiConfigDirectory = layout.buildDirectory.dir("generated/geminiConfig/kotlin")
val generateGeminiConfig by tasks.registering {
    val outputDirectory = geminiConfigDirectory
    val localConfigFile = rootProject.layout.projectDirectory.file("local.properties")
    val environmentKey = providers.environmentVariable("GEMINI_API_KEY")
    outputs.dir(geminiConfigDirectory)
    outputs.upToDateWhen { false }
    doLast {
        val properties = Properties()
        if (localConfigFile.asFile.exists()) localConfigFile.asFile.inputStream().use(properties::load)
        val apiKey = (environmentKey.orNull ?: properties.getProperty("GEMINI_API_KEY", "")).trim()
        val encodedKey = apiKey.map { "\\u" + it.code.toString(16).padStart(4, '0') }.joinToString("")
        val output = outputDirectory.get().file("org/bavc/kpm/core/data/config/GeminiConfig.kt").asFile
        output.parentFile.mkdirs()
        output.writeText("package org.bavc.kpm.core.data.config\n\ninternal object GeminiConfig { val apiKey: String = \"$encodedKey\" }\n")
    }
}

val coinRankingConfigDirectory = layout.buildDirectory.dir("generated/coinRankingConfig/kotlin")
val generateCoinRankingConfig by tasks.registering {
    val outputDirectory = coinRankingConfigDirectory
    val localConfigFile = rootProject.layout.projectDirectory.file("local.properties")
    val environmentKey = providers.environmentVariable("COINRANKING_API_KEY")
    outputs.dir(coinRankingConfigDirectory)
    outputs.upToDateWhen { false }
    doLast {
        val properties = Properties()
        if (localConfigFile.asFile.exists()) localConfigFile.asFile.inputStream().use(properties::load)
        val apiKey = (environmentKey.orNull ?: properties.getProperty("COINRANKING_API_KEY", "")).trim()
        val encodedKey = apiKey.map { "\\u" + it.code.toString(16).padStart(4, '0') }.joinToString("")
        val output = outputDirectory.get().file("org/bavc/kpm/core/data/config/CoinRankingConfig.kt").asFile
        output.parentFile.mkdirs()
        output.writeText("package org.bavc.kpm.core.data.config\n\ninternal object CoinRankingConfig { val apiKey: String = \"$encodedKey\" }\n")
    }
}

tasks.configureEach {
    if (name.startsWith("compile") && name.contains("Kotlin") || name.startsWith("ksp")) {
        dependsOn(generateGeminiConfig)
        dependsOn(generateCoinRankingConfig)
    }
}

compose.resources {
    packageOfResClass = "org.bavc.kpm.resources"
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }
    
    sourceSets {
        commonMain {
            kotlin.srcDir(geminiConfigDirectory)
            kotlin.srcDir(coinRankingConfigDirectory)
        }
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.ktor.android)
            implementation(libs.koin.android)
            implementation(libs.koin.androidx.compose)
            implementation(libs.biometric)
            implementation(libs.androidx.work)
            implementation(libs.androidx.core.ktx)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.materialIconsExtended)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.navigation.compose)
            implementation(libs.compose.ui.backhandler)

            implementation(libs.room.runtime)
            implementation(libs.sqlite.bundled)
            implementation(libs.bundles.ktor)

            api(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.koin.compose.navigation)


            implementation(libs.coil.compose.core)
            implementation(libs.coil.compose)
            implementation(libs.coil.core)
            implementation(libs.coil.svg)
            implementation(libs.coil.network.ktor)

            implementation(libs.kotlin.date.time)
            implementation(libs.kotlinx.serialization.json)
        }
        androidUnitTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        iosMain.dependencies {
            implementation(libs.ktor.ios)
        }
    }
}

android {
    namespace = "org.bavc.kpm"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "org.bavc.kpm"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    ksp(libs.room.compiler)
    debugImplementation(libs.compose.uiTooling)
}

