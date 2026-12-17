public class InvalidInputException extends Exception {
    private final String key;
    private final transient Object[] args;

    public InvalidInputException(String key, Object... args) {
        super(key);
        this.key = key;
        this.args = args;
    }

    public String getKey() {
        return key;
    }

    public Object[] getArgs() {
        return args;
    }
}
