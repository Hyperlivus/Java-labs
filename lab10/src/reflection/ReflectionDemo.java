package reflection;

import java.lang.reflect.InaccessibleObjectException;
import java.util.Scanner;

public class ReflectionDemo {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            literal();
            keyboard();
        } catch (InaccessibleObjectException e) {
            System.out.println("Access to String fields is closed. Run with the VM option:");
            System.out.println("--add-opens java.base/java.lang=ALL-UNNAMED");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input: " + e.getMessage());
        } catch (ReflectiveOperationException e) {
            System.out.println("Reflection error: " + e);
        }
    }

    private static void literal() throws ReflectiveOperationException {
        System.out.println("===== String literal =====");
        String text = "Hello, world";
        String sameLiteral = "Hello, world";
        change(text, "Changed by reflection");
        System.out.println("Another variable with the same literal: " + sameLiteral);
        System.out.println();
    }

    private static void keyboard() throws ReflectiveOperationException {
        System.out.println("===== String from keyboard =====");
        String text = ask("Enter a string");
        String replacement = ask("Enter a replacement");
        change(text, replacement);
    }

    private static void change(String text, String replacement) throws ReflectiveOperationException {
        int identity = System.identityHashCode(text);
        System.out.println("Before: " + text + " (length " + text.length() + ")");
        StringModifier.replace(text, replacement);
        System.out.println("After:  " + text + " (length " + text.length() + ")");
        System.out.println("Same object: " + (identity == System.identityHashCode(text)));
    }

    private static String ask(String prompt) {
        System.out.print(prompt + ": ");
        return scanner.hasNextLine() ? scanner.nextLine() : "";
    }
}
