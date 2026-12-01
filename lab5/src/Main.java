import encryptor.Encryptor;
import files.FileManager;
import scraper.Scraper;
import text.MaxWordsLine;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println();
            System.out.println("1. Find the line with the maximum number of words");
            System.out.println("2. Encrypt file");
            System.out.println("3. Decrypt file");
            System.out.println("4. Count tags on a web page");
            System.out.println("0. Exit");
            System.out.print("Choose: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> maxWordsLine();
                    case "2" -> encrypt();
                    case "3" -> decrypt();
                    case "4" -> countTags();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Unknown command");
                }
            } catch (IOException e) {
                System.out.println("I/O error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private static void maxWordsLine() throws IOException {
        String path = ask("File path");
        String line = MaxWordsLine.find(FileManager.readLines(path));
        if (line == null) {
            System.out.println("File is empty");
            return;
        }
        System.out.println("Words: " + MaxWordsLine.countWords(line));
        System.out.println(line);
    }

    private static void encrypt() throws IOException {
        String source = ask("Source file");
        String target = ask("Target file");
        askEncryptor().encrypt(source, target);
        System.out.println("Encrypted into " + target);
    }

    private static void decrypt() throws IOException {
        String source = ask("Source file");
        String target = ask("Target file");
        askEncryptor().decrypt(source, target);
        System.out.println("Decrypted into " + target);
    }

    private static Encryptor askEncryptor() {
        String key = ask("Key character");
        if (key.length() != 1) {
            throw new IllegalArgumentException("key must be exactly one character");
        }
        return new Encryptor(key.charAt(0));
    }

    private static void countTags() throws IOException {
        String url = ask("URL (e.g. https://www.wikipedia.org)");
        Scraper scraper;
        try {
            scraper = new Scraper(URI.create(url).toURL());
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("bad URL: " + url);
        }
        List<Scraper.TagStatistic> statistics = scraper.scrap();

        System.out.println("--- By tag name ---");
        statistics.stream().sorted(Scraper.BY_NAME).forEach(Main::print);
        System.out.println("--- By frequency ---");
        statistics.stream().sorted(Scraper.BY_COUNT).forEach(Main::print);
    }

    private static void print(Scraper.TagStatistic statistic) {
        System.out.printf("%-12s %d%n", statistic.name(), statistic.count());
    }

    private static String ask(String prompt) {
        System.out.print(prompt + ": ");
        String value = scanner.nextLine().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("value must not be empty");
        }
        return value;
    }
}
