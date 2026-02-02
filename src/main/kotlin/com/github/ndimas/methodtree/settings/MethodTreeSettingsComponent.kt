package com.github.ndimas.methodtree.settings

import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.JSpinner
import javax.swing.SpinnerNumberModel

/**
 * UI component for the MethodTree settings form.
 *
 * This creates the actual form elements that appear in Settings > Tools > MethodTree.
 */
class MethodTreeSettingsComponent {

    private val mainPanel: JPanel
    
    // Depth setting
    private val maxDepthSpinner = JSpinner(SpinnerNumberModel(0, 0, 100, 1)).apply {
        toolTipText = "Maximum call tree depth (0 = unlimited)"
    }
    
    // Output options
    private val includeFilePathCheckbox = JBCheckBox("Include file path in output").apply {
        toolTipText = "Add the file path for each method in the output"
    }
    
    private val includeLineNumbersCheckbox = JBCheckBox("Include line numbers").apply {
        toolTipText = "Add line numbers for each method in the output"
    }
    
    private val includeHeaderCheckbox = JBCheckBox("Include summary header").apply {
        toolTipText = "Add a header with call tree statistics"
    }
    
    private val includeSeparatorsCheckbox = JBCheckBox("Include separators between methods").apply {
        toolTipText = "Add visual separators between method code blocks"
    }
    
    private val showNotificationCheckbox = JBCheckBox("Show notification after copying").apply {
        toolTipText = "Display a balloon notification when the call tree is copied"
    }
    
    private val showRecursiveCallsCheckbox = JBCheckBox("Show recursive call markers").apply {
        toolTipText = "Mark methods that are called recursively"
    }

    init {
        mainPanel = FormBuilder.createFormBuilder()
            .addLabeledComponent(
                JBLabel("Maximum depth (0 = unlimited):"),
                maxDepthSpinner,
                1,
                false
            )
            .addSeparator()
            .addComponent(JBLabel("<html><b>Output Options</b></html>"))
            .addComponent(includeFilePathCheckbox, 5)
            .addComponent(includeLineNumbersCheckbox, 5)
            .addComponent(includeHeaderCheckbox, 5)
            .addComponent(includeSeparatorsCheckbox, 5)
            .addComponent(showRecursiveCallsCheckbox, 5)
            .addSeparator()
            .addComponent(JBLabel("<html><b>Notifications</b></html>"))
            .addComponent(showNotificationCheckbox, 5)
            .addComponentFillVertically(JPanel(), 0)
            .panel
    }

    /**
     * Returns the main panel for embedding in the settings dialog.
     */
    fun getPanel(): JComponent = mainPanel

    /**
     * Returns the component that should receive focus.
     */
    fun getPreferredFocusedComponent(): JComponent = maxDepthSpinner

    // Getters and setters for binding to settings

    var maxDepth: Int
        get() = maxDepthSpinner.value as Int
        set(value) {
            maxDepthSpinner.value = value
        }

    var includeFilePath: Boolean
        get() = includeFilePathCheckbox.isSelected
        set(value) {
            includeFilePathCheckbox.isSelected = value
        }

    var includeLineNumbers: Boolean
        get() = includeLineNumbersCheckbox.isSelected
        set(value) {
            includeLineNumbersCheckbox.isSelected = value
        }

    var includeHeader: Boolean
        get() = includeHeaderCheckbox.isSelected
        set(value) {
            includeHeaderCheckbox.isSelected = value
        }

    var includeSeparators: Boolean
        get() = includeSeparatorsCheckbox.isSelected
        set(value) {
            includeSeparatorsCheckbox.isSelected = value
        }

    var showNotification: Boolean
        get() = showNotificationCheckbox.isSelected
        set(value) {
            showNotificationCheckbox.isSelected = value
        }

    var showRecursiveCalls: Boolean
        get() = showRecursiveCallsCheckbox.isSelected
        set(value) {
            showRecursiveCallsCheckbox.isSelected = value
        }
}
