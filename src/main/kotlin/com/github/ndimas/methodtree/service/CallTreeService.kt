package com.github.ndimas.methodtree.service

import com.github.ndimas.methodtree.analyzer.AnalyzerRegistry
import com.github.ndimas.methodtree.analyzer.MethodCallAnalyzer
import com.github.ndimas.methodtree.model.*
import com.github.ndimas.methodtree.settings.MethodTreeSettings
import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiElement

/**
 * Service for building and formatting method call trees.
 *
 * This service coordinates the analysis using language-specific analyzers.
 */
@Service(Service.Level.PROJECT)
class CallTreeService(private val project: Project) {

    private val settings: MethodTreeSettings
        get() = MethodTreeSettings.instance

    /**
     * Builds a call tree starting from the given PSI element (usually a method).
     */
    fun buildCallTree(rootElement: PsiElement): CallTree {
        val analyzer = AnalyzerRegistry.findAnalyzer(rootElement)
            ?: throw IllegalArgumentException("Unsupported language: ${rootElement.language.displayName}")

        val rootNode = analyzer.extractMethodInfo(rootElement)
            ?: throw IllegalArgumentException("Could not extract method info")
        
        val builder = CallTreeBuilder(rootNode, settings.maxDepth)
        val visitedMethods = mutableSetOf<String>()
        
        analyzeRecursively(rootElement, rootNode, analyzer, builder, visitedMethods, 1)
        
        return builder.build()
    }

    private fun analyzeRecursively(
        element: PsiElement,
        node: MethodNode,
        analyzer: MethodCallAnalyzer,
        builder: CallTreeBuilder,
        visitedMethods: MutableSet<String>,
        currentDepth: Int
    ) {
        val maxDepth = settings.getEffectiveMaxDepth()
        
        if (currentDepth >= maxDepth) {
            builder.updateMaxDepth(currentDepth)
            return
        }
        
        builder.updateMaxDepth(currentDepth)
        visitedMethods.add(node.qualifiedName)
        
        val calls = analyzer.findMethodCalls(element)
        
        for (call in calls) {
            val resolvedMethod = analyzer.resolveMethodCall(call) ?: continue
            val qualifiedName = analyzer.getQualifiedName(resolvedMethod)
            
            if (!analyzer.isProjectMethod(resolvedMethod)) {
                builder.addSkippedMethod(qualifiedName, SkipReason.EXTERNAL_LIBRARY)
                continue
            }
            
            if (qualifiedName in visitedMethods) {
                if (settings.showRecursiveCalls) {
                    val recursiveNode = analyzer.extractMethodInfo(resolvedMethod)?.copy(isRecursive = true)
                    if (recursiveNode != null) {
                        node.children.add(recursiveNode)
                    }
                }
                builder.addSkippedMethod(qualifiedName, SkipReason.ALREADY_VISITED)
                continue
            }
            
            val childNode = analyzer.extractMethodInfo(resolvedMethod)
            if (childNode == null) {
                builder.addSkippedMethod(qualifiedName, SkipReason.UNRESOLVED)
                continue
            }
            
            node.children.add(childNode)
            
            // Note: We might need a different analyzer if the child call is in a different language
            val childAnalyzer = AnalyzerRegistry.findAnalyzer(resolvedMethod) ?: analyzer
            
            analyzeRecursively(resolvedMethod, childNode, childAnalyzer, builder, visitedMethods, currentDepth + 1)
        }
    }

    /**
     * Formats a call tree as a string for clipboard.
     */
    fun formatCallTree(callTree: CallTree): String {
        val sb = StringBuilder()
        val allMethods = callTree.getAllMethods()
        
        if (settings.includeHeader) {
            sb.appendLine("// ===== ${callTree.root.qualifiedName} =====")
            val stats = if (callTree.wasDepthLimited) {
                "Depth: ${callTree.maxDepthReached} (limited to ${callTree.configuredMaxDepth}) | Methods: ${allMethods.size}"
            } else {
                "Depth: ${callTree.maxDepthReached} | Methods: ${allMethods.size}"
            }
            sb.appendLine("// $stats")
            sb.appendLine()
        }
        
        for ((index, methodNode) in allMethods.withIndex()) {
            if (settings.includeSeparators && index > 0) {
                sb.appendLine()
                sb.appendLine("// ${"─".repeat(60)}")
            }
            
            val header = buildString {
                append("// [${index + 1}] ${methodNode.qualifiedName}")
                if (settings.includeFilePath || settings.includeLineNumbers) {
                    append(" (")
                    if (settings.includeFilePath) {
                        val fileName = methodNode.filePath.substringAfterLast("/").substringAfterLast("\\")
                        append(fileName)
                    }
                    if (settings.includeLineNumbers) {
                        if (settings.includeFilePath) append(":")
                        append(methodNode.lineNumber)
                    }
                    append(")")
                }
                if (methodNode.isRecursive) {
                    append(" [RECURSIVE]")
                }
            }
            sb.appendLine(header)
            
            if (settings.includeSeparators) {
                sb.appendLine("// ${"─".repeat(60)}")
            }
            
            if (!methodNode.isRecursive) {
                sb.appendLine(methodNode.sourceCode)
            }
        }
        
        return sb.toString()
    }
}
