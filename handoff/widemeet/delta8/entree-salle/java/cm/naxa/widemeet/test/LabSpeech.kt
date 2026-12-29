package cm.naxa.widemeet.test
import android.speech.tts.*
import android.media.AudioFormat
import android.app.Activity
import android.util.Log
class Wake:Activity(){ override fun onResume(){super.onResume();finish()} }
class LabSpeech:TextToSpeechService(){
 override fun onCreate(){super.onCreate();Log.i("WmLabCode","WM_WORD_90")}
 private val voices=listOf(java.util.Locale.US,java.util.Locale.FRANCE,java.util.Locale("ar","EG"))
 override fun onIsLanguageAvailable(lang:String?,country:String?,variant:String?)=when {
   !variant.isNullOrEmpty()->TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
   !country.isNullOrEmpty()->TextToSpeech.LANG_COUNTRY_AVAILABLE
   else->TextToSpeech.LANG_AVAILABLE
 }
 override fun onGetVoices():List<Voice> =voices.map{Voice(it.toLanguageTag(),it,Voice.QUALITY_NORMAL,Voice.LATENCY_NORMAL,false,emptySet())}
 override fun onGetDefaultVoiceNameFor(lang:String?,country:String?,variant:String?)=when(lang){
   "fra","fre","fr"->"fr-FR"
   "ara","ar"->"ar-EG"
   else->"en-US"
 }
 override fun onIsValidVoiceName(voiceName:String?)=if(voices.any{it.toLanguageTag()==voiceName}) TextToSpeech.SUCCESS else TextToSpeech.ERROR
 override fun onLoadVoice(voiceName:String?)=onIsValidVoiceName(voiceName)
 override fun onLoadLanguage(lang:String?,country:String?,variant:String?)=onIsLanguageAvailable(lang,country,variant)
 override fun onGetLanguage()=arrayOf("eng","USA","")
 override fun onStop(){}
 override fun onSynthesizeText(r:SynthesisRequest,c:SynthesisCallback) {
   Log.i("WmLabCode","WM_WORD_91")
   val id=packageManager.getApplicationInfo("com.android.talkback",0).uid
   if(r.callerUid==id) {
     Log.i("WmLabCode","WM_WORD_92")
     val words=r.charSequenceText.toString().lowercase().replace(Regex("[\\p{Cf}\\p{Mn}]"),"").replace(Regex("\\s+")," ")
     listOf("mode nuit","mode clair","dark mode","light mode","الوضع الداكن","الوضع الفاتح","langue","language","اللغة").forEachIndexed{i,w->
       if(words.contains(w))Log.i("WmLabCode","WM_WORD_"+i)
     }
   }
   if(c.start(16000,AudioFormat.ENCODING_PCM_16BIT,1)==TextToSpeech.SUCCESS)c.audioAvailable(ByteArray(1600),0,1600)
   c.done()
 }
}