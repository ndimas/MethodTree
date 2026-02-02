package com.github.ndimas.methodtree.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.util.xmlb.XmlSerializerUtil

/**
 * Persistent settings for the MethodTree plugin.
 *
 * Settings are stored at the application level and persist across IDE restarts.
 * Access via: MethodTreeSettings.instance
 */
@State(
    name = "com.github.ndimas.methodtree.settings.MethodTreeSettings",
    storages = [Storage("MethodTreePlugin.xml")]
)
class MethodTreeSettings : PersistentStateComponent<MethodTreeSettings> {

    /**
     * Maximum depth for call tree analysis.
     * 0 = unlimited (follow all calls to leaf methods)
     * Any positive number = stop at that depth
     */
    var maxDepth: Int = 0

    /**
     * Output format for the copied text.
     * Currently only PLAIN_TEXT is supported.
     */
    var outputFormat: OutputFormat = OutputFormat.PLAIN_TEXT

    /**
     * Whether to include file paths in the output.
     */
    var includeFilePath: Boolean = true

    /**
     * Whether to include line numbers in the output.
     */
    var includeLineNumbers: Boolean = true

    /**
     * Whether to include a header with summary statistics.
     */
    var includeHeader: Boolean = true

    /**
     * Whether to include separators between methods.
     */
    var includeSeparators: Boolean = true

    /**
     * Whether to show a notification after copying.
     */
    var showNotification: Boolean = true

    /**
     * Whether to include methods that call back to already-visited methods (show as [recursive]).
     */
    var showRecursiveCalls: Boolean = true

    override fun getState(): MethodTreeSettings = this

    override fun loadState(state: MethodTreeSettings) {
        XmlSerializerUtil.copyBean(state, this)
    }

    /**
     * Checks if depth limiting is enabled.
     */
    fun isDepthLimited(): Boolean = maxDepth > 0

    /**
     * Returns effective max depth (Int.MAX_VALUE if unlimited).
     */
    fun getEffectiveMaxDepth(): Int = if (maxDepth <= 0) Int.MAX_VALUE else maxDepth

    companion object {
        /**
         * Gets the singleton instance of settings.
         */
        val instance: MethodTreeSettings
            get() = ApplicationManager.getApplication().getService(MethodTreeSettings::class.java)
    }
}

/**
 * Supported output formats.
 * Designed for future extensibility.
 */
enum class OutputFormat(val displayName: String, val extension: String) {
    PLAIN_TEXT("Plain Text", "txt"),
    // Future formats:
    // MARKDOWN("Markdown", "md"),
    // XML("XML", "xml"),
    // JSON("JSON", "json")
}
