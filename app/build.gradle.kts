import com.mikepenz.aboutlibraries.plugin.DuplicateMode
import com.mikepenz.aboutlibraries.plugin.DuplicateRule
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.aboutLibraries)
}

// 签名配置：优先读取根目录 keystore.properties（已加入 .gitignore，勿提交），
// 不存在时回退到环境变量（GitHub Actions 注入）。
val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("keystore.properties")
if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.inputStream().use(keystoreProperties::load)
}

val releaseStoreFile: File? = keystoreProperties.getProperty("storeFile")
    ?.let { rootProject.file(it) }
    ?: System.getenv("RELEASE_KEYSTORE_FILE")?.let { File(it) }

val releaseStorePassword = keystoreProperties.getProperty("storePassword")
    ?: System.getenv("RELEASE_KEYSTORE_PASSWORD").orEmpty()

val releaseKeyAlias = keystoreProperties.getProperty("keyAlias")
    ?: System.getenv("RELEASE_KEY_ALIAS").orEmpty()

val releaseKeyPassword = keystoreProperties.getProperty("keyPassword")
    ?: System.getenv("RELEASE_KEY_PASSWORD").orEmpty()

// 演示模式开关：只有精确 `-Pdemo=true` 才开启（`-Pdemo` 无值 / `-Pdemo=false` / 其它值都不算）。
// 它同时决定 debug 的 DEMO_MODE 与 APK 产物：普通构建使用 `app/build` 输出 `app-debug.apk`；
// 演示构建使用独立的 `app/build-demo` 目录输出 `app-debug-demo.apk`，AGP 不会清理或覆盖普通包。
val demoMode = project.findProperty("demo")?.toString() == "true"

// AGP 会在同一输出目录切换 outputFileName 时清理另一产物；因此演示构建整体使用独立构建目录。
// `layout.buildDirectory` 必须在插件配置输出路径之前生效（脚本顶层设置）。
if (demoMode) {
    layout.buildDirectory.set(layout.projectDirectory.dir("build-demo"))
}

