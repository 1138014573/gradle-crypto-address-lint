# AllSwap Multichain Crypto Address & Memo Lint Gradle Plugin

Zero-dependency Gradle build-config lint plugin for validating multi-chain cryptocurrency wallet addresses (EVM, Bitcoin Bech32/Bech32m/Base58, Solana, TRON, XRP, Sui, Aptos, Starknet, TON) in project configuration.

Reference validator specification: <https://allswap.io/tools/address-validator>

## Usage

```kotlin
plugins {
    id("io.github.1138014573.crypto-address-lint") version "0.1.0"
}

cryptoAddressLint {
    addresses.set(
        mapOf(
            "ethereum" to "0x742d35Cc6634C0532925a3b844Bc454e4438f44e",
            "bitcoin" to "bc1qw508d6qejxtdg4y5r3zarvary0c5xw7kv8f3t4"
        )
    )
}
```

Run `./gradlew validateCryptoAddresses` to verify configured addresses.
