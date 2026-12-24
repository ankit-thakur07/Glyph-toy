# Contributing to Glyph Toy — Wattage Indicator

Thank you for your interest in contributing to **Glyph Toy — Wattage Indicator**! We welcome contributions, bug reports, feature requests, and improvements.

---

## How to Contribute

### 1. Reporting Bugs
Before creating a bug report, please check existing issues to see if the problem has already been reported.

When opening a bug report, please include:
- **Device model** (e.g., Nothing Phone (4a) Pro, Phone (3)).
- **Nothing OS version** and Android API level.
- **Steps to reproduce** the issue.
- **Expected vs. actual behavior**.
- Logcat logs if applicable.

### 2. Requesting Features
We welcome feature ideas! When proposing a new feature:
- Clearly describe the use case and why it would be beneficial.
- Keep in mind the physical constraints of the Glyph Matrix (e.g., 13x13 or 25x25 LED grid resolution).

### 3. Submitting Pull Requests (PRs)
1. **Fork the repository** and clone your fork locally.
2. **Create a branch** for your feature or bugfix:
   ```bash
   git checkout -b feature/amazing-feature
   ```
3. **Make your changes** following the project's code conventions.
4. **Test your changes**:
   - Run `./gradlew assembleDebug` to verify the build.
   - Run `./gradlew testDebugUnitTest` to run all unit tests.
5. **Commit your changes**:
   ```bash
   git commit -m "feat: add support for XYZ"
   ```
6. **Push to your fork** and submit a Pull Request back to the main repository.

---

## Code Style & Conventions

- Use **idiomatic Kotlin** following the standard Kotlin Style Guide.
- Ensure all public functions and complex logic are well-documented.
- Keep changes focused and atomic.

---

## Licensing & Copyright

By contributing to this repository, you agree that your contributions will be licensed under the project's [MIT License](LICENSE).
