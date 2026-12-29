package com.jobly.android

import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.geometry.Rect
import androidx.compose.foundation.layout.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.BitmapFactory
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.*
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.*

/** One token per cold process. Never gates the destination, the splash or a request. */
internal class StartTicket : androidx.lifecycle.DefaultLifecycleObserver {
    override fun onPause(owner:androidx.lifecycle.LifecycleOwner) { finish() }
    override fun onDestroy(owner:androidx.lifecycle.LifecycleOwner) { finish() }
    companion object {
        private val unused = AtomicBoolean(true)
        fun claim(restored:Boolean): StartTicket? =
            if (unused.getAndSet(false) && !restored) StartTicket() else null
        fun allowed(c:Context) = ValueAnimator.areAnimatorsEnabled() &&
            c.getSystemService(AccessibilityManager::class.java)?.isTouchExplorationEnabled != true
    }
    var anchor:Rect?=null
    var lastFrameMs=0L; private set
    fun sample(dt:Long){lastFrameMs=dt/1_000_000L}
    var active by mutableStateOf(true)
        private set
    @Volatile private var art: StartArt? = null
    @Synchronized fun finish() { active = false; art = null }
    fun prepare(context:Context) {
        if (!active || !allowed(context)) return
        fun load(id:Int) = BitmapFactory.decodeResource(context.resources,id,
            BitmapFactory.Options().apply { inScaled=false })?.asImageBitmap()
        // Resource decode runs on a background dispatcher. Never wait for it.
        val decoded = try {
            StartArt(load(R.drawable.jobly_start_family) ?: return,
                load(R.drawable.jobly_start_jour) ?: return, load(R.drawable.jobly_start_nuit) ?: return)
        } catch (_:RuntimeException) { return }
        synchronized(this) { if (active) art=decoded }
    }
    fun peek()=art
}
internal class StartArt(val atlas: ImageBitmap, val day: ImageBitmap, val night: ImageBitmap)
private class Brand(val id:String, val x:Int, val y:Int, val width:Int, val plane:Int,
                    l:Int, t:Int, w:Int, h:Int) {
    val origin=IntOffset(l,t)
    val extent=IntSize(w,h)
    val ratio=h.toFloat()/w
}
private val family=arrayOf(
    Brand("naxa+", 231, 236, 226, 1, 236, 881, 226, 43),
    Brand("naxa-tv", 541, 160, 244, 1, 2, 703, 244, 101),
    Brand("naxa-services", 842, 233, 247, 1, 2, 808, 247, 69),
    Brand("widemeet", 857, 529, 255, 1, 501, 808, 255, 57),
    Brand("campus237", 938, 754, 133, 1, 2, 571, 133, 128),
    Brand("cotiz", 951, 1020, 111, 1, 590, 2, 111, 146),
    Brand("vigil", 891, 1290, 142, 1, 412, 423, 142, 140),
    Brand("bootik", 792, 1517, 225, 1, 643, 703, 225, 75),
    Brand("suite", 532, 1613, 150, 1, 653, 571, 150, 124),
    Brand("loyable", 266, 1512, 230, 1, 2, 881, 230, 53),
    Brand("zipple", 162, 1314, 134, 1, 452, 2, 134, 148),
    Brand("grillad", 119, 1035, 137, 1, 807, 571, 137, 115),
    Brand("agricolte", 139, 765, 127, 1, 780, 423, 127, 131),
    Brand("naxa-rh", 203, 523, 244, 1, 253, 808, 244, 60),
    Brand("naxa360", 522, 466, 274, 2, 365, 703, 274, 89),
    Brand("naxa-finance", 343, 675, 218, 2, 558, 423, 218, 139),
    Brand("naxa-logistics", 721, 661, 213, 2, 195, 423, 213, 142),
    Brand("naxa-btp", 662, 1356, 185, 2, 705, 2, 185, 146),
    Brand("my-naxa", 385, 1355, 241, 2, 760, 808, 241, 54),
    Brand("naxa-collect", 303, 1112, 189, 2, 2, 423, 189, 144),
    Brand("kiosko", 793, 1111, 107, 2, 250, 703, 107, 100),
    Brand("jobly", 540, 1127, 207, 3, 2, 2, 132, 119),
    Brand("naxa", 540, 892, 501, 0, 139, 571, 510, 127)
)
private fun phase(t:Float, a:Float, b:Float):Float {
    val x=((t-a)/(b-a)).coerceIn(0f,1f)
    return x*x*x*(10f+x*(-15f+6f*x))
}
private fun mix(a:Float,b:Float,t:Float)=a+(b-a)*t

/** START-01. The overlaid surface has neither pointer input nor a focus target.
 * Only initial session resolution owns it. Frame sampling never extends that scope. */
