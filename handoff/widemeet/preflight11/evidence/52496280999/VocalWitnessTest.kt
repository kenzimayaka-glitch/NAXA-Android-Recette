package cm.naxa.widemeet
import android.os.*
import kotlinx.coroutines.*
import org.json.JSONObject
import org.junit.Test
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.*

class VocalWitnessTest {
 private fun stamp()=SystemClock.elapsedRealtimeNanos()
 private fun printRun(code:Int,raw:List<Long>,delivered:Int,wall:Long){
  val values=raw.sorted()
  fun percentile(p:Double)=values[ceil(p*values.size).toInt()-1]/1000L
  android.util.Log.i("WMDELTA","WM_METRIC $code "+listOf(raw.size,delivered,percentile(.50),percentile(.95),values.last()/1000L,wall/1000L).joinToString(" "))
 }
 @Test fun measureReceiptAndEndOfWindowFloor()=runBlocking{
  check(Build.HARDWARE in setOf("ranchu","goldfish"))
  check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
  val s=syntheticPushLease()
  val id=UUID.randomUUID().toString()
  val recording=UUID.randomUUID().toString()
  suspend fun sample(index:Int,lag:Long,ttl:Int,valid:()->Boolean):SpeechRead{
   return readLiveSpeech(s,id,"en",valid){p->
    check(p.getJSONObject("data").getString("room_id")==id)
    val body=JSONObject().put("recording_id",recording).put("start_ms",index*1000L)
     .put("end_ms",index*1000L+450).put("ttl_ms",ttl).put("status","ready")
     .put("source_language","fr").put("language","en").put("fallback",false).put("uncertain",false)
     .put("text","Synthetic clock sample")
    if(lag>0)delay(lag)
    JSONObject(body.toString())
   }
  }
  repeat(10){check(sample(it,0,4000){true}.window!=null)}
  for((code,lag,ttl) in listOf(Triple(201,0L,4000),Triple(202,80L,4000),Triple(203,120L,50))){
   val start=stamp()
   val raw=mutableListOf<Long>()
   val keys=mutableSetOf<String>()
   repeat(32){i->
    val t0=stamp()
    val out=sample(i,lag,ttl){true}
    raw.add(stamp()-t0)
    if(out.window!=null)check(keys.add(out.window.key))
   }
   printRun(code,raw,keys.size,stamp()-start)
   check(keys.size==if(lag<ttl)32 else 0)
  }
  val hits=AtomicInteger()
  val start=stamp()
  val times=coroutineScope{
   List(4){r->async(Dispatchers.Default){
    List(12){i->
     val t0=stamp()
     if(sample(r*100+i,80L,4000){true}.window!=null)hits.incrementAndGet()
     stamp()-t0
    }
   }}.awaitAll().flatten()
  }
  printRun(204,times,hits.get(),stamp()-start)
  check(hits.get()==48)
  val active=java.util.concurrent.atomic.AtomicBoolean(true)
  val change=launch{delay(40);active.set(false)}
  val refusal=runCatching{sample(999,165L,4000){active.get()}}.exceptionOrNull()
  change.join()
  check(refusal is IllegalArgumentException && refusal.message=="request_rejected")
 }
}
