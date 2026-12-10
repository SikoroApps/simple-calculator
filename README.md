# Simple Calculator

A native Android calculator built with Kotlin and Jetpack Compose. It works entirely offline and needs no account, backend, network permission, ads, analytics, or paid service.

## Features
- Addition, subtraction, multiplication and division with normal operator precedence
- Decimal numbers, percentages, sign toggle, clear and backspace
- Chained calculations and parentheses
- Division-by-zero and malformed-expression handling
- Light/dark system theme
- Automated unit tests for the calculation engine

## Build
Open this project in Android Studio, or run the GitHub Actions workflow. The workflow builds a debug APK and runs unit tests on every push and pull request to `main`.

The APK is available as a workflow artifact after a successful run.

## Requirements
- Android 6.0 (API 23) or newer
- JDK 17
- Free/open-source Android and Kotlin toolchain
