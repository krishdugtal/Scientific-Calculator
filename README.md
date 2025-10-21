# Scientific Calculator
This is a pure-Java scientific calculator implemented with Swing. It includes:

- A tokenizing + shunting-yard evaluation engine (supports + - * / % ^, parentheses, functions like sin, cos, tan, sqrt, log, ln, abs, exp, constants pi and e).
- A responsive Swing UI with keyboard support and a simple history panel.

Build & run (Windows PowerShell):

```powershell
cd 'C:\Users\rishi\OneDrive\Documents\GitHub\Scientific-Calculator'
javac -d out src/*.java
java -cp out Main
```

Notes:
- The UI is intentionally lightweight and uses only standard Java (no external libs).
- If you want JavaFX instead of Swing, or additional functions/operators, tell me which ones and I can add them.
