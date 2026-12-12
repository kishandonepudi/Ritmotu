package com.ritmotu.core.protocol.atv

import android.security.keystore.KeyInfo
import android.security.keystore.KeyProperties
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.security.KeyFactory
import java.security.KeyStore
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** The ATV client key must keep the settings ADR-0004 (amended) and D-016 require. */
@RunWith(AndroidJUnit4::class)
class ClientIdentityKeyTest {
    private val alias = "ritmotu_atv_client_test"
    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    @After fun tearDown() = keyStore.deleteEntry(alias)

    @Test fun keyHasTheAgreedPurposesAndPaddingsAndCannotBeExported() {
        ClientIdentity(alias).certificate()
        val key = ClientIdentity(alias).keyManager().getPrivateKey(alias)
        val info = KeyFactory.getInstance(key.algorithm, "AndroidKeyStore").getKeySpec(key, KeyInfo::class.java)

        assertEquals(KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_DECRYPT, info.purposes)
        assertArrayEquals(arrayOf(KeyProperties.ENCRYPTION_PADDING_NONE), info.encryptionPaddings)
        assertTrue(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1 in info.signaturePaddings)
        assertEquals(2048, info.keySize)
        assertNull("private key must not be exportable", key.encoded)
    }
}
