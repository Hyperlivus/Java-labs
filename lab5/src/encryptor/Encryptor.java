package encryptor;

import files.FileManager;

import java.io.IOException;

public class Encryptor {
    private final char key;

    public Encryptor(char key) {
        this.key = key;
    }

    public void encrypt(String sourcePath, String targetPath) throws IOException {
        FileManager.copy(
                FileManager.openReader(sourcePath),
                new EncryptingWriter(FileManager.openWriter(targetPath), key)
        );
    }

    public void decrypt(String sourcePath, String targetPath) throws IOException {
        FileManager.copy(
                new DecryptingReader(FileManager.openReader(sourcePath), key),
                FileManager.openWriter(targetPath)
        );
    }
}
