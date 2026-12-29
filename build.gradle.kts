plugins {
    java
    id("org.jetbrains.intellij.platform")
}

dependencies {
    intellijPlatform {
        local(providers.gradleProperty("ideHome").orElse("/opt/rustrover"))
        bundledPlugin("com.intellij.modules.jcef")
    }
}

sourceSets.main { java.srcDir("src/main/gen") }
tasks.processResources {
    from(zipTree("src/main/twemoji-17.0.3.zip")) { into("twemoji") }
}
intellijPlatform {
    instrumentCode = false
    pluginConfiguration {
        name = "Discord Components Lang"
        ideaVersion { sinceBuild = "263" }
    }
}

val ideHome = providers.gradleProperty("ideHome").orElse("/opt/rustrover")
val sdkTests by tasks.registering(JavaExec::class) {
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().output + sourceSets.main.get().output +
        fileTree(ideHome.get() + "/lib") { include("*.jar") } +
        fileTree(ideHome.get() + "/plugins/jcef-plugin/lib/modules") { include("*.jar") }
    systemProperty("idea.home.path", ideHome.get())
    systemProperty("java.awt.headless", "true")
    mainClass = "dev.ynovka.dc.Tests"
}
tasks.test { dependsOn(sdkTests); enabled = false }

val server = providers.gradleProperty("dclServer").orElse("../dc-lang-rust/target/release/dcl-lsp")
tasks.prepareSandbox {
    from(server) {
        into("Discord Components Lang/bin")
        filePermissions { unix("rwxr-xr-x") }
    }
    doFirst { require(file(server.get()).isFile) { "Missing dcl-lsp: ${server.get()}" } }
}
sdkTests { systemProperty("dcl.server", file(server.get()).absolutePath) }
