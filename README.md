# Scientific Calculator

A small Java-based scientific calculator application. This repository contains a console and/or GUI calculator implemented in Java with simple arithmetic and scientific functions.

## Project structure

```text
Scientific-Calculator/
├── .gitattributes
├── .gitignore
├── LICENSE
├── README.md
├── src/
│   ├── Calculator.java
│   ├── CalculatorUI.java
│   └── Main.java
├── assets/
│   └── screenshot.png
```

## Features

- Basic arithmetic: addition, subtraction, multiplication, division
- Scientific operations: sin, cos, tan, exponent, log (depending on implementation in `Calculator.java`)
- Simple GUI front-end (`CalculatorUI.java`) and a `Main` entry point
- A tokenizing + shunting-yard evaluation engine (supports + - * / % ^, parentheses, functions like sin, cos, tan, sqrt, log, ln, abs, exp, constants pi and e)
- A responsive Swing UI with keyboard support and a simple history panel

## Screenshot

![Project screenshot](assets/screenshot.png)

## Prerequisites

- Java JDK 8 or newer installed and available on PATH
- PowerShell (Windows) or bash on other platforms

## Build and run (PowerShell)

Open PowerShell in the project root and run:

```powershell
javac -d out src\*.java
java -cp out Main
```

Notes:
- The `javac` command compiles all `.java` files in `src/` into the `out/` directory.
- The `java` command runs the `Main` class. If your `Main` is in a package, use the fully-qualified name.

## Running from an IDE

- Import the project into IntelliJ IDEA, Eclipse, or VS Code as a Java project.
- Set the project SDK to a compatible Java version.

## Tests

This project currently has no automated tests. Contributions adding unit tests (for example using JUnit) are welcome.

## Contributing

Contributions are welcome. Please fork the repository, make changes on a branch, and open a pull request describing your changes.

## License

This project is licensed under the [MIT License](LICENSE).
