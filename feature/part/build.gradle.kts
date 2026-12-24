plugins {
    id("partlore.android.feature")
}

android {
    namespace = "dev.partlore.feature.part"
}

dependencies {
    implementation(project(":core:content"))
    implementation(project(":core:userdata"))
}
