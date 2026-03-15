# Contributing to MyText Editor

Thank you for your interest in contributing to MyText Editor! This document provides guidelines and instructions for contributing.

## Code of Conduct

- Be respectful and constructive
- Focus on what is best for the community
- Show empathy towards others

## How to Contribute

### Reporting Bugs

Before creating a bug report, please:
1. Check if the bug has already been reported
2. Try to reproduce the issue with the latest version

When reporting bugs, include:
- **Title**: Clear and descriptive
- **Description**: What happened vs. what you expected
- **Steps to Reproduce**: Detailed steps to reproduce the issue
- **Environment**: Java version, OS, MyText Editor version
- **Screenshots**: If applicable

### Suggesting Features

Feature suggestions are welcome! Please provide:
- Clear description of the feature
- Use cases and benefits
- Possible implementation approach (optional)

### Pull Requests

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Make your changes
4. Commit with clear messages (`git commit -m 'Add amazing feature'`)
5. Push to your fork (`git push origin feature/amazing-feature`)
6. Open a Pull Request

## Development Setup

### Prerequisites
- JDK 17 or higher
- Maven 3.6 or higher
- Git

### Building
```bash
# Clone the repository
git clone https://github.com/yourusername/mytext-editor.git
cd mytext-editor

# Compile
mvn clean compile

# Run
mvn javafx:run

# Build JAR
mvn clean package
```

## Code Style

### Java Code Style
- Follow standard Java conventions
- Use meaningful variable and method names
- Add Javadoc comments for public APIs
- Keep methods focused and small
- Maximum line length: 120 characters

### Example:
```java
/**
 * Opens a file in a new tab.
 *
 * @param file the file to open
 * @return true if file was opened successfully
 */
public boolean openFile(File file) {
    if (file == null || !file.exists()) {
        return false;
    }
    // Implementation
    return true;
}
```

### CSS Style
- Use consistent indentation (4 spaces)
- Group related properties
- Add comments for complex selectors
- Use CSS variables for repeated values

## Testing

- Test on multiple platforms if possible
- Verify both light and dark themes
- Test with various file sizes
- Check keyboard shortcuts work correctly

## Documentation

- Update README.md if adding user-facing features
- Update docs/ARCHITECTURE.md if changing architecture
- Update docs/FEATURES.md if adding features
- Add inline comments for complex logic

## Commit Messages

Use clear, descriptive commit messages:

```
Short (50 chars or less) summary

More detailed explanatory text, if necessary. Wrap it to about 72
characters. The blank line separating the summary from the body is
critical.

- Bullet points are okay
- Use imperative mood ("Add feature" not "Added feature")
```

## Questions?

Feel free to open an issue for questions or join discussions.

Thank you for contributing!
