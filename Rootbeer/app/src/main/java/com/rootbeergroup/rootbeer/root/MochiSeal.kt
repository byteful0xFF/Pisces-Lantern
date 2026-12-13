package com.rootbeergroup.rootbeer.root

import java.io.File
import java.io.IOException
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Opens the sealed Mochi payload shipped under assets/payload.
 *
 * The Quest 2 exploit and its su/overlay layer never sit in the APK as
 * executable files. They are AES-256-GCM blobs in the canonical
 * `12-byte IV || ciphertext || 16-byte tag` form, and the digest is checked
 * after decryption so a repacked or corrupted asset is rejected before it
 * can be pushed to the headset.
 */
object MochiSeal {

    const val ASSET_EXPLOIT = "mochi"
    const val ASSET_LAYER = "mochi_magisk"

    const val SHA_EXPLOIT = "2088a23e381942d8e8b0e66cd69d3d3d089d94598e06d0fcb383065e4dd678f7"
    const val SHA_LAYER = "3bc9a893cd0c62c78a4b2b61cf0157a871d71e682c9cc9ffc1449b5e0ea4f200"

    // Four key quarters; the real key is KA ^ KB ^ KC ^ KD, big-endian. No
    // complete AES key and no single pair that reconstructs one appears as a
    // literal in the dex, so a strings pass cannot recover the key.
    private val KA = intArrayOf(
        0x689b2b79.toInt(), 0x143082f7.toInt(), 0xa81593e6.toInt(), 0xcb6d822b.toInt(),
        0x43e4eeca.toInt(), 0x08240bd4.toInt(), 0x7371ce41.toInt(), 0x27c84aec.toInt(),
    )
    private val KB = intArrayOf(
        0xc3d9df35.toInt(), 0xb2f6e111.toInt(), 0x7281693f.toInt(), 0x3f4436b8.toInt(),
        0x38d32898.toInt(), 0xc7807c8d.toInt(), 0xb3f81d23.toInt(), 0xa42cb759.toInt(),
    )
    private val KC = intArrayOf(
        0x1f6060ab.toInt(), 0xe575c7b4.toInt(), 0xd5fc578c.toInt(), 0x3dc3531d.toInt(),
        0x4e77dac3.toInt(), 0xdcc327f2.toInt(), 0xe2312daa.toInt(), 0x00ba5034.toInt(),
    )
    private val KD = intArrayOf(
        0x239b68e0.toInt(), 0xc8445114.toInt(), 0xa4be1b15.toInt(), 0xccbc42f8.toInt(),
        0x80b7b314.toInt(), 0x95e62c50.toInt(), 0x90d1d74f.toInt(), 0x6420c708.toInt(),
    )

    fun unseal(sealed: File, out: File, expectedSha256: String) {
        val blob = sealed.readBytes()
        if (blob.size < 12 + 16) throw IOException("sealed payload is truncated")

        val iv = blob.copyOfRange(0, 12)
        val body = blob.copyOfRange(12, blob.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.DECRYPT_MODE,
            SecretKeySpec(key(), "AES"),
            GCMParameterSpec(128, iv),
        )
        val plain = cipher.doFinal(body)
        val digest = MessageDigest.getInstance("SHA-256").digest(plain)
            .joinToString("") { "%02x".format(it) }
        if (digest != expectedSha256) {
            plain.fill(0)
            throw IOException("payload digest mismatch")
        }
        out.outputStream().use { it.write(plain) }
        plain.fill(0)
    }

    private fun key(): ByteArray {
        val key = ByteArray(32)
        for (i in KA.indices) {
            val value = KA[i] xor KB[i] xor KC[i] xor KD[i]
            key[i * 4] = (value ushr 24).toByte()
            key[i * 4 + 1] = (value ushr 16).toByte()
            key[i * 4 + 2] = (value ushr 8).toByte()
            key[i * 4 + 3] = value.toByte()
        }
        return key
    }
}



