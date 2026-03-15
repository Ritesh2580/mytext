# MyText Editor - Architecture Documentation

## Overview

MyText Editor is built using a modular architecture that separates concerns across different layers. This document describes the architectural decisions, component interactions, and design patterns used in the application.

## Architectural Layers

```
┌─────────────────────────────────────────────────────────────────┐
│                        Presentation Layer                        │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌────────┐ │
│  │ EditorMenu  │  │ EditorTool  │  │  FindDialog │  │ Status │ │
│  │    Bar      │  │    Bar      │  │             │  │  Bar   │ │
│  └─────────────┘  └─────────────┘  └─────────────┘  └────────┘ │
│                         ┌─────────────┐                         │
│                         │  EditorTab  │                         │
│                         │  (CodeArea) │                         │
│                         └─────────────┘                         │
├─────────────────────────────────────────────────────────────────┤
│                     Application Controller                       │
│                      ┌───────────────┐                          │
│                      │  EditorWindow │                          │
│                      │   (Main UI)   │                          │
│                      └───────────────┘                          │
├─────────────────────────────────────────────────────────────────┤
│                        Entry Point                               │
│              ┌─────────────────────────────┐                    │
│              │       MyTextEditor          │                    │
│              │   (JavaFX Application)      │                    │
│              └─────────────────────────────┘                    │
└─────────────────────────────────────────────────────────────────┘
```

## Component Descriptions

### 1. Entry Point Layer

#### MyTextEditor.java
- **Type**: JavaFX Application
- **Responsibility**: Application lifecycle management
- **Key Methods**:
  - `start(Stage)` - Initializes the primary stage and creates EditorWindow
  - `stop()` - Handles application shutdown
  - `main()` - Entry point for the application

#### MyTextEditorLauncher.java
- **Type**: Launcher class
- **Responsibility**: Provides a non-Application entry point for JAR packaging
- **Purpose**: Works around JavaFX module system restrictions

### 2. Application Controller Layer

#### EditorWindow.java
- **Type**: Main controller
- **Responsibility**: Coordinates all UI components and handles global operations
- **Key Responsibilities**:
  - Manages the TabPane containing all EditorTabs
  - Handles file operations (open, save, save-as)
  - Manages theme switching
  - Coordinates find/replace operations
  - Sets up keyboard shortcuts

### 3. Presentation Layer

#### EditorTab.java
- **Type**: UI Component (extends Tab)
- **Responsibility**: Represents a single document
- **Features**:
  - Contains a CodeArea for text editing
  - Manages file association
  - Tracks modification state
  - Implements zoom functionality
  - Provides find operations
  - Line number display

#### EditorMenuBar.java
- **Type**: UI Component (extends MenuBar)
- **Responsibility**: Provides menu-based access to all features
- **Menus**:
  - File: New, Open, Save, Save As, Close, Exit
  - Edit: Undo, Redo, Cut, Copy, Paste, Select All, Find
  - View: Zoom In, Zoom Out, Reset Zoom, Night Mode
  - Help: About

#### EditorToolBar.java
- **Type**: UI Component (extends ToolBar)
- **Responsibility**: Provides quick access to common operations
- **Features**: Button-based access to frequently used features

#### StatusBar.java
- **Type**: UI Component (extends HBox)
- **Responsibility**: Displays document and editor status
- **Displays**:
  - Current line and column
  - Document statistics (lines, characters)
  - Zoom level
  - Current theme
  - Modification status

#### FindDialog.java
- **Type**: Dialog controller
- **Responsibility**: Provides search functionality
- **Features**:
  - Search text input
  - Case sensitivity option
  - Find Next/Previous buttons
  - Result status display

## Design Patterns

### 1. Model-View-Controller (MVC)
The application loosely follows MVC pattern:
- **Model**: EditorTab (contains document data and state)
- **View**: All UI components (MenuBar, ToolBar, StatusBar, etc.)
- **Controller**: EditorWindow (coordinates between model and view)

