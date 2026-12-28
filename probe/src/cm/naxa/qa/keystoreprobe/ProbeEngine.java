package cm.naxa.qa.keystoreprobe;

import android.os.SystemClock;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyInfo;
import android.security.keystore.KeyProperties;

import java.io.IOException;
import java.security.InvalidAlgorithmParameterException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.ProviderException;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.UnrecoverableEntryException;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.security.spec.ECGenParameterSpec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/** Local QA only. No external input, no persistent state, no AndroidKeyStore enumeration.
 *  Never expose raw exception messages, stack traces, keys, certificate bytes or challenge. */
public final class ProbeEngine {
    private static final String PROVIDER = "AndroidKeyStore";
    private static final String OID = "1.3.6.1.4.1.11129.2.1.17";
    private static final String ALIAS_PREFIX = "cm.naxa.qa.keystoreprobe.ephemeral.";
    private static final int MAX_CHAIN = 8;
    private ProbeEngine() {}

    public enum Step { SG, SL, CO, SP, GG, KI, KG, PK, KQ, KH, LM, CH, EX, SV, CL, SK }
    private enum Category { KS, JK, PV, PA, UR, AG, IO, SC, ST, AR, OT }
    public enum State { OK, YES, NO, FAIL, SKIP }
    public enum Case { A, B, C }

    public static final class Event {
        public final Case test;
        public final Step step;
        public final State state;
        private final Category main, cause;
        public final long millis;
        private Event(Case test, Step step, State state, Category main, Category cause, long millis) {
            this.test=test; this.step=step; this.state=state; this.main=main; this.cause=cause; this.millis=Math.max(0,Math.min(999999L,millis));
        }
        public String line() {
            // Fixed enum names and bounded elapsed duration only.
            return test.name()+" "+step.name()+" "+state.name()+
                (main==null?"":" "+main.name()+(cause==null||cause==main?"":"-"+cause.name()))+
                " "+millis+"ms";
        }
    }
    public static final class Report {
        private final List<Event> events=new ArrayList<>();
        private boolean cleanup=true;
        public List<Event> events() { return new ArrayList<>(events); }
        public boolean cleanupConfirmed() { return cleanup; }
        public boolean passed(Case c,Step s) {
            for(Event e:events)if(e.test==c&&e.step==s&&(e.state==State.OK||e.state==State.YES))return true;
            return false;
        }
        public boolean attempted(Case c) {
            for(Event e:events)if(e.test==c&&e.state!=State.SKIP)return true;
            return false;
        }
        public String publicText() {
            StringBuilder b=new StringBuilder("QA KeyStore - local seulement\nA EC sans attestation\nB EC avec défi\nC RSA avec défi (diagnostic conditionnel)\n\n");
            for(Event e:events)b.append(e.line()).append('\n');
            b.append("\nNETTOYAGE QA ").append(cleanup?"OK":"NON CONFIRME").append('\n');
            b.append("Aucun test ne vaut admission Kiosko.");
            return b.toString();
        }
    }

    private static Category category(Throwable e) {
        // API26 public only. The Android internal throwable type name is
        // classified without invoking hidden APIs or exposing its message.
        if("android.security.KeyStoreException".equals(e.getClass().getName()))return Category.KS;
        if(e instanceof UnrecoverableKeyException||e instanceof UnrecoverableEntryException)return Category.UR;
        if(e instanceof KeyStoreException)return Category.JK;
        if(e instanceof ProviderException)return Category.PV;
        if(e instanceof InvalidAlgorithmParameterException)return Category.PA;
        if(e instanceof NoSuchAlgorithmException||e instanceof NoSuchProviderException)return Category.AG;
        if(e instanceof IOException)return Category.IO;
        if(e instanceof SecurityException)return Category.SC;
        if(e instanceof IllegalStateException)return Category.ST;
        if(e instanceof IllegalArgumentException)return Category.AR;
        return Category.OT;
    }
    public static Event classifyForTest(Exception error) {
        return failed(Case.B,Step.KG,error,0L);
    }
    private static Event failed(Case c,Step s,Exception error,long elapsed) {
        Category primary=category(error), cause=null;
        Throwable t=error.getCause();
        for(int i=0;i<5&&t!=null;i++){
            Category next=category(t);if(next!=Category.OT)cause=next;
            Throwable n=t.getCause(); if(n==t)break;t=n;
        }
        return new Event(c,s,State.FAIL,primary,cause,elapsed);
    }
    private static long elapsed(long start){return SystemClock.elapsedRealtime()-start;}
    private static void event(Report r,Case c,Step step,State state,long start){
        r.events.add(new Event(c,step,state,null,null,elapsed(start)));
    }
    private static void skip(Report r,Case c) {r.events.add(new Event(c,Step.SK,State.SKIP,null,null,0));}

