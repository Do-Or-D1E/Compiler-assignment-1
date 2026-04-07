# CS4031 Compiler Construction - Assignment 01
## Lexical Analyzer (Scanner) Implementation

---

## 1. Language Name & Extension

**Language Name:** CustomLang  
**File Extension:** `.lang`

This is a custom programming language designed for educational purposes in compiler construction.

---

## 2. Keywords

The language supports the following **13 keywords** (case-sensitive):

| Keyword | Description |
|---------|-------------|
| `start` | Marks the beginning of a program |
| `finish` | Marks the end of a program |
| `declare` | Variable declaration |
| `if` | Conditional statement |
| `else` | Alternative branch for conditional |
| `loop` | Loop construct |
| `condition` | Condition evaluation block |
| `input` | Read input from user |
| `output` | Display output to user |
| `function` | Function definition |
| `return` | Return from function |
| `break` | Exit from loop |
| `continue` | Skip to next loop iteration |

---

## 3. Identifier Rules

**Regex:** `[A-Z][a-z0-9_]{0,30}`

**Rules:**
- Must start with an **uppercase letter** (A-Z)
- Followed by lowercase letters (a-z), digits (0-9), or underscores (_)
- Maximum length: **31 characters**

**Valid Examples:**
- `Count`
- `Variable_name`
- `X`
- `Total_sum_2024`

**Invalid Examples:**
- `count` (starts with lowercase)
- `Variable` (contains uppercase after first character)
- `2Count` (starts with digit)
- `myVariable` (starts with lowercase)

---

## 4. Literal Formats

### 4.1 Integer Literals
**Regex:** `[+-]?[0-9]+`

**Examples:**
- `42`
- `+100`
- `-567`
- `0`

### 4.2 Floating-Point Literals
**Regex:** `[+-]?[0-9]+\.[0-9]{1,6}([eE][+-]?[0-9]+)?`

**Rules:**
- Optional sign (+/-)
- Decimal point required
- 1-6 digits after decimal point
- Optional exponent notation (e or E)

**Examples:**
- `3.14`
- `+2.5`
- `-0.123456`
- `1.5e10`
- `2.0E-3`

**Invalid:**
- `3.` (no digits after decimal)
- `.14` (no digits before decimal)
- `1.2345678` (more than 6 decimal places)

### 4.3 String Literals
**Regex:** `"([^"\\\n]|\\.)*"`

**Supported Escape Sequences:**
- `\"` - Double quote
- `\\` - Backslash
- `\n` - Newline
- `\t` - Tab
- `\r` - Carriage return

**Examples:**
- `"Hello World"`
- `"Line 1\nLine 2"`
- `"Path: C:\\Users\\Documents"`
- `"He said \"Hello\""`

### 4.4 Character Literals
**Regex:** `'([^'\\\n]|\\.)'`

**Examples:**
- `'A'`
- `'9'`
- `'\''` (escaped single quote)
- `'\n'` (newline character)
- `'\\'` (backslash character)

### 4.5 Boolean Literals
**Values:** `true`, `false` (case-sensitive)

---

## 5. Operators

### 5.1 Arithmetic Operators
| Operator | Description | Precedence |
|----------|-------------|------------|
| `**` | Exponentiation | 1 (Highest) |
| `*` | Multiplication | 2 |
| `/` | Division | 2 |
| `%` | Modulus | 2 |
| `+` | Addition | 3 |
| `-` | Subtraction | 3 |

### 5.2 Relational Operators
| Operator | Description | Precedence |
|----------|-------------|------------|
| `<` | Less than | 4 |
| `<=` | Less than or equal | 4 |
| `>` | Greater than | 4 |
| `>=` | Greater than or equal | 4 |
| `==` | Equal to | 5 |
| `!=` | Not equal to | 5 |

### 5.3 Logical Operators
| Operator | Description | Precedence |
|----------|-------------|------------|
| `!` | Logical NOT | 6 |
| `&&` | Logical AND | 7 |
| `||` | Logical OR | 8 |

### 5.4 Assignment Operators
| Operator | Description | Precedence |
|----------|-------------|------------|
| `=` | Assignment | 9 (Lowest) |
| `+=` | Add and assign | 9 |
| `-=` | Subtract and assign | 9 |
| `*=` | Multiply and assign | 9 |
| `/=` | Divide and assign | 9 |

### 5.5 Increment/Decrement Operators
| Operator | Description |
|----------|-------------|
| `++` | Increment |
| `--` | Decrement |

---

## 6. Punctuators

The language supports the following punctuators:

| Symbol | Usage |
|--------|-------|
| `(` `)` | Parentheses (grouping, function calls) |
| `{` `}` | Braces (code blocks) |
| `[` `]` | Brackets (array indexing) |
| `,` | Comma (parameter separation) |
| `;` | Semicolon (statement terminator) |
| `:` | Colon (function return type) |

---

## 7. Comment Syntax

### 7.1 Single-Line Comments
**Syntax:** `## comment text`

**Example:**
```
## This is a single-line comment
declare Count = 10; ## Comment after code
```

### 7.2 Multi-Line Comments
**Syntax:** `#| comment text |#`