### 2. Observer Pattern
JavaFX properties and bindings are used extensively:
- Tab selection changes trigger status bar updates
- Text changes trigger modification tracking
- Theme changes trigger style updates

### 3. Command Pattern
Actions are encapsulated as commands:
- Menu items and toolbar buttons use action handlers
- Keyboard shortcuts map to the same commands
- Undo/Redo operations are handled by the CodeArea

### 4. Singleton (per window)
EditorWindow acts as a coordinator singleton for each window instance.

## Component Interactions

### Opening a File
```
User -> EditorMenuBar -> EditorWindow -> EditorTab (new) -> File System
                                              |
                                              v
                                        CodeArea (load)
```

### Saving a File
```
User -> EditorMenuBar -> EditorWindow -> EditorTab -> File System
                                              |
                                              v
                                        Update title (remove *)
```

### Finding Text
```
User -> FindDialog -> EditorWindow -> EditorTab -> CodeArea (select)
           |
           v
    Update status label
```

### Theme Switching
```
User -> EditorMenuBar/ToolBar -> EditorWindow -> Scene (apply CSS)
                                                    |
                                                    v
                                              StatusBar (update theme label)
```

## Data Flow

### Document State
```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   File      │ --> │  EditorTab  │ --> │  CodeArea   │
│  (Disk)     │     │  (Memory)   │     │  (Display)  │
└─────────────┘     └─────────────┘     └─────────────┘
                           |
                           v
                    ┌─────────────┐
                    │  Modified   │
                    │  Property   │
                    └─────────────┘
```

### Status Updates
```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  CodeArea   │ --> │  EditorTab  │ --> │  StatusBar  │
│  (Events)   │     │  (Query)    │     │  (Display)  │
└─────────────┘     └─────────────┘     └─────────────┘
```

## Key Technical Decisions

### 1. RichTextFX CodeArea
**Decision**: Use RichTextFX's CodeArea instead of standard JavaFX TextArea

**Rationale**:
- Built-in line number support
- Better performance for large files
- Rich text styling capabilities
- Built-in undo/redo management

### 2. CSS-based Theming
**Decision**: Use external CSS files for theming

**Rationale**:
- Easy to modify without recompilation
- Can support user-defined themes in future
- Clean separation of presentation and logic

### 3. Tab-based Interface
**Decision**: Use TabPane for multiple documents

**Rationale**:
- Familiar interface (similar to browsers and IDEs)
- Native JavaFX support
- Easy to implement with built-in close buttons

### 4. Non-modal Find Dialog
**Decision**: Make FindDialog non-modal

**Rationale**:
- Allows editing while searching
- Can find in multiple documents without reopening dialog
- Better user experience for iterative searching

## Threading Model

MyText Editor uses JavaFX's single-threaded UI model:
- All UI updates happen on the JavaFX Application Thread
- File I/O operations are performed synchronously on the UI thread
- For large files, consider implementing background loading in future versions

## Memory Management

- Each EditorTab maintains a reference to its CodeArea
- When a tab is closed, the CodeArea is eligible for garbage collection
- File content is loaded entirely into memory (consider memory-mapped files for large documents in future)

## Extension Points

### Adding New File Format Support
1. Add extension to `FILE_EXTENSIONS` array in EditorWindow
2. Add syntax highlighting support in EditorTab

### Adding New Menu Items
1. Add MenuItem in EditorMenuBar.createXXXMenu()
2. Implement handler method in EditorWindow
3. Add keyboard shortcut in setupKeyboardShortcuts()

### Adding New Themes
1. Create new CSS file in resources
2. Add theme toggle logic in EditorWindow.applyTheme()

## Future Architectural Improvements

1. **Plugin System**: Interface-based plugin architecture for extensibility
2. **Settings Management**: Persistent preferences storage
3. **Multiple Windows**: Support for multiple EditorWindow instances
4. **Background I/O**: Move file operations to background threads
5. **Virtualized Rendering**: For handling very large files
