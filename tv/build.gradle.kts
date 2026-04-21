plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.google.services)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

@Suppress("UNCHECKED_CAST")
val buildVersions = rootProject.extra["build_versions"] as Map<String, Int>
val compileSdkValue = buildVersions.getValue("compile_sdk")
val minSdkValue = buildVersions.getValue("min_sdk")
val targetSdkValue = buildVersions.getValue("target_sdk")

//app versioning
val versionMajor = 2
val versionMinor = 0
val versionPatch = 0
val versionDebug = 2

val baseVersionCode = versionMajor * 10000 + versionMinor * 100 + versionPatch
val baseVersionName = "Vidzy_${versionMajor}.${versionMinor}.${versionPatch}.tv"

android {
    namespace = "ir.vidzy.app.tv"
    compileSdk = compileSdkValue

    defaultConfig {
        applicationId = "ir.vidzy.app.tv"
        minSdk = minSdkValue
        targetSdk = targetSdkValue
        versionCode = baseVersionCode
        versionName = baseVersionName

        buildConfigField(
            "String",
            "PAYMENT_REDIRECT_URL",
            project.property("PAYMENT_REDIRECT_URL") as String
        )
        buildConfigField(
            "String",
            "PAYMENT_SINGLE_REDIRECT_URL",
            project.property("PAYMENT_SINGLE_REDIRECT_URL") as String
        )
    }

    buildTypes {
        debug {
            versionNameSuffix = ".debug.${versionDebug}"
            applicationIdSuffix = ".debug"
            resValue("string", "app_version", "${defaultConfig.versionName}${versionNameSuffix}")
            //sandbox
            /*            buildConfigField(
                            "String",
                            "IMAGE_BASE_URL",
                            project.property("DEBUG_IMAGE_BASE_URL") as String
                        )
                        buildConfigField(
                            "String",
                            "VIDEO_BASE_URL",
                            project.property("DEBUG_FILE_BASE_URL") as String
                        )*/


            //production
            buildConfigField(
                "String",
                "IMAGE_BASE_URL",
                project.property("IMAGE_BASE_URL") as String
            )
            buildConfigField(
                "String",
                "VIDEO_BASE_URL",
                project.property("FILE_BASE_URL") as String
            )
        }

        release {
            buildConfigField(
                "String",
                "IMAGE_BASE_URL",
                project.property("IMAGE_BASE_URL") as String
            )
            buildConfigField(
                "String",
                "VIDEO_BASE_URL",
                project.property("FILE_BASE_URL") as String
            )

            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    flavorDimensions += "version"

    productFlavors {
        create("tv") {
            dimension = "version"
            buildConfigField("String", "MARKET_PAGE", "\"bazaar://details?id=ir.vidzy.app.tv\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {

    implementation(project(":domain"))
    implementation(project(":data"))
    implementation(project(":ui:core"))
    implementation(project(":logger"))
    implementation(project(":fetch2"))

    implementation(libs.core.ktx)
    implementation(libs.app.compat)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.lifecycle.runtime)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.tv.foundation)
    implementation(libs.androidx.material3.tv)
    implementation(libs.androidx.material3.android)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.animation.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)

    //DI
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.androidx.compiler)

    //Async
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    //Image Loading
    implementation(libs.coil)
    implementation(libs.coil.net)

    //Permissions
    implementation(libs.dexter)

    //Slider
    implementation(libs.androidx.foundation)
    implementation(libs.dotsindicator)

    //Navigation
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)

    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    //Async
    implementation(libs.coroutines.core)
    implementation(libs.kotlinx.collections.immutable)

    //HTTP
    api(libs.retrofit)
    api(libs.retrofit.moshi.converter)
    api(libs.okhttp.logging)

    //Database
    api(libs.room.runtime)
    ksp(libs.room.compiler)
    api(libs.room.ktx)

    //Data Store
    implementation(libs.androidx.datastore.preferences)

    //Lottie
    implementation(libs.lottie.compose)

    //Shimmer
    implementation(libs.compose.shimmer)

    //Paging
    implementation(libs.paging.compose)

    //Media 3
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.media3.exoplayer.hls)

    //Baazar
    implementation(libs.bazaar.poolakey)
    implementation(libs.bazaar.auth)

    //Qr code
    implementation(libs.qrose)
    implementation(libs.qrose.oned)

    //Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)
//    implementation(libs.firebase.crashlytics)
    implementation(libs.play.services.auth)
    implementation(libs.playservice.ads)

}

// Set APK name for different variants
android.applicationVariants.all {
    outputs.all {
        val outputImpl = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
        val versionName = versionName
        val versionCode = versionCode
        outputImpl.outputFileName = "${versionName}_${versionCode}.apk"
    }
}
