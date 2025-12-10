# Contributing to FinancIA Mobile

Thanks for your interest in contributing!

## Branching model
- `main`: stable, deployable branch
- feature branches: `feature/short-name`
- bugfix branches: `fix/short-name`

## Commit messages
Use Conventional Commits:
- `feat: add login screen`
- `fix: crash on startup`
- `chore: update dependencies`

## Code style
- Kotlin style guide
- Use KDoc on public classes and functions
- Prefer immutable data classes and sealed classes for state

## Running checks locally
```bash
./gradlew clean lint test assembleDebug
```

## Pull requests
- Link related issues
- Include screenshots for UI changes
- Add tests for new logic where possible
