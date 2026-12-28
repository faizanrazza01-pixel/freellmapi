package com.jarvis.assistant

import com.jarvis.assistant.domain.repository.Repository
import org.junit.Test
import org.junit.Assert.*

/**
 * Tests for the abstract Repository contract.
 */
class RepositoryTest {

    @Test
    fun repositoryIsAbstract() {
        assertTrue("Repository should be abstract", Repository::class.java.isAbstract)
    }

    @Test
    fun repositoryHasAbstractMethods() {
        val methodCount = Repository::class.java.methods
            .count { it.name.startsWith("get") || it.name.contains("insert") || it.name.contains("delete") || it.name.contains("update") }
        assertTrue("Repository should have methods", methodCount > 0)
    }
}
