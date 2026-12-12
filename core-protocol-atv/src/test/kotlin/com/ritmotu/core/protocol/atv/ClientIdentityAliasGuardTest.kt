package com.ritmotu.core.protocol.atv

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The client key allows raw RSA decrypt (ADR-0004 amendment), so only [ClientIdentity] may name its alias.
 * Fails if the alias literal shows up in any other main source file of the repo.
 */
class ClientIdentityAliasGuardTest {
    @Test fun `client key alias is named only in ClientIdentity`() {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }
            .first { File(it, "settings.gradle.kts").exists() }
        val sources = root.walk()
            .onEnter { it.name !in SKIPPED_DIRS }
            .filter { it.isFile && it.extension in SOURCE_EXTENSIONS && "/src/main/" in it.invariantSeparatorsPath }
            .toList()
        assertTrue("scan found ClientIdentity.kt", sources.any { it.invariantSeparatorsPath.endsWith(OWNER) })

        val offenders = sources.filter { !it.invariantSeparatorsPath.endsWith(OWNER) && ALIAS in it.readText() }
        assertEquals(emptyList<String>(), offenders.map { it.relativeTo(root).invariantSeparatorsPath })
    }

    private companion object {
        const val ALIAS = "ritmotu_atv_client"
        const val OWNER = "core-protocol-atv/src/main/kotlin/com/ritmotu/core/protocol/atv/ClientIdentity.kt"
        val SOURCE_EXTENSIONS = setOf("kt", "java", "xml")
        val SKIPPED_DIRS = setOf(".git", ".gradle", ".claude", ".idea", "build", "node_modules")
    }
}
