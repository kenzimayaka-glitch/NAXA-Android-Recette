package cm.naxa.naxasecurity.test;
import android.speech.tts.*;
import android.media.AudioFormat;
import java.util.Locale;

// This service runs as an independent test APK. No Kotlin or target APK dependency.
public final class VigilSilentVoice extends TextToSpeechService {
    private void mark(String kind) { android.util.Log.i("VigilNewQA","CHECK TB "+kind); }
    @Override public void onCreate() { super.onCreate(); mark("BOUND"); }
    @Override protected String[] onGetLanguage() { return new String[]{"eng","USA",""}; }
    @Override protected int onIsLanguageAvailable(String lang,String country,String variant) {
        if(!("eng".equals(lang)||"fra".equals(lang)||"fre".equals(lang)||"en".equals(lang)||"fr".equals(lang)||"ar".equals(lang)||"ara".equals(lang)||"ff".equals(lang)||"ful".equals(lang)))
            return TextToSpeech.LANG_NOT_SUPPORTED;
        return country==null||country.isEmpty()?TextToSpeech.LANG_AVAILABLE:TextToSpeech.LANG_COUNTRY_AVAILABLE;
    }
    @Override protected int onLoadLanguage(String l,String c,String v) { return onIsLanguageAvailable(l,c,v); }
    @Override protected void onStop() {}
    private static String norm(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}]+"," ").trim();
    }
    private void matches(String raw,String id,String[] expected){
        String[] ordered={"fr","en","ff-CM","ar"};
        for(int i=0;i<4;i++) if(raw.contains(norm(expected[i]))) mark("PANEL "+ordered[i]+" "+id);
    }
    @Override protected void onSynthesizeText(SynthesisRequest r,SynthesisCallback out) {
        String raw=r.getCharSequenceText().toString().toLowerCase(Locale.ROOT);
        String letters=norm(raw);
        if(letters.contains("business") && letters.contains("fcfa")) {
            matches(letters,"B1.18",new String[]{"mois","month","lewru","شهر"});
        }
        if(letters.contains("erp")) {
            matches(letters,"B1.21",new String[]{"tous les services Vigil","all Vigil services","carwe Vigil fof","جميع خدمات Vigil"});
        }
        String input=r.getCharSequenceText().toString().toLowerCase(Locale.ROOT).replaceAll("[^a-zɓء-ي]+"," ").trim();
        String[][] words={{"tab home","tab monitor","tab alerts"},{"tabbere jaɓɓorgo","tabbere rewindo","tabbere jeertine"},{"onglet accueil","onglet surveillance","onglet alertes"},{"تبويب الرئيسية","تبويب المراقبة","تبويب التنبيهات"}};
        String[] tags={"en","ff-CM","fr","ar"};
        for(int lang=0;lang<words.length;lang++) for(int i=0;i<3;i++) {
            if(input.contains(words[lang][i])) mark("RECEIVED "+tags[lang]+" "+i);
        }
        if(out.start(16000,AudioFormat.ENCODING_PCM_16BIT,1)==TextToSpeech.SUCCESS)
            out.audioAvailable(new byte[3200],0,3200);
        out.done();
    }
}
