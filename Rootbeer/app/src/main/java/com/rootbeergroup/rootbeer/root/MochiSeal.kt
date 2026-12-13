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

    const val SHA_EXPLOIT = "e88f47ec9521b842c76618d8b65ae977cb53705e91db1a343fd515bab17b5bf1"
    const val SHA_LAYER = "c717070c45e76bcb2a9d571e00818ac4c97c90184c3e74ae7e16f16004d142b8"

    // Split key halves; the real key is KA[i] ^ KB[i] big-endian, so no
    // complete AES key appears as a literal in the dex.
    private val KA = intArrayOf(
        0xb650909a.toInt(), 0xf3d897f4.toInt(), 0x245017ba.toInt(), 0x5e2b9427.toInt(),
        0x20cab08f.toInt(), 0x68367761.toInt(), 0x1157b9a0.toInt(), 0x6ab0ac07.toInt(),
    )
    private val KB = intArrayOf(
        0x8282030b.toInt(), 0x8ae09fa4.toInt(), 0x8c14481b.toInt(), 0xdbc22b5d.toInt(),
        0xa523cf50.toInt(), 0xc3ca111b.toInt(), 0x0fb658b2.toInt(), 0x9a30ed01.toInt(),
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
            val value = KA[i] xor KB[i]
            key[i * 4] = (value ushr 24).toByte()
            key[i * 4 + 1] = (value ushr 16).toByte()
            key[i * 4 + 2] = (value ushr 8).toByte()
            key[i * 4 + 3] = value.toByte()
        }
        return key
    }
}
