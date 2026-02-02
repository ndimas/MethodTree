package com.github.ndimas.methodtree

import com.github.ndimas.methodtree.model.Language
import com.github.ndimas.methodtree.model.MethodNode
import com.github.ndimas.methodtree.service.CallTreeService
import com.intellij.openapi.components.service
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class MyPluginTest : BasePlatformTestCase() {

    fun testMethodNodeDataStructure() {
        val node = MethodNode(
            name = "testMethod",
            qualifiedName = "com.example.Test.testMethod",
            containingClass = "Test",
            signature = "void testMethod()",
            sourceCode = "void testMethod() { }",
            filePath = "/path/to/Test.java",
            lineNumber = 10,
            language = Language.JAVA
        )

        assertEquals("testMethod", node.name)
        assertEquals("com.example.Test.testMethod", node.qualifiedName)
        assertEquals(1, node.getTotalMethodCount())
        assertEquals(1, node.getMaxDepth())
    }

    fun testCallTreeServiceLoading() {
        val service = project.service<CallTreeService>()
        assertNotNull(service)
    }

    fun testLanguageDetection() {
        assertEquals(Language.JAVA, Language.fromExtension("java"))
        assertEquals(Language.KOTLIN, Language.fromExtension("kt"))
        assertEquals(Language.PYTHON, Language.fromExtension("py"))
        assertNull(Language.fromExtension("unknown"))
    }
}
