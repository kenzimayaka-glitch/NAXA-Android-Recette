package cm.naxa.shared.backup;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Android 8+ system-picker transport. Call on a background dispatcher after a
 * dedicated ActivityResult callback; discard result on a revoked/changed session.
 * Never pass an arbitrary URI or an OPEN_DOCUMENT result to newDocument().
 * No broad storage permission and no persistent URI grant are requested. */
public final class SafArchiveDocuments {
    private SafArchiveDocuments() {}
    public static Intent createBackup(String name, String archiveMime) {
        if (!"application/json".equals(archiveMime) && !"application/octet-stream".equals(archiveMime))
            throw new IllegalArgumentException("unsupported archive MIME type");
        if (name == null || name.trim().isEmpty() || name.contains("/") || name.contains("\\"))
            throw new IllegalArgumentException("invalid filename");
        return new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType(archiveMime)
                .putExtra(Intent.EXTRA_TITLE,name)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
    }
    public static Intent selectBackup() {
        return new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/json","application/octet-stream"})
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    }
    private static Uri resultUri(int resultCode, Intent data) throws IOException {
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null ||
                !"content".equals(data.getData().getScheme()))
            throw new IOException("no document selected");
        Uri uri = data.getData();
        if (data.getClipData() != null && (data.getClipData().getItemCount() != 1 ||
                !uri.equals(data.getClipData().getItemAt(0).getUri())))
            throw new IOException("ambiguous document selection");
        return uri;
    }
    /** Dedicated CREATE_DOCUMENT result only. Avoid persistent grants and overwrites. */
    public static ArchiveTransfer.NewDocument newDocument(ContentResolver resolver, int code, Intent result)
            throws IOException {
        Uri uri = resultUri(code,result);
        if (resolver == null) throw new IOException("document unavailable");
        return new ArchiveTransfer.NewDocument() {
            private boolean opened;
            @Override public synchronized OutputStream openNew() throws IOException {
                if (opened) throw new IOException("document already used");
                opened = true;
                return resolver.openOutputStream(uri,"wt");
            }
            @Override public synchronized InputStream reopen() throws IOException {
                if (!opened) throw new IOException("document not written");
                return resolver.openInputStream(uri);
            }
        };
    }
    /** Dedicated OPEN_DOCUMENT result only. Read and preview, never replace. */
    public static ArchiveTransfer.Read existingDocument(ContentResolver resolver, int code, Intent result)
            throws IOException {
        Uri uri = resultUri(code,result);
        if (resolver == null) throw new IOException("document unavailable");
        return () -> resolver.openInputStream(uri);
    }
}
