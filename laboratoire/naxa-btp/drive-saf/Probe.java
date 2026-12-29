package cm.naxa.btp;
import java.io.*;
import java.util.*;
import cm.naxa.shared.backup.ArchiveTransfer;
public class Probe {
    static int count;
    static void ok(boolean b){if(!b) throw new AssertionError(); count++;}
    interface Attempt{void run() throws Exception;}
    static void reject(Attempt t) throws Exception{
        try{ t.run(); } catch(java.security.GeneralSecurityException|IOException e){count++;return;}
        throw new AssertionError("accepted");
    }
    public static void main(String[] args)throws Exception{
        byte[] a=BtpEnvelope.scope("test","account","site");
        char[] k=UUID.randomUUID().toString().toCharArray();
        byte[] clear="FICHE-FICTIVE-01".getBytes("UTF-8");
        byte[] packet=BtpEnvelope.seal(clear,k,a);
        ok(!Arrays.equals(packet,BtpEnvelope.seal(clear,k,a)));
        ok(Arrays.equals(clear,BtpEnvelope.open(packet,k,a)));
        for(byte[] other:new byte[][]{BtpEnvelope.scope("test","other","site"),BtpEnvelope.scope("test","account","other"),BtpEnvelope.scope("other","account","site")})
            reject(()->BtpEnvelope.open(packet,k,other));
        reject(()->BtpEnvelope.open(packet,UUID.randomUUID().toString().toCharArray(),a));
        for(int i:new int[]{0,23,41,packet.length-1}){
            byte[] corrupt=packet.clone();corrupt[i]^=1;
            reject(()->BtpEnvelope.open(corrupt,k,a));
        }
        reject(()->BtpEnvelope.open(Arrays.copyOf(packet,packet.length-1),k,a));
        reject(()->BtpEnvelope.read(new ByteArrayInputStream(new byte[BtpEnvelope.LIMIT+1])));
        reject(()->BtpEnvelope.verifyCopy(packet,new byte[packet.length]));
        ArchiveTransfer.Guard verify=bytes->{
            try { if(!Arrays.equals(clear,BtpEnvelope.open(bytes,k,a)))throw new IOException(); }
            catch(java.security.GeneralSecurityException e){throw new IOException(e);}
        };
        ByteArrayOutputStream saved=new ByteArrayOutputStream();
        ArchiveTransfer.exportNew(packet,BtpEnvelope.LIMIT,verify,new ArchiveTransfer.NewDocument(){
            public OutputStream openNew(){return saved;}
            public InputStream reopen(){return new ByteArrayInputStream(saved.toByteArray());}
        });
        byte[] imported=ArchiveTransfer.readForPreview(()->new ByteArrayInputStream(saved.toByteArray()),BtpEnvelope.LIMIT,verify);
        BtpEnvelope.verifyCopy(packet,imported);
        ok(Arrays.equals(packet,BtpEnvelope.read(new ByteArrayInputStream(imported))));
        System.out.println("BTP_JVM_OK "+count);
    }
}