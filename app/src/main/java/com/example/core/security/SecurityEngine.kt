package com.example.core.security

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class CenterSeal(
    val sealCode: String,
    val sha256Prefix: String,
    val issuedDate: String
)

object SecurityEngine {
    private const val INTERNAL_SECRET = "SONOKALMA-LOPIVI-2026-HMAC-SHIELD"

    fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(input.toByteArray(StandardCharsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hmacSha256Hex(input: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        val keySpec = SecretKeySpec(INTERNAL_SECRET.toByteArray(StandardCharsets.UTF_8), "HmacSHA256")
        mac.init(keySpec)
        val bytes = mac.doFinal(input.toByteArray(StandardCharsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun signCenterReport(centerName: String, avgDb: Double, calmPct: Int, incidentCount: Int): CenterSeal {
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val payload = "$centerName|$avgDb|$calmPct|$incidentCount|$today"
        val hash = hmacSha256Hex(payload).uppercase(Locale.ROOT)
        return CenterSeal(
            sealCode = "SONO-${hash.substring(0, 12)}",
            sha256Prefix = sha256Hex(payload).substring(0, 24),
            issuedDate = today
        )
    }
}
