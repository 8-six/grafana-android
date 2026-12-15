plugins {
    alias(libs.plugins.graft.android.benchmark)
}

android {
    namespace = "io.github.eightsix.graft.benchmark"
}

baselineProfile {
    // A managed device would download a large system image, and emulator numbers are meaningless.
    useConnectedDevices = true
}
