package cm.naxa.widemeet.test
import android.speech.tts.*
import android.media.AudioFormat
import android.app.Activity
import android.util.Log
class Wake:Activity(){ override fun onResume(){super.onResume();finish()} }
class LabSpeech:TextToSpeechService(){
 override fun onIsLanguageAvailable(lang:String?,country:String?,variant:String?)=TextToSpeech.LANG_AVAILABLE
 override fun onLoadLanguage(lang:String?,country:String?,variant:String?)=TextToSpeech.LANG_AVAILABLE
 override fun onGetLanguage()=arrayOf("eng","USA","")
 override fun onStop(){}
 override fun onSynthesizeText(r:SynthesisRequest,c:SynthesisCallback) {
   val id=packageManager.getApplicationInfo("com.android.talkback",0).uid
   if(r.callerUid==id) {
     val words=r.charSequenceText.toString().lowercase()
     listOf("mode nuit","mode clair","dark mode","light mode","الوضع الداكن","الوضع الفاتح","langue","language","اللغة").forEachIndexed{i,w->
       if(words.contains(w))Log.i("WmLabCode","WM_WORD_"+i)
     }
   }
   if(c.start(16000,AudioFormat.ENCODING_PCM_16BIT,1)==TextToSpeech.SUCCESS)c.audioAvailable(ByteArray(320),0,320)
   c.done()
 }
}