@Composable internal fun FamilyLaunch(
    ticket:StartTicket, dark:Boolean, modifier:Modifier, focus:String="jobly"
) {
    val ctx=androidx.compose.ui.platform.LocalContext.current
    val chosen=remember(focus) { family.firstOrNull { it.id==focus && it.plane==3 } } ?: return
    if(!ticket.active) return
    // Do not pop in over a form which has already been displayed.
    val art=ticket.peek() ?: return
    val clock=remember(ticket) { mutableFloatStateOf(0f) }
    val cut=remember { Path() }
    val duration=1500L
    LaunchedEffect(ticket) {
        val start=withFrameNanos { it }
        while(ticket.active) {
            val dt=withFrameNanos { it-start }
            ticket.sample(dt)
            if(dt>=duration*1_000_000L || !StartTicket.allowed(ctx)) {
                ticket.finish()
                break
            }
            clock.floatValue=dt/(duration*1_000_000f)
        }
    }
    Canvas(modifier.testTag("start01-family")) {
        if (!ticket.active || size.width>size.height) return@Canvas
        val t=clock.floatValue
        val zoom=phase(t,.483f,.713f)
        val land=phase(t,.702f,1f)
        val reveal=phase(t,.702f,.998f)
        val scale=min(size.width/1080f,size.height/1920f)
        val ox=(size.width-1080f*scale)*.5f
        val oy=(size.height-1920f*scale)*.5f
        val field=if(dark) art.night else art.day
        val f=1+.035f*(1-phase(t,0f,.46f))+.115f*zoom+.53f*phase(t,.625f,.938f)
        val fw=(size.width*f).roundToInt()
        val fh=(size.height*f).roundToInt()
        fun DrawScope.relief() {
            drawImage(field,dstOffset=IntOffset(((size.width-fw)*.5f).roundToInt(),
                ((size.height-fh)*.49f).roundToInt()),dstSize=IntSize(fw,fh),filterQuality=FilterQuality.Low)
        }
        if (reveal<=0f) relief() else {
            // The current Jobly career photograph and the real form remain underneath.
            cut.reset(); cut.moveTo(0f,0f)
            for (i in 0..32) {
                val x=i/32f
                cut.lineTo(x*size.width,(2292f-2500f*reveal-58*x-90*sin(x*3.375f))*size.height/1920f)
            }
            cut.lineTo(size.width,0f);cut.close()
            clipPath(cut) { relief() }
        }
        fun mark(b:Brand,cx:Float,cy:Float,width:Float,amount:Float) {
            if(amount<.012f) return
            val w=width*scale
            val h=w*b.ratio
            drawImage(art.atlas,srcOffset=b.origin,srcSize=b.extent,
                dstOffset=IntOffset((ox+cx*scale-w/2).roundToInt(),(oy+cy*scale-h/2).roundToInt()),
                dstSize=IntSize(max(1,w.roundToInt()),max(1,h.roundToInt())),
                alpha=amount.coerceIn(0f,1f),filterQuality=FilterQuality.Low)
        }
        family.forEachIndexed { i,b ->
            if(b!==chosen && b.plane!=0) {
                val outer=b.plane==1
                val d=.064f*(.5f+.5f*cos(i*1.83f))+(if(outer) .038f else 0f)
                val onset=phase(t,.07f+d,.251f+d)
                val exit=if(!outer) phase(t,.433f+d*.33f,.563f+d*.27f)
                    else phase(t,.459f+d*.38f,.631f+d*.42f)
                val depth=(1-onset)*(if(outer) .051f else .097f)-exit*.076f+(.47f-t)*.047f*b.plane
                val tang=(1-onset)*15+(t-.43f)*9*b.plane-exit*5
                mark(b,b.x+(b.x-540)*depth-(b.y-940)/820f*tang,
                    b.y+(b.y-940)*depth+(b.x-540)/460f*tang,
                    b.width*(.77f+.23f*onset-.29f*exit),onset*(1-exit))
            }
        }
        val parent=phase(t,0f,.16f)
        val out=phase(t,.428f,.562f)
        mark(family.last(),540f,892+31*(1-parent)-98*out,501+55*(1-phase(t,0f,.36f))-100*out,
            (.84f+.16f*parent)*(1-out))
        val emerge=phase(t,.091f,.301f)
        val arc=sin(PI.toFloat()*land)
        // Exact inset of the J inside the supplied 400 × 120 wordmark. The brand is never mirrored.
        val anchor=ticket.anchor
        val tx=if(anchor==null)540f else (anchor.left+anchor.width*66f/400f-ox)/scale
        val ty=if(anchor==null)811f else (anchor.top+anchor.height*60.5f/120f-oy)/scale
        val targetWidth=if(anchor==null)207f else anchor.width*132f/400f/scale
        val w=mix(chosen.width*(.79f+.21f*emerge),min(445f,430f/chosen.ratio),zoom)
        mark(chosen,mix(mix(chosen.x.toFloat(),540f,zoom),tx,land)+52*arc,
            mix(mix(chosen.y+23*(1-emerge),811f,zoom),ty,land)-36*arc,
            mix(w,targetWidth,land),emerge*(if(anchor==null)1f-land else 1f))
    }
}

internal val LocalStartAnchor=staticCompositionLocalOf<StartTicket?>{null}
internal val LocalStartTicket=staticCompositionLocalOf<StartTicket?>{null}

internal fun Modifier.joblyAnchor(ticket:StartTicket?):Modifier =
    if(ticket==null) this else onGloballyPositioned { coordinates ->
        val bounds=coordinates.boundsInRoot()
        if(ticket.active && bounds.width>0f && bounds.height>0f)ticket.anchor=bounds
    }

/** No interception. A tap still reaches the same underlying control. */
@Composable internal fun JoblyStartHost(ticket:StartTicket?,dark:Boolean,content:@Composable ()->Unit){
    val ctx=androidx.compose.ui.platform.LocalContext.current
    val allow=LocalAlphaMotion.current
    val enabled=remember(ticket){ticket!=null && allow && StartTicket.allowed(ctx) && ticket.peek()!=null}
    if(!enabled || !allow)SideEffect{ticket?.finish()}
    val active=if(enabled && allow && ticket?.active==true)ticket else null
    val modifier=if(active==null) Modifier else Modifier.pointerInput(active){
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed=false,pass=PointerEventPass.Initial)
            active.finish()
        }
    }
    Box(Modifier.fillMaxSize().then(modifier)){
        CompositionLocalProvider(LocalStartAnchor provides active){content()}
        if(active!=null)FamilyLaunch(active,dark,Modifier.matchParentSize())
    }
}
