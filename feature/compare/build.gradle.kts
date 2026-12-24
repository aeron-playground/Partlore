plugins {
    id("partlore.android.feature")
}

android {
    namespace = "dev.partlore.feature.compare"
}

dependencies {
    implementation(project(":core:content"))
    implementation(project(":core:userdata"))
}
