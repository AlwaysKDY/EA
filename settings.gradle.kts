pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
// 文件: settings.gradle.kts
// ... (之前的配置)
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {

        maven("https://maven.aliyun.com/repository/google") // <--- 检查这一行或下一行
        maven("https://maven.aliyun.com/repository/public")

        google()
        mavenCentral()
        maven(url = "https://jitpack.io")
    }
}
// ...

rootProject.name = "EA"
include(":app")
 