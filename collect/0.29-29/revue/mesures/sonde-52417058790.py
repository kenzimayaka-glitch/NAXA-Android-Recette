import pathlib,re
test=pathlib.Path("app/src/androidTest/java")
(test/"ObserveFrame.kt").write_text("package cm.naxa.collect\n\nimport android.graphics.Bitmap\nimport android.os.Bundle\nimport androidx.compose.ui.graphics.asAndroidBitmap\nimport androidx.compose.ui.test.*\nimport androidx.compose.ui.test.junit4.ComposeTestRule\nimport androidx.test.platform.app.InstrumentationRegistry\nimport java.security.MessageDigest\nimport java.nio.ByteBuffer\n\ninternal fun observeFrame(rule:ComposeTestRule,id:String):String {\n    check(BuildConfig.DEBUG && BuildConfig.VERSION_CODE==29 && android.os.Build.VERSION.SDK_INT==35)\n    rule.waitForIdle()\n    val root=if(rule.onAllNodes(isDialog(),useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty())rule.onAllNodes(isDialog(),useUnmergedTree=true).onLast().assertIsDisplayed() else rule.onAllNodes(isRoot(),useUnmergedTree=true).onLast().assertIsDisplayed()\n    val img=root.captureToImage().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888,false)\n    try{\n        val w=img.width\n        val h=img.height\n        check(w>=48 && h>=48)\n        val bytes=ByteBuffer.allocate(img.byteCount)\n        img.copyPixelsToBuffer(bytes)\n        val digest=MessageDigest.getInstance(\"SHA-256\").digest(bytes.array()).joinToString(\"\"){\"%02x\".format(it.toInt() and 255)}\n        val tones=HashSet<Int>()\n        for(y in 0 until h step 7)for(x in 0 until w step 7) tones.add(img.getPixel(x,y))\n        check(tones.size>2)\n        InstrumentationRegistry.getInstrumentation().sendStatus(0,Bundle().apply{\n            putString(\"stream\",\"\\nFrame29=$id:$w:$h:\"+tones.size+\":\" +digest+\"\\n\")\n        })\n        return id\n    }finally{img.recycle()}\n}\n")
for name in ["SessionScreensTest","CaseScreensTest","RegistersTest","OwnerRestoreTest","FactorTest","DraftScreensTest","DeviceScreensTest","HistoryScreensTest","EvidenceScreensTest","LedgerScreensTest","AssignedVisitTest","RelayWindowTest","ClientScreensTest","RegisterHistoryTest","RouteScreensTest","ProofScreensTest","CollectionScreensTest","GroupReceiptTest","PeriodControlTest","FollowScreensTest","ReviewScreensTest","PeriodVisitsDeviceTest","IntegrationScreensTest","ConflictScreensTest","ReleaseReviewTest","SupportScreensTest"]:
    p=test/(name+".kt")
    raw=p.read_text()
    rule=re.search(r'val (\w+)\s*=\s*create(?:Android|Empty)?ComposeRule',raw).group(1)
    assert raw.count("VerifiedSurface=")==1
    a=raw.replace('VerifiedSurface=$id','VerifiedSurface=${observeFrame('+rule+',id)}')
    for k in ('S013','S141'):
        a=a.replace('VerifiedSurface='+k,'VerifiedSurface=${observeFrame('+rule+',"'+k+'")}')
    a=a.replace('VerifiedSurface="+mapping.getValue(spec.id)+','VerifiedSurface="+observeFrame('+rule+',mapping.getValue(spec.id))+')
    assert a!=raw
    p.write_text(raw if name in ["RegistersTest","CaseScreensTest","FactorTest","PeriodVisitsDeviceTest"] else a)
p=pathlib.Path('tests/run_access.py')
s=p.read_text()
s=s.replace('    marks=re.findall',"""    frames=re.findall(r'Frame29=(S[0-9]{3}:[0-9]+:[0-9]+:[0-9]+:[a-f0-9]{64})',report)
    for frame in frames: print('Render29',case,frame,flush=True)
    marks=re.findall""")
