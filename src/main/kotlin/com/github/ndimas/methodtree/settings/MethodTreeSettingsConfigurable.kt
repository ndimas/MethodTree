package com.github.ndimas.methodtree.settings

import com.intellij.openapi.options.Configurable
import javax.swing.JComponent

/**
 * Configurable implementation for the MethodTree settings page.
 *
 * This class connects the settings UI component with the persistent settings state.
 * It appears in Settings > Tools > MethodTree.
 */
class MethodTreeSettingsConfigurable : Configurable {

    private var component: MethodTreeSettingsComponent? = null

    override fun getDisplayName(): String = "MethodTree"

    override fun getPreferredFocusedComponent(): JComponent? {
        return component?.getPreferredFocusedComponent()
    }

    override fun createComponent(): JComponent? {
        component = MethodTreeSettingsComponent()
        return component?.getPanel()
    }

    override fun isModified(): Boolean {
        val settings = MethodTreeSettings.instance
        val comp = component ?: return false
        
        return comp.maxDepth != settings.maxDepth ||
                comp.includeFilePath != settings.includeFilePath ||
                comp.includeLineNumbers != settings.includeLineNumbers ||
                comp.includeHeader != settings.includeHeader ||
                comp.includeSeparators != settings.includeSeparators ||
                comp.showNotification != settings.showNotification ||
                comp.showRecursiveCalls != settings.showRecursiveCalls
    }

    override fun apply() {
        val settings = MethodTreeSettings.instance
        val comp = component ?: return
        
        settings.maxDepth = comp.maxDepth
        settings.includeFilePath = comp.includeFilePath
        settings.includeLineNumbers = comp.includeLineNumbers
        settings.includeHeader = comp.includeHeader
        settings.includeSeparators = comp.includeSeparators
        settings.showNotification = comp.showNotification
        settings.showRecursiveCalls = comp.showRecursiveCalls
    }

    override fun reset() {
        val settings = MethodTreeSettings.instance
        val comp = component ?: return
        
        comp.maxDepth = settings.maxDepth
        comp.includeFilePath = settings.includeFilePath
        comp.includeLineNumbers = settings.includeLineNumbers
        comp.includeHeader = settings.includeHeader
        comp.includeSeparators = settings.includeSeparators
        comp.showNotification = settings.showNotification
        comp.showRecursiveCalls = settings.showRecursiveCalls
    }

    override fun disposeUIResources() {
        component = null
    }
}
