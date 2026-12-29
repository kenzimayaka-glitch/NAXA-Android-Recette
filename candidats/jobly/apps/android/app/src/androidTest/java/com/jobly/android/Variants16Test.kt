package com.jobly.android
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import kotlinx.coroutines.*
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.SemanticsProperties

class Variants16Test {
    @get:Rule val ui=createComposeRule()
    private val context get()=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var root:android.view.View
    private lateinit var hostContext:android.content.Context
    private fun capture(tag:String){
            check(BuildConfig.DEBUG);ui.waitForIdle();Thread.sleep(400)
            val api=android.os.Build.VERSION.SDK_INT
            val window=ui.runOnIdle{

                var c:android.content.Context=hostContext
                while(c is android.content.ContextWrapper && c !is android.app.Activity)c=c.baseContext
                val win=(c as android.app.Activity).window
                check(win.decorView===root && (win.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE)==0)
                win
            }
            val pos=IntArray(2)

            val screenshot=android.graphics.Bitmap.createBitmap(root.width,root.height,android.graphics.Bitmap.Config.ARGB_8888)
            val latch=java.util.concurrent.CountDownLatch(1)
            var result=-1
            val stamp=java.time.Instant.now()
            ui.runOnIdle{
                check((window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE)==0)
                android.view.PixelCopy.request(window,screenshot,{code->result=code;latch.countDown()},android.os.Handler(android.os.Looper.getMainLooper()))
            }
            check(latch.await(10,java.util.concurrent.TimeUnit.SECONDS))
            check(result==android.view.PixelCopy.SUCCESS)
            val dest=java.io.File(context.filesDir,tag+".png")
            dest.outputStream().use{check(screenshot.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it))}

