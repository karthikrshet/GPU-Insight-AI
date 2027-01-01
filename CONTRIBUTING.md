# Contributing to GPU Insight AI

Thank you for your interest in contributing!

## Getting Started
1. Fork the repository
2. Create a feature branch: `git checkout -b feat/your-feature`
3. Commit using Conventional Commits: `feat:`, `fix:`, `docs:`, `perf:`, `test:`
4. Push and open a Pull Request

## Commit Message Format
```
<type>(<scope>): <short description>
```
Types: feat, fix, docs, perf, refactor, test, chore

## Code Style
- Follow Kotlin coding conventions
- Run `./gradlew testDebugUnitTest lintDebug` before pushing
- Write unit tests for all use cases and ViewModels
- Aim for >80% coverage on domain layer
