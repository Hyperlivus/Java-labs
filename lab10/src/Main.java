import encryptor.Encryptor;
import files.FileManager;
import i18n.Language;
import i18n.Messages;
import logging.LogConfig;
import scraper.Scraper;
import text.MaxWordsLine;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {
    private static final Logger logger = LogConfig.getLogger(Main.class);
    private static final Scanner scanner = new Scanner(System.in);
    private static final Messages messages = new Messages(Language.ENGLISH);

    public static void main(String[] args) {
        LogConfig.init();
        logger.info("Application started");
        while (true) {
            printMenu();
            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();
            logger.log(Level.FINE, "Menu choice: {0}", choice);
            if (choice.equals("0")) {
                break;
            }
            try {
                execute(choice);
            } catch (InvalidInputException e) {
                logger.log(Level.WARNING, "Invalid input: {0}", e.getKey());
                System.out.println(messages.get("error.input", messages.get(e.getKey(), e.getArgs())));
            } catch (IOException e) {
                logger.log(Level.SEVERE, "I/O error: " + e, e);
                System.out.println(messages.get("error.io", e.getMessage()));
            }
        }
        logger.info("Application finished");
    }

    private static void printMenu() {
        System.out.println();
        for (int i = 1; i <= 6; i++) {
            System.out.println(i + ". " + messages.get("menu." + i));
        }
        System.out.println("0. " + messages.get("menu.0"));
        System.out.print(messages.get("menu.choose") + ": ");
    }

    private static void execute(String choice) throws IOException, InvalidInputException {
        switch (choice) {
            case "1" -> maxWordsLine();
            case "2" -> encrypt();
            case "3" -> decrypt();
            case "4" -> countTags();
            case "5" -> chooseLanguage();
            case "6" -> showLogLevels();
            default -> throw new InvalidInputException("error.command", choice);
        }
    }

    private static void maxWordsLine() throws IOException, InvalidInputException {
        String path = ask("ask.file");
        String line = MaxWordsLine.find(FileManager.readLines(path));
        if (line == null) {
            logger.log(Level.INFO, "File {0} is empty", path);
            System.out.println(messages.get("words.empty"));
            return;
        }
        System.out.println(messages.get("words.count", MaxWordsLine.countWords(line)));
        System.out.println(line);
    }

    private static void encrypt() throws IOException, InvalidInputException {
        String source = ask("ask.source");
        String target = ask("ask.target");
        askEncryptor().encrypt(source, target);
        System.out.println(messages.get("encrypted", target));
    }

    private static void decrypt() throws IOException, InvalidInputException {
        String source = ask("ask.source");
        String target = ask("ask.target");
        askEncryptor().decrypt(source, target);
        System.out.println(messages.get("decrypted", target));
    }

    private static Encryptor askEncryptor() throws InvalidInputException {
        String key = ask("ask.key");
        if (key.length() != 1) {
            throw new InvalidInputException("error.key");
        }
        return new Encryptor(key.charAt(0));
    }

    private static void countTags() throws IOException, InvalidInputException {
        List<Scraper.TagStatistic> statistics = new Scraper(askUrl()).scrap();
        System.out.println("--- " + messages.get("tags.name") + " ---");
        statistics.stream().sorted(Scraper.BY_NAME).forEach(Main::print);
        System.out.println("--- " + messages.get("tags.count") + " ---");
        statistics.stream().sorted(Scraper.BY_COUNT).forEach(Main::print);
    }

    private static URL askUrl() throws InvalidInputException {
        String text = ask("ask.url");
        try {
            URL url = URI.create(text).toURL();
            if (url.getProtocol().equals("http") || url.getProtocol().equals("https")) {
                return url;
            }
        } catch (MalformedURLException | IllegalArgumentException e) {
            logger.log(Level.FINE, "Cannot parse URL: {0}", e.getMessage());
        }
        throw new InvalidInputException("error.url", text);
    }

    private static void chooseLanguage() throws InvalidInputException {
        Language[] languages = Language.values();
        for (int i = 0; i < languages.length; i++) {
            System.out.println((i + 1) + ". " + languages[i].title());
        }
        String choice = ask("ask.language");
        for (int i = 0; i < languages.length; i++) {
            if (choice.equals(String.valueOf(i + 1))) {
                messages.setLanguage(languages[i]);
                logger.log(Level.INFO, "Language changed to {0}", languages[i]);
                System.out.println(messages.get("language.changed", languages[i].title()));
                return;
            }
        }
        throw new InvalidInputException("error.language", choice);
    }

    private static void showLogLevels() {
        System.out.println(messages.get("log.levels", LogConfig.LOGGER_LEVEL.getName(),
                LogConfig.FILE_LEVEL.getName(), LogConfig.CONSOLE_LEVEL.getName()));
        Level[] levels = {Level.SEVERE, Level.WARNING, Level.INFO, Level.CONFIG,
                Level.FINE, Level.FINER, Level.FINEST};
        for (Level level : levels) {
            logger.log(level, "Test message of level {0}", level.getName());
        }
        System.out.println(messages.get("log.file", LogConfig.LOG_FILE));
    }

    private static void print(Scraper.TagStatistic statistic) {
        System.out.printf("%-12s %d%n", statistic.name(), statistic.count());
    }

    private static String ask(String key) throws InvalidInputException {
        System.out.print(messages.get(key) + ": ");
        String value = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        if (value.isEmpty()) {
            throw new InvalidInputException("error.empty");
        }
        return value;
    }
}
