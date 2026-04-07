import java.io.FileReader;

public class JFlexRunner {
    public static void main(String[] args) {
        try {
            // Pass the test file to the generated Scanner
            Scanner scanner = new Scanner(new FileReader("tests/test1.lang"));
            Token token;
            // yylex() returns the next token
            while ((token = scanner.yylex()) != null) {
                System.out.println(token);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}