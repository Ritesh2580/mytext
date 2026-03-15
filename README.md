# MyText Editor

A modern, multi-tab text editor built with **JavaFX** and **Maven**. MyText Editor provides a clean, intuitive interface for editing text files with support for multiple file formats, syntax highlighting, night mode, and more.

![Version](https://img.shields.io/badge/version-1.0.0-blue.svg)
![Java](https://img.shields.io/badge/Java-17%2B-orange.svg)
![JavaFX](https://img.shields.io/badge/JavaFX-21-green.svg)
![License](https://img.shields.io/badge/license-MIT-lightgrey.svg)

## Features

### Core Features
- **Multi-Tab Interface** - Work with multiple documents simultaneously in a tabbed interface
- **File Operations** - Create, open, save, and save-as with support for multiple file formats
- **Undo/Redo** - Full undo and redo support for all editing operations
- **Find** - Search within documents with case-sensitive option
- **Zoom** - Zoom in/out and reset zoom for comfortable viewing
- **Night Mode** - Toggle between light and dark themes for different lighting conditions

### Supported File Formats
- Plain Text (`.txt`)
- Java Source (`.java`)
- Markdown (`.md`)
- XML (`.xml`)
- JSON (`.json`)
- HTML (`.html`, `.htm`)
- CSS (`.css`)
- JavaScript (`.js`)
- Python (`.py`)
- Properties (`.properties`)
- And more...

### User Interface
- **Modern Design** - Clean, modern interface with Material Design-inspired aesthetics
- **Line Numbers** - Optional line numbers in the editor
- **Status Bar** - Real-time display of cursor position, document statistics, zoom level, and theme
- **Keyboard Shortcuts** - Extensive keyboard shortcuts for power users
- **Responsive Layout** - Adapts to different window sizes

## Screenshots

*Screenshots will be added in future releases*

## Requirements

- **Java Development Kit (JDK)** 17 or higher
- **Maven** 3.6 or higher (for building from source)
- **JavaFX** 21 (automatically managed by Maven)

## Installation

### Option 1: Build from Source

1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/mytext-editor.git
   cd mytext-editor
   ```

2. Build with Maven:
   ```bash
   mvn clean package
   ```

3. Run the application:
   ```bash
   mvn javafx:run
   ```

   Or run the generated JAR:
   ```bash
   java -jar target/mytext-editor-1.0-SNAPSHOT.jar
   ```

### Option 2: Run with Maven

```bash
mvn clean javafx:run
```

## Keyboard Shortcuts

| Shortcut | Action |
|----------|--------|
| `Ctrl + N` | New document |
| `Ctrl + O` | Open file |
| `Ctrl + S` | Save current file |
| `Ctrl + Shift + S` | Save as... |
| `Ctrl + W` | Close current tab |
| `Ctrl + Z` | Undo |
| `Ctrl + Y` | Redo |
| `Ctrl + X` | Cut |
| `Ctrl + C` | Copy |
| `Ctrl + V` | Paste |
| `Ctrl + A` | Select all |
| `Ctrl + F` | Find in document |
| `Ctrl + +` | Zoom in |
| `Ctrl + -` | Zoom out |
| `Ctrl + 0` | Reset zoom |
| `Alt + F4` | Exit application |

## Project Structure

```
mytext-editor/
├── pom.xml                          # Maven configuration
├── README.md                        # This file
├── docs/                            # Additional documentation
│   ├── ARCHITECTURE.md              # Architecture overview
│   ├── FEATURES.md                  # Feature documentation
│   └── CONTRIBUTING.md              # Contribution guidelines
└── src/
    └── main/
        ├── java/
        │   └── com/mytexteditor/
        │       ├── MyTextEditor.java              # Main application entry
        │       ├── MyTextEditorLauncher.java      # Launcher for JAR packaging
        │       └── ui/
        │           ├── EditorWindow.java          # Main window controller
        │           ├── EditorTab.java             # Document tab component
        │           ├── EditorMenuBar.java         # Menu bar
        │           ├── EditorToolBar.java         # Tool bar
        │           ├── StatusBar.java             # Status bar
        │           └── FindDialog.java            # Find dialog
        └── resources/
            └── com/mytexteditor/styles/
                ├── base.css                     # Common styles
                ├── light-theme.css              # Light theme
                └── dark-theme.css               # Dark theme
```

## Architecture

MyText Editor follows a modular architecture with clear separation of concerns:

- **Entry Point** (`MyTextEditor.java`) - JavaFX Application class that initializes the editor
- **UI Package** (`com.mytexteditor.ui`) - Contains all UI components
  - `EditorWindow` - Main window controller and coordinator
  - `EditorTab` - Individual document tab with CodeArea
  - `EditorMenuBar` - Application menu bar
  - `EditorToolBar` - Quick access toolbar
  - `StatusBar` - Status information display
  - `FindDialog` - Search functionality

For detailed architecture information, see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Dependencies

- **JavaFX Controls** - Core UI components
- **JavaFX FXML** - UI layout support
- **RichTextFX** - Advanced text editing with syntax highlighting
- **UndoFX** - Undo/redo framework

## Building

### Development Build
```bash
mvn clean compile
```

### Production Build
```bash
mvn clean package
```

This creates an executable JAR in `target/mytext-editor-1.0-SNAPSHOT.jar`.

## Future Roadmap

### Version 1.1 (Planned)
- [ ] Find and Replace functionality
- [ ] Go to Line feature
- [ ] Recent files menu
- [ ] Print support
- [ ] Word wrap toggle

### Version 1.2 (Planned)
- [ ] Syntax highlighting for more languages
- [ ] Code folding
- [ ] Auto-indentation
- [ ] Bracket matching
- [ ] Multiple cursors

### Version 2.0 (Planned)
- [ ] Plugin system
- [ ] Split view
- [ ] Minimap
- [ ] Settings/preferences dialog
- [ ] Custom themes

## Contributing

Contributions are welcome! Please see [docs/CONTRIBUTING.md](docs/CONTRIBUTING.md) for guidelines.

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Acknowledgments

- [RichTextFX](https://github.com/FXMisc/RichTextFX) - For the powerful CodeArea component
- [JavaFX](https://openjfx.io/) - For the modern UI framework
- [Material Design](https://material.io/) - For color palette inspiration

## Contact

For questions, issues, or suggestions, please open an issue on the project repository.

---

**MyText Editor** - Built with JavaFX
