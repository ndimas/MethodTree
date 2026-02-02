package com.github.ndimas.methodtree.actions

import com.github.ndimas.methodtree.MyBundle
import com.github.ndimas.methodtree.service.CallTreeService
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.psi.PsiElement
import java.awt.datatransfer.StringSelection

/**
 * Action that copies the method call tree to the clipboard.
 *
 * This action appears in the editor context menu when right-clicking on a Java method.
 * It analyzes all method calls recursively and copies the source code to the clipboard.
 */
class CopyMethodTreeAction : AnAction() {

    override fun getActionUpdateThread(): ActionUpdateThread {
        return ActionUpdateThread.BGT
    }

    @Suppress("UNCHECKED_CAST")
    override fun update(e: AnActionEvent) {
        val psiFile = e.getData(CommonDataKeys.PSI_FILE)
        val editor = e.getData(CommonDataKeys.EDITOR)

        var enabled = false

        if (psiFile != null && editor != null) {
            @Suppress("UNCHECKED_CAST")
            val offset: Int = editor.caretModel.offset
            @Suppress("UNCHECKED_CAST")
            val element: PsiElement? = psiFile.findElementAt(offset)

            if (element != null) {
                // Find nearest parent that is a method-like structure supported by any analyzer
                var current: PsiElement? = element
                while (current != null && current !is com.intellij.psi.PsiFile) {
                    val analyzer = com.github.ndimas.methodtree.analyzer.AnalyzerRegistry.findAnalyzer(current!!)
                    if (analyzer != null) {
                        enabled = true
                        break
                    }
                    @Suppress("UNCHECKED_CAST")
                    val parentOfCurrent: PsiElement? = current.parent as? PsiElement?
                    if (parentOfCurrent != null && parentOfCurrent !is com.intellij.psi.PsiFile) {
                        current = parentOfCurrent
                    } else {
                        current = null
                    }
                }
            }
        }

        e.presentation.isEnabledAndVisible = enabled
    }

    @Suppress("UNCHECKED_CAST")
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        @Suppress("UNCHECKED_CAST")
        val psiFile = e.getData(CommonDataKeys.PSI_FILE) as com.intellij.psi.PsiFile? ?: return
        @Suppress("UNCHECKED_CAST")
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return

        @Suppress("UNCHECKED_CAST")
        val offset: Int = editor.caretModel.offset
        @Suppress("UNCHECKED_CAST")
        val element: PsiElement? = psiFile.findElementAt(offset)

        // Find nearest parent that is supported
        var targetElement: PsiElement? = null
        var current: PsiElement? = element
        while (current != null && current !is com.intellij.psi.PsiFile) {
            if (com.github.ndimas.methodtree.analyzer.AnalyzerRegistry.findAnalyzer(current!!) != null) {
                targetElement = current
                break
            }
            @Suppress("UNCHECKED_CAST")
            val parentOfCurrent: PsiElement? = current.parent as? PsiElement?
            if (parentOfCurrent != null && parentOfCurrent !is com.intellij.psi.PsiFile) {
                current = parentOfCurrent
            } else {
                current = null
            }
        }

        if (targetElement == null) {
            showNotification(
                project,
                MyBundle.message("notification.error.title"),
                MyBundle.message("notification.error.noMethod"),
                NotificationType.WARNING
            )
            return
        }

        try {
            @Suppress("UNCHECKED_CAST")
            val callTreeService = project.getService(CallTreeService::class.java)
            @Suppress("UNCHECKED_CAST")
            val callTree = callTreeService.buildCallTree(targetElement!!)

            // Format and copy to clipboard
            @Suppress("UNCHECKED_CAST")
            val formattedOutput: String = callTreeService.formatCallTree(callTree) as String
            CopyPasteManager.getInstance().setContents(StringSelection(formattedOutput))

            // Show success notification
            @Suppress("UNCHECKED_CAST")
            val summary = callTree.getSummary()
            @Suppress("UNCHECKED_CAST")
            val message: String = if (callTree.wasDepthLimited) {
                MyBundle.message("notification.success.contentLimited", summary.totalMethods, callTree.configuredMaxDepth)
            } else {
                MyBundle.message("notification.success.content", summary.totalMethods, callTree.maxDepthReached)
            }

            showNotification(
                project,
                MyBundle.message("notification.success.title"),
                message,
                NotificationType.INFORMATION
            )

        } catch (ex: Exception) {
            @Suppress("UNCHECKED_CAST")
            val errorMessage = if (ex.message != null) ex.message!! else "Unknown error"
            showNotification(
                project,
                MyBundle.message("notification.error.title"),
                MyBundle.message("notification.error.analysisError", errorMessage),
                NotificationType.ERROR
            )
        }
    }

    private fun showNotification(
        project: com.intellij.openapi.project.Project,
        title: String,
        content: String,
        type: NotificationType
    ) {
        @Suppress("UNCHECKED_CAST")
        val group = NotificationGroupManager.getInstance().getNotificationGroup("MethodTree Notifications") ?: return
        group.createNotification(title, content, type).notify(project)
    }
}