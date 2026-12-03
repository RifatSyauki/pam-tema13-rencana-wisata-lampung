import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "org.pam_tema13_rencana_wisata_lampung.project.MainKt"

        tasks.register<JavaExec>("runMinggu2Demo") {
            group = "application"
            description = "Menjalankan demo sumber data minggu 2 di konsol."
            classpath = sourceSets.main.get().runtimeClasspath
            mainClass.set("org.pam_tema13_rencana_wisata_lampung.project.DemoMinggu2Kt")
        }

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "org.pam_tema13_rencana_wisata_lampung.project"
            packageVersion = "1.0.0"
        }
    }
}