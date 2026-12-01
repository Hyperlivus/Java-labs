package encryptor;

import java.io.FilterReader;
import java.io.IOException;
import java.io.Reader;

/**
 * Reverses {@link EncryptingWriter}: every read character is shifted back by the code of the key character.
 */
public class DecryptingReader extends FilterReader {
    private final char key;

    public DecryptingReader(Reader in, char key) {
        super(in);
        this.key = key;
    }

    @Override
    public int read() throws IOException {
        int c = super.read();
        return c == -1 ? -1 : (char) (c - key);
    }

    @Override
    public int read(char[] cbuf, int off, int len) throws IOException {
        int read = super.read(cbuf, off, len);
        for (int i = off; i < off + Math.max(read, 0); i++) {
            cbuf[i] = (char) (cbuf[i] - key);
        }
        return read;
    }
}
