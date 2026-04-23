package cat.fukuchan.yesno.data.server

import android.content.Context
import java.io.File
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.MessageDigest
import java.security.cert.X509Certificate
import java.security.spec.ECGenParameterSpec
import java.util.Date
import javax.security.auth.x500.X500Principal
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import org.koin.core.annotation.Singleton

@Singleton
internal class KeyStoreManager(private val context: Context) {

    private val keyAlias = "yesno-server"
    private val keystoreFilename = "server.p12"
    private val keystorePassword = charArrayOf()

    val alias: String = keyAlias

    fun getOrGenerateKeyStore(): KeyStore {
        val file = keystoreFile()
        if (file.exists()) {
            return loadKeyStore(file)
        }
        return generateKeyStore(file)
    }

    fun getOrGenerateFingerprint(): String {
        val cert = getOrGenerateKeyStore().getCertificate(keyAlias) as X509Certificate
        return MessageDigest.getInstance("SHA-256").digest(cert.encoded).joinToString("") {
            "%02x".format(it)
        }
    }

    private fun keystoreFile(): File = File(context.filesDir, keystoreFilename)

    private fun loadKeyStore(file: File): KeyStore {
        return KeyStore.getInstance("PKCS12").apply {
            file.inputStream().use { load(it, keystorePassword) }
        }
    }

    private fun generateKeyStore(file: File): KeyStore {
        val keyPair =
            KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec("secp256r1")) }
                .generateKeyPair()

        val now = Date()
        val tenYearsLater = Date(now.time + 10L * 365 * 24 * 3600 * 1000)
        val subject = X500Principal("CN=Yes-No Anywhere")

        val certBuilder =
            JcaX509v3CertificateBuilder(
                subject,
                BigInteger.ONE,
                now,
                tenYearsLater,
                subject,
                keyPair.public,
            )
        val signer = JcaContentSignerBuilder("SHA256withECDSA").build(keyPair.private)
        val cert = JcaX509CertificateConverter().getCertificate(certBuilder.build(signer))

        val keyStore =
            KeyStore.getInstance("PKCS12").apply {
                load(null, null)
                setKeyEntry(keyAlias, keyPair.private, keystorePassword, arrayOf(cert))
            }

        file.outputStream().use { keyStore.store(it, keystorePassword) }

        return keyStore
    }
}
