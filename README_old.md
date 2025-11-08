# SysML v2 Validator

A lightweight SysML v2 syntax and semantic validator with comprehensive error reporting.

## Project Overview

This project implements a Minimal Viable Product (MVP) for SysML v2 validation that can detect:
- Syntax errors
- Lexical errors
- Semantic errors
- Identifier reference errors (including spelling mistakes)
- Type mismatches
- Constraint violations

## Technical Architecture

The validator uses a hybrid approach combining:
- **MontiCore SysML v2 Parser**: For robust parsing and symbol table management
- **Pilot Implementation**: For comprehensive semantic validation
- **Custom Error Detection**: For spelling mistake detection using Levenshtein distance

## Features

- ✅ Syntax validation with precise line/column numbers
- ✅ Symbol table management for identifier resolution
- ✅ Spelling error detection for undefined references
- ✅ Type checking and constraint validation
- ✅ Command-line interface
- ✅ Detailed error reporting

## Build and Run

### Prerequisites
- Java 17 or higher
- Maven 3.6.0 or higher

### Build
```bash
mvn clean compile
```

### Run
```bash
java -cp target/classes com.sysmlvalidator.SysMLValidatorCLI <input-file.sysml>
```

### Package
```bash
mvn clean package
java -jar target/sysml-v2-validator-1.0.0.jar <input-file.sysml>
```

## Usage Examples

### Validate a SysML v2 file
```bash
java -jar target/sysml-v2-validator-1.0.0.jar examples/sample.sysml
```

### Output format
```
✓ Parsing successful
✓ Symbol table created
✓ Validation complete

Errors found:
[ERROR] Line 15: Undefined reference 'Devcie' (did you mean 'Device'?)
[WARNING] Line 8: Unused import 'MathFunctions'
```

## Project Structure

```
sysml-v2-validator/
├── src/
│   ├── main/
│   │   ├── java/com/sysmlvalidator/
│   │   │   ├── SysMLValidator.java          # Main validator class
│   │   │   ├── SysMLValidatorCLI.java       # Command-line interface
│   │   │   ├── error/
│   │   │   │   ├── ValidationError.java     # Error representation
│   │   │   │   └── ErrorReporter.java       # Error formatting
│   │   │   ├── parser/
│   │   │   │   └── MontiCoreParser.java     # MontiCore integration
│   │   │   └── util/
│   │   │       └── SpellChecker.java        # Spelling error detection
│   │   └── resources/
│   └── test/
├── pom.xml
└── README.md
```

## Implementation Status

- [x] Step 1: Maven project structure and dependencies
- [ ] Step 2: Basic Java package structure and main validator class
- [ ] Step 3: MontiCore parser integration with symbol table management
- [ ] Step 4: Error detection and reporting with line/column numbers
- [ ] Step 5: Spelling error detection using Levenshtein distance
- [ ] Step 6: Command-line interface and testing

## Dependencies

- MontiCore Language Workbench v7.9.0
- SLF4J for logging
- PicoCLI for command-line interface
- JUnit 5 for testing

## License

This project is developed for educational and research purposes.