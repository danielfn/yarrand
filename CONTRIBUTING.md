# Contributing to Yarrand

Thank you for considering contributing to Yarrand! This document provides guidelines and instructions for contributing.

## Code of Conduct

Be respectful and considerate. We aim to maintain a welcoming and inclusive community.

## How to Contribute

### Reporting Bugs

1. Check if the bug has already been reported in [Issues](https://github.com/danielfn/yarrand/issues)
2. If not, create a new issue with:
   - Clear title and description
   - Steps to reproduce
   - Expected vs actual behavior
   - Android version and device info
   - Yarr server version if relevant

### Suggesting Enhancements

1. Check if the enhancement has been suggested
2. Open a new issue with:
   - Clear description of the feature
   - Use cases and benefits
   - Mockups or examples if applicable

### Pull Requests

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Make your changes following the guidelines below
4. Commit with clear messages (`git commit -m 'Add amazing feature'`)
5. Push to your fork (`git push origin feature/amazing-feature`)
6. Open a Pull Request

## Development Guidelines

### Prerequisites

- JDK 17 or higher
- Android SDK with API 34
- Android Studio (recommended) or command-line tools
- Mise for tool management (optional)

### Setup

```bash
# Clone the repository
git clone https://github.com/danielfn/yarrand.git
cd yarrand

# Install tools with mise (optional)
mise install

# Build the project
./gradlew build

# Run tests
./gradlew test

# Install on device
./gradlew installDebug
```

### Code Style

#### Language and Comments

- **Code**: Always in English
- **Comments**: In English
- **User-facing text**: Use string resources

#### Kotlin Style

- Follow [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use `camelCase` for variables and functions
- Use `PascalCase` for classes
- Use meaningful variable names
- Add comments for non-obvious logic

#### Formatting

- Use 4 spaces for indentation
- Max line length: 120 characters
- Use trailing commas in multi-line declarations

### Project Structure

```text
app/src/main/
├── java/com/danielfn/yarrand/
│   ├── MainActivity.kt
│   ├── SettingsActivity.kt
│   └── YarrandPreferences.kt
├── res/
│   ├── layout/
│   ├── values/
│   └── menu/
└── AndroidManifest.xml
```

### Testing

#### Unit Tests

- Write tests for business logic
- Test file: `app/src/test/java/com/danielfn/yarrand/`
- Run: `./gradlew test`

#### Instrumented Tests

- Test Android components
- Test file: `app/src/androidTest/java/com/danielfn/yarrand/`
- Run: `./gradlew connectedAndroidTest`

### Before Submitting

1. **Format code**: Ensure code is properly formatted
2. **Run tests**: All tests must pass
3. **Update documentation**: Update README or docs if needed
4. **Test manually**: Test on a real device or emulator
5. **Commit messages**: Use clear, descriptive commit messages

### Commit Message Format

Use [Conventional Commits](https://www.conventionalcommits.org/):

```text
<type>(<scope>): <description>

[optional body]

[optional footer]
```

Types:

- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting)
- `refactor`: Code refactoring
- `test`: Adding or updating tests
- `chore`: Maintenance tasks

Examples:

```text
feat(settings): add connection timeout configuration

fix(webview): handle SSL certificate errors gracefully

docs(readme): update installation instructions
```

## Testing Your Changes

### Manual Testing Checklist

- [ ] App launches successfully
- [ ] Settings can be opened and saved
- [ ] Server URL validation works
- [ ] WebView loads Yarr correctly
- [ ] Back button navigates within Yarr
- [ ] Pull-to-refresh works
- [ ] Dark mode toggle works (if applicable)
- [ ] App survives rotation
- [ ] Session persists after closing app

### Test Scenarios

1. **First Launch**: App should prompt for server URL
2. **Invalid URL**: Should show error and not save
3. **Valid URL**: Should load Yarr successfully
4. **Navigation**: Back button should work within Yarr
5. **Menu Actions**: Home, refresh, settings should work
6. **Settings Change**: Changing URL should reload Yarr

## Adding New Features

### Feature Workflow

1. **Discuss**: Open an issue to discuss the feature first
2. **Branch**: Create a feature branch
3. **Implement**: Write code following guidelines
4. **Test**: Add tests and test manually
5. **Document**: Update relevant documentation
6. **Submit**: Open a pull request

### Adding Dependencies

- Keep dependencies minimal
- Use stable, well-maintained libraries
- Document why the dependency is needed
- Update `app/build.gradle.kts`

### Adding String Resources

All user-facing text must use string resources:

```xml
<!-- app/src/main/res/values/strings.xml -->
<string name="your_string_key">Your text here</string>
```

Usage in Kotlin:

```kotlin
getString(R.string.your_string_key)
```

## Documentation

### Update Documentation

When making changes, update:

- `README.md`: User-facing changes
- `docs/status.md`: Project status and roadmap
- `docs/architecture.md`: Architecture changes
- Code comments: Complex logic

### Writing Documentation

- Use clear, concise language
- Include code examples where helpful
- Keep it up to date
- Use proper Markdown formatting

## Questions?

If you have questions:

1. Check existing issues and documentation
2. Open a new issue with the `question` label
3. Be specific about what you need help with

## License

By contributing, you agree that your contributions will be licensed under the MIT License.

Thank you for contributing to Yarrand! 🎉
