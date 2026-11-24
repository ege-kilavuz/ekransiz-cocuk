package com.minikkasif.app.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale

/** PIN düz metin saklanmaz: rastgele tuz + SHA-256 özeti. */
object PinHasher {

    private val validPin = Regex("^\\d{1,4}$")
    private val random = SecureRandom()

    fun isValid(pin: String): Boolean = validPin.matches(pin)

    fun newSalt(): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hash(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$salt:$pin".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { String.format(Locale.US, "%02x", it.toInt() and 0xff) }
    }

    fun verify(pin: String, salt: String?, expected: String?): Boolean {
        if (!isValid(pin) || salt.isNullOrBlank() || expected.isNullOrBlank()) return false
        val actual = hash(pin, salt)
        return MessageDigest.isEqual(
            actual.toByteArray(Charsets.UTF_8),
            expected.lowercase(Locale.US).toByteArray(Charsets.UTF_8)
        )
    }
}
