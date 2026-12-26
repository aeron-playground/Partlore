plugins {
    id("partlore.android.feature")
}

android {
    namespace = "dev.partlore.feature.glossary"
}

dependencies {
    implementation(project(":core:content"))
}
