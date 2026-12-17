package i18n;

import java.util.Locale;

public enum Language {
    ENGLISH("English", "en"),
    UKRAINIAN("Українська", "uk"),
    GERMAN("Deutsch", "de");

    private final String title;
    private final Locale locale;

    Language(String title, String tag) {
        this.title = title;
        this.locale = Locale.forLanguageTag(tag);
    }

    public String title() {
        return title;
    }

    public Locale locale() {
        return locale;
    }
}
