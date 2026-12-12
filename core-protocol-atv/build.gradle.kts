plugins {
    alias(libs.plugins.ritmotu.android.library)
    alias(libs.plugins.protobuf)
}

android {
    namespace = "com.ritmotu.core.protocol.atv"
    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

// Our hand-written .proto files (ADR-0004 provenance) compile to Java lite classes.
protobuf {
    protoc { artifact = libs.protobuf.protoc.get().toString() }
    generateProtoTasks {
        all().forEach { task ->
            task.builtins { create("java") { option("lite") } }
        }
    }
}

dependencies {
    implementation(projects.coreData)
    implementation(libs.protobuf.javalite)
    implementation(libs.tink.android)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
}
