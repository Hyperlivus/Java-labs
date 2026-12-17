package encryptor;

import files.FileManager;
import logging.LogConfig;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Encryptor {
    private static final Logger logger = LogConfig.getLogger(Encryptor.class);

    private final char key;

    public Encryptor(char key) {
        this.key = key;
    }

    public void encrypt(String sourcePath, String targetPath) throws IOException {
        logger.log(Level.INFO, "Encrypting {0} into {1}", new Object[]{sourcePath, targetPath});
        FileManager.copy(
                FileManager.openReader(sourcePath),
                new EncryptingWriter(FileManager.openWriter(targetPath), key)
        );
    }

    public void decrypt(String sourcePath, String targetPath) throws IOException {
        logger.log(Level.INFO, "Decrypting {0} into {1}", new Object[]{sourcePath, targetPath});
        FileManager.copy(
                new DecryptingReader(FileManager.openReader(sourcePath), key),
                FileManager.openWriter(targetPath)
        );
    }
}
