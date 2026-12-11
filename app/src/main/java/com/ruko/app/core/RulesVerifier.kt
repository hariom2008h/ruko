package com.ruko.app.core

import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

/** Checks that a rules file was signed by the owner's key (ECDSA P-256 with SHA-256). */
object RulesVerifier {

    /**
     * @param data the exact bytes of the rules file.
     * @param signatureBase64 the signature of [data] in DER form, as Base64.
     * @param publicKeyBase64 the public key in X.509 DER form, as Base64. Empty means "no key": never valid.
     */
    fun verify(data: ByteArray, signatureBase64: String, publicKeyBase64: String): Boolean {
        if (publicKeyBase64.isBlank() || signatureBase64.isBlank()) return false
        return try {
            val decoder = Base64.getMimeDecoder()
            val key = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(decoder.decode(publicKeyBase64.trim())))
            val signature = Signature.getInstance("SHA256withECDSA")
            signature.initVerify(key)
            signature.update(data)
            signature.verify(decoder.decode(signatureBase64.trim()))
        } catch (e: Exception) {
            false
        }
    }
}
