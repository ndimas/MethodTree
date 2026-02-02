package com.github.ndimas.methodtree.model

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Represents a complete method call tree.
 *
 * This is the top-level structure that contains the root method
 * and metadata about the analysis.
 *
 * @property root The root method node (the method that was analyzed)
 * @property maxDepthReached The maximum depth actually reached during analysis
 * @property configuredMaxDepth The max depth that was configured (0 = unlimited)
 * @property wasDepthLimited Whether the tree was truncated due to depth limit
 * @property analysisTime The time when this tree was generated
 * @property skippedMethods Methods that were skipped (e.g., external libraries)
 */
data class CallTree(
    val root: MethodNode,
    val maxDepthReached: Int,
    val configuredMaxDepth: Int,
    val wasDepthLimited: Boolean,
    val analysisTime: LocalDateTime = LocalDateTime.now(),
    val skippedMethods: List<SkippedMethod> = emptyList()
) {
    /**
     * Returns the total number of unique methods in the tree.
     */
    fun getTotalMethodCount(): Int = root.getTotalMethodCount()

    /**
     * Returns all methods flattened into a list (depth-first, unique).
     */
    fun getAllMethods(): List<MethodNode> = root.flatten()

    /**
     * Returns a formatted timestamp string.
     */
    fun getFormattedTime(): String {
        return analysisTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
    }

    /**
     * Returns summary statistics about the call tree.
     */
    fun getSummary(): CallTreeSummary {
        val allMethods = getAllMethods()
        val languageCounts = allMethods.groupBy { it.language }.mapValues { it.value.size }
        
        return CallTreeSummary(
            rootMethodName = root.qualifiedName,
            totalMethods = allMethods.size,
            maxDepth = maxDepthReached,
            wasLimited = wasDepthLimited,
            languageBreakdown = languageCounts,
            skippedCount = skippedMethods.size
        )
    }
}

/**
 * Represents a method that was skipped during analysis.
 */
data class SkippedMethod(
    val qualifiedName: String,
    val reason: SkipReason
)

/**
 * Reasons why a method might be skipped.
 */
enum class SkipReason(val description: String) {
    EXTERNAL_LIBRARY("External library method"),
    DEPTH_LIMIT("Depth limit reached"),
    ALREADY_VISITED("Already included in tree"),
    UNRESOLVED("Could not resolve method"),
    UNSUPPORTED_LANGUAGE("Language not supported")
}

/**
 * Summary statistics for a call tree.
 */
data class CallTreeSummary(
    val rootMethodName: String,
    val totalMethods: Int,
    val maxDepth: Int,
    val wasLimited: Boolean,
    val languageBreakdown: Map<Language, Int>,
    val skippedCount: Int
) {
    override fun toString(): String {
        val limitedNote = if (wasLimited) " (depth limited)" else ""
        return "CallTree: $rootMethodName | Methods: $totalMethods | Depth: $maxDepth$limitedNote | Skipped: $skippedCount"
    }
}

/**
 * Builder class for constructing CallTree instances.
 * Useful for the analysis process where we build the tree incrementally.
 */
class CallTreeBuilder(
    private val rootMethod: MethodNode,
    private val configuredMaxDepth: Int = 0
) {
    private val skippedMethods = mutableListOf<SkippedMethod>()
    private var maxDepthReached = 1
    private var wasDepthLimited = false

    /**
     * Records a skipped method.
     */
    fun addSkippedMethod(qualifiedName: String, reason: SkipReason) {
        skippedMethods.add(SkippedMethod(qualifiedName, reason))
        if (reason == SkipReason.DEPTH_LIMIT) {
            wasDepthLimited = true
        }
    }

    /**
     * Updates the maximum depth reached.
     */
    fun updateMaxDepth(depth: Int) {
        if (depth > maxDepthReached) {
            maxDepthReached = depth
        }
    }

    /**
     * Builds the final CallTree.
     */
    fun build(): CallTree {
        return CallTree(
            root = rootMethod,
            maxDepthReached = maxDepthReached,
            configuredMaxDepth = configuredMaxDepth,
            wasDepthLimited = wasDepthLimited,
            skippedMethods = skippedMethods.toList()
        )
    }
}