    /** Same EC parameters as the Kiosko production probe path; B adds an ephemeral
     * challenge. RSA C only if useful to differentiate an EC-only failure;
     * it is never a compatibility fallback or admission proof. */
    public static Report run() {
        Report r=new Report();
        boolean a=runCase(r,Case.A,false,false);
        boolean b=runCase(r,Case.B,true,false);
        if(!a||!b)runCase(r,Case.C,true,true); else skip(r,Case.C);
        return r;
    }
    private static boolean runCase(Report r,Case c,boolean attestation,boolean rsa) {
        KeyStore store=null;String alias=ALIAS_PREFIX+UUID.randomUUID().toString();
        boolean absent=false, attempt=false;
        Step step=Step.SG;long start=SystemClock.elapsedRealtime();
        boolean signOk=false, structuralOk=false, secure=false;
        try {
            store=KeyStore.getInstance(PROVIDER);event(r,c,step,State.OK,start);
            step=Step.SL;start=SystemClock.elapsedRealtime();store.load(null);event(r,c,step,State.OK,start);
            step=Step.CO;start=SystemClock.elapsedRealtime();
            // Never delete a pre-existing alias even if a UUID collision occurs.
            absent=!store.containsAlias(alias);
            if(!absent){event(r,c,step,State.NO,start);return false;}
            event(r,c,step,State.YES,start);
            step=Step.SP;start=SystemClock.elapsedRealtime();
            KeyGenParameterSpec.Builder builder=new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_SIGN)
                    .setDigests(KeyProperties.DIGEST_SHA256);
            if(rsa)builder.setKeySize(2048).setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1);
            else builder.setAlgorithmParameterSpec(new ECGenParameterSpec("secp256r1"));
            if(attestation){byte[] challenge=new byte[32];new SecureRandom().nextBytes(challenge);builder.setAttestationChallenge(challenge);}
            KeyGenParameterSpec spec=builder.build();event(r,c,step,State.OK,start);
            step=Step.GG;start=SystemClock.elapsedRealtime();KeyPairGenerator gen=KeyPairGenerator.getInstance(rsa?"RSA":"EC",PROVIDER);event(r,c,step,State.OK,start);
            step=Step.KI;start=SystemClock.elapsedRealtime();gen.initialize(spec);event(r,c,step,State.OK,start);
            step=Step.KG;start=SystemClock.elapsedRealtime();attempt=true;KeyPair pair=gen.generateKeyPair();event(r,c,step,State.OK,start);
            step=Step.PK;start=SystemClock.elapsedRealtime();
            boolean typeOk=(rsa?"RSA":"EC").equalsIgnoreCase(pair.getPrivate().getAlgorithm())&&pair.getPrivate().getEncoded()==null;
            event(r,c,step,typeOk?State.YES:State.NO,start);
            step=Step.KQ;start=SystemClock.elapsedRealtime();
            KeyInfo info=KeyFactory.getInstance(rsa?"RSA":"EC",PROVIDER).getKeySpec(pair.getPrivate(),KeyInfo.class);
            boolean keyInfoOk=info.getKeySize()==(rsa?2048:256)&&info.getOrigin()==KeyProperties.ORIGIN_GENERATED&&(info.getPurposes()&KeyProperties.PURPOSE_SIGN)!=0;
            event(r,c,step,keyInfoOk?State.YES:State.NO,start);
            step=Step.KH;start=SystemClock.elapsedRealtime();secure=info.isInsideSecureHardware();
            event(r,c,step,secure?State.YES:State.NO,start);
            step=Step.LM;start=SystemClock.elapsedRealtime();Certificate[] chain=store.getCertificateChain(alias);
            boolean leafMatches=chain!=null&&chain.length>0&&chain[0] instanceof X509Certificate&&Arrays.equals(pair.getPublic().getEncoded(),chain[0].getPublicKey().getEncoded());
            event(r,c,step,leafMatches?State.YES:State.NO,start);
            step=Step.CH;start=SystemClock.elapsedRealtime();
            boolean chainOk=leafMatches&&chain.length>=2&&chain.length<=MAX_CHAIN;
            // For A, an auto-signed one-element chain is expected and is not attestation proof.
            event(r,c,step,chainOk?State.YES:State.NO,start);
            step=Step.EX;start=SystemClock.elapsedRealtime();
            boolean extension=leafMatches&&((X509Certificate)chain[0]).getExtensionValue(OID)!=null;
            event(r,c,step,extension?State.YES:State.NO,start);
            step=Step.SV;start=SystemClock.elapsedRealtime();
            byte[] message=new byte[32];new SecureRandom().nextBytes(message);
            String signatureAlgorithm=rsa?"SHA256withRSA":"SHA256withECDSA";
            Signature signer=Signature.getInstance(signatureAlgorithm);signer.initSign(pair.getPrivate());signer.update(message);byte[] signature=signer.sign();
            Signature verifier=Signature.getInstance(signatureAlgorithm);verifier.initVerify(pair.getPublic());verifier.update(message);signOk=verifier.verify(signature);
            event(r,c,step,signOk?State.YES:State.NO,start);
            structuralOk=typeOk&&keyInfoOk&&(!attestation||(chainOk&&extension));
            return structuralOk&&secure&&signOk;
        } catch(Exception e) {
            r.events.add(failed(c,step,e,elapsed(start)));
            return false;
        } finally {
            long cleanStart=SystemClock.elapsedRealtime();
            if(store!=null&&absent&&attempt){
                try {
                    // The alias was confirmed absent in this QA app's UID
                    // immediately before its own generation attempt.
                    if(store.containsAlias(alias))store.deleteEntry(alias);
                    boolean gone=!store.containsAlias(alias);
                    if(!gone)r.cleanup=false;
                    event(r,c,Step.CL,gone?State.OK:State.FAIL,cleanStart);
                }catch(Exception e){r.cleanup=false;r.events.add(failed(c,Step.CL,e,elapsed(cleanStart)));}
            }else{
                // No generation attempted under a new alias, so no deletion.
                event(r,c,Step.CL,State.SKIP,cleanStart);
            }
        }
    }
}
