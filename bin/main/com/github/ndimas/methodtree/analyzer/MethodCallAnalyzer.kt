package com.github.ndimas.methodtree.analyzer

import com.github.ndimas.methodtree.model.MethodNode
import com.intellij.psi.PsiElement

/**
 * Interface for language-specific method call analyzers.
 *
 * Implementations should know how to detect method calls, resolve them,
 * and extract method metadata for a specific programming language.
 */
interface MethodCallAnalyzer {
    
    /**
     * Checks if this analyzer supports the given element.
     */
    fun supports(element: PsiElement): Boolean
    
    /**
     * Extracts method information and source code from a method element.
     */
    fun extractMethodInfo(method: PsiElement): MethodNode?
    
    /**
     * Finds all method call expressions within the body of a method.
     */
    fun findMethodCalls(method: PsiElement): Collection<PsiElement>
    
    /**
     * Resolves a method call expression to its target method definition.
     */
    fun resolveMethodCall(callExpression: PsiElement): PsiElement?
    
    /**
     * Checks if the given method is part of the current project (not a library).
     */
    fun isProjectMethod(method: PsiElement): Boolean
    
    /**
     * Returns a unique identifier for the method.
     */
    fun getQualifiedName(method: PsiElement): String
}
