package cm.naxa.mynaxa;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONObject;
import android.os.*;
import android.content.*;
import android.content.pm.ApplicationInfo;
import android.security.keystore.*;
import cm.naxa.shared.backup.ArchiveTransfer;
import java.io.*;
import java.security.KeyStore;
import javax.crypto.*;
import java.util.*;
import static cm.naxa.mynaxa.InstitutionalDisplay.*;

public final class ArchiveProbe {
    private final ArrayList<String> checks=new ArrayList<>();
    private static void ok(boolean v){if(!v)throw new AssertionError();}
    private interface Work {void run() throws Exception;}
    private void deny(String name,Work w)throws Exception{
        try{w.run();throw new AssertionError();}catch(IOException expected){checks.add(name);}
    }
    private static final class Vault implements ArchiveTransfer.Read,ArchiveTransfer.NewDocument{
        byte[] stored;
        Runnable duringRead=()->{};
        boolean altered;
        public OutputStream openNew()throws IOException{
            if(stored!=null)throw new IOException();
            return new ByteArrayOutputStream(){public void close(){stored=toByteArray();if(altered)stored[17]^=1;}};
        }
        public InputStream reopen()throws IOException{return open();}
        public InputStream open()throws IOException{
            if(stored==null)throw new IOException();
            duringRead.run();
            return new ByteArrayInputStream(stored);
        }
    }
    private static final class Lab implements Authority {
        String role="administrator";
        boolean active=true;
        long expires=SystemClock.elapsedRealtime()+90000;
        EnumSet<Operation> grant=EnumSet.allOf(Operation.class);
        Binding current;
        public void require(Binding scope,Operation op)throws IOException{
            if(!active || !role.equals("administrator") || current!=scope || !grant.contains(op)
              || SystemClock.elapsedRealtime()>=expires)throw new IOException();
        }
    }
    private SecretKey key(String alias)throws Exception{
        KeyGenerator k=KeyGenerator.getInstance("AES","AndroidKeyStore");
        k.init(new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
             .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
             .setKeySize(256).build());
        return k.generateKey();
    }
    private void runChecks()throws Exception{
        Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
        ok(BuildConfig.DEBUG && BuildConfig.SESSION_ORIGIN.equals("https://fixture.invalid"));
        ok(c.getPackageName().equals("cm.naxa.mynaxa.nativeqa") && (Build.FINGERPRINT.contains("generic") || Build.MODEL.contains("sdk") || Build.HARDWARE.equals("ranchu") || Build.HARDWARE.equals("goldfish")));
        ok((c.getApplicationInfo().flags&ApplicationInfo.FLAG_ALLOW_BACKUP)==0);
        try(android.content.res.XmlResourceParser rules=c.getResources().getXml(R.xml.staff_no_extraction)){
            int n=0;
            while(rules.next()!=1)if(rules.getEventType()==2 && "exclude".equals(rules.getName()))n++;
            ok(n==18);
        }
        int roleCount=0;
        for(String role:StaffEntitlementsKt.getEntitlementRoles()){
            roleCount++;
            Scope test=new Scope(role,null,null,Collections.emptyMap(),Collections.emptyMap(),Collections.emptyMap(),1L);
            for(String op:new String[]{"naxa_control_backup_export","naxa_control_backup_restore"}){
                try{StaffPolicy.INSTANCE.checkRequest(test,op,new JSONObject(),null);throw new AssertionError();}
                catch(IllegalStateException refused){ok("DENIED".equals(refused.getMessage()));}
            }
        }
        ok(roleCount==6);checks.add("policy6x2");
        checks.add("isolated");
        SharedPreferences src=c.getSharedPreferences("display",0),dst=c.getSharedPreferences("empty",0);
        ok(src.getAll().isEmpty()&&dst.getAll().isEmpty());
        DisplayPreferences ui=new DisplayPreferences(src);
        ui.choose("ar");ui.theme(2);
        ok(src.edit().putString("exclude","fixture").commit());
        Map<String,?> initial=src.getAll();
        Lab lab=new Lab();
        Binding b=new Binding("agentA","orgA","siteA","rev1","session1","vaultA");
        lab.current=b;
        SecretKey key=key("lab.1"),wrong=key("lab.2");
        InstitutionalDisplay d=new InstitutionalDisplay(lab,b,key);
        Vault v=new Vault();
        for(String role:new String[]{"finance","commercial","support","technical","brand_ambassador"}){
            lab.role=role;
            deny("deny_"+role,()->d.deposit(src,v));
        }
        lab.role="administrator";lab.grant.remove(Operation.DEPOSIT);
        deny("no_grant",()->d.deposit(src,v));ok(v.stored==null);
        lab.grant.add(Operation.DEPOSIT);
        d.deposit(src,v);ok(v.stored.length==34);checks.add("sealed");
        Vault v2=new Vault();d.deposit(src,v2);ok(!Arrays.equals(v.stored,v2.stored));checks.add("fresh_iv");
        deny("no_overwrite",()->d.deposit(src,v));
        Vault changed=new Vault();changed.altered=true;
        deny("write_changed",()->d.deposit(src,changed));
        deny("wrong_key",()->new InstitutionalDisplay(lab,b,wrong).preview(v));
        String[] values={"agentA","orgA","siteA","rev1","session1","vaultA"};
        String[] axes={"actor","org","site","revision","session","vault"};
        for(int i:new int[]{0,1,2,3,5}){
            String[] diff=values.clone();diff[i]="other";
            Binding alt=new Binding(diff[0],diff[1],diff[2],diff[3],diff[4],diff[5]);
            lab.current=alt;
            deny("wrong_"+axes[i],()->new InstitutionalDisplay(lab,alt,key).preview(v));
        }
        lab.current=b;
        for(int i:new int[]{3,5,18,33}){
            byte[] bad=v.stored.clone();bad[i]^=1;
            deny("tamper_"+i,()->d.preview(()->new ByteArrayInputStream(bad)));
        }
        deny("truncated",()->d.preview(()->new ByteArrayInputStream(v.stored,0,29)));
        deny("oversize",()->d.preview(()->new ByteArrayInputStream(new byte[35])));
        deny("unavailable",()->d.preview(new Vault()));
        v.duringRead=()->lab.active=false;
        deny("revoked_read",()->d.preview(v));lab.active=true;v.duringRead=()->{};
        InstitutionalDisplay.Preview one=d.preview(v);ok(one.display()==8);
        deny("explicit_cancel",()->one.confirm(false,dst));
        deny("reuse_cancel",()->one.confirm(true,dst));
        InstitutionalDisplay.Preview two=d.preview(v);lab.role="finance";
        deny("role_changed",()->two.confirm(true,dst));lab.role="administrator";
        InstitutionalDisplay.Preview three=d.preview(v);lab.grant.remove(Operation.RESTORE);
        deny("restore_denied",()->three.confirm(true,dst));lab.grant.add(Operation.RESTORE);
        InstitutionalDisplay.Preview four=d.preview(v);lab.expires=0;
        deny("expired",()->four.confirm(true,dst));lab.expires=SystemClock.elapsedRealtime()+90000;
        InstitutionalDisplay.Preview five=d.preview(v);d.cancel();
        deny("cancel_pending",()->five.confirm(true,dst));
        deny("closed",()->d.preview(v));
        Binding fresh=new Binding("agentA","orgA","siteA","rev1","session2","vaultA");
        lab.current=fresh;
        InstitutionalDisplay next=new InstitutionalDisplay(lab,fresh,key);
        deny("occupied",()->next.preview(v).confirm(true,src));
        InstitutionalDisplay.Preview last=next.preview(v);
        ok(dst.getAll().isEmpty()&&last.display()==8);checks.add("preview_only");
        last.confirm(true,dst);
        ok(dst.getAll().size()==2&&"ar".equals(dst.getString("language",null))&&dst.getInt("theme",-1)==2);
        DisplayPreferences restored=new DisplayPreferences(dst);
        ok(restored.getLanguage().equals("ar") && restored.getMode()==2);
        checks.add("restore_whitelist");
        deny("single_use",()->last.confirm(true,dst));
        ok(src.getAll().equals(initial));checks.add("source_intact");
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
        ks.deleteEntry("lab.1");ks.deleteEntry("lab.2");
        ok(!ks.containsAlias("lab.1")&&!ks.containsAlias("lab.2"));checks.add("lab_keys_removed");
    }
    @Test public void verifyArchive()throws Exception{
        try{runChecks();}
        catch(Throwable e){
            android.util.Log.i("StaffVaultTest","MN_FAIL "+checks.size()+"_"+e.getClass().getSimpleName()+"_"+e.getStackTrace()[0].getLineNumber()+"_"+(e.getStackTrace().length>1?e.getStackTrace()[1].getLineNumber():0));
            throw new AssertionError("vault");
        }
        android.util.Log.i("StaffVaultTest","MN_PASS "+String.join(",",checks));
    }
}
