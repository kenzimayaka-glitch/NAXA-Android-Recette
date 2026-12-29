package cm.naxa.widemeet.test;

import android.speech.tts.*;
import android.media.AudioFormat;
import android.util.Log;
import java.util.*;

// Runs in the separate instrumentation APK process. Android SDK only.
// Never persist an utterance, even on failure.
public final class LabSpeech extends TextToSpeechService {
    private static void code(int i) { Log.i("WmLabCode","WM_WORD_"+i); }
    @Override public void onCreate() { super.onCreate(); code(90); }
    @Override protected int onIsLanguageAvailable(String lang,String country,String variant) {
        if(variant!=null&&!variant.isEmpty())return TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE;
        if(country!=null&&!country.isEmpty())return TextToSpeech.LANG_COUNTRY_AVAILABLE;
        return TextToSpeech.LANG_AVAILABLE;
    }
    @Override public List<Voice> onGetVoices() {
        List<Voice> list=new ArrayList<>();
        for(Locale l:new Locale[]{Locale.US,Locale.FRANCE,new Locale("ar","EG")})
            list.add(new Voice(l.toLanguageTag(),l,Voice.QUALITY_NORMAL,Voice.LATENCY_NORMAL,false,Collections.emptySet()));
        return list;
    }
    @Override public String onGetDefaultVoiceNameFor(String lang,String country,String variant) {
        if("fra".equals(lang)||"fre".equals(lang)||"fr".equals(lang))return "fr-FR";
        if("ara".equals(lang)||"ar".equals(lang))return "ar-EG";
        return "en-US";
    }
    @Override public int onIsValidVoiceName(String name) {
        for(Voice v:onGetVoices()) if(v.getName().equals(name)) return TextToSpeech.SUCCESS;
        return TextToSpeech.ERROR;
    }
    @Override public int onLoadVoice(String name) { return onIsValidVoiceName(name); }
    @Override protected int onLoadLanguage(String l,String c,String v) { return onIsLanguageAvailable(l,c,v); }
    @Override protected String[] onGetLanguage() { return new String[]{"eng","USA",""}; }
    @Override protected void onStop(){}
    @Override protected void onSynthesizeText(SynthesisRequest r,SynthesisCallback c) {
        code(91);
        try {
            if(r.getCallerUid()==getPackageManager().getApplicationInfo("com.android.talkback",0).uid) {
                code(92);
                String s=r.getCharSequenceText().toString().toLowerCase(Locale.ROOT)
                    .replaceAll("[\\p{Cf}\\p{Mn}]","").replaceAll("\\s+"," ");
                String[] markers={"mode nuit","mode clair","dark mode","light mode","الوضع الداكن","الوضع الفاتح","langue","language","اللغة"};
                for(int j=0;j<markers.length;j++) if(s.contains(markers[j])) code(j);
            }
        } catch(android.content.pm.PackageManager.NameNotFoundException missing) { code(93); }
        if(c.start(16000,AudioFormat.ENCODING_PCM_16BIT,1)==TextToSpeech.SUCCESS)c.audioAvailable(new byte[1600],0,1600);
        c.done();
    }
}
