# MyText Editor - Feature Documentation

This document provides detailed information about all features in MyText Editor.

## Table of Contents

1. [File Operations](#file-operations)
2. [Editing Features](#editing-features)
3. [Search and Navigation](#search-and-navigation)
4. [View Options](#view-options)
5. [User Interface](#user-interface)

---

## File Operations

### New Document
Creates a new untitled document in a new tab.

**How to use:**
- Menu: File → New
- Toolbar: Click "New" button
- Keyboard: `Ctrl + N`

**Behavior:**
- Creates a new tab with title "Untitled X"
- Tab is marked with asterisk (*) when modified
- Multiple untitled documents are numbered sequentially

### Open File
Opens an existing file from the file system.

**How to use:**
- Menu: File → Open...
- Toolbar: Click "Open" button
- Keyboard: `Ctrl + O`

**Supported Formats:**
- Text files (*.txt)
- Java files (*.java)
- Markdown files (*.md)
- XML files (*.xml)
- JSON files (*.json)
- HTML files (*.html, *.htm)
- CSS files (*.css)
- JavaScript files (*.js)
- Python files (*.py)
- Properties files (*.properties)
- All files (*.*)

**Behavior:**
- If file is already open, switches to that tab
- Files are loaded with UTF-8 encoding
- Shows error dialog if file cannot be read

### Save
Saves the current document.

**How to use:**
- Menu: File → Save
- Toolbar: Click "Save" button
- Keyboard: `Ctrl + S`

**Behavior:**
- If document has been saved before, overwrites existing file
- If document is untitled, prompts for location (Save As)
- Removes asterisk (*) from tab title after saving

### Save As
Saves the current document with a new name or location.

**How to use:**
- Menu: File → Save As...
- Keyboard: `Ctrl + Shift + S`

**Behavior:**
- Opens file chooser dialog
- Updates tab title to new filename
- Subsequent saves go to new location

### Close Tab
Closes the current document tab.

**How to use:**
- Menu: File → Close Tab
- Keyboard: `Ctrl + W`
- Tab: Click X button on tab

**Behavior:**
- If document has unsaved changes, prompts to save
- If last tab is closed, creates new untitled document

### Close All Tabs
Closes all open document tabs.

**How to use:**
- Menu: File → Close All Tabs

**Behavior:**
- Prompts to save each modified document
- Creates new untitled document when complete

---

## Editing Features

### Undo
Reverses the last editing action.

**How to use:**
- Menu: Edit → Undo
- Toolbar: Click "Undo" button
- Keyboard: `Ctrl + Z`

**Behavior:**
- Unlimited undo depth (limited by memory)
- Works across all editing operations

### Redo
Reapplies the last undone action.

**How to use:**
- Menu: Edit → Redo
- Toolbar: Click "Redo" button
- Keyboard: `Ctrl + Y`

**Behavior:**
- Only available after undo
- Redo history is cleared when new edits are made

### Cut
Removes selected text and copies it to clipboard.

**How to use:**
- Menu: Edit → Cut
- Toolbar: Click "Cut" button
- Keyboard: `Ctrl + X`

### Copy
Copies selected text to clipboard.

**How to use:**
- Menu: Edit → Copy
- Toolbar: Click "Copy" button
- Keyboard: `Ctrl + C`

### Paste
Inserts clipboard content at cursor position.

**How to use:**
- Menu: Edit → Paste
- Toolbar: Click "Paste" button
- Keyboard: `Ctrl + V`

### Select All
Selects all text in the current document.

**How to use:**
- Menu: Edit → Select All
- Keyboard: `Ctrl + A`

---

## Search and Navigation

### Find
Opens the find dialog for searching text.

**How to use:**
- Menu: Edit → Find...
- Toolbar: Click "Find" button
- Keyboard: `Ctrl + F`

**Features:**
- Case-sensitive search option
- Find Next / Find Previous buttons
- Wrap-around search (restarts from beginning/end)
- Status indicator (Found / Not found)

**Behavior:**
- Non-modal dialog (can edit while open)
- Pre-populates with selected text
- Highlights found text in document
- Search wraps around when reaching end/beginning

---

## View Options

### Zoom In
Increases the text size.

**How to use:**
- Menu: View → Zoom In
- Toolbar: Click "Zoom In" button
- Keyboard: `Ctrl + Plus` or `Ctrl + Equals`

**Behavior:**
- Increases font size by 10%
- Maximum zoom: 300%
- Applies only to current tab

### Zoom Out
Decreases the text size.

**How to use:**
- Menu: View → Zoom Out
- Toolbar: Click "Zoom Out" button
- Keyboard: `Ctrl + Minus`

**Behavior:**
- Decreases font size by 10%
- Minimum zoom: 50%
- Applies only to current tab

### Reset Zoom
Returns zoom to default (100%).

**How to use:**
- Menu: View → Reset Zoom
- Keyboard: `Ctrl + 0`

### Night Mode
Toggles between light and dark themes.

**How to use:**
- Menu: View → Night Mode
- Toolbar: Toggle "Night Mode" button

**Behavior:**
- Applies immediately to entire application
- Persists for session (not saved to disk yet)
- Affects all UI elements including dialogs

**Light Theme:**
- White background
- Dark text
- Blue accent color
- Optimized for daytime use

**Dark Theme:**
- Dark blue-gray background
- Light text
- Cyan accent color
- Optimized for low-light environments

---

## User Interface

### Tab Interface

**Features:**
- Multiple documents in tabs
- Close button on each tab
- Tab title shows filename
- Asterisk (*) indicates unsaved changes
- Click to switch between documents

### Line Numbers
- Displayed on left side of editor
- Synchronized with text
- Different background color for distinction

### Status Bar

Located at bottom of window, displays:

1. **Status** (left side)
   - "Ready" - Document is saved
   - "Modified" - Document has unsaved changes (shown in yellow)

2. **Position** (right side)
   - Current line number
   - Current column number

3. **Statistics** (right side)
   - Total number of lines
   - Total number of characters

4. **Zoom Level** (right side)
   - Current zoom percentage

5. **Theme** (right side)
   - Current theme name (Light/Dark)

### Keyboard Navigation

| Key | Action |
|-----|--------|
| `Arrow Keys` | Move cursor |
| `Home` | Move to start of line |
| `End` | Move to end of line |
| `Ctrl + Home` | Move to start of document |
| `Ctrl + End` | Move to end of document |
| `Page Up` | Scroll up one page |
| `Page Down` | Scroll down one page |
| `Ctrl + Tab` | Switch to next tab |

### Mouse Operations

- **Click** - Position cursor
- **Double-click** - Select word
- **Triple-click** - Select line
- **Click + Drag** - Select text
- **Scroll** - Scroll document
- `Ctrl + Scroll` - Zoom in/out

---

## Future Features

### Planned for Version 1.1
- **Find and Replace** - Find text and replace with different text
- **Go to Line** - Jump to specific line number
- **Recent Files** - Quick access to recently opened files
- **Print** - Print document
- **Word Wrap Toggle** - Enable/disable word wrapping

### Planned for Version 1.2
- **Enhanced Syntax Highlighting** - Support for more languages
- **Code Folding** - Collapse/expand code sections
- **Auto-indentation** - Automatic indentation for code
- **Bracket Matching** - Highlight matching brackets
- **Multiple Cursors** - Edit multiple locations simultaneously

### Planned for Version 2.0
- **Plugin System** - Extend functionality with plugins
- **Split View** - View multiple documents side-by-side
- **Minimap** - Overview of entire document
- **Settings Dialog** - Configure preferences
- **Custom Themes** - Create and import custom themes
