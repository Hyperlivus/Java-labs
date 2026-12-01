import tree.Tree;

import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Random random = new Random();
    private static Tree<Integer> tree = new Tree<>();

    public static void main(String[] args) {
        while (true) {
            System.out.println();
            System.out.println("1. Fill with random numbers (random order)");
            System.out.println("2. Fill with random numbers (sorted ascending)");
            System.out.println("3. Add numbers from keyboard");
            System.out.println("4. Remove numbers");
            System.out.println("5. Show tree");
            System.out.println("6. Traversals (in-order, pre-order, post-order)");
            System.out.println("7. Clear tree");
            System.out.println("0. Exit");
            System.out.print("Choose: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> fillRandom(false);
                    case "2" -> fillRandom(true);
                    case "3" -> addFromKeyboard();
                    case "4" -> removeFromKeyboard();
                    case "5" -> show();
                    case "6" -> traversals();
                    case "7" -> tree = new Tree<>();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Unknown command");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private static void fillRandom(boolean sorted) {
        System.out.print("How many numbers: ");
        int count = Integer.parseInt(scanner.nextLine().trim());
        if (count <= 0 || count > 1000) {
            throw new IllegalArgumentException("count must be between 1 and 1000");
        }

        int[] numbers = new int[count];
        for (int i = 0; i < count; i++) {
            numbers[i] = random.nextInt(100);
        }
        if (sorted) {
            Arrays.sort(numbers);
        }

        System.out.println("Insertion order: " + Arrays.toString(numbers));
        tree = new Tree<>();
        for (int n : numbers) {
            tree.add(n);
        }
        show();
    }

    private static void addFromKeyboard() {
        System.out.print("Numbers separated by spaces: ");
        for (int n : readNumbers()) {
            if (!tree.add(n)) {
                System.out.println(n + " is already in the tree");
            }
        }
        show();
    }

    private static void removeFromKeyboard() {
        System.out.print("Numbers to remove: ");
        for (int n : readNumbers()) {
            if (!tree.remove(n)) {
                System.out.println(n + " not found");
            }
        }
        show();
    }

    private static int[] readNumbers() {
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            throw new IllegalArgumentException("no numbers entered");
        }
        return Arrays.stream(line.split("\\s+")).mapToInt(Integer::parseInt).toArray();
    }

    private static void show() {
        System.out.println("Size: " + tree.size() + ", black height: " + tree.validate());
        System.out.print(tree.draw());
        System.out.println();
    }

    private static void traversals() {
        StringBuilder in = new StringBuilder();
        StringBuilder pre = new StringBuilder();
        StringBuilder post = new StringBuilder();
        tree.inOrder(v -> in.append(v).append(' '));
        tree.preOrder(v -> pre.append(v).append(' '));
        tree.postOrder(v -> post.append(v).append(' '));
        System.out.println("In-order:   " + in);
        System.out.println("Pre-order:  " + pre);
        System.out.println("Post-order: " + post);
    }
}
