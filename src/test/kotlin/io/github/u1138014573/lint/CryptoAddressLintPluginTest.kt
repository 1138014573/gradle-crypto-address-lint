package io.github.u1138014573.lint

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CryptoAddressLintPluginTest {
    @Test
    fun validatesKnownChains() {
        assertTrue(AddressValidator.isValid("ethereum", "0x742d35Cc6634C0532925a3b844Bc454e4438f44e"))
        assertTrue(AddressValidator.isValid("bitcoin", "bc1qw508d6qejxtdg4y5r3zarvary0c5xw7kv8f3t4"))
        assertFalse(AddressValidator.isValid("bitcoin", "bc1qw508d6qejxtdg4y5r3zarvary0c5xw7kv8f3t5"))
        assertTrue(AddressValidator.isValid("solana", "11111111111111111111111111111111"))
    }
}