**Example:**
```
#| This is a multi-line comment
   that spans multiple lines
   and can contain any text |#
```

---

## 8. Sample Programs

### Sample Program 1: Basic Arithmetic
```
## Calculate sum and average
start
    declare Num1 = 10;
    declare Num2 = 20;
    declare Sum = Num1 + Num2;
    declare Average = Sum / 2.0;
    
    output "Sum: ";
    output Sum;
    output "Average: ";
    output Average;
finish
```

### Sample Program 2: Conditional Logic
```
## Check if number is positive, negative, or zero
start
    declare Number = -5;
    
    if (Number > 0) {
        output "Positive";
    } else {
        if (Number < 0) {
            output "Negative";
        } else {
            output "Zero";
        }
    }
finish
```

### Sample Program 3: Loop with Function
```
## Calculate factorial using loop
start
    declare N = 5;
    declare Factorial = 1;
    declare Counter = 1;
    
    loop (Counter <= N) {
        Factorial *= Counter;
        Counter++;
    }
    
    output "Factorial: ";
    output Factorial;
finish
```

---

## 9. Execution Instructions

### 9.1 Prerequisites
- Java Development Kit (JDK) 8 or higher
- JFlex 1.9.1 (included as `jflex-full-1.9.1.jar`)
- Java-Cup Runtime (included as `java-cup-runtime.jar`)

### 9.2 Project Structure
```
Assignment1/
├── TokenType.java
├── Token.java
├── SymbolTable.java
├── ManualScanner.java
├── Scanner.flex
├── JFlexRunner.java
├── CompareScanners.java
├── jflex-full-1.9.1.jar
├── java-cup-runtime.jar
├── bin/                    (compiled classes)
├── tests/
│   ├── test1.lang
│   ├── test2.lang
│   ├── test3.lang
│   ├── test4.lang
│   ├── test5.lang
│   └── TestResults.txt
└── README.md
```

### 9.3 Compilation Steps

#### Step 1: Compile Manual Scanner
```bash
javac -d bin TokenType.java Token.java SymbolTable.java ManualScanner.java
```

#### Step 2: Generate JFlex Scanner
```bash
java -cp "jflex-full-1.9.1.jar;java-cup-runtime.jar" jflex.Main Scanner.flex
```

#### Step 3: Compile JFlex Scanner
```bash
javac -d bin TokenType.java Token.java Scanner.java JFlexRunner.java
```

#### Step 4: (Optional) Compile Comparison Tool
```bash
javac -d bin CompareScanners.java
```

### 9.4 Running the Scanners

#### Run Manual Scanner
```bash
java -cp bin ManualScanner tests/test1.lang
```

#### Run JFlex Scanner
```bash
java -cp bin JFlexRunner tests/test1.lang
```

#### Run Comparison Tool (if implemented)
```bash
java -cp bin CompareScanners tests/test1.lang
```

### 9.5 Testing All Test Files
```bash
java -cp bin ManualScanner tests/test1.lang
java -cp bin ManualScanner tests/test2.lang
java -cp bin ManualScanner tests/test3.lang
java -cp bin ManualScanner tests/test4.lang
java -cp bin ManualScanner tests/test5.lang
```

---

## 10. Test Files Description

| File | Purpose | Content |
|------|---------|---------|
| `test1.lang` | All valid tokens | Includes at least one example of every token type |
| `test2.lang` | Complex expressions | Tests operator precedence and complex formulas |
| `test3.lang` | String/char escapes | Tests escape sequences in strings and characters |
| `test4.lang` | Lexical errors | Contains intentional errors for error handling |
| `test5.lang` | Comments | Tests single-line and multi-line comment handling |
| `TestResults.txt` | Output log | Contains actual scanner output for all tests |

---

## 11. Features Implemented

### Part 1: Manual Scanner (ManualScanner.java)
- ✅ Hand-coded DFA simulation
- ✅ All token types from Section 3
- ✅ Symbol table with identifier tracking
- ✅ Statistics reporting (token counts, lines processed, comments removed)
- ✅ Line and column tracking
- ✅ Comment removal (single-line and multi-line)
- ✅ Error detection and reporting

### Part 2: JFlex Scanner (Scanner.flex)
- ✅ Complete JFlex specification
- ✅ All token patterns defined
- ✅ Identical output to Manual Scanner
- ✅ Proper priority ordering
- ✅ Error handling

### Part 3: Testing & Documentation
- ✅ 5 comprehensive test files
- ✅ TestResults.txt with all outputs
- ✅ Complete README.md
- ✅ Comparison verification

---

## 12. Team Members

**[Your Name]** - [Roll Number]  
**[Partner Name]** - [Roll Number]

---

## 13. Notes

- The scanner correctly handles all token types defined in Section 3 of the assignment
- Both Manual and JFlex scanners produce identical output
- Error handling is implemented for invalid tokens
- Symbol table tracks identifier usage and frequency
- Line and column numbers are accurately tracked for all tokens
- Comments are properly removed and counted

---

## 14. References

- JFlex Documentation: https://jflex.de/
- Assignment Specification: CS4031 Assignment 01
- Java Documentation: https://docs.oracle.com/javase/8/docs/
