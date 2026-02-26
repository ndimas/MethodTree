# MethodTree

![Build](https://github.com/ndimas/MethodTree/workflows/Build/badge.svg)
[![Version](https://img.shields.io/jetbrains/plugin/v/MARKETPLACE_ID.svg)](https://plugins.jetbrains.com/plugin/MARKETPLACE_ID)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/MARKETPLACE_ID.svg)](https://plugins.jetbrains.com/plugin/MARKETPLACE_ID)

## Template ToDo list
- [x] Create a new [IntelliJ Platform Plugin Template][template] project.
- [ ] Get familiar with the [template documentation][template].
- [ ] Adjust the [pluginGroup](./gradle.properties) and [pluginName](./gradle.properties), as well as the [id](./src/main/resources/META-INF/plugin.xml) and [sources package](./src/main/kotlin).
- [ ] Adjust the plugin description in `README` (see [Tips][docs:plugin-description])
- [ ] Review the [Legal Agreements](https://plugins.jetbrains.com/docs/marketplace/legal-agreements.html?from=IJPluginTemplate).
- [ ] [Publish a plugin manually](https://plugins.jetbrains.com/docs/intellij/publishing-plugin.html?from=IJPluginTemplate) for the first time.
- [ ] Set the `MARKETPLACE_ID` in the above README badges. You can obtain it once the plugin is published to JetBrains Marketplace.
- [ ] Set the [Plugin Signing](https://plugins.jetbrains.com/docs/intellij/plugin-signing.html?from=IJPluginTemplate) related [secrets](https://github.com/JetBrains/intellij-platform-plugin-template#environment-variables).
- [ ] Set the [Deployment Token](https://plugins.jetbrains.com/docs/marketplace/plugin-upload.html?from=IJPluginTemplate).
- [ ] Click the <kbd>Watch</kbd> button on the top of the [IntelliJ Platform Plugin Template][template] to be notified about releases containing new features and fixes.
- [ ] Configure the [CODECOV_TOKEN](https://docs.codecov.com/docs/quick-start) secret for automated test coverage reports on PRs

<!-- Plugin description -->
# MethodTree

An IntelliJ IDEA plugin that analyzes and copies method call trees from Java code.

## Features

- **Method Call Tree Analysis**: Analyzes the entire call tree of a method, recursively exploring all method calls
- **Context Menu Integration**: Right-click on any method in the editor to analyze and copy its call tree
- **Language Support**: Supports Java method analysis with extensible analyzer architecture
- **Customizable Output**: Configure output format including:
  - Maximum analysis depth
  - Include/exclude file paths and line numbers
  - Show recursive calls
  - Custom formatting with separators
- **Clipboard Integration**: Automatically copies the formatted call tree to clipboard with success notifications
- **Error Handling**: Provides clear error messages for unsupported languages or analysis failures

## How It Works

1. Right-click on a method in your Java code
2. Select "Copy Method Tree" from the context menu
3. The plugin analyzes all method calls recursively, starting from the selected method
4. The formatted call tree is copied to your clipboard
5. A notification shows the analysis summary and number of methods analyzed

## Technical Implementation

The plugin uses a service-based architecture:
- **CallTreeService**: Coordinates analysis using language-specific analyzers
- **AnalyzerRegistry**: Manages available language analyzers
- **MethodCallAnalyzer**: Base interface for language-specific implementations
- **JavaMethodCallAnalyzer**: Java-specific implementation for PSI-based analysis
- **CallTree & MethodNode**: Data models representing the call tree structure
- **CopyMethodTreeAction**: Action that integrates with IntelliJ's editor context menu

## Customization

Plugin settings can be configured in:
- **Settings/Preferences** > **MethodTree** > **MethodTree**

Available options:
- Maximum depth for analysis
- Include file paths in output
- Include line numbers in output
- Show recursive calls
- Include separators between methods
- Include header in output

This specific section is a source for the [plugin.xml](/src/main/resources/META-INF/plugin.xml) file which will be extracted by the [Gradle](/build.gradle.kts) during the build process.

To keep everything working, do not remove `<!-- ... -->` sections. 
<!-- Plugin description end -->

## Installation

- Using the IDE built-in plugin system:

  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>Marketplace</kbd> > <kbd>Search for "MethodTree"</kbd> >
  <kbd>Install</kbd>

- Using JetBrains Marketplace:

  Go to [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/MARKETPLACE_ID) and install it by clicking the <kbd>Install to ...</kbd> button in case your IDE is running.

  You can also download the [latest release](https://plugins.jetbrains.com/plugin/MARKETPLACE_ID/versions) from JetBrains Marketplace and install it manually using
  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>⚙️</kbd> > <kbd>Install plugin from disk...</kbd>

- Manually:

  Download the [latest release](https://github.com/ndimas/MethodTree/releases/latest) and install it manually using
  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>⚙️</kbd> > <kbd>Install plugin from disk...</kbd>


---
Plugin based on the [IntelliJ Platform Plugin Template][template].

[template]: https://github.com/JetBrains/intellij-platform-plugin-template
[docs:plugin-description]: https://plugins.jetbrains.com/docs/intellij/plugin-user-experience.html#plugin-description-and-presentation
