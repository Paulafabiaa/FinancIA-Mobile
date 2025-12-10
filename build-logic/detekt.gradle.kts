plugins {
    id("io.gitlab.arturbosch.detekt") version "1.23.6"
}

detekt {
    toolVersion = "1.23.6"
    config.setFrom(files("detekt.yml"))
    buildUponDefaultConfig = true
}
