package com.github.ndimas.methodtree

import com.github.ndimas.methodtree.model.*
import com.github.ndimas.methodtree.settings.MethodTreeSettings
import com.github.ndimas.methodtree.settings.OutputFormat
import com.intellij.openapi.components.service
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class MyPluginTest : BasePlatformTestCase() {

    // ========================================================================
    // MethodNode Tests
    // ========================================================================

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

    fun testMethodNodeFlattenWithoutChildren() {
        val node = MethodNode(
            name = "parentMethod",
            qualifiedName = "com.example.Parent.parentMethod",
            containingClass = "Parent",
            signature = "void parentMethod()",
            sourceCode = "void parentMethod() {}",
            filePath = "/path/to/Parent.java",
            lineNumber = 10,
            language = Language.JAVA
        )

        val flattened = node.flatten()
        assertEquals(1, flattened.size)
        assertEquals("com.example.Parent.parentMethod", flattened[0].qualifiedName)
    }

    fun testMethodNodeFlattenWithChildren() {
        val parent = MethodNode(
            name = "parentMethod",
            qualifiedName = "com.example.Parent.parentMethod",
            containingClass = "Parent",
            signature = "void parentMethod()",
            sourceCode = "void parentMethod() {}",
            filePath = "/path/to/Parent.java",
            lineNumber = 10,
            language = Language.JAVA
        )

        val child1 = MethodNode(
            name = "childMethod1",
            qualifiedName = "com.example.Parent.childMethod1",
            containingClass = "Parent",
            signature = "void childMethod1()",
            sourceCode = "void childMethod1() {}",
            filePath = "/path/to/Parent.java",
            lineNumber = 20,
            language = Language.JAVA
        )

        val child2 = MethodNode(
            name = "childMethod2",
            qualifiedName = "com.example.Parent.childMethod2",
            containingClass = "Parent",
            signature = "void childMethod2()",
            sourceCode = "void childMethod2() {}",
            filePath = "/path/to/Parent.java",
            lineNumber = 30,
            language = Language.JAVA
        )

        parent.children.add(child1)
        parent.children.add(child2)

        val grandChild = MethodNode(
            name = "grandChildMethod",
            qualifiedName = "com.example.Parent.grandChildMethod",
            containingClass = "Parent",
            signature = "void grandChildMethod()",
            sourceCode = "void grandChildMethod() {}",
            filePath = "/path/to/Parent.java",
            lineNumber = 40,
            language = Language.JAVA
        )

        child1.children.add(grandChild)

        val flattened = parent.flatten()
        assertEquals(4, flattened.size)
        
        // Check order (should be depth-first: parent, child1, grandchild, child2)
        assertEquals("com.example.Parent.parentMethod", flattened[0].qualifiedName)
        assertEquals("com.example.Parent.childMethod1", flattened[1].qualifiedName)
        assertEquals("com.example.Parent.grandChildMethod", flattened[2].qualifiedName)
        assertEquals("com.example.Parent.childMethod2", flattened[3].qualifiedName)
    }

    fun testMethodNodeGetTotalMethodCount() {
        val root = MethodNode(
            name = "root",
            qualifiedName = "com.example.Root.root",
            containingClass = "Root",
            signature = "void root()",
            sourceCode = "void root() {}",
            filePath = "/path/to/Root.java",
            lineNumber = 1,
            language = Language.JAVA
        )

        assertEquals(1, root.getTotalMethodCount())

        val child1 = MethodNode("child1", "com.example.Root.child1", "Root", "", "{}", "/path/to/R.java", 2, Language.JAVA)
        val child2 = MethodNode("child2", "com.example.Root.child2", "Root", "", "{}", "/path/to/R.java", 3, Language.JAVA)
        root.children.add(child1)
        root.children.add(child2)

        assertEquals(3, root.getTotalMethodCount())

        val grandChild = MethodNode("grandchild", "com.example.Root.grandchild", "Root", "", "{}", "/path/to/R.java", 4, Language.JAVA)
        child1.children.add(grandChild)

        assertEquals(4, root.getTotalMethodCount())
    }

    fun testMethodNodeGetMaxDepth() {
        val root = MethodNode(
            name = "root",
            qualifiedName = "com.example.Root.root",
            containingClass = "Root",
            signature = "void root()",
            sourceCode = "void root() {}",
            filePath = "/path/to/Root.java",
            lineNumber = 1,
            language = Language.JAVA
        )

        assertEquals(1, root.getMaxDepth())

        val child1 = MethodNode("child1", "com.example.Root.child1", "Root", "", "{}", "/path/to/R.java", 2, Language.JAVA)
        val child2 = MethodNode("child2", "com.example.Root.child2", "Root", "", "{}", "/path/to/R.java", 3, Language.JAVA)
        root.children.add(child1)
        root.children.add(child2)

        assertEquals(2, root.getMaxDepth())

        val grandChild1 = MethodNode("grandchild1", "com.example.Root.gc1", "Root", "", "{}", "/path/to/R.java", 4, Language.JAVA)
        child1.children.add(grandChild1)
        assertEquals(3, root.getMaxDepth())

        val greatGrandChild = MethodNode("greatgc", "com.example.Root.ggc", "Root", "", "{}", "/path/to/R.java", 5, Language.JAVA)
        grandChild1.children.add(greatGrandChild)
        assertEquals(4, root.getMaxDepth())
    }

    fun testMethodNodeCopyFunction() {
        val original = MethodNode(
            name = "original",
            qualifiedName = "com.example.Original.original",
            containingClass = "Original",
            signature = "void original()",
            sourceCode = "void original() {}",
            filePath = "/path/to/Original.java",
            lineNumber = 10,
            language = Language.JAVA
        )

        val copy = original.copy()
        assertEquals(original.qualifiedName, copy.qualifiedName)
        assertEquals(original.name, copy.name)
        assertNotSame(original, copy) // Should be a different instance
    }

    fun testMethodNodeCopyWithCustomValues() {
        val original = MethodNode(
            name = "original",
            qualifiedName = "com.example.Original.original",
            containingClass = "Original",
            signature = "void original()",
            sourceCode = "void original() {}",
            filePath = "/path/to/Original.java",
            lineNumber = 10,
            language = Language.JAVA
        )

        val copy = original.copy(
            name = "modifiedName",
            isRecursive = true
        )

        assertEquals("modifiedName", copy.name)
        assertTrue(copy.isRecursive)
        assertEquals(original.qualifiedName, copy.qualifiedName) // Other fields unchanged
    }

    // ========================================================================
    // CallTreeBuilder Tests
    // ========================================================================

    fun testCallTreeBuilderBuildSimpleTree() {
        val root = MethodNode(
            name = "root",
            qualifiedName = "com.example.Root.root",
            containingClass = "Root",
            signature = "void root()",
            sourceCode = "void root() {}",
            filePath = "/path/to/Root.java",
            lineNumber = 1,
            language = Language.JAVA
        )

        val builder = CallTreeBuilder(root, configuredMaxDepth = 0)
        val tree = builder.build()

        assertEquals("com.example.Root.root", tree.root.qualifiedName)
        assertEquals(0, tree.skippedMethods.size)
    }

    fun testCallTreeBuilderAddSkippedExternalMethod() {
        val root = MethodNode(
            name = "root",
            qualifiedName = "com.example.Root.root",
            containingClass = "Root",
            signature = "void root()",
            sourceCode = "void root() {}",
            filePath = "/path/to/Root.java",
            lineNumber = 1,
            language = Language.JAVA
        )

        val builder = CallTreeBuilder(root, configuredMaxDepth = 0)
        builder.addSkippedMethod("java.lang.String.valueOf", SkipReason.EXTERNAL_LIBRARY)
        
        val tree = builder.build()

        assertEquals(1, tree.skippedMethods.size)
        assertEquals("java.lang.String.valueOf", tree.skippedMethods[0].qualifiedName)
        assertEquals(SkipReason.EXTERNAL_LIBRARY, tree.skippedMethods[0].reason)
    }

    fun testCallTreeBuilderAddSkippedAlreadyVisitedMethod() {
        val root = MethodNode(
            name = "root",
            qualifiedName = "com.example.Root.root",
            containingClass = "Root",
            signature = "void root()",
            sourceCode = "void root() {}",
            filePath = "/path/to/Root.java",
            lineNumber = 1,
            language = Language.JAVA
        )

        val builder = CallTreeBuilder(root, configuredMaxDepth = 0)
        builder.addSkippedMethod("com.example.Root.root", SkipReason.ALREADY_VISITED)
        
        val tree = builder.build()

        assertEquals(1, tree.skippedMethods.size)
        assertEquals(SkipReason.ALREADY_VISITED, tree.skippedMethods[0].reason)
    }

    fun testCallTreeBuilderAddSkippedUnresolvedMethod() {
        val root = MethodNode(
            name = "root",
            qualifiedName = "com.example.Root.root",
            containingClass = "Root",
            signature = "void root()",
            sourceCode = "void root() {}",
            filePath = "/path/to/Root.java",
            lineNumber = 1,
            language = Language.JAVA
        )

        val builder = CallTreeBuilder(root, configuredMaxDepth = 0)
        builder.addSkippedMethod("unknown.method", SkipReason.UNRESOLVED)
        
        val tree = builder.build()

        assertEquals(1, tree.skippedMethods.size)
        assertEquals(SkipReason.UNRESOLVED, tree.skippedMethods[0].reason)
    }

    fun testCallTreeBuilderUpdateMaxDepth() {
        val root = MethodNode(
            name = "root",
            qualifiedName = "com.example.Root.root",
            containingClass = "Root",
            signature = "void root()",
            sourceCode = "void root() {}",
            filePath = "/path/to/Root.java",
            lineNumber = 1,
            language = Language.JAVA
        )

        val builder = CallTreeBuilder(root, configuredMaxDepth = 0)
        
        // maxDepthReached is private, but we can test via build()
        assertEquals(1, builder.build().maxDepthReached)

        builder.updateMaxDepth(5)
        assertEquals(5, builder.build().maxDepthReached)

        builder.updateMaxDepth(3) // Should not decrease
        assertEquals(5, builder.build().maxDepthReached)
    }

    fun testCallTreeBuilderWasDepthLimitedFlag() {
        val root = MethodNode(
            name = "root",
            qualifiedName = "com.example.Root.root",
            containingClass = "Root",
            signature = "void root()",
            sourceCode = "void root() {}",
            filePath = "/path/to/Root.java",
            lineNumber = 1,
            language = Language.JAVA
        )

        val builder = CallTreeBuilder(root, configuredMaxDepth = 2)
        
        // Initially not limited
        assertFalse(builder.build().wasDepthLimited)
        
        // After hitting depth limit, should be marked as limited
        builder.updateMaxDepth(2)
        builder.addSkippedMethod("some.method", SkipReason.DEPTH_LIMIT)
        
        assertTrue(builder.build().wasDepthLimited)
    }

    // ========================================================================
    // CallTree Tests
    // ========================================================================

    fun testCallTreeGetSummary() {
        val root = MethodNode(
            name = "root",
            qualifiedName = "com.example.Root.root",
            containingClass = "Root",
            signature = "",
            sourceCode = "{}",
            filePath = "/path/to/R.java",
            lineNumber = 1,
            language = Language.JAVA
        )

        val child1 = MethodNode(
            name = "child1",
            qualifiedName = "com.example.Root.child1",
            containingClass = "Root",
            signature = "",
            sourceCode = "{}",
            filePath = "/path/to/R.java",
            lineNumber = 2,
            language = Language.JAVA
        )

        root.children.add(child1)

        val builder = CallTreeBuilder(root, configuredMaxDepth = 0)
        builder.addSkippedMethod("skipped.method", SkipReason.EXTERNAL_LIBRARY)

        val tree = builder.build()
        val summary = tree.getSummary()

        assertEquals(2, summary.totalMethods)
        assertEquals(1, summary.skippedCount)
    }

    fun testCallTreeGetAllMethodsIncludesSkipped() {
        val root = MethodNode("root", "com.example.Root.root", "Root", "", "{}", "/path/to/R.java", 1, Language.JAVA)
        val child = MethodNode("child", "com.example.Root.child", "Root", "", "{}", "/path/to/R.java", 2, Language.JAVA)

        root.children.add(child)

        val builder = CallTreeBuilder(root, configuredMaxDepth = 0)
        builder.addSkippedMethod("skipped.method", SkipReason.EXTERNAL_LIBRARY)

        val tree = builder.build()
        val allMethods = tree.getAllMethods()

        assertEquals(2, allMethods.size) // root + child (not skipped methods in this list)
    }

    fun testCallTreeWasDepthLimitedWithUnlimitedConfig() {
        val root = MethodNode("root", "com.example.Root.root", "Root", "", "{}", "/path/to/R.java", 1, Language.JAVA)
        val builder = CallTreeBuilder(root, configuredMaxDepth = 0)
        val tree = builder.build()

        assertFalse(tree.wasDepthLimited)
    }

    fun testCallTreeWasDepthLimitedWithLimitReached() {
        val root = MethodNode("root", "com.example.Root.root", "Root", "", "{}", "/path/to/R.java", 1, Language.JAVA)
        
        // wasDepthLimited is only set when DEPTH_LIMIT skip reason is used
        val builder = CallTreeBuilder(root, configuredMaxDepth = 2)
        builder.updateMaxDepth(2)
        builder.addSkippedMethod("some.method", SkipReason.DEPTH_LIMIT)
        val tree = builder.build()

        assertTrue(tree.wasDepthLimited)
    }

    fun testCallTreeConfiguredMaxDepthPreserved() {
        val root = MethodNode("root", "com.example.Root.root", "Root", "", "{}", "/path/to/R.java", 1, Language.JAVA)
        val builder = CallTreeBuilder(root, configuredMaxDepth = 5)
        val tree = builder.build()

        assertEquals(5, tree.configuredMaxDepth)
    }

    // ========================================================================
    // Settings Tests (Unit tests without application context)
    // ========================================================================

    fun testMethodTreeSettingsDefaultValues() {
        // Create settings directly instead of using singleton instance
        val settings = MethodTreeSettings()
        
        assertEquals(0, settings.maxDepth) // Default: unlimited
        assertTrue(settings.includeFilePath)
        assertTrue(settings.includeLineNumbers)
        assertTrue(settings.includeHeader)
        assertTrue(settings.includeSeparators)
        assertTrue(settings.showNotification)
        assertTrue(settings.showRecursiveCalls)
    }

    fun testMethodTreeSettingsGetEffectiveMaxDepthUnlimited() {
        val settings = MethodTreeSettings()
        
        // Default maxDepth is 0, which means unlimited
        assertEquals(Int.MAX_VALUE, settings.getEffectiveMaxDepth())
        
        settings.maxDepth = -1 // Also unlimited
        assertEquals(Int.MAX_VALUE, settings.getEffectiveMaxDepth())
    }

    fun testMethodTreeSettingsGetEffectiveMaxDepthLimited() {
        val settings = MethodTreeSettings()
        
        settings.maxDepth = 5
        assertEquals(5, settings.getEffectiveMaxDepth())
        
        settings.maxDepth = 10
        assertEquals(10, settings.getEffectiveMaxDepth())
    }

    fun testMethodTreeSettingsIsDepthLimited() {
        val settings = MethodTreeSettings()
        
        assertFalse(settings.isDepthLimited()) // Default is unlimited (0)
        
        settings.maxDepth = 5
        assertTrue(settings.isDepthLimited())
        
        settings.maxDepth = 1
        assertTrue(settings.isDepthLimited())
    }

    fun testOutputFormatEnum() {
        assertEquals("Plain Text", OutputFormat.PLAIN_TEXT.displayName)
        assertEquals("txt", OutputFormat.PLAIN_TEXT.extension)
    }

    fun testOutputFormatValues() {
        assertTrue(OutputFormat.PLAIN_TEXT in OutputFormat.values())
    }

    // ========================================================================
    // Language Detection Tests
    // ========================================================================

    fun testLanguageDetection() {
        assertEquals(Language.JAVA, Language.fromExtension("java"))
        assertEquals(Language.KOTLIN, Language.fromExtension("kt"))
        assertEquals(Language.PYTHON, Language.fromExtension("py"))
        assertNull(Language.fromExtension("unknown"))
    }

    fun testLanguageFromFileName() {
        // Test language detection from file extension (case insensitive)
        assertEquals(Language.JAVA, Language.fromExtension("java"))
        assertEquals(Language.JAVA, Language.fromExtension("Java")) // Case insensitive
        assertEquals(Language.KOTLIN, Language.fromExtension("kt"))
        assertEquals(Language.PYTHON, Language.fromExtension("py"))
        assertNull(Language.fromExtension("unknown"))
    }

    fun testLanguageFromQualifiedName() {
        val node = MethodNode(
            name = "test",
            qualifiedName = "com.example.Test.test",
            containingClass = "Test",
            signature = "",
            sourceCode = "",
            filePath = "/path/to/Test.java",
            lineNumber = 1,
            language = Language.JAVA
        )

        assertEquals(Language.JAVA, node.language)
    }

    // ========================================================================
    // Recursive Call Detection Tests
    // ========================================================================

    fun testMethodNodeIsRecursiveFlag() {
        val normal = MethodNode(
            name = "normal",
            qualifiedName = "com.example.Normal.normal",
            containingClass = "Normal",
            signature = "",
            sourceCode = "",
            filePath = "/path/to/N.java",
            lineNumber = 1,
            language = Language.JAVA
        )

        assertFalse(normal.isRecursive)

        val recursive = normal.copy(isRecursive = true)
        assertTrue(recursive.isRecursive)
    }

    fun testCallTreeBuilderHandlesRecursiveCalls() {
        // Test that a method with isRecursive flag set is properly tracked
        val normalMethod = MethodNode(
            name = "normalMethod",
            qualifiedName = "com.example.Normal.normalMethod",
            containingClass = "Normal",
            signature = "void normalMethod()",
            sourceCode = "void normalMethod() {}",
            filePath = "/path/to/Normal.java",
            lineNumber = 10,
            language = Language.JAVA
        )

        // Create a separate method that is marked as recursive (not the same node)
        val recursiveCall = MethodNode(
            name = "normalMethod", // Same name but different instance
            qualifiedName = "com.example.Normal.normalMethod",
            containingClass = "Normal",
            signature = "void normalMethod()",
            sourceCode = "void normalMethod() {}",
            filePath = "/path/to/Normal.java",
            lineNumber = 15, // Different line number
            language = Language.JAVA,
            isRecursive = true
        )

        // Add the recursive call as a child to simulate calling back to same method
        normalMethod.children.add(recursiveCall)

        assertEquals(2, normalMethod.getTotalMethodCount())
        assertTrue(normalMethod.children[0].isRecursive)
        
        // Verify flatten() works correctly (should deduplicate by qualifiedName)
        val flattened = normalMethod.flatten()
        // Both methods have same qualifiedName so should only appear once
        assertEquals(1, flattened.size)
    }
}
