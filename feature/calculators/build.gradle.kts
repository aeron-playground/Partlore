plugins {
    id("partlore.android.feature")
}

android {
    namespace = "dev.partlore.feature.calculators"
}

dependencies {
    implementation(project(":core:calc"))
    implementation(project(":core:content"))
}
