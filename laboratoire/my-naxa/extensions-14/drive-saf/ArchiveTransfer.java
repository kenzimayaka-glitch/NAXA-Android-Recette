package cm.naxa.shared.backup;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * Transport of an already encrypted, product-owned backup envelope.
 * Does not decrypt, change keys, create authority, install a restored archive,
 * or assert Google Drive synchronization. The product's guard must validate
 * authenticated scope, encryption, schema and current authority; it must not
 * mutate the archive, create rights, or import business data.
 */
public final class ArchiveTransfer {
    private ArchiveTransfer() {}
    public static final int MAX_LIMIT = 64 * 1024 * 1024;

    public interface Guard {
        void verify(byte[] encryptedEnvelope) throws IOException;
    }
    public interface Read {
        InputStream open() throws IOException;
    }
    public interface NewDocument {
        OutputStream openNew() throws IOException;
        InputStream reopen() throws IOException;
    }

    private static void requireLimit(int limit) {
        if (limit < 1 || limit > MAX_LIMIT) throw new IllegalArgumentException("invalid limit");
    }
    private static byte[] digest(byte[] bytes) {
        try { return MessageDigest.getInstance("SHA-256").digest(bytes); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    private static void validate(byte[] value, int limit, Guard guard) throws IOException {
        if (guard == null || value == null || value.length == 0 || value.length > limit) {
            throw new IOException("invalid archive");
        }
        byte[] copy = value.clone();
        try {
            guard.verify(copy);
            if (!MessageDigest.isEqual(copy,value)) throw new IOException("archive changed by guard");
        } finally { Arrays.fill(copy,(byte)0); }
    }
    private static byte[] readBounded(InputStream in, int limit) throws IOException {
        if (in == null) throw new IOException("document unavailable");
        ByteArrayOutputStream out = new ByteArrayOutputStream(Math.min(limit,8192));
        byte[] buf = new byte[8192];
        try (InputStream closeable = in) {
            int remaining = limit;
            for (;;) {
                int n = closeable.read(buf,0,Math.min(buf.length,remaining == 0 ? 1 : remaining));
                if (n < 0) break;
                if (n == 0) {
                    int b = closeable.read();
                    if (b < 0) break;
                    if (remaining == 0) throw new IOException("archive too large");
                    out.write(b);
                    remaining--;
                } else {
                    if (n > remaining) throw new IOException("archive too large");
                    out.write(buf,0,n);
                    remaining-=n;
                }
            }
            return out.toByteArray();
        } finally { Arrays.fill(buf,(byte)0); }
    }

    /**
     * Call only after system CREATE_DOCUMENT returns a newly created document.
     * The caller creates a NEW document for each backup; never use a URI from
     * the restore picker as a destination. No overwrite, deletion or retry.
     */
    public static byte[] exportNew(byte[] envelope, int limit, Guard guard, NewDocument doc)
            throws IOException {
        requireLimit(limit);
        if (doc == null) throw new IOException("document unavailable");
        if (envelope == null || envelope.length == 0 || envelope.length > limit) {
            throw new IOException("invalid archive");
        }
        byte[] snapshot = envelope.clone();
        byte[] read = null;
        try {
            validate(snapshot,limit,guard);
            byte[] expected = digest(snapshot);
            try (OutputStream out = doc.openNew()) {
                if (out == null) throw new IOException("document unavailable");
                out.write(snapshot);
                out.flush();
            }
            read = readBounded(doc.reopen(),limit);
            if (read.length != snapshot.length || !MessageDigest.isEqual(expected,digest(read))) {
                throw new IOException("document read-back mismatch");
            }
            validate(read,limit,guard);
            return expected; // local read-back, not remote synchronization
        } finally {
            Arrays.fill(snapshot,(byte)0);
            if (read != null) Arrays.fill(read,(byte)0);
        }
    }

    /**
     * Return the authenticated encrypted envelope only for a separate preview
     * in an isolated destination. The product must re-authenticate, compare
     * current authority and require explicit confirmation before any import.
     * The caller owns the returned byte array and must clear it after use.
     */
    public static byte[] readForPreview(Read document, int limit, Guard guard) throws IOException {
        requireLimit(limit);
        if (document == null) throw new IOException("document unavailable");
        byte[] bytes = readBounded(document.open(),limit);
        try {
            validate(bytes,limit,guard);
            return bytes;
        } catch (IOException | RuntimeException e) {
            Arrays.fill(bytes,(byte)0);
            throw e;
        }
    }
}
