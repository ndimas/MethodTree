# MethodTree IntelliJ Plugin - Implementation Plan

## 📋 Overview

**MethodTree** is an IntelliJ IDEA plugin that allows developers to right-click on any method and copy its complete call tree (the method's source code plus all methods it calls, recursively) to the clipboard.

### Key Requirements
- **Languages**: Start with Java, extensible architecture for Kotlin, TypeScript, JS, Python
- **Depth**: Configurable depth (default: full/unlimited)
- **Output**: Source code of all methods in the call tree
- **Scope**: Skip external/library methods, only include project code
- **Format**: Plain text (extensible to other formats like XML/Markdown)
- **Compatibility**: IntelliJ IDEA 2024.x to 2025.3

---

## 🏗️ Architecture

### Design Principles
1. **Strategy Pattern** for language-specific analyzers
2. **Template Method Pattern** for output formatters
3. **Service-based architecture** using IntelliJ's extension points
4. **Settings persistence** via IntelliJ's `PersistentStateComponent`

### Package Structure
```
com.github.ndimas.methodtree/
├── actions/
│   └── CopyMethodTreeAction.kt        # Right-click action handler
├── analyzer/
│   ├── MethodCallAnalyzer.kt          # Interface for language analyzers
│   ├── MethodCallResult.kt            # Data class for call analysis results
│   └── java/
│       └── JavaMethodCallAnalyzer.kt  # Java-specific implementation
├── formatter/
│   ├── OutputFormatter.kt             # Interface for formatters
│   └── PlainTextFormatter.kt          # Plain text implementation
├── model/
│   ├── MethodNode.kt                  # Represents a method in the call tree
│   └── CallTree.kt                    # The complete call tree structure
├── service/
│   ├── CallTreeService.kt             # Main service for building call trees
│   └── ClipboardService.kt            # Clipboard operations
├── settings/
│   ├── MethodTreeSettings.kt          # Persistent settings state
│   ├── MethodTreeSettingsConfigurable.kt  # Settings UI
│   └── MethodTreeSettingsComponent.kt     # Settings form
└── util/
    └── PsiUtils.kt                    # PSI utility functions
```

---

## 📦 Phase 1: Foundation Setup

### Task 1.1: Update Plugin Dependencies
**File**: `gradle.properties`

Add Java PSI dependencies for code analysis:
```properties
platformBundledPlugins = com.intellij.java
```

### Task 1.2: Update Plugin Configuration
**File**: `src/main/resources/META-INF/plugin.xml`

- Add Java module dependency
- Register the right-click action
- Register settings configurable
- Register application/project services

### Task 1.3: Create Data Models
**Files**: 
- `model/MethodNode.kt` - Represents a method with its metadata
- `model/CallTree.kt` - Tree structure holding all methods

```kotlin
// MethodNode.kt
data class MethodNode(
    val name: String,
    val qualifiedName: String,
    val containingClass: String,
    val sourceCode: String,
    val filePath: String,
    val lineNumber: Int,
    val children: MutableList<MethodNode> = mutableListOf()
)

// CallTree.kt
data class CallTree(
    val root: MethodNode,
    val depth: Int,
    val totalMethods: Int
)
```

---

## 📦 Phase 2: Core Analysis Engine

### Task 2.1: Create Analyzer Interface
**File**: `analyzer/MethodCallAnalyzer.kt`

```kotlin
interface MethodCallAnalyzer {
    fun supports(element: PsiElement): Boolean
    fun extractMethodInfo(method: PsiElement): MethodNode?
    fun findMethodCalls(method: PsiElement): List<PsiElement>
    fun resolveMethodCall(call: PsiElement): PsiElement?
    fun isProjectMethod(method: PsiElement): Boolean
}
```

### Task 2.2: Implement Java Analyzer
**File**: `analyzer/java/JavaMethodCallAnalyzer.kt`

- Use `PsiMethod` for method detection
- Use `PsiMethodCallExpression` for call identification
- Use `PsiReference.resolve()` to resolve method calls
- Filter out methods from libraries using `ProjectFileIndex`

### Task 2.3: Create Call Tree Service
**File**: `service/CallTreeService.kt`

- Main orchestration service
- Recursive tree building with depth limiting
- Cycle detection (avoid infinite loops for recursive methods)
- Progress indicator support for large trees

---

## 📦 Phase 3: Output Formatting

### Task 3.1: Create Formatter Interface
**File**: `formatter/OutputFormatter.kt`

```kotlin
interface OutputFormatter {
    val name: String
    val id: String
    fun format(callTree: CallTree, settings: MethodTreeSettings): String
}
```

### Task 3.2: Implement Plain Text Formatter
**File**: `formatter/PlainTextFormatter.kt`

Output format example:
```
// ===== Call Tree for: com.example.MyClass.myMethod =====
// Depth: 3 | Total Methods: 5

// ─────────────────────────────────────────────────────────
// [1] com.example.MyClass.myMethod (MyClass.java:25)
// ─────────────────────────────────────────────────────────
public void myMethod() {
    helper();
    process();
}

// ─────────────────────────────────────────────────────────
// [2] com.example.MyClass.helper (MyClass.java:35)
// ─────────────────────────────────────────────────────────
private void helper() {
    // ...
}

// ... more methods
```

---

## 📦 Phase 4: User Interface

### Task 4.1: Create Right-Click Action
**File**: `actions/CopyMethodTreeAction.kt`

- Extend `AnAction`
- Override `actionPerformed()` to trigger tree building
- Override `update()` to enable/disable based on cursor position
- Show notification on success/failure

### Task 4.2: Register Action in plugin.xml

```xml
<actions>
    <action id="MethodTree.CopyCallTree"
            class="com.github.ndimas.methodtree.actions.CopyMethodTreeAction"
            text="Copy Method Call Tree"
            description="Copy the complete call tree of this method to clipboard">
        <add-to-group group-id="EditorPopupMenu" anchor="after" relative-to-action="CopyReference"/>
        <add-to-group group-id="ProjectViewPopupMenu" anchor="after" relative-to-action="CopyReference"/>
    </action>
</actions>
```

### Task 4.3: Create Settings UI
**Files**:
- `settings/MethodTreeSettings.kt` - State class
- `settings/MethodTreeSettingsConfigurable.kt` - Settings page
- `settings/MethodTreeSettingsComponent.kt` - Form UI

Settings options:
- Max depth (spinner, 0 = unlimited)
- Output format (dropdown, for future extensibility)
- Include file path in output (checkbox)
- Include line numbers (checkbox)

---

## 📦 Phase 5: Polish & Testing

### Task 5.1: Add Progress Indication
- Show progress bar for large call trees
- Allow cancellation
- Display method count being processed

### Task 5.2: Add Notifications
- Success notification with method count
- Warning if tree is truncated due to depth limit
- Error notification for failures

### Task 5.3: Create Unit Tests
**File**: `test/kotlin/com/github/ndimas/methodtree/`
- Test Java analyzer with sample code
- Test formatter output
- Test cycle detection

### Task 5.4: Update Documentation
**File**: `README.md`
- Plugin description
- Usage instructions
- Configuration options
- Planned features

---

## 📅 Implementation Order

| Phase | Task | Estimated Effort | Priority |
|-------|------|------------------|----------|
| 1 | Foundation Setup | 1 hour | 🔴 Critical |
| 2 | Core Analysis Engine | 3-4 hours | 🔴 Critical |
| 3 | Output Formatting | 1 hour | 🔴 Critical |
| 4 | User Interface | 2 hours | 🔴 Critical |
| 5 | Polish & Testing | 2 hours | 🟡 Important |

**Total Estimated Time**: ~9-10 hours

---

## 🔮 Future Enhancements (Out of Scope for v1)

### Language Support
- [ ] Kotlin analyzer (`KtFunction`, `KtCallExpression`)
- [ ] TypeScript/JavaScript analyzer (requires JS plugin dependency)
- [ ] Python analyzer (requires Python plugin dependency)

### Output Formats
- [ ] XML format with structured metadata
- [ ] Markdown format with code blocks
- [ ] JSON format for tooling integration

### Advanced Features
- [ ] Tool window for visual tree exploration
- [ ] Clickable method links in output
- [ ] Export to file
- [ ] Call tree diff between versions
- [ ] Integration with AI tools (copy for context)

---

## 🔧 Technical Notes

### PSI (Program Structure Interface)
The plugin uses IntelliJ's PSI to:
1. Parse source code into an AST
2. Navigate method definitions
3. Resolve method references
4. Determine if code is from project or library

### Key IntelliJ APIs
- `PsiMethod` - Java method representation
- `PsiMethodCallExpression` - Method call in Java
- `ProjectFileIndex` - Determine if file is in project
- `CopyPasteManager` - Clipboard operations
- `AnAction` - Action framework
- `PersistentStateComponent` - Settings persistence

### Compatibility
- Using IntelliJ Platform Gradle Plugin 2.x
- Target: IntelliJ IDEA 2024.1+ (build 241+)
- JDK 21 for development

---

## ✅ Acceptance Criteria

1. ✅ Right-click on a Java method shows "Copy Method Call Tree" action
2. ✅ Action copies the method and all called project methods to clipboard
3. ✅ External library methods are skipped
4. ✅ Recursive calls don't cause infinite loops
5. ✅ Depth can be configured in settings
6. ✅ Output is properly formatted plain text
7. ✅ Works in IntelliJ IDEA 2024.x - 2025.3
8. ✅ Code architecture supports adding new languages

---

## 🚀 Ready to Start?

Reply with **"Let's build Phase 1"** to begin implementation!
