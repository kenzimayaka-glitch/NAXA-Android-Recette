package cm.naxa.mynaxa;

import android.content.SharedPreferences;
import android.os.Looper;
import cm.naxa.shared.backup.ArchiveTransfer;
import java.io.*;
import java.util.Arrays;
import java.security.GeneralSecurityException;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;

/** Private qualification port only. No URI, SAF, API key, stored session or exported component. */
final class InstitutionalDisplay {
    enum Operation { DEPOSIT, PREVIEW, RESTORE }
    interface Authority {
        // Re-read the operation grant, subject, institution, site, generation and revision.
        void require(Binding binding, Operation operation) throws IOException;
    }
    static final class Binding {
        final String actor, organization, site, revision, session, vault;
        Binding(String actor,String organization,String site,String revision,String session,String vault) {
            for (String s:new String[]{actor,organization,site,revision,session,vault})
                if(s==null || !s.matches("[a-zA-Z0-9_-]{1,80}")) throw new IllegalArgumentException();
            this.actor=actor;this.organization=organization;this.site=site;
            this.revision=revision;this.session=session;this.vault=vault;
        }
        byte[] aad() throws IOException {
            ByteArrayOutputStream b=new ByteArrayOutputStream();
            DataOutputStream o=new DataOutputStream(b);
            for(String v:new String[]{"cm.naxa.mynaxa.nativeqa","display","v1",actor,organization,site,revision,vault})o.writeUTF(v);
            return b.toByteArray();
        }
    }
    private static final int SIZE=4+12+2+16;
    private static final String[] LANG={"fr","en","ar"};
    private final Authority authority;
    private final Binding scope;
    private final SecretKey key;
    private final Object lock=new Object();
    private boolean closed;
    private Preview pending;

    InstitutionalDisplay(Authority authority,Binding scope,SecretKey key){
        this.authority=authority;this.scope=scope;this.key=key;
    }
    private static void require(boolean ok) throws IOException {
        if(!ok) throw new IOException("Unavailable");
    }
    private void check(Operation op) throws IOException {
        require(Looper.myLooper()!=Looper.getMainLooper() && !Thread.currentThread().isInterrupted());
        synchronized(lock){require(!closed);}
        authority.require(scope,op);
        synchronized(lock){require(!closed);}
    }
    private static void wipe(byte[] data){if(data!=null) Arrays.fill(data,(byte)0);}
    private byte[] encode(SharedPreferences p) throws IOException {
        String lang=p.getString("language",null);
        if(lang==null)lang=p.getBoolean("english",false)?"en":"fr";
        int language=Arrays.asList(LANG).indexOf(lang),theme=p.getInt("theme",0);
        require(language>=0 && theme>=0 && theme<=2);
        byte[] plain={(byte)language,(byte)theme}, encrypted=null;
        try{
            Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE,key);
            c.updateAAD(scope.aad());
            byte[] iv=c.getIV();
            encrypted=c.doFinal(plain);
            require(iv.length==12 && encrypted.length==18);
            byte[] out=new byte[SIZE];
            out[0]='M';out[1]='N';out[2]='D';out[3]=1;
            System.arraycopy(iv,0,out,4,12);
            System.arraycopy(encrypted,0,out,16,18);
            return out;
        }catch(GeneralSecurityException e){throw new IOException("Unavailable");}
        finally{wipe(plain);wipe(encrypted);}
    }
    private int decode(byte[] data, Operation op) throws IOException {
        check(op);
        require(data.length==SIZE && data[0]=='M' && data[1]=='N' && data[2]=='D' && data[3]==1);
        byte[] raw=null;
        try{
            Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE,key,new GCMParameterSpec(128,data,4,12));
            c.updateAAD(scope.aad());
            raw=c.doFinal(data,16,data.length-16);
            require(raw.length==2 && raw[0]>=0 && raw[0]<3 && raw[1]>=0 && raw[1]<3);
            check(op);
            return raw[0]*3+raw[1];
        }catch(GeneralSecurityException e){throw new IOException("Unavailable");}
        finally{wipe(raw);}
    }
    void deposit(SharedPreferences src,ArchiveTransfer.NewDocument staging) throws IOException {
        check(Operation.DEPOSIT);
        byte[] envelope=encode(src);
        try {
            ArchiveTransfer.exportNew(envelope,SIZE,b->decode(b,Operation.DEPOSIT),new ArchiveTransfer.NewDocument(){
                public OutputStream openNew()throws IOException{check(Operation.DEPOSIT);return staging.openNew();}
                public InputStream reopen()throws IOException{check(Operation.DEPOSIT);return staging.reopen();}
            });
            check(Operation.DEPOSIT);
        }finally{wipe(envelope);}
    }
    final class Preview {
        private byte[] data;
        private Preview(byte[] data){this.data=data;}
        int display() throws IOException {
            byte[] copy=consume(false);
            try{return decode(copy,Operation.PREVIEW);}finally{wipe(copy);}
        }
        private byte[] consume(boolean once) throws IOException {
            synchronized(lock){
                require(!closed && pending==this && data!=null);
                byte[] copy=data.clone();
                if(once)discard();
                return copy;
            }
        }
        void discard(){synchronized(lock){wipe(data);data=null;if(pending==this)pending=null;}}
        void confirm(boolean explicit,SharedPreferences empty) throws IOException {
            byte[] copy=consume(true);
            try{
                require(explicit);
                int v=decode(copy,Operation.RESTORE);
                synchronized(lock){
                    require(empty.getAll().isEmpty());
                    check(Operation.RESTORE);
                    require(empty.edit().putString("language",LANG[v/3]).putInt("theme",v%3).commit());
                }
            }finally{wipe(copy);}
        }
    }
    Preview preview(ArchiveTransfer.Read source) throws IOException {
        synchronized(lock){if(pending!=null)pending.discard();}
        check(Operation.PREVIEW);
        byte[] data=ArchiveTransfer.readForPreview(source,SIZE,b->decode(b,Operation.PREVIEW));
        synchronized(lock){
            try{check(Operation.PREVIEW);require(pending==null);}
            catch(IOException | RuntimeException e){wipe(data);throw e;}
            pending=new Preview(data);
            return pending;
        }
    }
    void cancel(){synchronized(lock){closed=true;if(pending!=null)pending.discard();}}
}
