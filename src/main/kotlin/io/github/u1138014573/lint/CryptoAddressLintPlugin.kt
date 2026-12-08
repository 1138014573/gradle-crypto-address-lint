package io.github.u1138014573.lint

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.provider.MapProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction

abstract class CryptoAddressLintExtension {
    abstract val addresses: MapProperty<String, String>
}

abstract class ValidateCryptoAddressesTask : DefaultTask() {
    @get:Input
    abstract val addresses: MapProperty<String, String>

    @TaskAction
    fun validate() {
        val entries = addresses.get()
        val failures = mutableListOf<String>()
        for ((chain, address) in entries) {
            if (!AddressValidator.isValid(chain, address)) {
                failures.add("$chain -> $address")
            }
        }
        if (failures.isNotEmpty()) {
            throw GradleException("Invalid cryptocurrency addresses configured: ${failures.joinToString(", ")}")
        }
        logger.lifecycle("Validated ${entries.size} configured cryptocurrency address(es).")
    }
}

object AddressValidator {
    private val evmChains = setOf(
        "ethereum", "arbitrum", "optimism", "base", "polygon", "bsc",
        "avalanche", "fantom", "linea", "scroll", "zksync", "blast"
    )
    private val bech32Charset = "qpzry9x8gf2tvdw0s3jn54khce6mua7l"

    fun isValid(chain: String, address: String): Boolean {
        val key = chain.trim().lowercase()
        val addr = address.trim()
        if (addr.isEmpty()) return false
        return when {
            key in evmChains -> addr.matches(Regex("^0x[0-9a-fA-F]{40}$"))
            key == "bitcoin" -> {
                if (addr.lowercase().startsWith("bc1") || addr.lowercase().startsWith("tb1")) {
                    verifyBech32(addr)
                } else {
                    addr.matches(Regex("^[13][1-9A-HJ-NP-Za-km-z]{25,34}$"))
                }
            }
            key == "solana" -> addr.matches(Regex("^[1-9A-HJ-NP-Za-km-z]{32,44}$"))
            key == "tron" -> addr.matches(Regex("^T[1-9A-HJ-NP-Za-km-z]{33}$"))
            key == "ripple" -> addr.matches(Regex("^r[1-9A-HJ-NP-Za-km-z]{24,34}$"))
            key in setOf("sui", "aptos", "starknet") -> addr.matches(Regex("^0x[0-9a-fA-F]{64}$"))
            key == "ton" -> addr.matches(Regex("^(EQ|UQ|kQ|0Q)[A-Za-z0-9_-]{46}$"))
            else -> false
        }
    }

    fun verifyBech32(address: String): Boolean {
        if (address.length !in 8..108) return false
        val hasLower = address.any { it in 'a'..'z' }
        val hasUpper = address.any { it in 'A'..'Z' }
        if (hasLower && hasUpper) return false
        val lower = address.lowercase()
        val pos = lower.lastIndexOf('1')
        if (pos < 1 || pos + 7 > lower.length) return false
        val hrp = lower.substring(0, pos)
        val dataPart = lower.substring(pos + 1)
        val values = IntArray(dataPart.length)
        for (i in dataPart.indices) {
            val idx = bech32Charset.indexOf(dataPart[i])
            if (idx < 0) return false
            values[i] = idx
        }
        val expanded = IntArray(hrp.length * 2 + 1 + values.size)
        for (i in hrp.indices) {
            expanded[i] = hrp[i].code shr 5
            expanded[hrp.length + 1 + i] = hrp[i].code and 31
        }
        expanded[hrp.length] = 0
        System.arraycopy(values, 0, expanded, hrp.length * 2 + 1, values.size)
        val pm = polymod(expanded)
        return pm == 1 || pm == 0x2bc830a3
    }

    private fun polymod(values: IntArray): Int {
        val gen = intArrayOf(0x3b6a57b2, 0x26508e6d, 0x1ea119fa, 0x3d4233dd, 0x2a1462b3)
        var chk = 1
        for (v in values) {
            val b = chk ushr 25
            chk = ((chk and 0x1ffffff) shl 5) xor v
            for (i in 0..4) {
                if (((b ushr i) and 1) != 0) chk = chk xor gen[i]
            }
        }
        return chk
    }
}

class CryptoAddressLintPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val ext = project.extensions.create("cryptoAddressLint", CryptoAddressLintExtension::class.java)
        ext.addresses.convention(emptyMap())
        project.tasks.register("validateCryptoAddresses", ValidateCryptoAddressesTask::class.java) {
            group = "verification"
            description = "Validates configured multi-chain cryptocurrency addresses."
            addresses.set(ext.addresses)
        }
    }
}