p.write_text(s)
(test/"MarksRenderTest.kt").write_text("package cm.naxa.collect\nimport androidx.activity.compose.setContent\nimport androidx.compose.runtime.mutableStateOf\nimport androidx.compose.ui.test.*\nimport androidx.compose.ui.test.junit4.createAndroidComposeRule\nimport org.junit.Rule\nimport org.junit.Test\nclass MarksRenderTest {\n @get:Rule val ui=createAndroidComposeRule<MainActivity>()\n @Test fun frames(){\n    val p=mutableStateOf(.22f)\n    ui.runOnUiThread {ui.activity.setContent{OpeningMarks(p.value)}}\n    for((index,v) in listOf(.22f,.60f,.88f).withIndex()){\n        ui.runOnIdle{p.value=v}\n        val a=ui.onNodeWithTag(\"opening-family\").assertIsDisplayed().getUnclippedBoundsInRoot()\n        val b=ui.onNodeWithTag(\"opening-product\").assertIsDisplayed().getUnclippedBoundsInRoot()\n        check(a.bottom<=b.top)\n        observeFrame(ui,\"S90\"+index)\n    }\n }\n}\n")
p.write_text(s.replace('allowed = {','allowed = {"MarksRenderTest",'))
def inject(name,anchor,expr):
    p=test/(name+".kt")
    raw=p.read_text()
    assert raw.count(anchor)==1
    indent=' '*(len(anchor)-len(anchor.lstrip()))
    p.write_text(raw.replace(anchor,indent+expr+'\n'+anchor))
inject("RegistersTest",'                press("back")\n                node("do-"+action)', 'observeFrame(ui,id)')
inject("CaseScreensTest",'                node("caseBack").performScrollTo().assertHasClickAction()', 'observeFrame(ui,mapping.getValue(spec.id))')
inject("FactorTest",'                compose.onNodeWithTag("institution-role").assertDoesNotExist()', 'observeFrame(compose,"S013")')
(test/"RealGestureTest.kt").write_text("package cm.naxa.collect\nimport androidx.compose.ui.test.*\nimport androidx.compose.ui.test.junit4.createAndroidComposeRule\nimport androidx.compose.ui.semantics.SemanticsProperties\nimport androidx.test.espresso.Espresso\nimport org.junit.Rule\nimport org.junit.Test\nclass RealGestureTest {\n @get:Rule val ui=createAndroidComposeRule<MainActivity>()\n @Test fun reentry(){\n    fun node(id:String)=ui.onNodeWithTag(id)\n    fun click(id:String)=node(id).performScrollTo().assertIsDisplayed().performTouchInput{click()}\n    ui.waitUntil(20000){ui.onAllNodesWithTag(\"open-login\").fetchSemanticsNodes().size==1}\n    click(\"open-login\")\n    click(\"recovery-open\")\n    node(\"recovery-request\").performScrollTo().assertIsNotEnabled()\n    observeFrame(ui,\"S015\")\n    Espresso.pressBack()\n    node(\"login-title\").assertExists()\n    click(\"login-cancel\")\n    node(\"collect-tab-2\").assertIsDisplayed().performTouchInput{click()}\n    ui.waitForIdle()\n    node(\"collect-tab-2\").assertIsSelected()\n    val list=node(\"workspaceList\")\n    fun position()=list.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value()\n    val before=position()\n    list.performTouchInput{swipeUp()}\n    ui.waitForIdle()\n    val after=position()\n    check(after>before)\n    observeFrame(ui,\"S084\")\n    list.performTouchInput{swipeDown()}\n    ui.waitForIdle()\n    check(position()<after)\n    node(\"collect-tab-0\").performTouchInput{click()}\n    node(\"collect-tab-0\").assertIsSelected()\n    observeFrame(ui,\"S014\")\n }\n}\n")
p.write_text(p.read_text().replace('allowed = {','allowed = {"RealGestureTest",'))
inject("PeriodVisitsDeviceTest",'                if(english)ui.onNodeWithTag("draft-export")','observeFrame(ui,"S141")')
