plugins {
    id("partlore.android.feature")
}

android {
    namespace = "dev.partlore.feature.search"
}

dependencies {
    implementation(project(":core:content"))
}
