# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Spring Boot 3.5.11 demonstration project using Kotlin and Java Message Service (JMS) with Apache ActiveMQ. The project demonstrates how to build a RESTful application that uses messaging queues for asynchronous communication.

## Technology Stack

- **Spring Boot**: 3.5.11
- **Java**: 17 (toolchain)
- **Kotlin**: 1.9.25
- **JMS Provider**: Apache ActiveMQ (via `spring-boot-starter-activemq`)
- **Build Tool**: Gradle (Kotlin DSL)

## Development Commands

### Build and Run

```bash
# Build the project
./gradlew build

# Run the application
./gradlew bootRun

# Run the application with specific JVM arguments
./gradlew bootRun --args='--spring.profiles.active=dev'
```

### Testing

```bash
# Run all tests
./gradlew test

# Run a specific test class
./gradlew test --tests SpringKotlinMqDemoApplicationTests

# Run tests with verbose output
./gradlew test --info
```

### Clean and Build

```bash
# Clean build artifacts
./gradlew clean

# Clean and build
./gradlew clean build

# Clean and build with no daemon
./gradlew clean build --no-daemon
```

## Architecture

This project follows the Spring Boot auto-configuration pattern with minimal manual setup. The project structure is organized as:

- **Main Application**: `src/main/kotlin/de/antrophos/demo/spring/mq_demo/SpringKotlinMqDemoApplication.kt`
- **Resources**: Configuration files in `src/main/resources/`
- **Tests**: Unit tests in `src/test/kotlin/de/antrophos/demo/spring/mq_demo/`

The project uses Kotlin features including:

- Extension functions
- DSL (Domain Specific Language) for configuration
- Coroutines (when added for async operations)

## Key Dependencies

- `spring-boot-starter-activemq`: JMS support with embedded ActiveMQ
- `spring-boot-starter-web`: REST API endpoints
- `jackson-module-kotlin`: JSON serialization for Kotlin
- `kotlin-reflect`: Kotlin reflection support

## Code Style

- Kotlin code uses strict JSR-305 annotations (`-Xjsr305=strict`)
- Project uses the `kotlin("plugin.spring")` compiler plugin for Spring integration
- Package naming uses underscores: `de.antrophos.demo.spring.mq_demo` (note the change from hyphens to underscores)

## Workflow Preferences

- **Prefer internal Claude Code tools**: When reading, writing, or modifying files, prefer the internal tools (Read, Write, Edit, Glob, Grep) over shell commands like `cat`, `sed`, `grep`, or `find` whenever possible
- This ensures better error handling, preserves file metadata, and provides more consistent behavior across different environments

- **Shell Preference**: On Windows 11, prefer PowerShell (`pwsh`) over bash for shell commands
  - Use `pwsh` instead of `bash` for terminal operations
  - PowerShell provides better Windows integration and is more suitable for Windows environments
  - This is the default behavior when working in this project on Windows

- **Prefer PowerShell (pwsh) over bash on Windows**: When using shell commands, prefer PowerShell syntax and syntax (`pwsh`) over bash, as this project runs on Windows 11
- Use Unix-style paths in shell commands (forward slashes `/dev/null` not `NUL`) even when using PowerShell
