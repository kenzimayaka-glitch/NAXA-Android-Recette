package cm.naxa.probe

import android.app.Activity
import android.app.Application
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.*
import android.util.Log
import android.view.*
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.semantics.*
import java.util.concurrent.atomic.AtomicBoolean

// This class is compiled only in the isolated, non-distributable measurement application.
class Probe:Application(), Application.ActivityLifecycleCallbacks {
    private val zero=android.os.Process.getStartUptimeMillis()
    private fun ms()=SystemClock.uptimeMillis()-zero
    private fun cpu()=Debug.threadCpuTimeNanos()/1000000L
    private var app=0L
    private var created=0L
    private var started=0L
    private var resumed=0L
    private var createdCpu=0L
    private var startCpu=0L
    private var resumeCpu=0L
    private val frameOnce=AtomicBoolean()
    private var drawn=false
    private var drawTime=0L
    private fun out(s:String){Log.i("WmCold","WM9 "+android.os.Process.myPid()+" "+s)}
    override fun onCreate(){
        super.onCreate()
        app=ms()
        check(packageName=="cm.naxa.widemeet.measure" && Build.HARDWARE in setOf("ranchu","goldfish"))
        check(applicationInfo.flags and ApplicationInfo.FLAG_TEST_ONLY!=0)
        check(applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE==0)
        check(checkSelfPermission("android.permission.INTERNET")==PackageManager.PERMISSION_DENIED)
        registerActivityLifecycleCallbacks(this)
    }
    override fun onActivityCreated(a:Activity,state:Bundle?){
        created=ms()
        createdCpu=cpu()
        check(a.javaClass.name=="cm.naxa.widemeet.MainActivity" && state==null)
    }
    override fun onActivityStarted(a:Activity){started=ms();startCpu=cpu()}
    override fun onActivityResumed(a:Activity){
        resumed=ms()
        resumeCpu=cpu()
        check(a.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE!=0)
        val v=a.window.decorView
        val h=HandlerThread("wm-frames").apply { start() }
        a.window.addOnFrameMetricsAvailableListener({_,f,missed->
            if(frameOnce.compareAndSet(false,true)){
                val data=listOf(FrameMetrics.FIRST_DRAW_FRAME,FrameMetrics.TOTAL_DURATION,FrameMetrics.INPUT_HANDLING_DURATION,
                   FrameMetrics.ANIMATION_DURATION,FrameMetrics.LAYOUT_MEASURE_DURATION,FrameMetrics.DRAW_DURATION,
                   FrameMetrics.SYNC_DURATION,FrameMetrics.COMMAND_ISSUE_DURATION,FrameMetrics.SWAP_BUFFERS_DURATION)
                out("F "+missed+" "+data.joinToString(" "){f.getMetric(it).toString()})
            }
        },Handler(h.looper))
        v.viewTreeObserver.addOnDrawListener {
            if(!drawn){
                drawn=true
                drawTime=ms()
                val wall=listOf(app,created,started,resumed,drawTime)
                val thread=listOf(createdCpu,startCpu,resumeCpu,cpu())
                v.post {
                    out("D "+(wall+thread).joinToString(" "))
                    inspect(v,0)
                }
            }
        }
    }
    // Inspect only tag membership after traversal, without screenshots, labels or tree export.
    @OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
    private fun inspect(v:View,attempt:Int){
        val tags=mutableSetOf<String>()
        fun visit(n:SemanticsNode){
            n.config.getOrNull(SemanticsProperties.TestTag)?.let{tags.add(it)}
            n.children.forEach{visit(it)}
        }
        fun walk(x:View){
            if(x is RootForTest)visit(x.semanticsOwner.unmergedRootSemanticsNode)
            if(x is ViewGroup)for(i in 0 until x.childCount)walk(x.getChildAt(i))
        }
        walk(v)
        val mask=listOf("wm-login","wm-entry-photo-join","wm-signin-logo","wm-auth-language","start01-family")
            .foldIndexed(0){index,n,tag->if(tag in tags)n or (1 shl index) else n}
        if(attempt==0)out("A "+ms()+" "+mask)
        if(mask==15 || attempt>=80)out("R "+ms()+" "+mask+" "+attempt)
        else v.postDelayed({inspect(v,attempt+1)},50L)
    }
    override fun onActivityPaused(a:Activity){}
    override fun onActivityStopped(a:Activity){}
    override fun onActivityDestroyed(a:Activity){}
    override fun onActivitySaveInstanceState(a:Activity,b:Bundle){}
}
