import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)

}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    
    jvm()
    
    androidLibrary {
       namespace = "com.unicauca.pacomer.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()
    
       compilerOptions {
           jvmTarget = JvmTarget.JVM_17
       }
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
    }
    
    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(project.dependencies.platform("com.google.firebase:firebase-bom:33.1.0"))
            implementation(libs.firebase.firestore)
            implementation(libs.ktor.client.okhttp)
        }

        iosMain.dependencies {
            // 👇 Solo iOS usa GitLive
            implementation(libs.firebase.firestore)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.material.icons.extended)
            implementation(libs.navigation.compose)
            implementation(libs.multiplatform.settings)
            implementation(libs.multiplatform.settings.no.arg)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
            implementation(libs.ktor.client.core)
            // ❌ Quitar: firebase.firestore, firebase.admin, protobuf.java aquí
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }

        val jvmMain by getting {
            dependencies {
                implementation(libs.ktor.client.cio)
                // ✅ Admin SDK — trae su propio protobuf-java, sin javalite
                implementation("com.google.cloud:google-cloud-firestore:3.20.0")
            }
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}

configurations.all {
    // Solo actúa sobre configuraciones JVM/Desktop
    if (name.contains("jvm", ignoreCase = true) ||
        name.contains("desktop", ignoreCase = true)) {

        // Excluir javalite completamente del classpath JVM
        exclude(group = "com.google.protobuf", module = "protobuf-javalite")

        resolutionStrategy.eachDependency {
            // Si algo pide javalite, redirigir a java completo
            if (requested.group == "com.google.protobuf" &&
                requested.name == "protobuf-javalite") {
                useTarget("com.google.protobuf:protobuf-java:3.25.3")
                because("JVM requiere protobuf-java, no javalite")
            }
        }
    }
}