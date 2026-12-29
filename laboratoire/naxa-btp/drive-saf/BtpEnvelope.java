package cm.naxa.btp;

import java.io.*;
import java.nio.ByteBuffer;
import java.security.*;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.*;

import static java.nio.charset.StandardCharsets.UTF_8;

/** Portable workpaper envelope. No AndroidKeyStore export, login credentials or access grants. */
public final class BtpEnvelope {
    private BtpEnvelope() {}
    private static final byte[] MAGIC = "NAXA-BTP-WORKPAPERS/1\n".getBytes(UTF_8);
    private static final int HEADER = MAGIC.length + 16 + 12;
    public static final int LIMIT = 8 * 1024 * 1024;

    public static byte[] scope(String endpoint, String actor, String site) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (String field : new String[]{"cm.naxa.btp/workpapers",endpoint,actor,site}) {
            if (field == null || field.trim().isEmpty() || field.indexOf(0)>=0)
                throw new IllegalArgumentException();
            byte[] b=field.getBytes(UTF_8);
            out.write(b,0,b.length);
            out.write(0);
        }
        return out.toByteArray();
    }

    private static Cipher cipher(int mode, char[] phrase, byte[] context, byte[] header)
            throws GeneralSecurityException {
        if (phrase.length < 12 || phrase.length > 128 || context.length==0)
            throw new GeneralSecurityException();
        PBEKeySpec spec = new PBEKeySpec(phrase, Arrays.copyOfRange(header,MAGIC.length,MAGIC.length+16),
                600000,256);
        byte[] raw=null;
        try {
            raw=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
            c.init(mode,new SecretKeySpec(raw,"AES"),new GCMParameterSpec(128,header,HEADER-12,12));
            c.updateAAD(header);
            c.updateAAD(context);
            return c;
        } finally {
            spec.clearPassword();
            if(raw!=null) Arrays.fill(raw,(byte)0);
        }
    }

    public static byte[] seal(byte[] plain, char[] phrase, byte[] context) throws GeneralSecurityException {
        if (plain.length<1 || plain.length>LIMIT-HEADER-16) throw new GeneralSecurityException();
        byte[] header=new byte[HEADER];
        new SecureRandom().nextBytes(header);
        System.arraycopy(MAGIC,0,header,0,MAGIC.length);
        byte[] body=cipher(Cipher.ENCRYPT_MODE,phrase,context,header).doFinal(plain);
        return ByteBuffer.allocate(HEADER+body.length).put(header).put(body).array();
    }

    public static byte[] open(byte[] data, char[] phrase, byte[] context) throws GeneralSecurityException {
        if (data.length<=HEADER+16 || data.length>LIMIT ||
            !Arrays.equals(MAGIC,Arrays.copyOf(data,MAGIC.length))) throw new GeneralSecurityException();
        return cipher(Cipher.DECRYPT_MODE,phrase,context,Arrays.copyOf(data,HEADER))
                .doFinal(data,HEADER,data.length-HEADER);
    }

    public static byte[] read(InputStream source) throws IOException {
        try (InputStream stream=source; ByteArrayOutputStream data=new ByteArrayOutputStream()) {
            byte[] buffer=new byte[16384];
            for (;;) {
                int count=stream.read(buffer);
                if(count<0) break;
                if(count==0 || count>LIMIT-data.size()) throw new IOException();
                data.write(buffer,0,count);
            }
            if(data.size()<=HEADER+16)throw new IOException();
            return data.toByteArray();
        }
    }

    public static void verifyCopy(byte[] expected, byte[] actual) throws GeneralSecurityException {
        MessageDigest sha=MessageDigest.getInstance("SHA-256");
        if (expected.length != actual.length ||
            !MessageDigest.isEqual(sha.digest(expected),sha.digest(actual))) throw new GeneralSecurityException();
    }
}
