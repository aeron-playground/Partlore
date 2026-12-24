plugins {
    id("partlore.android.feature")
}

android {
    namespace = "dev.partlore.feature.picker"
}

dependencies {
    implementation(project(":core:content"))
}