android {
    namespace = "com.yunmei.vibe"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "com.yunmei.vibe"
        minSdk = 31
        targetSdk = 37
        versionCode = 34
        versionName = "0.5.1"

        // CI 构建号：GitHub Actions 在 Debug 工作流里通过 -PbuildStamp=<run_number> 注入，
        // App 内 Debug 更新检查据此与远端 ci-* 标签的 run_number 精确比较；
        // 本地构建（未传参）为 "0"，即任何 CI 产物都视为更新。见 .github/workflows/build-debug.yml。
        buildConfigField("String", "BUILD_STAMP", "\"${project.findProperty("buildStamp") ?: "0"}\"")

        // 演示模式默认关闭：正常 debug / release 包都读写真实存储。
        // 只有 debug 构建显式传入 `-Pdemo=true` 才会覆盖为 true（见 buildTypes.debug）。
        buildConfigField("boolean", "DEMO_MODE", "false")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (releaseStoreFile?.exists() == true) {
            create("release") {
                storeFile = releaseStoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            // 演示模式开关：仅 debug 变体可打开，DemoGate 用它决定是否灌演示数据 +
            // 往 OkHttp 里塞 DemoMockInterceptor；主源集据此把 SecureStore / SettingsPrefs /
            // AppPreferences(DataStore) 全部切到进程内内存沙盒。
            //
            // 默认关闭：`./gradlew :app:assembleDebug` 还是真实数据；
            // 需要出 README 截图 / 本地演示时显式加 `-Pdemo=true`（`-Pdemo` 无值或其它值都不算开启）：
            //   ./gradlew :app:assembleDebug -Pdemo=true
            // 演示构建产物为 app/build-demo/outputs/apk/debug/app-debug-demo.apk，
            // 使用独立构建目录，不会清理或覆盖普通构建的 app/build/outputs/apk/debug/app-debug.apk。
            buildConfigField("boolean", "DEMO_MODE", demoMode.toString())
        }
        release {
            if (releaseStoreFile?.exists() == true) {
                signingConfig = signingConfigs.getByName("release")
            }
            // P1-2 第一步（已完成）：开启代码压缩（R8），keep 规则见 proguard-rules.pro。
            // P1-2 第二步：开启资源压缩。若后续发现动态引用资源被误删，用 keep.xml 的
            // tools:keep / tools:discard 精确补回，不关闭整个压缩。
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        // 冻结历史告警（29 条：NewApi 14 / GradleDependency 7 / NewerVersionAvailable 4 / 其余 4，均为既有 API 版本、依赖版本与既有写法）：
        // 仅对新增告警失败；需要更新时删除 app/lint-baseline.xml 后重跑 lintDebug（AGP 会自动重建基线）。
        baseline = file("lint-baseline.xml")
        abortOnError = true
        checkReleaseBuilds = false
    }
}

// APK 输出文件名（AGP 9.5 新 Variants API；旧式 applicationVariants 已移除）。
// 只对 debug 变体改名：普通构建固定 app-debug.apk（app/build），`-Pdemo=true` 固定
// app-debug-demo.apk（app/build-demo，独立目录）；androidTest 变体随所属构建目录输出。
androidComponents {
    onVariants(selector().withBuildType("debug")) { variant ->
        variant.outputs.forEach { output ->
            output.outputFileName.set(
                if (demoMode) "app-debug-demo.apk" else "app-debug.apk"
            )
        }
    }
}

// 开放源代码许可页的库清单由 AboutLibraries 在构建期自动生成（InstallerX Revived 同款）。
// 额外库（非 Gradle 依赖的上游项目）通过 configPath 下的 libraries/*.json 注入。
aboutLibraries {
    collect {
        configPath = file("config")
    }
    license {
        // 上游项目使用的许可证（GPL-3.0 / MIT）补全全文，
        // 否则 configPath 下 libraries/*.json 里的 licenses 引用无法解析。
        additionalLicenses.addAll("MIT")
    }
    library {
        duplicationMode = DuplicateMode.MERGE
        duplicationRule = DuplicateRule.SIMPLE
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        freeCompilerArgs.addAll(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
        )
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.coui.ui)
    implementation(libs.coui.icons)
    implementation(libs.coui.preference)
    implementation(libs.coui.blur)
    implementation(libs.coui.kit)
    implementation(libs.coui.kit.icons)
    implementation(libs.coui.kit.material3) {
        // 项目固定使用 1.5.0-alpha26 的 Expressive API；coui-material3 只调用稳定的主题/排版 API，
        // 排除其传递的 1.5.0 稳定版，避免把项目既有的 material3 版本拉低。
        exclude(group = "androidx.compose.material3", module = "material3")
    }
    // Custom Tabs：服务协议 / 隐私政策页面
    implementation(libs.androidx.browser)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // Monet / Material You 动态取色引擎（KernelSU 同款封装）。
    implementation(libs.material.kolor)

    // 官方 Miuix 组件库（KernelSU-Style-UI-Kit 同款接入）。
    implementation(libs.miuix.ui)
    implementation(libs.miuix.icons)
    implementation(libs.miuix.blur)
    // 官方 Miuix 设置项组件（SwitchPreference / OverlayDropdownPreference / ArrowPreference）。
    implementation(libs.miuix.preference)
    // miuix-nav：自带返回栈 + 预测性返回过渡运行时（InstallerX Revived 的返回动画依赖它）。
    implementation(libs.miuix.navigation)

    // 手势返回（navigationevent）：miuix-nav 的预测性返回与 entry 包装依赖它。
    implementation(libs.androidx.navigationevent.compose)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    // 网络层：登录/学校/门锁/打卡/开门密码接口。
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)

    // 加密存储（账号/门锁敏感数据）与二维码能力。
    // 账号与门锁的敏感数据用 Tink AEAD 加密（见 SecureStore.kt）。
    implementation(libs.tink.android)
    implementation(libs.zxing.core)

    // 小米超级岛（澎湃 OS 焦点通知 V3）参数构建：与 InstallerX Revived 同款依赖。
    implementation(libs.focus.api)

    // 偏好设置（DataStore）。
    implementation(libs.hiddenapibypass)
    implementation(libs.androidx.datastore.preferences)

    // FastBle 2.3.4 原本托管在已停服的 JCenter；改用本地 AAR，让构建不依赖外部镜像。
    implementation(files("libs/FastBleLib-2.3.4.aar"))

    // 开放源代码许可页（AboutLibraries，与 InstallerX Revived 同款实现）。
    implementation(libs.aboutlibraries.core)
    implementation(libs.aboutlibraries.compose.m3)

    debugImplementation(libs.androidx.compose.ui.tooling)

    // 本地截图测试（app/src/androidTest）：Compose 测试规则抓图，UiAutomator 点底栏。
    // 只在 androidTest 变体里生效，不进正式包。
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    // androidx.concurrent:concurrent-futures 统一到 1.3.0（版本见版本目录的 concurrentFutures）：
    // uiautomator 2.4.1 传递引入 androidx.test:core:1.7.0，后者对 concurrent-futures 有版本约束；
    // 若主运行时类路径解析出的版本与之不一致，AGP 会把它作为严格约束注入 androidTest 变体，
    // :app:debugAndroidTestRuntimeClasspath 会报「Conflicting requirements」。
    // 在主依赖里显式声明，确保两边解析到同一版本。
    implementation(libs.androidx.concurrent.futures)
}