            log("capture "+tag+" "+stamp)
            screenshot.recycle()
        }


    private fun log(s:String){android.util.Log.i("JiaQa","JU_V16 "+s)}
    private val dark=mutableStateOf(false)
    private val scale=mutableStateOf(1f)
    private val move=mutableStateOf(true)
    private val lang=mutableStateOf("fr")
    private val opened=mutableListOf<String>()
    @Composable private fun Scene(content:@Composable (DeskLanguage)->Unit){
        root=LocalView.current.rootView
        hostContext=LocalContext.current
        val density=LocalDensity.current.density
        val t=DeskLanguage(lang.value=="en",lang.value=="ar")
        val sink=remember{object:UriHandler{override fun openUri(uri:String){opened.add(uri)}}}
        CompositionLocalProvider(LocalLayoutDirection provides if(t.arabic)LayoutDirection.Rtl else LayoutDirection.Ltr,
            LocalDensity provides Density(density,scale.value), LocalUriHandler provides sink){
            AlphaDesignTheme(if(dark.value)"dark" else "light",motion=move.value){
                Surface(Modifier.fillMaxSize()){content(t)}
            }
        }
    }
    private fun back(){
        ui.runOnIdle{
            var c:android.content.Context=hostContext
            while(c is android.content.ContextWrapper && c !is androidx.activity.ComponentActivity)c=c.baseContext
            (c as androidx.activity.ComponentActivity).onBackPressedDispatcher.onBackPressed()
        }
        ui.waitForIdle()
    }
    @Test fun sourceCard(){
        val link="https://jobicy.com/jobs/test-role"
        val item=JSONObject().put("title","Contrôle de stock").put("companyName","Atelier test")
            .put("sourcePlatform","Jobicy").put("sourceUrl",link).put("countryCode","CM")
            .put("location","Cameroun").put("remoteMode","REMOTE").put("applicationReady",false)
            .put("sourcePublishedAt","2026-12-28T12:00:00Z").put("deadline","2027-01-01T00:00:00Z")
        val closed=mutableStateOf(false)
        ui.setContent{Scene{t->
            Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(18.dp)){
                TalentOfferContent(item,item,t,"discovery",closed.value){!closed.value}
            }
        }}
        for(l in listOf("fr","en","ar")){
            ui.runOnIdle{lang.value=l;dark.value=l!="fr";scale.value=if(l=="ar")2f else 1f}
            val origin=if(l=="ar")"المصدر" else "Source"
            ui.onNodeWithText(origin+" · Jobicy").performScrollTo().assertIsDisplayed()
            ui.onNodeWithTag("offer-external-apply").assertDoesNotExist()
            ui.onNodeWithTag("desk-apply").assertDoesNotExist()
            val action=ui.onNodeWithTag("offer-source")
            action.performScrollTo().assertIsDisplayed()
            if(l=="fr")capture("source")
            if(l=="ar")capture("sourceRTL")
            action.performClick()
            ui.onNodeWithText(when(l){"ar"->"إلغاء";"en"->"Cancel";else->"Annuler"}).performClick()
            check(opened.isEmpty())
            log("attribution "+l+" cancel noNativeApply")
        }
        ui.onNodeWithTag("offer-source").performClick()
        ui.onNodeWithText("فتح").performClick()
        ui.runOnIdle{check(opened==listOf(link));closed.value=true}
        ui.onNodeWithTag("offer-source").assertIsNotEnabled()
        log("exact partner URL intercepted locally; expired disabled")
    }
    @Test fun depth(){
        val phase=mutableStateOf(0)
        val stack=mutableStateOf(listOf(Desk.HOME))
        val ink=android.graphics.Bitmap.createBitmap(180,240,android.graphics.Bitmap.Config.ARGB_8888)
        val canvas=android.graphics.Canvas(ink)
        val paint=android.graphics.Paint().apply{color=android.graphics.Color.rgb(255,208,0)}
        canvas.drawCircle(90f,122f,68f,paint)
        paint.color=android.graphics.Color.rgb(10,50,106)
        canvas.drawRoundRect(48f,80f,132f,164f,14f,14f,paint)
        paint.color=android.graphics.Color.WHITE
        canvas.drawCircle(90f,122f,16f,paint)
        val probe=ink.asImageBitmap()
        var hits=0
        lang.value="en"
        ui.setContent{Scene{
            WorkspaceNavigation(stack.value,{stack.value=stack.value.dropLast(1)}){desk->
                if(desk==Desk.HOME)NativeTalentHomeScreen(NativeTalentHomeData(firstName="QA",completion=73,applications=2,offers=4,
                    portraitLoading=phase.value==1,portraitFailed=phase.value==0,
                    portrait=if(phase.value==2)probe else null,cutout=phase.value==2),lang.value,
                    {route->check(route=="/jobs");hits++;stack.value=listOf(Desk.HOME,Desk.JOBS)},{},{},
                    onRetry={phase.value=1})
                else Text("QA",Modifier.testTag("destination"))
            }
        }}
        ui.onNodeWithText("Retry loading portrait").performScrollTo().performClick()
        ui.onNodeWithText("Loading portrait…").assertExists()
        ui.onNodeWithTag("portrait-layer").assertDoesNotExist()
        ui.runOnIdle{phase.value=2}
        ui.mainClock.advanceTimeBy(1200)
        val portrait=ui.onNodeWithTag("portrait-layer")
        portrait.assertIsDisplayed()
        val b=portrait.fetchSemanticsNode().boundsInRoot
        val text=ui.onNodeWithTag("talent-explore").fetchSemanticsNode().boundsInRoot
        check(b.left>=text.right-1f && b.width>0f)
        log("retry loading LTR right portrait x="+b.left+" buttonRight="+text.right)
        capture("mask")
        ui.runOnIdle{move.value=false;lang.value="ar";dark.value=true;scale.value=2f}
        portrait.performScrollTo().assertIsDisplayed()
        ui.onNodeWithContentDescription("صورتك الشخصية").assertExists()
        capture("maskRTL")
        ui.onNodeWithTag("talent-explore").performScrollTo().performClick()
        ui.onNodeWithTag("destination").assertExists()
        back()
        ui.onNodeWithTag("portrait-layer").assertExists()
        ui.runOnIdle{check(hits==1);move.value=true;scale.value=1f}
        ui.onNodeWithTag("talent-explore").performScrollTo().performClick()
        ui.onNodeWithTag("destination").assertExists()
        back()
        ui.onNodeWithTag("portrait-layer").assertExists()
        ui.runOnIdle{check(hits==2);phase.value=3}
        ui.onNodeWithTag("portrait-layer").assertDoesNotExist()
        log("rtl 200 reduced; animated RTL push pop; absent ok")
    }
    @Test fun coach(){
        val wire=object:JoblyTransport{
            override suspend fun request(path:String,method:String,body:JSONObject?,bearer:String):JSONObject{
                if(path=="/auth/username/login")return JSONObject().put("access_token","test")
                check(bearer=="test" && method=="GET")
                if(path=="/me")return JSONObject().put("user",JSONObject().put("authUserId","u1").put("role","recruiter"))
                check(path=="/jia/conversations?ecosystem=RECRUITER")
                return JSONObject().put("messages",org.json.JSONArray())
            }
        }
        val session=JoblySession(wire)
        runBlocking{session.login("fixture","local","recruiter")}
        val file=java.io.File(context.filesDir,"bench.glb")
        val digest=java.security.MessageDigest.getInstance("SHA-256").digest(file.readBytes()).joinToString(""){"%02x".format(it)}
        val assets=listOf(JiaAsset("C01",digest){file.inputStream()})
        val show=mutableStateOf(true)
        lang.value="ar";dark.value=true
        ui.setContent{Scene{t->CompositionLocalProvider(LocalJiaBench provides assets,LocalJiaBenchTime provides 2400L){
            if(show.value)RecruiterJia(session,t,{show.value=false},{error("expired")})
        }}}
        ui.waitUntil(30000){ui.onAllNodesWithTag("jia-live").fetchSemanticsNodes().isNotEmpty()}
        ui.onNodeWithContentDescription("J’IA، مستشارة التوظيف").assertIsDisplayed()
        fun find(v:android.view.View):JiaStage?{
            if(v is JiaStage)return v
            if(v is android.view.ViewGroup)for(i in 0 until v.childCount)find(v.getChildAt(i))?.let{return it}
            return null
        }
        val stage=ui.runOnIdle{checkNotNull(find(root))}
        ui.waitUntil(45000){stage.lastError || stage.frames>14 && stage.presented>=6}
        check(!stage.lastError && !stage.daylight)
        val sample=ui.runOnIdle{checkNotNull(stage.getBitmap(96,96))}
        val pixels=IntArray(96*96)
        sample.getPixels(pixels,0,96,0,0,96,96);sample.recycle()
        val colors=pixels.filter{it ushr 24>128}.distinct().size
        val clear=pixels.count{it ushr 24==0}
        log("dark recruiter rtl frames="+stage.frames+" buffers="+stage.presented+" colors="+colors+" clear="+clear)
        check(colors>24 && clear>128)
        capture("coachRTL")
        ui.runOnIdle{move.value=false;scale.value=2f}
        ui.onNodeWithTag("recruiter-question").performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("jia-ask").performScrollTo().assertIsNotEnabled()
        ui.runOnIdle{check(!stage.motion)}
        back()
        ui.onNodeWithTag("jia-live").assertDoesNotExist()
        ui.runOnIdle{check(!show.value && !stage.isAttachedToWindow)}
        log("200 reduced send disabled no prompt back detached")
    }

    @Test fun navInsets(){
        val ink=android.graphics.Bitmap.createBitmap(180,240,android.graphics.Bitmap.Config.ARGB_8888)
        val canvas=android.graphics.Canvas(ink)
        val paint=android.graphics.Paint().apply{color=android.graphics.Color.rgb(255,208,0)}
        canvas.drawCircle(90f,122f,68f,paint)
        paint.color=android.graphics.Color.rgb(10,50,106)
        canvas.drawRoundRect(48f,80f,132f,164f,14f,14f,paint)
        paint.color=android.graphics.Color.WHITE
        canvas.drawCircle(90f,122f,16f,paint)
        val probe=ink.asImageBitmap()

        lateinit var owner:android.view.View
        move.value=false
        lang.value="en"
        ui.setContent{Scene{
            owner=LocalView.current
            WorkspaceNavigation(listOf(Desk.HOME),{}){
                NativeTalentHomeScreen(NativeTalentHomeData(firstName="QA",completion=73,applications=2,offers=4,
                    portrait=probe,cutout=true),lang.value,{},{},{},
                    modifier=Modifier.safeDrawingPadding().imePadding().clipToBounds().testTag("native-talent-direct"),onClose={})
            }
        }}
        for(locale in listOf("en","ar")){
            ui.runOnIdle{lang.value=locale;dark.value=locale=="ar";scale.value=if(locale=="ar")2f else 1f}
            ui.onNodeWithTag("portrait-layer").performScrollTo().assertIsDisplayed()
            val tabs=ui.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role,androidx.compose.ui.semantics.Role.Tab))
            tabs.assertCountEquals(5)
            val rects=tabs.fetchSemanticsNodes().map{it.boundsInRoot}
            val max=rects.maxOf{it.bottom}
            val low=rects.minOf{it.top}
            val range=ui.runOnIdle{
                val offset=IntArray(2)
                owner.getLocationInWindow(offset)
                val bottom=checkNotNull(androidx.core.view.ViewCompat.getRootWindowInsets(root))
                    .getInsets(androidx.core.view.WindowInsetsCompat.Type.navigationBars()).bottom
                Triple(offset[1],bottom,root.height)
            }
            log("insets "+locale+" tabs="+rects.size+" root="+range.third+" origin="+range.first+
                " bar="+range.second+" top="+low+" last="+max)
            check(rects.all{it.width>0f && it.height>0f} && max+range.first<=range.third-range.second+1)
            check(rects.sortedBy{it.left}.zipWithNext().all{(a,b)->a.right<=b.left+1})
            capture(if(locale=="en")"bounds" else "boundsRTL")
        }
    }

    @Test fun refreshControls(){
        val image=android.graphics.Bitmap.createBitmap(48,64,android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
        var model by mutableStateOf(NativeTalentHomeData(portrait=image,completion=22))
        var retry=0
        val routes=mutableListOf<String>()
        move.value=false
        lang.value="en"
        ui.setContent{Scene{
            NativeTalentHomeScreen(model,lang.value,{routes.add(it)},{},{},
                modifier=Modifier.safeDrawingPadding().imePadding().clipToBounds(),onRetry={retry++})
        }}
        ui.onNodeWithTag("portrait-layer").assertExists()
        ui.runOnIdle{model=model.copy(portraitLoading=true)}
        ui.onNodeWithTag("portrait-layer").assertDoesNotExist()
        ui.onNodeWithText("Loading portrait…").assertExists()
        ui.runOnIdle{model=model.copy(portraitLoading=false,portraitFailed=true)}
        ui.onNodeWithTag("portrait-layer").assertDoesNotExist()
        ui.onNodeWithText("Retry loading portrait").performScrollTo().performClick()
        ui.runOnIdle{assertEquals(1,retry);model=model.copy(portraitFailed=false,completion=88)}
        ui.onNodeWithTag("portrait-layer").assertExists()
        ui.onNodeWithText("88%",useUnmergedTree=true).performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("22%",useUnmergedTree=true).assertDoesNotExist()
        ui.runOnIdle{model=model.copy(completion=null)}
        ui.onNodeWithTag("talent-profile-progress",useUnmergedTree=true).assertDoesNotExist()
        ui.onNodeWithContentDescription("More options").performScrollTo().assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription,"Collapsed")).performClick()
        ui.onNodeWithTag("menu/talent/profile").assertIsDisplayed().performClick()
        ui.waitForIdle()
        ui.runOnIdle{assertEquals(listOf("/talent/profile"),routes);lang.value="ar";scale.value=2f;dark.value=true}
        ui.onNodeWithContentDescription("فتح التنقل").performScrollTo().performClick()
        ui.onNodeWithTag("drawer/communities").performScrollTo().performClick()
        ui.runOnIdle{assertEquals(listOf("/talent/profile","/communities"),routes)}
        ui.onNodeWithContentDescription("خيارات أخرى").performClick()
        ui.onNodeWithText("ADMIN").assertDoesNotExist()
        ui.onNodeWithTag("menu/talent/settings").performScrollTo().performClick()
        ui.runOnIdle{assertEquals("/talent/settings",routes.last())}
        log("refresh stale excluded retry=1 profile 22 to 88 to unavailable menus EN AR200 no admin")
    }

    @Test fun recommendation(){
        val routes=mutableListOf<String>()
        val submitted=mutableListOf<String>()
        val original=NativeTalentOffer("qa_1","discovery","Coordination logistique","Atelier QA","Douala",null)
        var job by mutableStateOf(original)
        lang.value="fr";move.value=false
        ui.setContent{Scene{
            NativeTalentHomeScreen(NativeTalentHomeData(recommendations=listOf(job)),lang.value,{routes.add(it)},{submitted.add(it)},{},
                modifier=Modifier.safeDrawingPadding().imePadding().clipToBounds())
        }}
        val field=ui.onNodeWithTag("talent-query")
        field.performScrollTo().performTextReplacement("x".repeat(199)+"🚀")
        field.assertTextContains("x".repeat(199))
        field.performClick().performTextReplacement("   achats  ")
        field.performImeAction()
        ui.runOnIdle{assertEquals(listOf("achats"),submitted)}
        field.assertIsNotFocused()
        val card=ui.onNodeWithTag("home-recommendation")
        card.performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Compatibilité",useUnmergedTree=true).assertDoesNotExist()
        card.performClick()
        ui.runOnIdle{assertEquals(listOf("/jobs/qa_1?source=discovery"),routes);job=job.copy(id="../bad")}
        card.performScrollTo().assertIsNotEnabled()
        ui.runOnIdle{job=job.copy(id="qa_2",source="recruiter",match=0);lang.value="ar";scale.value=2f;dark.value=true}
        ui.onNodeWithContentDescription("التوافق 0%",useUnmergedTree=true).assertExists()
        ui.runOnIdle{job=job.copy(match=100,title="تنسيق الخدمات اللوجستية")}
        val score=ui.onNodeWithContentDescription("التوافق 100%",useUnmergedTree=true)
        score.performScrollTo().assertIsDisplayed()
        capture("matchAR")
        card.performClick()
        ui.runOnIdle{assertEquals("/jobs/qa_2?source=recruiter",routes.last());assertEquals(2,routes.size)}
        log("trim IME focus unicode source discovery recruiter invalid disabled AR200 absent zero 100")
    }

    @Test fun privacyFallback(){
        var closed by mutableStateOf(false)
        lang.value="ar";dark.value=true;scale.value=2f
        ui.setContent{Scene{t->
            if(!closed)NativePublicPage("/legal/privacy",{closed=true},english=t.english,arabic=t.arabic)
        }}
        ui.onNodeWithText("سياسة الخصوصية متاحة هنا بالفرنسية.").assertIsDisplayed()
        capture("noticeAR")
        ui.onNode(hasScrollToIndexAction()).performScrollToIndex(9)
        ui.onNodeWithText("9. Contact et identité du responsable").assertIsDisplayed()
        ui.onNodeWithText("العودة إلى JOBLY →").performClick()
        ui.onNodeWithText("العودة إلى JOBLY →").assertDoesNotExist()
        ui.runOnIdle{assertTrue(closed);lang.value="en";scale.value=1f;dark.value=false;closed=false}
        ui.onNodeWithText("Privacy policy").assertIsDisplayed()
        ui.onNodeWithText("سياسة الخصوصية متاحة هنا بالفرنسية.").assertDoesNotExist()
        ui.onNodeWithText("← Back to JOBLY").performClick()
        ui.runOnIdle{assertTrue(closed)}
        log("privacy FR fallback signalled AR200 section9 return EN no notice return")
    }

    // Original test artwork. No photo, external asset, personal record or contact.
    private fun illustratedSubject():android.graphics.Bitmap{
        val bmp=android.graphics.Bitmap.createBitmap(480,620,android.graphics.Bitmap.Config.ARGB_8888)
        val c=android.graphics.Canvas(bmp)
        val paint=android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        fun tint(v:Int){paint.color=v or 0xff000000.toInt()}
        fun area(v:Int,p:String){tint(v);c.drawPath(checkNotNull(androidx.core.graphics.PathParser.createPathFromPathData(p)),paint)}
        fun disk(v:Int,x:Float,y:Float,r:Float){tint(v);c.drawCircle(x,y,r,paint)}
        val hair=0x24182A
        val skin=0xA45638
        disk(hair,244f,235f,173f)
        for(i in 0..38){
            val a=2.0*Math.PI*i/39
            disk(if(i%4==0)0x332035 else hair,244f+151f*kotlin.math.cos(a).toFloat(),210f+153f*kotlin.math.sin(a).toFloat(),(33+i*19%26).toFloat())
        }
        disk(hair,244f,221f,154f)
        area(0x754033,"M178 277 L303 290 L315 414 L398 445 L340 540 L128 528 L92 449 L167 414 Z")
        area(skin,"M163 340 Q235 452 311 351 L312 416 L360 449 L235 549 L143 443 Z")
        area(0x103A76,"M13 620 L31 492 Q41 451 163 406 L238 498 L316 406 Q425 434 450 493 L475 620 Z")
        area(0xFFF3D4,"M150 422 L176 397 L241 473 L306 399 L332 423 L258 620 L207 620 Z")
        area(0x2981BC,"M44 462 L150 409 L236 620 L58 620 Z")
        area(0x488DCB,"M333 410 L425 457 L433 620 L241 620 Z")
        area(0x174782,"M143 398 L207 540 L232 620 L106 508 L151 497 L96 471 Z")
        area(0x1456A0,"M333 398 L276 538 L248 620 L368 506 L330 498 L382 472 Z")
        disk(0xFFCF25,343f,530f,12f)
        for(x in listOf(122f,357f)){
            disk(skin,x,253f,25f);disk(0xFFD349,x,281f,10f)
        }
        area(skin,"M121 198 Q155 182 193 116 Q247 180 347 178 L341 283 Q324 362 248 379 Q175 376 140 296 Z")
        area(0xC46D44,"M144 206 Q178 189 196 146 Q247 193 332 190 L314 290 Q289 354 244 370 Q180 351 153 277 Z")
        for(x in listOf(194f,286f)){
            c.save();c.translate(x,240f)
            area(0x382034,"M-35 -22 Q-5 -47 32 -25 L26 -20 Q4 -31 -35 -16 Z")
            area(0xFFEDDE,"M-28 4 Q0 -17 26 3 Q0 22 -28 4 Z")
            disk(0x331C29,0f,3f,11f);disk(0xFFF3E7,3f,0f,3f)
            area(hair,"M-30 3 Q1 -25 29 5 Q3 -8 -30 7 Z")
            c.restore()
        }
        area(0x92432D,"M241 245 L223 280 Q234 293 252 282 L238 278 Z")
        area(0x7D233B,"M194 307 Q229 315 284 303 Q244 364 194 307 Z")
        area(0xFFF4E9,"M202 309 Q234 317 279 306 Q243 333 202 309 Z")
        area(0xF48B75,"M222 331 Q244 322 259 329 Q246 339 222 331 Z")
        return bmp
    }

    @Test fun portraitGesture(){
        val bmp=illustratedSubject()
        check(usablePortraitMask(bmp))
        val image=bmp.asImageBitmap()
        val original=IntArray(bmp.width*bmp.height)
        bmp.getPixels(original,0,480,0,0,480,620)
        val partial=original.count{it ushr 24 in 1..254}
        check(partial>100 && original.count{it ushr 24==0}>50000)
        val stack=mutableStateOf(listOf(Desk.HOME))
        val hits=mutableListOf<String>()
        ui.setContent{Scene{t->
            WorkspaceNavigation(stack.value,{stack.value=stack.value.dropLast(1)}){d->
                if(d==Desk.HOME) NativeTalentHomeScreen(
                    NativeTalentHomeData(firstName="QA",portrait=image,cutout=true,offers=0,completion=65,applications=1),lang.value,
                    {r->check(r=="/ai/companion");hits.add(r);stack.value=listOf(Desk.HOME,Desk.JIA)},{},{},
                    modifier=Modifier.safeDrawingPadding().imePadding().clipToBounds())
                else Text("J’IA",Modifier.testTag("qa-arrival"))
            }
        }}
        ui.mainClock.advanceTimeBy(1200)
        val layer=ui.onNodeWithTag("portrait-layer")
        val stage=ui.onNodeWithTag("portrait-stage")
        val scroll=ui.onNodeWithTag("talent-home-scroll")
        // Follow the illustrated subject *after* the paint transform. Its layout box
        // deliberately remains fixed inside portrait-stage during parallax.
        fun relative(tag:String):Float {
            capture(tag)
            val shot=checkNotNull(android.graphics.BitmapFactory.decodeFile(java.io.File(context.filesDir,tag+".png").absolutePath))
            val colors=IntArray(shot.width*shot.height)
            shot.getPixels(colors,0,shot.width,0,0,shot.width,shot.height)
            var mass=0; var moment=0L
            for(i in colors.indices){
                val p=colors[i]
                if((p shr 16 and 255) in 193..199 && (p shr 8 and 255) in 106..112 && (p and 255) in 65..71){
                    moment+=(i/shot.width).toLong()
                    mass++
                }
            }
            shot.recycle()
            val bottom=stage.fetchSemanticsNode().boundsInRoot.bottom
            val offset=scroll.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value()
            log("track "+tag+" mask="+mass+" centroid="+(moment.toFloat()/mass)+" panel="+bottom+" scroll="+offset)
            check(mass>500)
            return moment.toFloat()/mass-bottom
        }
        val a=relative("origin")
        scroll.performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.ScrollBy){it(0f,144f)}
        ui.waitForIdle()
        val b=relative("forward")
        log("subject alpha="+partial+" delta="+(b-a))
        check(b<a-2f && b>=a-46f)
        val distance=scroll.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value()
        check(distance>=140f && kotlin.math.abs((b-a)+distance*.046f)<1.75f)
        scroll.performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.ScrollBy){it(0f,-144f)}
        ui.waitForIdle()
        check(kotlin.math.abs(relative("reverse")-a)<2f)
        ui.onNodeWithText("Parler à J’IA").performScrollTo().assertIsDisplayed().performClick()
        ui.onNodeWithTag("qa-arrival").assertIsDisplayed()
        back()
        layer.assertIsDisplayed()
        ui.runOnIdle{check(hits.size==1);dark.value=true;move.value=false}
        val atRest=relative("stationary")
        scroll.performTouchInput{swipe(center,androidx.compose.ui.geometry.Offset(center.x,center.y-158f),600)}
        ui.waitForIdle()
        val range=scroll.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
        check(range.value()>0f && kotlin.math.abs(relative("reduced")-atRest)<2f)
        val after=IntArray(original.size)
        bmp.getPixels(after,0,480,0,0,480,620)
        check(original.contentEquals(after))
        log("portrait FR forward JIA pop reduced touch stationary original unchanged")
    }

    @Test fun batchCompact(){
        val attempts=mutableListOf<String>()
        val acknowledgements=mutableListOf<String>()
        val offers=listOf("alpha","beta","gamma","partner").map{JobBookmark(
            if(it=="partner")"discovery" else "recruiter",it,
            when(it){"alpha"->"اختبار ١";"beta"->"اختبار ٢";"gamma"->"اختبار ٣";else->"اختبار ٤"},null)}
        var dismissed=false
        val wire=object:JoblyTransport{
            override suspend fun request(path:String,method:String,body:JSONObject?,bearer:String):JSONObject{
                if(path=="/auth/username/login")return JSONObject().put("access_token","demo")
                check(bearer=="demo")
                if(path=="/me")return JSONObject().put("user",JSONObject().put("authUserId","qa").put("role","talent").put("firstName","QA"))
                check(method=="POST")
                val req=checkNotNull(body)
                if(path=="/applications/bulk-check"){
                    check(req.getInt("selectedCount")==3)
                    return JSONObject().put("ok",true).put("selectedCount",3).put("weeklyRemaining",4)
                }
                val key=path.substringAfterLast("/")
                check(path.startsWith("/jobs/") && key in setOf("alpha","beta","gamma"))
                if(req.getString("action")=="prepare")return JSONObject().put("state","READY").put("revision","v1").put("version","2026-12-28T04:00:00Z").put("file","QA.pdf")
                check(req.getString("action")=="apply" && req.getBoolean("consent") && req.getInt("bulkCount")==3)
                attempts.add(key)
                if(key=="beta" && attempts.count{it=="beta"}==1)throw java.io.IOException("offline")
                if(key=="gamma")return JSONObject().put("state","CLOSED")
                return JSONObject().put("state","RECEIVED").put("reference","QA-"+key).put("submittedAt","2026-12-29T00:00:00Z")
            }
        }
        val session=JoblySession(wire)
        runBlocking{session.login("fixture","local","talent")}
        val clock=session.serverTime
        val tick=clock.tick()
        check(clock.observe(tick,tick,java.time.Instant.now().epochSecond*1000L,null,"no-store",null))
        move.value=false;lang.value="ar";scale.value=2f;dark.value=true
        var compact by mutableStateOf(true)
        ui.setContent{Scene{t->
            Column(Modifier.fillMaxSize().safeDrawingPadding()){
                Box(if(compact)Modifier.height(284.dp).fillMaxWidth() else Modifier.fillMaxSize()){
                    ReviewApplications(session,t,offers,{error("expired")},{key,_->acknowledgements.add(key)},{dismissed=true})
                }
            }
        }}
        val submit=ui.onNodeWithTag("confirm-apply")
        ui.onNodeWithTag("result-partner-EXTERNAL").performScrollTo().assertIsDisplayed()
        submit.performScrollTo().assertIsDisplayed()
        check(attempts.isEmpty())
        submit.performClick()
        val summary=ui.onNodeWithTag("review-finished")
        summary.performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("result-gamma-CLOSED").performScrollTo().assertIsDisplayed()
        check(attempts==listOf("alpha","beta","gamma") && acknowledgements==listOf("recruiter:alpha"))
        submit.performScrollTo().assertIsDisplayed().performClick()
        ui.onNodeWithTag("result-beta-RECEIVED").performScrollTo().assertIsDisplayed()
        check(attempts==listOf("alpha","beta","gamma","beta") && acknowledgements==listOf("recruiter:alpha","recruiter:beta"))
        submit.assertDoesNotExist()
        ui.runOnIdle{compact=false;lang.value="fr";scale.value=1f;dark.value=false}
        summary.performScrollTo().assertTextEquals("Envoyées 2 · déjà reçues 0 · à finaliser 1 · échecs 1")
        capture("bilan")
        ui.onNodeWithTag("review-back").assertIsDisplayed().performClick()
        check(dismissed)
        log("compact 284dp AR200 FR 4 selected 3 internal requests 1 retry 2 synthetic receipts 1 closed 1 external untouched")
    }

    @Test fun boardSweep(){
        val rows=listOf("SCREENING","SHORTLISTED").mapIndexed{i,status->
            JSONObject().put("status",status).put("candidateName","QA "+(i+1)).put("jobTitle","تنسيق الخدمات اللوجستية").put("location","Douala")
        }
        val read=mutableListOf<String>()
        lang.value="ar";scale.value=2f;move.value=false
        ui.setContent{Scene{t->
            Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp)){
                RecruiterBoard(rows,t){read.add(it.getString("status"))}
            }
        }}
        val lanes=ui.onNodeWithTag("ats-columns")
        ui.onNodeWithText("الفرز · 1").assertIsDisplayed()
        lanes.performTouchInput{swipeRight()}
        ui.waitForIdle()
        val moved=lanes.fetchSemanticsNode().config[SemanticsProperties.HorizontalScrollAxisRange].value()
        check(moved>0f)
        ui.onNodeWithText("QA 2").performScrollTo().assertIsDisplayed().performClick()
        check(read==listOf("SHORTLISTED"))
        capture("atsRTL")
        lanes.performTouchInput{swipeLeft()}
        ui.waitForIdle()
        check(lanes.fetchSemanticsNode().config[SemanticsProperties.HorizontalScrollAxisRange].value()<moved)
        ui.runOnIdle{lang.value="en";dark.value=true;scale.value=1f;move.value=true}
        ui.onNodeWithText("QA 1").performScrollTo().assertIsDisplayed().performClick()
        check(read==listOf("SHORTLISTED","SCREENING") && rows.first().getString("status")=="SCREENING")
        log("ATS RTL200 swipe outward="+moved+" inverse EN dark press no write")
    }
    @Test fun coachSilence(){
        val wire=object:JoblyTransport{
            override suspend fun request(path:String,method:String,body:JSONObject?,bearer:String):JSONObject{
                if(path=="/auth/username/login")return JSONObject().put("access_token","test")
                check(bearer=="test" && method=="GET")
                if(path=="/me")return JSONObject().put("user",JSONObject().put("authUserId","u1").put("role","recruiter"))
                check(path=="/jia/conversations?ecosystem=RECRUITER")
                return JSONObject().put("messages",org.json.JSONArray())
            }
        }
        val session=JoblySession(wire)
        runBlocking{session.login("fixture","local","recruiter")}
        val file=java.io.File(context.filesDir,"bench.glb")
        val digest=java.security.MessageDigest.getInstance("SHA-256").digest(file.readBytes()).joinToString(""){"%02x".format(it)}
        val assets=listOf(JiaAsset("C01",digest){file.inputStream()})
        val show=mutableStateOf(true)
        lang.value="en";dark.value=false
        ui.setContent{Scene{t->CompositionLocalProvider(LocalJiaBench provides assets,LocalJiaBenchTime provides 2400L){
            if(show.value)RecruiterJia(session,t,{show.value=false},{error("expired")})
        }}}
        ui.waitUntil(30000){ui.onAllNodesWithTag("jia-live").fetchSemanticsNodes().isNotEmpty()}
        ui.onNodeWithTag("jia-live").assertIsDisplayed()
        fun find(v:android.view.View):JiaStage?{
            if(v is JiaStage)return v
            if(v is android.view.ViewGroup)for(i in 0 until v.childCount)find(v.getChildAt(i))?.let{return it}
            return null
        }
        val stage=ui.runOnIdle{checkNotNull(find(root))}
        ui.waitUntil(45000){stage.lastError || stage.frames>14 && stage.presented>=6}
        check(!stage.lastError && stage.daylight && stage.motion)
        ui.runOnIdle{
            stage.lowBudgetForBench()
            stage.silentTrack=JiaAudio(ByteArray(80000),16000,listOf(
                0f to FloatArray(4),620f to floatArrayOf(.65f,.2f,0f,0f),
                910f to FloatArray(4),2500f to FloatArray(4)))
            stage.greet()
        }
        fun settle(ms:Long){
            val n=ui.runOnIdle{stage.reviewMs=ms;stage.wake();stage.presented}
            ui.waitUntil(40000){stage.presented>=n+5 || stage.lastError}
            check(!stage.lastError)
        }
        fun pixels():IntArray{
            val b=ui.runOnIdle{checkNotNull(stage.getBitmap(160,160))}
            val px=IntArray(25600)
            b.getPixels(px,0,160,0,0,160,160);b.recycle()
            return px
        }
        settle(620L)
        check(stage.jawValue>.55f)
        val open=pixels()
        capture("silence")
        settle(910L)
        check(stage.jawValue<.03f)
        val closed=pixels()
        val changed=open.indices.count{open[it]!=closed[it]}
        check(changed>10)
        ui.runOnIdle{stage.silentTrack=null;stage.interruptC01();move.value=false}
        ui.waitUntil(45000){!stage.motion && stage.stillReady}
        val light=pixels()
        capture("neutral")
        val n=ui.runOnIdle{dark.value=true;stage.presented}
        ui.waitUntil(45000){!stage.daylight && stage.presented>n && stage.stillReady}
        val night=pixels()
        val clear=light.indices.count{light[it] ushr 24==0 && night[it] ushr 24==0}
        val full=light.indices.count{light[it] ushr 24>245 && night[it] ushr 24>245}
        val edges=light.count{it ushr 24 in 1..254}
        log("R2 silent cues 620 910 delta="+changed+" commonClear="+clear+" commonSolid="+full+" partial="+edges+" frames="+stage.frames+" timestamps="+stage.presented)
        check(clear>3000 && full>3000 && edges>0)
        capture("neutralDark")
        back()
        ui.runOnIdle{check(!stage.isAttachedToWindow && !show.value)}
    }

    @Test fun openUndated(){
        val item=JSONObject().put("title","Gestion des stocks").put("companyName","Atelier QA")
            .put("sourcePlatform","QA").put("countryCode","CM").put("location","Douala")
            .put("publicationDateEstimated",true).put("publishedAt","2026-12-01T05:00:00Z")
            .put("sourceOpenVerifiedAt","2026-12-29T10:00:00Z").put("applicationReady",false)
        ui.setContent{Scene{t->
            Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(18.dp)){
                TalentOfferContent(item,item,t,"discovery",false){false}
            }
        }}
        for(l in listOf("fr","en","ar")){
            ui.runOnIdle{lang.value=l;dark.value=l!="fr";scale.value=if(l=="ar")2f else 1f}
            val labels=when(l){
                "fr"->listOf("Date de publication non communiquée","Date limite non communiquée","Dernière vérification")
                "en"->listOf("Publication date not provided","Deadline not provided","Last checked")
                else->listOf("تاريخ النشر غير محدد","الموعد النهائي غير محدد","آخر تحقق")
            }
            labels.forEach { ui.onNodeWithText(it,substring=true).performScrollTo().assertIsDisplayed() }
            ui.onNodeWithText("1 décembre",substring=true).assertDoesNotExist()
            ui.onNodeWithTag("offer-external-apply").assertDoesNotExist()
            if(l!="en")capture(if(l=="fr")"undated" else "undatedRTL")
        }
    }

    @Test fun marketSelection(){
        val listing=JSONObject().put("id","cm-qa").put("title","Gestion des stocks").put("source","discovery")
            .put("sourcePlatform","QA").put("companyName","Atelier QA").put("countryCode","CM")
            .put("location","Douala").put("matchPercent",12).put("applicationReady",false)
            .put("sourceUrl","https://example.org/jobs/cm-qa").put("offerStatus","ACTIVE")
            .put("description","Suivre les entrées et les sorties.").put("contractType","CDI")
        val paths=java.util.concurrent.CopyOnWriteArrayList<String>()
        fun results(cm:Boolean):JSONObject{
            val n=if(cm)1 else 0
            return JSONObject().put("count",n).put("totalAvailable",n).put("matchingCount",0)
                .put("jobs",if(cm)org.json.JSONArray().put(listing) else org.json.JSONArray())
                .put("matchingPolicy",JSONObject().put("matchingThreshold",50))
                .put("market",JSONObject().put("scope","local").put("countryCode",if(cm)"CM" else JSONObject.NULL)
                    .put("canSelect",true).put("selectionRequired",!cm))
        }
        val wire=object:JoblyTransport{
            override suspend fun request(path:String,method:String,body:JSONObject?,bearer:String):JSONObject{
                if(path=="/auth/username/login")return JSONObject().put("access_token","test")
                check(method=="GET" && bearer=="test")
                if(path=="/me")return JSONObject().put("user",JSONObject().put("authUserId","user").put("role","talent"))
                paths.add(path)
                return when(path){
                    "/jobs?page=1&limit=20&marketProtocol=local-v2&remoteCard=af2"->results(false)
                    "/jobs?page=1&limit=20&localCountry=CM&marketProtocol=local-v2"->results(true).put("marketProtocol","local-v2")
                    "/jobs/cm-qa?source=discovery"->JSONObject().put("source","discovery").put("job",listing)
                    else->error("request not allowed")
                }
            }
        }
        val session=JoblySession(wire)
        runBlocking{session.login("fixture","local","talent")}
        val unknown=results(true).also{it.getJSONObject("market").put("countryCode","ZZ")}
        projectJobFeed(unknown,1,"local",emptyList())
        check(unknown.getJSONArray("jobs").length()==0 && unknown.getJSONObject("market").getBoolean("selectionRequired"))
        check(runCatching{projectJobFeed(results(true),1,"local",listOf("SN"))}.isFailure)
        check(runCatching{jobFeedQuery(1,"","local",listOf("CM","SN"))}.isFailure)
        check(jobFeedQuery(2,"CDI","local",listOf("CM"))=="?page=2&limit=20&q=CDI&localCountry=CM")
        val selected=mutableStateOf(TalentRegion())
        val feed=JobFeedOptions()
        val tick=session.serverTime.tick()
        check(session.serverTime.observe(tick,tick,java.time.Instant.now().epochSecond*1000L,null,"no-store",null))
        move.value=false
        ui.setContent{Scene{t->CompositionLocalProvider(LocalJobFeed provides feed,LocalTalentRegion provides selected){
            DeskContent(session,t,Desk.JOBS,{error("route")}){error("expired")}
        }}}
        fun ready(tag:String){ui.waitUntil(12000){ui.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()}}
        ready("choose-local")
        ui.onNodeWithText("Aucun résultat.").assertDoesNotExist()
        ui.onNodeWithTag("choose-local").assertIsDisplayed()
        capture("country")
        ui.onNodeWithTag("choose-local").performClick()
        ui.onNodeWithTag("local-query").performTextInput("CM")
        ui.onNodeWithTag("local-CM").performScrollTo().performClick()
        ready("score-rule")
        val list=ui.onNodeWithTag("ready/jobs")
        ui.onNodeWithTag("market-count").assertTextEquals("Offres disponibles · CM · 1")
        list.performScrollToNode(hasText("Gestion des stocks",substring=true))
        capture("local")
        ui.onNodeWithText("Gestion des stocks",substring=true).assertIsDisplayed().performClick()
        ready("offer-back")
        ui.waitUntil(12000){paths.contains("/jobs/cm-qa?source=discovery")}
        ui.onNodeWithTag("desk-apply").assertDoesNotExist()
        ui.onNodeWithTag("offer-back").performClick()
        ready("score-rule")
        check(selected.value==TalentRegion("local",listOf("CM")))
        check(paths.size==3 && opened.isEmpty())
        ui.runOnIdle{lang.value="ar";dark.value=true;scale.value=2f}
        list.performScrollToIndex(0)
        list.performScrollToNode(hasTestTag("score-rule"))
        ui.onNodeWithTag("score-rule").assertIsDisplayed()
        capture("localRTL")
        log("CM picker list detail return RTL200 score retained no external or write")
    }

    @Test fun marketBatch(){
        val attempts=mutableListOf<String>()
        val acknowledgements=mutableListOf<String>()
        val catalog=listOf("alpha","beta","gamma","partner").map{JobBookmark(
            if(it=="partner")"discovery" else "recruiter",it,
            when(it){"alpha"->"اختبار ١";"beta"->"اختبار ٢";"gamma"->"اختبار ٣";else->"اختبار ٤"},null)}
        var dismissed=false
        val wire=object:JoblyTransport{
            override suspend fun request(path:String,method:String,body:JSONObject?,bearer:String):JSONObject{
                if(path=="/auth/username/login")return JSONObject().put("access_token","demo")
                check(bearer=="demo")
                if(path=="/jobs?page=1&limit=20&localCountry=CM&marketProtocol=local-v2")return JSONObject().put("marketProtocol","local-v2").put("market",JSONObject().put("scope","local").put("countryCode","CM")).put("jobs",org.json.JSONArray(catalog.map{it.reference().put("countryCode","CM").put("title",it.title)}))
                if(path=="/me")return JSONObject().put("user",JSONObject().put("authUserId","qa").put("role","talent").put("firstName","QA"))
                check(method=="POST")
                val req=checkNotNull(body)
                if(path=="/applications/bulk-check"){
                    check(req.getInt("selectedCount")==3)
                    return JSONObject().put("ok",true).put("selectedCount",3).put("weeklyRemaining",4)
                }
                val key=path.substringAfterLast("/")
                check(path.startsWith("/jobs/") && key in setOf("alpha","beta","gamma"))
                if(req.getString("action")=="prepare")return JSONObject().put("state","READY").put("revision","v1").put("version","2026-12-28T04:00:00Z").put("file","QA.pdf")
                check(req.getString("action")=="apply" && req.getBoolean("consent") && req.getInt("bulkCount")==3)
                attempts.add(key)
                if(key=="beta" && attempts.count{it=="beta"}==1)throw java.io.IOException("offline")
                if(key=="gamma")return JSONObject().put("state","CLOSED")
                return JSONObject().put("state","RECEIVED").put("reference","QA-"+key).put("submittedAt","2026-12-29T00:00:00Z")
            }
        }
        val session=JoblySession(wire)
        runBlocking{session.login("fixture","local","talent")}
        val offers=runBlocking{session.readDesk(Desk.JOBS,jobCountries=listOf("CM"))}.rows("jobs").map{
            JobBookmark(it.getString("source"),it.getString("id"),it.getString("title"),null)}
        check(offers==catalog)
        val clock=session.serverTime
        val tick=clock.tick()
        check(clock.observe(tick,tick,java.time.Instant.now().epochSecond*1000L,null,"no-store",null))
        move.value=false;lang.value="ar";scale.value=2f;dark.value=true
        var compact by mutableStateOf(true)
        ui.setContent{Scene{t->
            Column(Modifier.fillMaxSize().safeDrawingPadding()){
                Box(if(compact)Modifier.height(284.dp).fillMaxWidth() else Modifier.fillMaxSize()){
                    ReviewApplications(session,t,offers,{error("expired")},{key,_->acknowledgements.add(key)},{dismissed=true})
                }
            }
        }}
        val submit=ui.onNodeWithTag("confirm-apply")
        ui.onNodeWithTag("result-partner-EXTERNAL").performScrollTo().assertIsDisplayed()
        submit.performScrollTo().assertIsDisplayed()
        check(attempts.isEmpty())
        submit.performClick()
        val summary=ui.onNodeWithTag("review-finished")
        summary.performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("result-gamma-CLOSED").performScrollTo().assertIsDisplayed()
        check(attempts==listOf("alpha","beta","gamma") && acknowledgements==listOf("recruiter:alpha"))
        submit.performScrollTo().assertIsDisplayed().performClick()
        ui.onNodeWithTag("result-beta-RECEIVED").performScrollTo().assertIsDisplayed()
        check(attempts==listOf("alpha","beta","gamma","beta") && acknowledgements==listOf("recruiter:alpha","recruiter:beta"))
        submit.assertDoesNotExist()
        ui.runOnIdle{compact=false;lang.value="fr";scale.value=1f;dark.value=false}
        summary.performScrollTo().assertTextEquals("Envoyées 2 · déjà reçues 0 · à finaliser 1 · échecs 1")
        capture("countryBatch")
        ui.onNodeWithTag("review-back").assertIsDisplayed().performClick()
        check(dismissed)
        log("compact 284dp AR200 FR 4 selected 3 internal requests 1 retry 2 synthetic receipts 1 closed 1 external untouched")
    }


    // Instrumentation assets are generated by the private contract bench.
    // No endpoint is contacted on device. Responses are from this revision's TS routes.
    @Test fun localContract(){
        val assets=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().context.assets
        val tape=assets.open("local-contract.json").bufferedReader().use{JSONObject(it.readText())}
        val path="/jobs?page=1&limit=20&localCountry=CM&marketProtocol=local-v2"
        val attempts=java.util.concurrent.CopyOnWriteArrayList<String>()
        val acknowledged=mutableSetOf<String>()
        val wire=object:JoblyTransport{
            override suspend fun request(path:String,method:String,body:JSONObject?,bearer:String):JSONObject{
                if(path=="/auth/username/login")return JSONObject().put("access_token","demo")
                check(bearer=="demo")
                if(path=="/me")return JSONObject().put("user",JSONObject().put("authUserId","qa").put("role","talent"))
                fun record(k:String)=JSONObject(tape.getJSONObject(k).toString())
                if(method=="GET")return record(path)
                val request=checkNotNull(body)
                check(method=="POST")
                if(path=="/applications/bulk-check"){
                    check(request.getInt("selectedCount")==2)
                    return record(path)
                }
                check(path in setOf("/jobs/north","/jobs/south"))
                check(request.getString("owner")=="qa" && request.getString("source")=="recruiter")
                val action=request.getString("action")
                if(action=="apply"){
                    val expected=record(path+"/prepare")
                    check(request.getBoolean("consent") && request.getInt("bulkCount")==2)
                    check(request.getString("revision")==expected.getString("revision"))
                    check(request.getString("version")==expected.getString("version"))
                    attempts.add(path)
                } else check(action=="prepare")
                return record(path+"/"+action)
            }
        }
        val session=JoblySession(wire)
        runBlocking{session.login("fixture","local","talent")}
        val selected=mutableStateOf(TalentRegion("local",listOf("CM")))
        val feed=JobFeedOptions()
        val rows=runBlocking{session.readDesk(Desk.JOBS,jobCountries=listOf("CM"))}.rows("jobs")
        val source=rows.single{it.field("source")=="discovery"}
        check(tape.getJSONObject(path).getInt("count")==3 && rows.size==3 && !source.optBoolean("applicationReady"))
        val offers=rows.map{
            check(it.field("countryCode")=="CM" && it.optBoolean("applicationReady")==(it.field("source")=="recruiter"))
            JobBookmark(it.getString("source"),it.getString("id"),it.getString("title"),null)
        }
        val tick=session.serverTime.tick()
        check(session.serverTime.observe(tick,tick,java.time.Instant.now().epochSecond*1000L,null,"no-store",null))
        move.value=false
        var review by mutableStateOf(false)
        ui.setContent{Scene{t->CompositionLocalProvider(LocalJobFeed provides feed,LocalTalentRegion provides selected){
            if(!review)DeskContent(session,t,Desk.JOBS,{error("route")}){error("expired")}
            else Column(Modifier.fillMaxSize().safeDrawingPadding()){
                ReviewApplications(session,t,offers,{error("expired")},{key,_->acknowledged.add(key)},{review=false})
            }
        }}}
        fun ready(tag:String){ui.waitUntil(12000){ui.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()}}
        ready("market-count")
        val title=source.getString("title")
        val list=ui.onNodeWithTag("ready/jobs")
        list.performScrollToNode(hasText(title,substring=true))
        ui.onNodeWithText(title,substring=true).performClick()
        ready("offer-headline")
        ui.onNodeWithText("Date de publication non communiquée").assertExists()
        ui.onNodeWithText("Date limite non communiquée").assertExists()
        ui.onNodeWithTag("desk-apply").assertDoesNotExist()
        ui.onNodeWithTag("offer-external-apply").assertDoesNotExist()
        ui.onNodeWithTag("offer-section-missions").assertExists()
        ui.onNodeWithTag("offer-headline").assertIsDisplayed()
        ui.onNodeWithTag("offer-source").performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("offer-back").performClick()
        ready("market-count")
        check(selected.value.countries==listOf("CM"))
        ui.runOnIdle{review=true}
        ready("confirm-apply")
        ui.onNodeWithTag("result-local-test-EXTERNAL").performScrollTo().assertIsDisplayed()
        check(attempts.isEmpty())
        ui.onNodeWithTag("confirm-apply").assertIsDisplayed().performClick()
        ready("review-finished")
        ui.onNodeWithTag("review-finished").performScrollTo()
            .assertTextEquals("Envoyées 2 · déjà reçues 0 · à finaliser 1 · échecs 0")
        check(attempts.size==2 && attempts.toSet()==setOf("/jobs/north","/jobs/south"))
        check(acknowledged==setOf("recruiter:north","recruiter:south"))
        ui.onNodeWithTag("confirm-apply").assertDoesNotExist()
        log("TS contract CM list detail unknown dates return review 2 receipts 1 external no network")
    }

    private fun isolatedTalent(handler:suspend (String,JSONObject?)->JSONObject):JoblySession {
        val wire=object:JoblyTransport {
            override suspend fun request(path:String,method:String,body:JSONObject?,bearer:String):JSONObject{
                if(path=="/auth/username/login")return JSONObject().put("access_token","demo")
                check(bearer=="demo")
                if(path=="/me")return JSONObject().put("user",JSONObject().put("authUserId","qa").put("role","talent").put("firstName","QA"))
                return handler(path,body)
            }
        }
        val session=JoblySession(wire)
        runBlocking{session.login("fixture","local","talent")}
        val clock=session.serverTime
        val tick=clock.tick()
        check(clock.observe(tick,tick,java.time.Instant.now().epochSecond*1000L,null,"no-store",null))
        move.value=false
        return session
    }

    private fun prepared()=JSONObject().put("state","READY").put("revision","v1")
        .put("version","2026-12-28T04:00:00Z").put("file","QA.pdf")

    @Test fun batchLimit(){
        val attempts=mutableListOf<String>()
        val receipts=mutableListOf<String>()
        val jobs=listOf("alpha","beta","gamma","delta").map{JobBookmark("recruiter",it,it,null)}
        val session=isolatedTalent{path,body->
            val req=checkNotNull(body)
            if(path=="/applications/bulk-check"){
                check(req.getInt("selectedCount")==4)
                JSONObject().put("ok",true).put("selectedCount",4).put("weeklyRemaining",4)
            }else if(req.getString("action")=="prepare")prepared()
            else {
                check(req.getString("action")=="apply" && req.getBoolean("consent") && req.getInt("bulkCount")==4)
                val key=path.substringAfterLast("/")
                attempts.add(key)
                when(key){
                    "alpha"->JSONObject().put("state","RECEIVED").put("reference","QA-1").put("submittedAt","2026-12-29T00:00:00Z")
                    "beta"->JSONObject().put("state","EXISTING")
                    "gamma"->JSONObject().put("state","QUOTA")
                    else->error("unexpected")
                }
            }
        }
        ui.setContent{Scene{t->Column(Modifier.fillMaxSize().safeDrawingPadding()){
            ReviewApplications(session,t,jobs,{error("expired")},{key,_->receipts.add(key)},{})
        }}}
        check(attempts.isEmpty())
        ui.onNodeWithTag("confirm-apply").assertIsDisplayed().performClick()
        ui.onNodeWithTag("review-finished").assertTextContains("non tentées 1",substring=true)
            .assertTextContains("échecs 1",substring=true).assertTextContains("dossiers existants 1",substring=true)
        listOf("alpha-RECEIVED","beta-EXISTING","gamma-QUOTA","delta-NOT_SENT").forEach{
            ui.onNodeWithTag("result-"+it).performScrollTo().assertIsDisplayed()
        }
        ui.onNodeWithTag("confirm-apply").assertDoesNotExist()
        check(attempts==listOf("alpha","beta","gamma") && receipts==listOf(jobs.first().key))
    }

    @Test fun unavailableRetry(){
        var reads=0
        var writes=0
        val session=isolatedTalent{path,body->
            check(path=="/jobs/alpha")
            if(checkNotNull(body).getString("action")=="prepare"){
                reads++
                if(reads==1)throw JoblyFailure(404)
                prepared()
            }else{
                writes++
                throw JoblyFailure(410)
            }
        }
        lang.value="en"
        ui.setContent{Scene{t->Column(Modifier.fillMaxSize().safeDrawingPadding()){
            ReviewApplications(session,t,listOf(JobBookmark("recruiter","alpha","QA",null)),{error("expired")},{_,_->error("no receipt")},{})
        }}}
        ui.onNodeWithTag("submit-error").assertTextEquals("Service or job unavailable")
        ui.onNodeWithTag("review-recheck").performClick()
        ui.onNodeWithTag("confirm-apply").assertIsDisplayed()
        check(writes==0)
        ui.onNodeWithTag("confirm-apply").performClick()
        ui.onNodeWithTag("result-alpha-CLOSED").assertTextEquals("Job closed")
        check(reads==3 && writes==1)
    }

    @Test fun marketIsolation(){
        val selected=mutableStateOf(TalentRegion("local",listOf("CM")))
        val gate=CompletableDeferred<Unit>()
        val reads=mutableListOf<String>()
        val countries=mutableListOf<String>()
        val session=isolatedTalent{path,_->
            reads.add(path)
            when{
                path.startsWith("/jobs?")->{
                    check(path.endsWith("&marketProtocol=local-v2"))
                    val country=path.substringAfter("localCountry=").substringBefore("&")
                    countries.add(country)
                    if(country=="SN")gate.await()
                    val row=JSONObject().put("countryCode",country).put("title","QA "+country).put("source","discovery").put("id","qa_"+country)
                    JSONObject().put("marketProtocol","local-v2").put("jobs",org.json.JSONArray().put(row)).put("totalAvailable",1)
                        .put("market",JSONObject().put("scope","local").put("countryCode",country))
                }
                path=="/profile"->JSONObject().put("user",JSONObject().put("profilePhotoUnavailable",true))
                path=="/applications"->JSONObject().put("applications",org.json.JSONArray())
                path=="/talent/ai-bonus"->JSONObject()
                else->error("unexpected")
            }
        }
        val feed=JobFeedOptions()
        var page:Desk?=null
        ui.setContent{Scene{t->CompositionLocalProvider(LocalJobFeed provides feed,LocalTalentRegion provides selected){
            DirectTalent(session,t,Desk.allowed(session.role),{page=it},{},{},{error("expired")})
        }}}
        ui.onNodeWithText("Réessayer de charger le portrait").assertExists()
        val card=ui.onNodeWithTag("home-recommendation")
        card.performScrollTo().assertIsDisplayed()
        ui.runOnIdle{selected.value=TalentRegion("local",listOf("SN"))}
        card.assertDoesNotExist()
        check(countries==listOf("CM","SN"))
        ui.runOnIdle{gate.complete(Unit)}
        ui.waitUntil(12000){ui.onAllNodesWithTag("home-recommendation").fetchSemanticsNodes().isNotEmpty()}
        card.performScrollTo().assertIsDisplayed().performClick()
        ui.runOnIdle{
            check(page==Desk.JOBS && session.pendingOffer?.getString("id")=="qa_SN")
            check(reads.count{it=="/profile"}==1 && reads.count{it=="/applications"}==1)
        }
    }

    private fun pairedTape():JSONObject{
        val assets=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().context.assets
        return assets.open("paired.json").bufferedReader().use{JSONObject(it.readText())}
    }

    private fun account(role:String,reply:(String,JSONObject?)->JSONObject):JoblySession{
        val wire=object:JoblyTransport{
            override suspend fun request(path:String,method:String,body:JSONObject?,bearer:String):JSONObject{
                if(path=="/auth/username/login")return JSONObject().put("access_token","demo")
                check(bearer=="demo")
                if(path=="/me")return JSONObject().put("user",JSONObject().put("authUserId","qa-"+role).put("role",role).put("firstName","QA"))
                return reply(path,body)
            }
        }
        return JoblySession(wire).also{runBlocking{it.login("fixture","local",role)}}
    }

    @Test fun twoHistories(){
        val tape=pairedTape()
        val paths=mutableListOf<String>()
        val get:(String,JSONObject?)->JSONObject={path,_->paths.add(path);tape.getJSONObject(path)}
        val talent=account("talent",get)
        val recruiter=account("recruiter",get)
        val files=runBlocking{talent.readDesk(Desk.FILES)}
        val inbox=runBlocking{recruiter.readDesk(Desk.INBOX)}
        val ids=setOf("north","south").map{tape.getJSONObject("/jobs/"+it+"/apply").getString("reference")}.toSet()
        check(ids.size==2 && talentSentCount(files)==2)
        for(result in listOf(files,inbox)){
            val rows=result.rows("applications")
            check(rows.size==2 && rows.map{it.field("id")}.toSet()==ids)
            check(rows.all{it.field("status")=="SUBMITTED" && it.isNull("viewedAt")})
        }
        check(inbox.rows("applications").all{it.optBoolean("directCvAvailable")})
        runBlocking{
            check(runCatching{talent.readDesk(Desk.INBOX)}.isFailure)
            check(runCatching{recruiter.readDesk(Desk.FILES)}.isFailure)
        }
        check(paths==listOf("/applications","/recruiter/applications?markViewed=0"))
    }

    @Test fun subscriptionIntegrity(){
        val tape=pairedTape()
        val fid="A".repeat(22)
        check(JoblyPush.noticeBound("qa",fid,fid))
        check(!JoblyPush.noticeBound("",fid,fid) && !JoblyPush.noticeBound("qa",fid,"B".repeat(22)))
        check(!JoblyPush.noticeBound("qa",null,null))
        check(listOf("fr","en","ar").map{JoblyPush.noticeCopy(it)}.distinct().size==3)
        for(product in listOf("TALENT","RECRUITER")){
            val other=if(product=="TALENT")"RECRUITER" else "TALENT"
            val key="/subscription?productType="+product
            val original=tape.getJSONObject(key)
            val plans=checkNotNull(renewalQuotes(original,product))
            check(plans.size==3 && renewalQuotes(original,other)==null)
            for(value in listOf<Any>("1000",1000.75,0,1)){
                val broken=JSONObject(original.toString())
                broken.getJSONArray("options").getJSONObject(0).put("monthly",value)
                check(renewalQuotes(broken,product)==null)
            }
            for(row in plans)for(period in listOf("MONTHLY","ANNUAL")){
                val name=row.field("code")
                val amount=row.getInt(period.lowercase(java.util.Locale.ROOT))
                val result=tape.getJSONObject(key+"/"+name+"/"+period)
                check(checkedCheckout(result,amount,product).getInt("amount")==amount)
                check(pendingTalentPayment(result,other)==null && !result.getBoolean("entitlementGranted"))
                val active=JSONObject(result.getJSONObject("subscription").toString()).put("status","ACTIVE").put("plan",name)
                val payment=JSONObject(result.getJSONObject("payment").toString()).put("status","SUCCESSFUL").put("smsMerchantAccount","fixture")
                val status=JSONObject().put("accepted",true).put("matched",true).put("payment",payment)
                val fresh=JSONObject().put("subscription",active)
                check(!talentPaymentConfirmed(result,status,result,product))
                check(talentPaymentConfirmed(result,status,fresh,product))
                active.put("productType",other)
                check(!talentPaymentConfirmed(result,status,fresh,product))
                active.put("productType",product)
                payment.put("amount",amount+1)
                check(!talentPaymentConfirmed(result,status,fresh,product))
            }
            check(pendingTalentPayment(tape.getJSONObject(key+"/historical"),product)?.amount==(if(product=="TALENT")25800 else 100000))
            val session=account(product.lowercase(java.util.Locale.ROOT)){_,_->error("unexpected")}
            session.billingTicket(product)
            check(runCatching{session.billingTicket(other)}.isFailure)
            session.close()
            check(runCatching{session.billingTicket(product)}.isFailure)
        }
    }

    private fun quoteJourney(product:String,locale:String,offline:Boolean=false){
        val root="/subscription?productType="+product
        val tape=pairedTape()
        val writes=mutableListOf<Int>()
        val session=account(product.lowercase(java.util.Locale.ROOT)){path,body->
            if(body==null){
                check(path==root)
                tape.getJSONObject(root+if(offline)"/offline" else "")
            }else{
                check(path=="/subscription" && !offline && body.field("productType")==product && body.field("interval")=="ANNUAL")
                check(body.field("provider")=="SMS_MTN" && body.field("plan")=="PREMIUM")
                java.util.UUID.fromString(body.field("requestId"))
                writes.add(body.getInt("quotedXaf"))
                tape.getJSONObject(root+"/PREMIUM/ANNUAL")
            }
        }
        move.value=false;lang.value=locale;dark.value=product=="RECRUITER"
        if(offline)scale.value=2f
        ui.setContent{Scene{t->
            Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                TalentRenewal(session,t,{error("unexpected expiry")})
            }
        }}
        fun tap(tag:String){ui.onNodeWithTag(tag).performScrollTo().assertIsDisplayed().performClick()}
        tap("subscription-load")
        val amounts=if(product=="TALENT")listOf(1000,4000,5000) else listOf(2000,10000,15000)
        val labels=listOf("START","PREMIUM","PRO")
        fun prices(mult:Int){
            for(i in labels.indices){
                ui.onNodeWithTag("quote-"+labels[i]).performScrollTo().assertIsDisplayed().assertTextContains((amounts[i]*mult).toString()+" FCFA",substring=true)
            }
        }
        prices(1);tap("year");prices(10)
        check(writes.isEmpty())
        if(offline){
            ui.onNodeWithTag("no-checkout").performScrollTo().assertIsDisplayed()
            ui.onNodeWithTag("payer").assertDoesNotExist()
            return
        }
        tap("quote-PREMIUM")
        ui.onNodeWithText("MTN MoMo").performScrollTo().performClick()
        ui.onNodeWithTag("payer").performScrollTo().performTextInput("600000000")
        val prepare=ui.onNodeWithText(if(locale=="fr")"Préparer le paiement" else "Prepare payment")
        prepare.performScrollTo().performClick()
        check(writes.isEmpty())
        ui.onNodeWithText(if(locale=="fr")"Confirmer" else "Confirm").performClick()
        ui.onNodeWithText("LAB-"+amounts[1]*10,substring=true).performScrollTo().assertIsDisplayed()
        check(writes==listOf(amounts[1]*10))
        ui.onNodeWithTag("payer").assertDoesNotExist()
    }
    @Test fun quoteTalent(){quoteJourney("TALENT","fr")}
    @Test fun quoteRecruiter(){quoteJourney("RECRUITER","en")}
    @Test fun quoteRtl(){quoteJourney("RECRUITER","ar",true)}
    @Test fun profileHeadroom(){
        val image=android.graphics.Bitmap.createBitmap(90,210,android.graphics.Bitmap.Config.ARGB_8888)
        image.eraseColor(android.graphics.Color.rgb(8,68,125))
        val probe=image.asImageBitmap()
        val threshold=mutableStateOf<Int?>(null)
        val rows=listOf(NativeTalentOffer("north","recruiter","QA",null,null,65))
        val base=NativeTalentHomeData(firstName="QA",completion=75,applications=1,offers=1,
            recommendations=rows,portrait=probe,cutout=true)
        var density=0f
        lang.value="en";move.value=false
        ui.setContent{Scene{
            density=LocalDensity.current.density
            NativeTalentHomeScreen(base.copy(matchingThreshold=threshold.value),lang.value,{},{},{})
        }}
        val layer=ui.onNodeWithTag("portrait-layer").performScrollTo()
        val frame=ui.onNodeWithTag("portrait-stage")
        val topGap=layer.fetchSemanticsNode().positionInRoot.y-frame.fetchSemanticsNode().positionInRoot.y
        check(topGap>=14.72f*density)
        ui.onNodeWithText("Explore jobs").performScrollTo().assertIsDisplayed()
        ui.runOnIdle{threshold.value=50}
        ui.onNodeWithText("Recommended jobs").performScrollTo().assertIsDisplayed()
        ui.runOnIdle{lang.value="ar";threshold.value=80;scale.value=2f}
        ui.onNodeWithText("فرص للاستكشاف").performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("portrait-layer").performScrollTo().assertIsDisplayed()
    }

    @Test fun noUnverifiedJia(){
        val session=isolatedTalent{_,_->error("no remote data")}
        val list=mutableStateOf<List<JiaAsset>>(emptyList())
        val hold=java.util.concurrent.CountDownLatch(1)
        ui.setContent{Scene{t->CompositionLocalProvider(LocalJiaBench provides list.value){
            Column(Modifier.fillMaxSize().safeDrawingPadding()){
                JiaPresence(session,t,false,""){error("expired")}
            }
        }}}
        ui.onNodeWithTag("jia-text-only").assertIsDisplayed()
        ui.onNodeWithTag("jia-live").assertDoesNotExist()
        try{
            ui.runOnIdle{
                list.value=listOf(JiaAsset("denied","0".repeat(64)){
                    hold.await(15,java.util.concurrent.TimeUnit.SECONDS)
                    java.io.ByteArrayInputStream(byteArrayOf())
                })
            }
            ui.onNodeWithTag("jia-preparing").assertIsDisplayed()
            ui.onNodeWithTag("jia-live").assertDoesNotExist()
        }finally{hold.countDown()}
        ui.waitUntil(10000){ui.onAllNodesWithText("Animation indisponible").fetchSemanticsNodes().isNotEmpty()}
        ui.onNodeWithTag("jia-live").assertDoesNotExist()
        check(opened.isEmpty())
    }
    @Test fun partialDenial(){
        val sent=mutableListOf<String>()
        val acknowledged=mutableListOf<String>()
        val frozen=listOf("gone","alpha","beta","gamma").map{JobBookmark("recruiter",it,it,null)}+
            JobBookmark("discovery","partner","Partner",null)
        val session=isolatedTalent{path,body->
            val req=checkNotNull(body)
            val id=path.substringAfterLast("/")
            if(path=="/applications/bulk-check"){
                check(req.getInt("selectedCount")==3)
                JSONObject().put("ok",true).put("selectedCount",3).put("weeklyRemaining",3)
            }else if(req.getString("action")=="prepare"){
                check(id!="partner")
                if(id=="gone")throw JoblyFailure(404)
                prepared()
            }else{
                check(req.getString("action")=="apply" && req.getBoolean("consent") && req.getInt("bulkCount")==3)
                sent.add(id)
                when(id){
                    "alpha"->JSONObject().put("state","RECEIVED").put("reference","QA-1")
                        .put("offerId",id).put("replayed",true).put("submittedAt","2026-12-29T00:00:00Z")
                    "beta"->JSONObject().put("state","FORBIDDEN")
                    else->error("a denial stops remaining writes")
                }
            }
        }
        ui.setContent{Scene{t->Column(Modifier.fillMaxSize().safeDrawingPadding()){
            ReviewApplications(session,t,frozen,{error("expired")},{key,_->acknowledged.add(key)},{})
        }}}
        ui.onNodeWithTag("result-gone-UNAVAILABLE").performScrollTo().assertIsDisplayed()
        check(sent.isEmpty())
        ui.onNodeWithTag("confirm-apply").performScrollTo().performClick()
        ui.onNodeWithTag("review-finished").performScrollTo()
            .assertTextContains("Envoyées 0 · déjà reçues 1",substring=true)
            .assertTextContains("non tentées 1",substring=true)
        for(key in listOf("alpha-RECEIVED","beta-DENIED","gamma-NOT_SENT","partner-EXTERNAL")){
            ui.onNodeWithTag("result-"+key).performScrollTo().assertIsDisplayed()
        }
        ui.onNodeWithTag("confirm-apply").assertDoesNotExist()
        check(sent==listOf("alpha","beta") && acknowledged==listOf(frozen[1].key))
    }

    @Test fun unconfirmedRetryOnly(){
        val attempts=mutableListOf<String>()
        val jobs=listOf("alpha","beta").map{JobBookmark("recruiter",it,it,null)}
        val session=isolatedTalent{path,body->
            val cmd=checkNotNull(body)
            if(path=="/applications/bulk-check")JSONObject().put("ok",true).put("selectedCount",2).put("weeklyRemaining",2)
            else if(cmd.getString("action")=="prepare")prepared()
            else{
                val id=path.substringAfterLast("/")
                attempts.add(id)
                JSONObject().put("state","RECEIVED").put("reference","ack-"+id)
                    .put("submittedAt","2026-12-29T01:23:45Z").put("offerId",if(attempts.size==2)"alpha" else id)
            }
        }
        lang.value="en"
        val signed=mutableListOf<String>()
        ui.setContent{Scene{t->Column(Modifier.fillMaxSize().safeDrawingPadding()){
            ReviewApplications(session,t,jobs,{error("expired")},{k,_->signed.add(k)},{})
        }}}
        ui.onNodeWithTag("confirm-apply").performClick()
        ui.onNodeWithTag("review-finished").assertTextContains("unconfirmed 1",substring=true)
        check(signed==listOf(jobs.first().key))
        ui.onNodeWithTag("confirm-apply").performClick()
        ui.onNodeWithTag("review-finished").assertTextContains("Sent 2",substring=true)
        check(attempts==listOf("alpha","beta","beta") && signed==jobs.map{it.key})
    }

    @Test fun undisclosedMode(){
        val data=JSONObject().put("remoteMode","NO")
        val proof=JSONObject()
        val fr=DeskLanguage(false,false)
        check(listedMode(data,"discovery",fr).isEmpty())
        check(listedMode(data,"recruiter",fr)=="Sur site")
        data.put("normalizedContent",proof)
        proof.put("remoteModeConfirmed",true)
        check(listedMode(data,"discovery",fr)=="Sur site")
        data.put("remoteMode","YES")
        check(listedMode(data,"discovery",DeskLanguage(true,false))=="Remote")
        proof.put("remoteModeConfirmed",false)
        check(listedMode(data,"discovery",DeskLanguage(false,true)).isEmpty())
        check(listedMode(data,"recruiter",DeskLanguage(false,true))=="عن بُعد")
    }

    @Test fun partnerExpiryAndSections(){
        val session=isolatedTalent{_,_->error("offline")}
        val now=checkNotNull(session.serverTime.bounds()).latest
        fun row(key:String,delta:Long)=JSONObject().put("title","Poste "+key)
            .put("sourceUrl","https://remowork.life/jobs/12345").put("sourceKey",key.repeat(64))
            .put("sourcePlatform","RemoWork").put("remoteMode","REMOTE").put("applicationReady",false)
            .put("validUntil",java.time.Instant.ofEpochMilli(now+delta).toString())
            .put("countryCode","CM").put("description","é".repeat(299)+"🎯"+"X".repeat(10))
        val rows=org.json.JSONArray().put(row("a",-5000)).put(row("b",600000)).put(row("b",600000)).put(row("c",90000000))
        check(visiblePartners(rows,"SN",session.serverTime).isEmpty())
        check(visiblePartners(rows,"CM",session.serverTime).single().first.getString("sourceKey")=="b".repeat(64))
        fun body(s:String)=offerParts(JSONObject().put("description",s),"Titre")
        val fr=body("Douala. Missions : Trier • Emballer • Profil recherché : CAP. Avantages : Bus. Comment postuler : En ligne")
        check(fr["missions"]==listOf("Trier","Emballer") && fr["profile"]==listOf("CAP.") && fr["application"]==listOf("En ligne"))
        check(body("Duties: Prepare deliveries. Requirements: Forklift licence")["profile"]==listOf("Forklift licence"))
        check(body("المهام: ترتيب المخزون؛ المتطلبات: شهادة")["profile"]==listOf("شهادة"))
        check(body("La fiche mentionne vos missions : voir https://example.org/role").keys==setOf("description"))
        val offer=NativeTalentOffer("north","recruiter","QA",null,null,50)
        val data=NativeTalentHomeData(recommendations=listOf(offer),matchingThreshold=50)
        check(NativeTalentHomeContract.recommended(data))
        check(!NativeTalentHomeContract.recommended(data.copy(recommendations=listOf(offer,offer.copy(match=49)))))
        check(!NativeTalentHomeContract.recommended(data.copy(matchingThreshold=null)))
        ui.setContent{Scene{t->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())){
            PartnerFeed(session,t,"CM",rows)
        }}}
        ui.onNodeWithTag("partner-open").performClick()
        ui.onNodeWithTag("partner-detail").performScrollTo().performClick()
        ui.onNodeWithTag("partner-description").performScrollTo().assertTextEquals("é".repeat(299)+"🎯")
        ui.onNodeWithTag("partner-next").assertDoesNotExist()
        check(opened.isEmpty())
    }

    @Test fun passiveRecruiter(){
        val entry=JSONObject().put("jobTitle","Coordinateur logistique").put("status","SUBMITTED")
            .put("submittedAt","2026-12-29T00:00:00Z").put("id","qa-ref").put("recruiterJobId","north")
        var count=0
        val allowed=mutableStateOf(false)
        lang.value="ar";dark.value=true;scale.value=2f
        ui.setContent{Scene{t->Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())){
            IncomingApplication(JSONObject(entry.toString()).put("directCvAvailable",allowed.value),t,"QA"){count++}
        }}}
        ui.onNodeWithTag("recruiter-document",useUnmergedTree=true).assertDoesNotExist()
        ui.runOnIdle{allowed.value=true}
        ui.onNodeWithTag("recruiter-document",useUnmergedTree=true).performScrollTo().assertIsDisplayed()
        check(count==0)
        ui.onNodeWithTag("recruiter-receipt").performClick()
        check(count==1)
    }
}
