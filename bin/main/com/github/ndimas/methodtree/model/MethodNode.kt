package com.github.ndimas.methodtree.model

/**
 * Represents a single method in the call tree.
 *
 * This is a language-agnostic representation of a method,
 * containing all information needed to display and format the method.
 *
 * @property name The simple name of the method (e.g., "calculateSum")
 * @property qualifiedName The fully qualified name including class (e.g., "com.example.Calculator.calculateSum")
 * @property containingClass The name of the class containing this method
 * @property signature The method signature including parameters
 * @property sourceCode The complete source code of the method
 * @property filePath The absolute path to the file containing this method
 * @property lineNumber The line number where this method starts (1-indexed)
 * @property language The programming language of this method
 * @property children The methods called by this method (call tree children)
 * @property isRecursive Whether this method appears as its own ancestor in the tree
 */
data class MethodNode(
    val name: String,
    val qualifiedName: String,
    val containingClass: String,
    val signature: String,
    val sourceCode: String,
    val filePath: String,
    val lineNumber: Int,
    val language: Language,
    val children: MutableList<MethodNode> = mutableListOf(),
    val isRecursive: Boolean = false
) {
    /**
     * Returns the relative file path from the project root.
     */
    fun getRelativePath(projectBasePath: String): String {
        return if (filePath.startsWith(projectBasePath)) {
            filePath.removePrefix(projectBasePath).removePrefix("/").removePrefix("\\")
        } else {
            filePath
        }
    }

    /**
     * Returns a display string for this method (class.method format).
     */
    fun getDisplayName(): String = "$containingClass.$name"

    /**
     * Returns the total number of methods in this subtree (including this node).
     */
    fun getTotalMethodCount(): Int {
        return 1 + children.sumOf { it.getTotalMethodCount() }
    }

    /**
     * Returns the maximum depth of this subtree.
     */
    fun getMaxDepth(): Int {
        return if (children.isEmpty()) {
            1
        } else {
            1 + (children.maxOfOrNull { it.getMaxDepth() } ?: 0)
        }
    }

    /**
     * Flattens the tree into a list of methods in depth-first order.
     * Each method appears only once (first occurrence).
     */
    fun flatten(): List<MethodNode> {
        val result = mutableListOf<MethodNode>()
        val visited = mutableSetOf<String>()
        flattenRecursive(this, result, visited)
        return result
    }

    private fun flattenRecursive(
        node: MethodNode,
        result: MutableList<MethodNode>,
        visited: MutableSet<String>
    ) {
        if (node.qualifiedName in visited) return
        visited.add(node.qualifiedName)
        result.add(node)
        for (child in node.children) {
            flattenRecursive(child, result, visited)
        }
    }
}

/**
 * Supported programming languages for method analysis.
 */
enum class Language(val displayName: String, val fileExtensions: List<String>) {
    JAVA("Java", listOf("java")),
    KOTLIN("Kotlin", listOf("kt", "kts")),
    TYPESCRIPT("TypeScript", listOf("ts", "tsx")),
    JAVASCRIPT("JavaScript", listOf("js", "jsx")),
    PYTHON("Python", listOf("py"));

    companion object {
        /**
         * Detects language from file extension.
         */
        fun fromExtension(extension: String): Language? {
            return entries.find { extension.lowercase() in it.fileExtensions }
        }
    }
}
