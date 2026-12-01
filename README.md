# CodeCrafters Shell Challenge - Java Implementation

[![CI](https://github.com/code-gamerr/build-your-own-shell/workflows/CI/badge.svg)](https://github.com/code-gamerr/build-your-own-shell/actions)
[![CodeQL](https://github.com/code-gamerr/build-your-own-shell/workflows/CodeQL%20Security%20Analysis/badge.svg)](https://github.com/code-gamerr/build-your-own-shell/actions)

A fully-featured POSIX-compliant shell implementation in Java, built as part of the [CodeCrafters "Build Your Own Shell" Challenge](https://app.codecrafters.io/courses/shell/overview).

## Overview

This project implements a functional Unix shell that can interpret shell commands, run external programs, handle built-in commands, and support advanced features like pipelines and I/O redirection.

## Completed Stages

This implementation includes all major shell features:

### ✅ Built-in Commands
- **echo** - Display text to stdout
- **exit** - Exit the shell with optional exit code
- **type** - Identify if a command is a builtin or external program
- **pwd** - Print the current working directory
- **cd** - Change directory (supports `~` for home directory)
- **jobs** - List background jobs

### ✅ External Program Execution
- Execute any program found in `$PATH`
- Proper error handling for non-existent commands
- Support for command arguments

### ✅ Quote Handling
- **Single quotes (`'`)** - Preserve literal strings
- **Double quotes (`"`)** - Allow variable substitution and escape sequences
- **Backslash escaping (`\`)** - Escape special characters

### ✅ I/O Redirection
- **`>` and `1>`** - Redirect stdout to file (overwrite)
- **`>>`** - Append stdout to file
- **`2>`** - Redirect stderr to file
- **`2>>`** - Append stderr to file

### ✅ Pipelines
- Multi-stage pipelines (`cmd1 | cmd2 | cmd3`)
- Pipeline with built-in commands
- Proper stream handling and process management

### ✅ Background Jobs
- Run commands in background with `&`
- Job control with `jobs` command
- Automatic job reaping

## Technology Stack

- **Language**: Java 21
- **Build Tool**: Maven 3
- **Testing**: JUnit 5
- **CI/CD**: GitHub Actions
- **Security**: CodeQL, Gitleaks

## Requirements

- Java 21 or higher
- Maven 3.6 or higher

## How to Run

### 1. Build the Project

```bash
mvn clean package
```

This compiles the code and creates an executable JAR at `target/codecrafters-shell.jar`.

### 2. Run the Shell

Using the provided script:

```bash
./your_program.sh
```

Or directly with Java:

```bash
java -jar target/codecrafters-shell.jar
```

Or from source:

```bash
java -cp target/classes Main
```

### 3. Run Tests

```bash
mvn test
```

## Example Usage

```bash
$ echo Hello, World!
Hello, World!

$ pwd
/home/user/projects

$ cd ~
$ pwd
/home/user

$ type echo
echo is a shell builtin

$ type ls
ls is /usr/bin/ls

$ echo "Line 1" > output.txt
$ echo "Line 2" >> output.txt
$ cat output.txt
Line 1
Line 2

$ echo hello | cat | grep hello
hello

$ ls -la | grep .java | wc -l
5

$ exit 0
```

## Project Structure

```
.
├── src/
│   ├── main/
│   │   └── java/
│   │       └── Main.java          # Shell implementation
│   └── test/
│       └── java/
│           └── ShellTest.java     # JUnit 5 tests
├── .github/
│   └── workflows/
│       ├── ci.yml                 # Build and test workflow
│       ├── codeql.yml             # CodeQL security analysis
│       └── gitleaks.yml           # Secret scanning
├── .gitleaks.toml                 # Gitleaks configuration
├── pom.xml                        # Maven configuration
└── README.md                      # This file
```

## Implementation Details

### Command Parsing

The shell uses a sophisticated tokenizer that:
- Respects quote boundaries (single and double)
- Handles escape sequences properly
- Splits on whitespace outside quotes
- Preserves special characters when escaped

### Pipeline Implementation

Pipelines are implemented by:
1. Splitting the command line on unquoted pipe characters
2. Creating a process chain where stdout of each process feeds into stdin of the next
3. Using threaded feeders to prevent deadlocks
4. Properly handling built-in commands in pipelines using piped streams

### Process Management

- External commands are executed using `ProcessBuilder`
- Background jobs are tracked in a job table
- Zombie processes are reaped automatically
- Proper cleanup on shell exit

## Testing

The project includes comprehensive JUnit 5 tests covering:
- All built-in commands
- External program execution
- Quote handling (single, double, escaped)
- All redirection operators
- Simple and multi-stage pipelines
- Error handling
- Exit codes

Run tests with:

```bash
mvn test
```

## Security

This project uses multiple security scanning tools:

- **CodeQL**: Static analysis for Java code quality and security vulnerabilities
- **Gitleaks**: Scans for accidentally committed secrets and credentials
- **OWASP Dependency Check**: Monitors for vulnerable dependencies (future enhancement)

## CI/CD

GitHub Actions workflows automatically:
- Build and test on every push and PR
- Run security scans
- Verify code quality
- Check for secrets in commits

## Contributing

This is a learning project for the CodeCrafters challenge. Feel free to:
- Report issues
- Suggest improvements
- Submit pull requests

## License

This project is part of the CodeCrafters challenge and is provided for educational purposes.

## Acknowledgments

- [CodeCrafters](https://codecrafters.io) for the excellent challenge
- The Java community for comprehensive documentation

## Author

Built by [Arnav Singh](https://github.com/code-gamerr) as part of the CodeCrafters Shell Challenge.
