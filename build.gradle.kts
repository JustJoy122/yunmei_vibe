// Bouncy Castle 仅由构建工具链（AGP 与 lint-gradle）传递引入，不进入 APK。
// 在不升级 AGP 版本的前提下，用普通 required 约束抬升构建期版本；未来 AGP 若自带更高版本，仍可正常胜出。

buildscript {
    dependencies {
        constraints {
            classpath("org.bouncycastle:bcprov-jdk18on:1.87")
            classpath("org.bouncycastle:bcpkix-jdk18on:1.87")
            classpath("org.bouncycastle:bcutil-jdk18on:1.87")
        }
    }
}

subprojects {
    // 工程插件（AGP）在各自项目的 buildscript classpath 上解析。
    buildscript {
        dependencies {
            constraints {
                classpath("org.bouncycastle:bcprov-jdk18on:1.87")
                classpath("org.bouncycastle:bcpkix-jdk18on:1.87")
                classpath("org.bouncycastle:bcutil-jdk18on:1.87")
            }
        }
    }

    // AGP 的 lint-gradle 工具链独立于应用运行时 classpath 解析。
    configurations.configureEach {
        val configurationName = name
        if (configurationName == "androidLintTool") {
            dependencies {
                constraints {
                    add(configurationName, "org.bouncycastle:bcprov-jdk18on:1.87")
                    add(configurationName, "org.bouncycastle:bcpkix-jdk18on:1.87")
                    add(configurationName, "org.bouncycastle:bcutil-jdk18on:1.87")
                }
            }
        }
    }
}
