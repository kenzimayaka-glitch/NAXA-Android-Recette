package cm.naxa.shared.backup;

import java.io.*;
import java.util.Arrays;
import java.security.MessageDigest;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class ArchiveTransferTest {
    static int ok;
    static void check(boolean pass,String name) {
        if (!pass) throw new AssertionError(name);
        System.out.println("PASS "+name); ok++;
    }
    interface Task { void run() throws Exception; }
    static void reject(Task task,String name) throws Exception {
        try { task.run(); } catch(IOException | IllegalArgumentException | SecurityException e) {
            check(true,name); return;
        }
        throw new AssertionError(name+" was accepted");
    }
    static byte[] fixture = new byte[]{ 5, 15, 17, 32 };
    static final ArchiveTransfer.Guard guard = data -> {
        // Test double only. A product verifies cryptographic envelope + current authority.
        if(!Arrays.equals(data,fixture)) throw new IOException("wrong envelope");
    };
    static class Doc implements ArchiveTransfer.NewDocument {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        boolean wrote;
        boolean corrupt;
        boolean failReopen;
        @Override public OutputStream openNew() {
            wrote=true; return bytes;
        }
        @Override public InputStream reopen() throws IOException {
            if(failReopen) throw new IOException("unavailable");
            byte[] b=bytes.toByteArray();
            if(corrupt) b[0]^=1;
            return new ByteArrayInputStream(b);
        }
    }
    public static void main(String[] args) throws Exception {
        Doc doc=new Doc();
        byte[] read=ArchiveTransfer.exportNew(fixture,4,guard,doc);
        check(Arrays.equals(read,MessageDigest.getInstance("SHA-256").digest(fixture)),"new document exact readback");
        check(Arrays.equals(ArchiveTransfer.readForPreview(doc::reopen,4,guard),fixture),"preview authenticated envelope");
        Doc over=new Doc();
        reject(()->ArchiveTransfer.exportNew(fixture,3,guard,over),"oversize before write");
        check(!over.wrote,"oversize no write");
        Doc wrong=new Doc();
        reject(()->ArchiveTransfer.exportNew(new byte[]{1},4,guard,wrong),"wrong archive before write");
        check(!wrong.wrote,"wrong archive no write");
        reject(()->ArchiveTransfer.readForPreview(()->new ByteArrayInputStream(new byte[5]),4,guard),"bounded incoming archive");
        reject(()->ArchiveTransfer.readForPreview(()->new ByteArrayInputStream(new byte[0]),4,guard),"empty input");
        reject(()->ArchiveTransfer.readForPreview(()->null,4,guard),"unavailable provider");
        Doc corrupt=new Doc(); corrupt.corrupt=true;
        reject(()->ArchiveTransfer.exportNew(fixture,4,guard,corrupt),"corrupt readback refused");
        Doc fail=new Doc(); fail.failReopen=true;
        reject(()->ArchiveTransfer.exportNew(fixture,4,guard,fail),"provider re-read failure");
        Doc revoked=new Doc(); AtomicInteger count=new AtomicInteger();
        reject(()->ArchiveTransfer.exportNew(fixture,4,b->{if(count.incrementAndGet()==2) throw new IOException("revoked");},revoked),"authority revoked during export");
        reject(()->ArchiveTransfer.readForPreview(doc::reopen,4,b->{b[0]^=1;}),"guard mutation refused");
        reject(()->ArchiveTransfer.readForPreview(doc::reopen,4,null),"guard mandatory");
        reject(()->ArchiveTransfer.readForPreview(doc::reopen,ArchiveTransfer.MAX_LIMIT+1,guard),"invalid maximum");
        check(Arrays.equals(fixture,new byte[]{5,15,17,32}),"caller original unchanged");
        System.out.println("TOTAL "+ok+"/16");
        if(ok!=16) throw new AssertionError("test count");
    }
}
