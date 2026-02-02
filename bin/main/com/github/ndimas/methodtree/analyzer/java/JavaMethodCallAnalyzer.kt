package com.github.ndimas.methodtree.analyzer.java

import com.github.ndimas.methodtree.analyzer.MethodCallAnalyzer
import com.github.ndimas.methodtree.model.Language
import com.github.ndimas.methodtree.model.MethodNode
import com.intellij.openapi.roots.ProjectFileIndex
import com.intellij.psi.*
import com.intellij.psi.util.PsiTreeUtil

/**
 * Java-specific implementation of MethodCallAnalyzer.
 */
class JavaMethodCallAnalyzer : MethodCallAnalyzer {

    override fun supports(element: PsiElement): Boolean {
        return element.language.id == "JAVA"
    }

    override fun extractMethodInfo(method: PsiElement): MethodNode? {
        if (method !is PsiMethod) return null
        
        val containingClass = method.containingClass ?: return null
        val containingFile = method.containingFile ?: return null
        val virtualFile = containingFile.virtualFile ?: return null
        
        val document = PsiDocumentManager.getInstance(method.project).getDocument(containingFile)
        val lineNumber = document?.getLineNumber(method.textOffset)?.plus(1) ?: 0
        
        return MethodNode(
            name = method.name,
            qualifiedName = getQualifiedName(method),
            containingClass = containingClass.name ?: "Unknown",
            signature = getMethodSignature(method),
            sourceCode = method.text,
            filePath = virtualFile.path,
            lineNumber = lineNumber,
            language = Language.JAVA
        )
    }

    override fun findMethodCalls(method: PsiElement): Collection<PsiElement> {
        if (method !is PsiMethod) return emptyList()
        return PsiTreeUtil.findChildrenOfType(method, PsiMethodCallExpression::class.java)
    }

    override fun resolveMethodCall(callExpression: PsiElement): PsiElement? {
        if (callExpression !is PsiMethodCallExpression) return null
        return callExpression.resolveMethod()
    }

    override fun isProjectMethod(method: PsiElement): Boolean {
        if (method !is PsiMethod) return false
        val containingFile = method.containingFile?.virtualFile ?: return false
        val fileIndex = ProjectFileIndex.getInstance(method.project)
        return fileIndex.isInContent(containingFile)
    }

    override fun getQualifiedName(method: PsiElement): String {
        if (method !is PsiMethod) return "Unknown"
        val className = method.containingClass?.qualifiedName ?: "Unknown"
        return "$className.${method.name}"
    }

    private fun getMethodSignature(method: PsiMethod): String {
        val params = method.parameterList.parameters.joinToString(", ") { param ->
            "${param.type.presentableText} ${param.name}"
        }
        val returnType = method.returnType?.presentableText ?: "void"
        return "$returnType ${method.name}($params)"
    }
}
