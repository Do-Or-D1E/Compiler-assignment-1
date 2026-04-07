import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class ManualScanner {
    private String source;
    private int currentPos = 0;
    private int line = 1;
    private int column = 1;
    private int totalTokens = 0;
    private int commentsRemoved = 0;
    private Map<TokenType, Integer> tokenCounts = new EnumMap<>(TokenType.class);
    private SymbolTable symbolTable = new SymbolTable();

    private static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
        "start", "finish", "loop", "condition", "declare", "output", "input",
        "function", "return", "break", "continue", "else", "if"
    ));

    public ManualScanner(String filePath) throws IOException {
        // Read all bytes
        this.source = new String(Files.readAllBytes(Paths.get(filePath)));
        // Initialize token counts
        for (TokenType t : TokenType.values()) {
            tokenCounts.put(t, 0);
        }
    }

    public List<Token> scan() {
        List<Token> tokens = new ArrayList<>();
        while (currentPos < source.length()) {
            char currentChar = peek();

            // 1. Whitespace Handling 
            if (Character.isWhitespace(currentChar)) {
                consumeWhitespace();
                continue;
            }

            // 2. Comments (Highest Priority) 
            // Check for # symbol
            if (currentChar == '#') {
                if (peekNext() == '#') {
                    // Single-line comment 
                    handleSingleLineComment();
                    continue;
                } else if (peekNext() == '|') {
                    // Multi-line comment
                    handleMultiLineComment();
                    continue;
                }
            }

            Token token = null;
            int startLine = line;
            int startCol = column;

            // 3. Identifiers & Keywords
            // Must start with Uppercase [A-Z]
            if (currentChar >= 'A' && currentChar <= 'Z') {
                token = scanIdentifier();
            }
            // 4. Boolean Literals (true/false) & Keyword check
            // Note: Our identifiers MUST start with Uppercase. 
            // Lowercase starts usually imply Keywords or Booleans in this language spec
            // unless they are invalid identifiers.
            else if (currentChar >= 'a' && currentChar <= 'z') {
                token = scanKeywordOrBoolean();
            }
            // 5. Numbers (Int & Float)
            // Priority: Float/Int > Single Operators.
            // Check digits OR (+/- followed by digit)
            else if (Character.isDigit(currentChar) || 
                    ((currentChar == '+' || currentChar == '-') && Character.isDigit(peekNext()))) {
                token = scanNumber();
            }
            // 6. String Literals 
            else if (currentChar == '"') {
                token = scanString();
            }
            // 7. Character Literals 
            else if (currentChar == '\'') {
                token = scanChar();
            }
            // 8. Operators & Punctuators
            else {
                token = scanOperatorOrPunctuator();
            }

            if (token != null) {
                tokens.add(token);
                totalTokens++;
                tokenCounts.put(token.getType(), tokenCounts.get(token.getType()) + 1);
            } else {
                // Unknown character / Error recovery
                System.err.println("Error: Unknown character '" + currentChar + "' at " + line + ":" + column);
                advance(); 
            }
        }
        
        // Final Output
        tokens.add(new Token(TokenType.EOF, "EOF", line, column));
        return tokens;
    }

    // --- Helper Methods ---

    private char peek() {
        if (currentPos >= source.length()) return '\0';
        return source.charAt(currentPos);
    }

    private char peekNext() {
        if (currentPos + 1 >= source.length()) return '\0';
        return source.charAt(currentPos + 1);
    }

    private char advance() {
        char c = source.charAt(currentPos++);
        column++;
        if (c == '\n') {
            line++;
            column = 1;
        }
        return c;
    }

    private void consumeWhitespace() {
        while (currentPos < source.length() && Character.isWhitespace(peek())) {
            advance();
        }
    }

    // --- Token Scanning Logic (DFA Simulations) ---

    private void handleSingleLineComment() {
        // pattern: ##[^\n]*
        advance(); // consume #
        advance(); // consume #
        while (currentPos < source.length() && peek() != '\n') {
            advance();
        }
        commentsRemoved++;
    }

    private void handleMultiLineComment() {
        // pattern: #| ... |# 
        advance(); // consume #
        advance(); // consume |
        while (currentPos < source.length()) {
            if (peek() == '|' && peekNext() == '#') {
                advance(); // consume |
                advance(); // consume #
                commentsRemoved++;
                return;
            }
            advance();
        }
        System.err.println("Error: Unclosed multi-line comment");
    }

    private Token scanIdentifier() {
        StringBuilder sb = new StringBuilder();
        int startCol = column;
        
        // DFA State 0: Accept Uppercase
        sb.append(advance());
        
        // DFA State 1: Accept a-z, 0-9, _ (Max 31 chars) 
        while (currentPos < source.length()) {
            char c = peek();
            if ((c >= 'a' && c <= 'z') || Character.isDigit(c) || c == '_') {
                if (sb.length() < 31) {
                    sb.append(advance());
                } else {
                    // Just consume but mark error logic if needed (Part 3)
                    advance(); 
                }
            } else {
                break;
            }
        }

        String lexeme = sb.toString();
        symbolTable.addIdentifier(lexeme, line); // 
        return new Token(TokenType.IDENTIFIER, lexeme, line, startCol);
    }

    private Token scanKeywordOrBoolean() {
        StringBuilder sb = new StringBuilder();
        int startCol = column;
        
        // Consume sequence of letters
        while (Character.isLetter(peek())) {
            sb.append(advance());
        }
        
        String lexeme = sb.toString();
        
        if (KEYWORDS.contains(lexeme)) {
            return new Token(TokenType.KEYWORD, lexeme, line, startCol);
        } else if (lexeme.equals("true") || lexeme.equals("false")) {
            return new Token(TokenType.BOOLEAN_LITERAL, lexeme, line, startCol);
        } else {
            // Error: Identifiers MUST start with Uppercase. 
            // If we are here, it started with lowercase but isn't a keyword.
            System.err.println("Error: Invalid Identifier '" + lexeme + "' (Must start with Uppercase) at " + line + ":" + startCol);
            return null; 
        }
    }

    private Token scanNumber() {
        StringBuilder sb = new StringBuilder();
        int startCol = column;
        boolean isFloat = false;

        // Optional Sign
        if (peek() == '+' || peek() == '-') {
            sb.append(advance());
        }

        // Digits
        while (Character.isDigit(peek())) {
            sb.append(advance());
        }

        // Check for Dot (Float) 
        if (peek() == '.') {
            isFloat = true;
            sb.append(advance());
            // Must have digits after dot
            while (Character.isDigit(peek())) {
                sb.append(advance());
            }
        }

        // Check for Exponent (Float)
        if (peek() == 'e' || peek() == 'E') {
            isFloat = true;
            sb.append(advance());
            if (peek() == '+' || peek() == '-') {
                sb.append(advance());
            }
            while (Character.isDigit(peek())) {
                sb.append(advance());
            }
        }

        return new Token(isFloat ? TokenType.FLOAT_LITERAL : TokenType.INTEGER_LITERAL, 
                         sb.toString(), line, startCol);
    }

    private Token scanString() {
        StringBuilder sb = new StringBuilder();
        int startCol = column;
        advance(); // consume open "
        sb.append('"');

        while (currentPos < source.length()) {
            char c = peek();
            if (c == '"') { // End of string
                sb.append(advance());
                return new Token(TokenType.STRING_LITERAL, sb.toString(), line, startCol);
            } else if (c == '\\') { // Escape
                sb.append(advance()); // consume \
                if (currentPos < source.length()) sb.append(advance()); // consume escaped char
            } else if (c == '\n') {
                // Illegal in single line string unless Part 3 bonus
                System.err.println("Error: Newline in string literal");
                advance();
            } else {
                sb.append(advance());
            }
        }
        return null; // Unterminated string
    }

    private Token scanChar() {
        StringBuilder sb = new StringBuilder();
        int startCol = column;
        advance(); // consume '
        sb.append('\'');
        
        if (peek() == '\\') {
            sb.append(advance()); // \
            sb.append(advance()); // escaped char
        } else {
            sb.append(advance()); // normal char
        }
        
        if (peek() == '\'') {
            sb.append(advance());
            return new Token(TokenType.CHAR_LITERAL, sb.toString(), line, startCol);
        }
        return null; 
    }

    private Token scanOperatorOrPunctuator() {
        char c = peek();
        int startCol = column;
        
        // Check Multi-char Operators first (Longest Match) [cite: 76]
        String twoChars = "" + c + peekNext();
        
        // 3.8 Operators list
        if (twoChars.equals("==") || twoChars.equals("!=") || 
            twoChars.equals("<=") || twoChars.equals(">=") || 
            twoChars.equals("&&") || twoChars.equals("||") || 
            twoChars.equals("++") || twoChars.equals("--") ||
            twoChars.equals("+=") || twoChars.equals("-=") ||
            twoChars.equals("*=") || twoChars.equals("/=") ||
            twoChars.equals("**")) {
            
            advance(); advance();
            return new Token(TokenType.OPERATOR, twoChars, line, startCol);
        }

        // Single Char Operators [cite: 83]
        if ("+-*/%<>=!".indexOf(c) != -1) {
            advance();
            return new Token(TokenType.OPERATOR, String.valueOf(c), line, startCol);
        }

        // Punctuators [cite: 62]
        if ("(){}[],;:".indexOf(c) != -1) {
            advance();
            return new Token(TokenType.PUNCTUATOR, String.valueOf(c), line, startCol);
        }

        return null;
    }

    // --- Statistics & Main ---
    
    public void printStatistics() {
        System.out.println("\n--- Scanner Statistics ---");
        System.out.println("Total Tokens: " + totalTokens);
        System.out.println("Lines Processed: " + line);
        System.out.println("Comments Removed: " + commentsRemoved);
        System.out.println("\n--- Token Counts ---");
        tokenCounts.forEach((k, v) -> System.out.println(k + ": " + v));
        
        symbolTable.printTable();
    }

    public static void main(String[] args) {
        // Usage example
        try {
            // Ensure you have a 'test1.lang' file or change path
            ManualScanner scanner = new ManualScanner("tests/test1.lang");
            List<Token> tokens = scanner.scan();
            
            for (Token t : tokens) {
                System.out.println(t);
            }
            
            scanner.printStatistics();
            
        } catch (IOException e) {
            System.err.println("File not found: " + e.getMessage());
        }
    }
}