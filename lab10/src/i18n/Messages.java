package i18n;

import java.text.MessageFormat;
import java.util.ResourceBundle;

public class Messages {
    private static final String BUNDLE = "location.messages";

    private Language language;
    private ResourceBundle bundle;

    public Messages(Language language) {
        setLanguage(language);
    }

    public void setLanguage(Language language) {
        this.bundle = ResourceBundle.getBundle(BUNDLE, language.locale());
        this.language = language;
    }

    public String get(String key, Object... args) {
        return new MessageFormat(bundle.getString(key), language.locale()).format(args);
    }
}
