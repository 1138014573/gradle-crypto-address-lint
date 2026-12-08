plugins {
    `java-gradle-plugin`
    `kotlin-dsl`
    id("com.gradle.plugin-publish") version "1.3.0"
}

group = "io.github.1138014573"
version = "0.1.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

gradlePlugin {
    website.set("https://allswap.io/tools/address-validator")
    vcsUrl.set("https://github.com/1138014573/gradle-crypto-address-lint")
    plugins {
        create("cryptoAddressLint") {
            id = "io.github.1138014573.crypto-address-lint"
            displayName = "AllSwap Multichain Crypto Address & Memo Lint Plugin"
            description = "Zero-dependency Gradle build-config lint plugin that validates multi-chain cryptocurrency wallet addresses, Bech32/Bech32m checksums, and memo/destination-tag policies in project configs (powered by AllSwap address validation rules)."
            tags.set(listOf("crypto", "blockchain", "validation", "lint", "web3", "allswap"))
            implementationClass = "io.github.u1138014573.lint.CryptoAddressLintPlugin"
            compatibility {
                features {
                    configurationCache.set(true)
                }
            }
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
