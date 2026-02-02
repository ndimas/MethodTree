package com.github.ndimas.methodtree.analyzer

import com.github.ndimas.methodtree.analyzer.java.JavaMethodCallAnalyzer
import com.intellij.psi.PsiElement

/**
 * Registry for method call analyzers.
 */
object AnalyzerRegistry {
    
    private val analyzers = listOf(
        JavaMethodCallAnalyzer()
        // Add more analyzers here as they are implemented (Kotlin, etc.)
    )

    /**
     * Finds the first analyzer that supports the given PSI element.
     */
    fun findAnalyzer(element: PsiElement): MethodCallAnalyzer? {
        return analyzers.find { it.supports(element) }
    }
}
