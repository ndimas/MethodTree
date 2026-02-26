package com.github.ndimas.methodtree.actions

import com.github.ndimas.methodtree.MyBundle
import com.github.ndimas.methodtree.analyzer.AnalyzerRegistry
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

    override fun update(e: AnActionEvent) {
        val psiFile: com.intellij.psi.PsiFile? = e.getData(CommonDataKeys.PSI_FILE)
        val editor = e.getData(CommonDataKeys.EDITOR)

        var enabled = false

        if (psiFile != null && editor != null) {
            val offset: Int = editor.caretModel.offset
            val element: PsiElement? = psiFile.findElementAt(offset)

            if (element != null) {
                // Find nearest parent that is a method-like structure supported by any analyzer
                var current: PsiElement? = element
                while (current != null && current !is com.intellij.psi.PsiFile) {
                    val analyzer = AnalyzerRegistry.findAnalyzer(current)
                    if (analyzer != null) {
                        enabled = true
                        break
                    }
                    val parentOfCurrent: PsiElement? = current.parent
                    if (parentOfCurrent != null && parentOfCurrent !is com.intellij.psi.PsiFile) {
                        current = parentOfCurrent
                    } else {
                        current = null
                    }
                }
            }
        }

        // Always visible, only enabled when there's a method under cursor
        e.presentation.isVisible = true
        e.presentation.isEnabled = enabled
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val psiFile: com.intellij.psi.PsiFile? = e.getData(CommonDataKeys.PSI_FILE)
        if (psiFile == null) return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return

        val offset: Int = editor.caretModel.offset
        val element: PsiElement? = psiFile.findElementAt(offset)

        // Find nearest parent that is supported
        var targetElement: PsiElement? = null
        var current: PsiElement? = element
        while (current != null && current !is com.intellij.psi.PsiFile) {
            if (AnalyzerRegistry.findAnalyzer(current) != null) {
                targetElement = current
                break
            }
            val parentOfCurrent: PsiElement? = current.parent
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
            val callTreeService = project.getService(CallTreeService::class.java)
            val callTree = callTreeService.buildCallTree(targetElement)

            // Format and copy to clipboard
            val formattedOutput: String = callTreeService.formatCallTree(callTree)
            CopyPasteManager.getInstance().setContents(StringSelection(formattedOutput))

            // Show success notification
            val summary = callTree.getSummary()
            val message: String = if (callTree.wasDepthLimited) {
                MyBundle.message("notification.success.contentLimited", summary.totalMethods.toString(), callTree.configuredMaxDepth.toString())
            } else {
                MyBundle.message("notification.success.content", summary.totalMethods.toString(), callTree.maxDepthReached.toString())
            }

            showNotification(
                project,
                MyBundle.message("notification.success.title"),
                message,
                NotificationType.INFORMATION
            )

        } catch (ex: Exception) {
            val errorMessage = ex.message ?: "Unknown error"
            showNotification(
                project,
                MyBundle.message("notification.error.title"),
                MyBundle.message("notification.error.analysisError", errorMessage as Any),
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
        val group = NotificationGroupManager.getInstance().getNotificationGroup("MethodTree Notifications") ?: return
        group.createNotification(title, content, type).notify(project)
    }
}
