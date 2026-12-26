plugins {
    alias(libs.plugins.android.library)
    `maven-publish`
}

group = findProperty("GROUP")?.toString() ?: "com.github.android-kotlin-ui.tap"
version = findProperty("VERSION_NAME")?.toString() ?: "unspecified"

android {
    namespace = "net.ankio.tap"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 29
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    // 端侧运行敲击分类模型
    implementation(libs.litert)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

afterEvaluate {
    publishing {
        publications {
            register<MavenPublication>("release") {
                from(components["release"])
                groupId = project.group.toString()
                artifactId = project.name
                version = project.version.toString()

                pom {
                    name.set(findProperty("POM_NAME")?.toString() ?: project.name)
                    description.set(findProperty("POM_DESCRIPTION")?.toString() ?: "")
                    url.set(findProperty("POM_URL")?.toString() ?: "")
                    licenses {
                        license {
                            name.set(findProperty("POM_LICENCE_NAME")?.toString() ?: "GNU General Public License v3.0")
                            url.set(findProperty("POM_LICENCE_URL")?.toString() ?: "https://www.gnu.org/licenses/gpl-3.0.html")
                        }
                    }
                    developers {
                        developer {
                            id.set(findProperty("POM_DEVELOPER_ID")?.toString() ?: "AnkioTomas")
                            name.set(findProperty("POM_DEVELOPER_NAME")?.toString() ?: "Ankio")
                        }
                    }
                    scm {
                        url.set(findProperty("POM_SCM_URL")?.toString() ?: "")
                        connection.set(findProperty("POM_SCM_CONNECTION")?.toString() ?: "")
                        developerConnection.set(findProperty("POM_SCM_DEV_CONNECTION")?.toString() ?: "")
                    }
                }
            }
        }
    }
}
