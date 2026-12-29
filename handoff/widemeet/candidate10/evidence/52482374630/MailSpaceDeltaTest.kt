package cm.naxa.widemeet

import android.net.Uri
import android.os.SystemClock
import android.util.Base64
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.app.ActivityOptionsCompat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.activity.compose.setContent
import androidx.compose.ui.text.TextRange
import androidx.test.platform.app.InstrumentationRegistry
import cm.naxa.widemeet.auth.*
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference

class MailSpaceDeltaTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()
    private fun host(content:@Composable ()->Unit){ui.runOnUiThread{ui.activity.setContent(content=content)}}
    private fun id() = UUID.randomUUID().toString()
    private val member = id()
    private val peer = id()
    private val a = id()
    private val b = id()
    private val mail = id()
    private val file = id()
    private val now = System.currentTimeMillis()
    private val session = Session(
        "WIDEMEET", "a".repeat(64), member, id(),
        now + 600000, now, now, SystemClock.elapsedRealtime(), false, a,
        listOf(Workspace(a,"enterprise","A","staff",true),
               Workspace(b,"enterprise","B","staff",true)))
    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext
    private val url = "https://127.0.0.1:1/functions/v1/widemeet-auth"
    private val auth by lazy { AuthGateway(ctx,url) }
    private val rooms by lazy { RoomGateway(url) }
    private val pdf = "%PDF-1.4 synthetic".toByteArray()
    private fun rows(vararg v:JSONObject) =
        JSONObject().put("items",JSONArray(v.toList()))
    private fun contacts() = rows(JSONObject()
        .put("member_id",peer).put("display_name","Contact Alpha"))
    private fun attachment() = JSONObject().put("id",file)
        .put("name","Alpha.pdf").put("mime","application/pdf")
        .put("bytes",pdf.size).put("kind","file")
        .put("peer_id",peer).put("sender_id",peer)
        .put("sha256",chatMediaDigest(pdf))
        .put("published_at","2026-12-25T04:00:00Z")
    private fun waitText(s:String) = ui.waitUntil(10000) {
        ui.onAllNodesWithText(s).fetchSemanticsNodes().isNotEmpty()
    }
    private fun tap(s:String) {
        waitText(s)
        ui.onNodeWithText(s).performScrollTo().performClick()
    }
    private fun body() = ui.onNodeWithTag("wm-mail-body")
    private fun selection() =
        body().fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange]

     fun switchedSpaceCancelsDownloadEvenWhenReplyArrivesLate() {
        val gate = CompletableDeferred<Unit>()
        val job = AtomicReference<Job>()
        val log = mutableListOf<String>()
        val api = SharedDocumentService(session,
            { action,_ ->
                assertEquals("center-contacts",action)
                contacts()
            }, { error("No meetings") }, { op,data ->
                assertEquals(peer,data.getString("peer_id"))
                log.add(op)
                when(op) {
                    "list" -> rows(attachment())
                    "download" -> {
                        assertEquals(file,data.getString("id"))
                        job.set(currentCoroutineContext().job)
                        withContext(NonCancellable) { gate.await() }
                        attachment().put("state","ready")
                            .put("content",Base64.encodeToString(pdf,Base64.NO_WRAP))
                    }
                    else -> throw AssertionError(op)
                }
            })
        val other = session.copy(activeWorkspaceId=b)
        val otherApi = SharedDocumentService(other,
            {_,_->rows()}, {JSONArray()}, {_,_->throw AssertionError("Cross-space")})
        val active = mutableStateOf(session)
        var code = -1
        val registry = object:ActivityResultRegistry() {
            override fun <I,O> onLaunch(requestCode:Int,
                contract:ActivityResultContract<I,O>,input:I,
                options:ActivityOptionsCompat?) {
                assertEquals("Alpha.pdf",input)
                code=requestCode
            }
        }
        val owner = object:ActivityResultRegistryOwner {
            override val activityResultRegistry:ActivityResultRegistry=registry
        }
        val out = File(ctx.cacheDir,"isolated-${id()}.pdf")
        try {
            host {
                CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) {
                    MaterialTheme {
                        Column(Modifier.verticalScroll(rememberScrollState())) {
                            SharedDocumentsPanel(false,auth,rooms,active.value,
                                if(active.value==session)api else otherApi)
                        }
                    }
                }
            }
            tap("Documents partagés")
            tap("Charger les sources")
            tap("Contact Alpha")
            tap("Télécharger")
            ui.runOnIdle {
                assertTrue(registry.dispatchResult(code,Uri.fromFile(out)))
            }
            waitText("Vérification du fichier…")
            ui.waitUntil(10000) { job.get()!=null }
            ui.runOnIdle { active.value=other }
            ui.waitUntil(10000) { job.get().isCancelled }
            tap("Documents partagés")
            tap("Charger les sources")
            waitText("Aucune source disponible.")
            gate.complete(Unit)
            ui.waitUntil(10000) { job.get().isCompleted }
            ui.runOnIdle {
                assertEquals(listOf("list","list","download"),log)
                assertFalse(out.exists())
            }
            listOf("Alpha.pdf","Contact Alpha","Fichier enregistré.",
                "Vérification du fichier…").forEach {
                ui.onNodeWithText(it).assertDoesNotExist()
            }
        } finally {
            gate.complete(Unit)
            out.delete()
        }
    }

    private var version = 3
    private var text = "ABCDEFGHIJ"
    private fun draft() = JSONObject()
        .put("id",mail).put("subject","Projet Alpha")
        .put("signature","Équipe").put("updated_at","2026-12-25T01:00:00Z")
        .put("receipt",true).put("recipient_count",1)
        .put("recipient_ids",JSONArray().put(peer)).put("author_id",member)
        .put("body",text).put("version",version).put("confirmed",false)
        .put("relation","new").put("acknowledged",JSONArray())
        .put("attachment",attachment())
    private fun openDraft(send:suspend (JSONObject)->JSONObject) {
        check(BuildConfig.WIDEMEET_CHAT_MEDIA_ENABLED)
        val service=InternalMailService(session) { op,data ->
            when(op) {
                "center-contacts" -> contacts()
                "center-mail-list" -> if(data.getString("folder")=="drafts")
                    rows(draft()) else rows()
                "center-mail-open" -> {
                    assertEquals(mail,data.getString("id"))
                    draft()
                }
                "center-mail-send" -> send(data)
                else -> throw AssertionError(op)
            }
        }
        host {
            MaterialTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    InternalMailPanel(false,auth,rooms,session,service) {}
                }
            }
        }
        waitText("Aucun courrier.")
        tap("Brouillons")
        tap("Projet Alpha")
        waitText("Alpha.pdf")
    }

     fun lostAcknowledgementKeepsDraftAndRequiresExplicitRetry() {
        val calls=mutableListOf<String>()
        val gate=CompletableDeferred<Unit>()
        try {
            openDraft { data ->
                assertEquals(mail,data.getString("id"))
                assertEquals(file,data.getString("attachment_id"))
                assertEquals(peer,data.getJSONArray("recipient_ids").getString(0))
                assertEquals(3,data.getInt("version"))
                assertEquals(text,data.getString("body"))
                calls.add(data.toString())
                if(calls.size==1) {
                    gate.await()
                    throw java.io.IOException("Synthetic lost reply")
                }
                JSONObject().put("id",mail).put("version",4).put("sent",true)
            }
            tap("Envoyer le courrier")
            waitText("Vérification en cours…")
            ui.onNodeWithText("Envoyer le courrier").assertIsNotEnabled()
            gate.complete(Unit)
            waitText("Opération non confirmée. Vérifiez vos droits ou rechargez la liste.")
            ui.onNodeWithText("Courrier envoyé.").assertDoesNotExist()
            ui.onNodeWithText("Contact Alpha").assertIsSelected()
            ui.onNodeWithText("Alpha.pdf").assertExists()
            body().assertTextContains(text)
            ui.runOnIdle { assertEquals(1,calls.size) }
            tap("Envoyer le courrier")
            waitText("Courrier envoyé.")
            ui.runOnIdle {
                assertEquals(2,calls.size)
                assertEquals(calls.first(),calls.last())
            }
        } finally { gate.complete(Unit) }
    }

     fun reopeningUnchangedDraftRestoresOnlyItsOwnCursor() {
        openDraft { throw AssertionError("No send") }
        body().performScrollTo().performClick()
        body().performTextInputSelection(TextRange(4))
        assertEquals(TextRange(4),selection())
        tap("Retour")
        waitText("Confirmer")
        ui.onNodeWithText("Confirmer").assertIsDisplayed().performClick()
        tap("Projet Alpha")
        waitText("Alpha.pdf")
        ui.onNodeWithText("Contact Alpha").assertIsSelected()
        body().assertTextContains(text)
        assertEquals(TextRange(4),selection())
        tap("Retour")
        waitText("Confirmer")
        ui.onNodeWithText("Confirmer").assertIsDisplayed().performClick()
        waitText("Projet Alpha")
        ui.runOnIdle { version++; text="Nouveau corps" }
        tap("Projet Alpha")
        waitText("Alpha.pdf")
        body().assertTextContains("Nouveau corps")
        assertEquals(TextRange.Zero,selection())
    }

    @Test fun rotateEditorKeepsScopedSelectionAndAttachment(){
        check(android.os.Build.HARDWARE in setOf("ranchu","goldfish"))
        check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
        val activity=ui.activity
        check(activity.window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE!=0)
        val device=androidx.test.uiautomator.UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        openDraft { throw AssertionError("No send") }
        body().performScrollTo().performClick()
        body().performTextInputSelection(TextRange(4))
        try{
            for(left in listOf(true,false)){
                if(left)device.setOrientationLeft() else device.setOrientationNatural()
                ui.waitUntil(15000){(device.displayWidth>device.displayHeight)==left}
                ui.waitForIdle()
                check(ui.activity===activity && !activity.isFinishing)
                ui.onNodeWithText("Contact Alpha").assertIsSelected()
                ui.onNodeWithText("Alpha.pdf").assertExists()
                body().assertTextContains(text)
                assertEquals(TextRange(4),selection())
            }
        }finally{device.setOrientationNatural();device.unfreezeRotation()}
    }
}
