package cm.naxa.widemeet

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.layout.*
import cm.naxa.widemeet.auth.*
import java.io.File

// Disposable layout around the unmodified product inbox, with synthetic session and gateway.
val LocalArabic=staticCompositionLocalOf { false }
fun businessLtr(value:String,arabic:Boolean)=value
@Composable fun MeetReadingPane(content:@Composable ()->Unit){Column{content()}}
@Composable fun MeetHeading(text:String,style:TextStyle=MaterialTheme.typography.bodyLarge){Text(text,style=style)}
@Composable fun MeetFeedback(text:String,color:androidx.compose.ui.graphics.Color){Text(text,color=color)}
@Composable fun NoticeWait(text:String){Text(text)}
@Composable fun MeetActions(horizontalArrangement:Arrangement.Horizontal,content:@Composable ()->Unit){
    Row(horizontalArrangement=horizontalArrangement){content()}
}
private val menuFr=listOf("Contacts et favoris","Actualités","Équipe","Réunions simultanées","Statistiques","Votes et enquêtes","Décisions et tâches","Abonnements","Sécurité","Livechat et support","FAQ","Langue","Apparence","Paramètres","WideMeet Connect","Transcription et IA","Traduction et écoute")
internal fun Context.signal(label:String) {
    File(filesDir,"verdict").appendText(label+"\n")
}

class MainActivity:ComponentActivity() {
    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        display(intent)
    }
    override fun onNewIntent(next:Intent){
        super.onNewIntent(next)
        setIntent(next)
        display(next)
    }
    private fun display(next:Intent){
        val p=Adapter.claim(this,next)
        if(p==null){
            check(next.action?.startsWith("invalid.lab.widemeet.open.")==true)
            signal(if(Adapter.reads==0 && Adapter.loads==0 && Adapter.permits==0) "stale_refused"
                else if(Adapter.reads==1 && Adapter.loads==2 && Adapter.permits==1) "replay_refused" else "guard_failed")
            finish()
            return
        }
        val nav=WideMeetNavigator()
        val source=RoomGateway { op,params,session ->
            val result=Adapter.request(this,p,session,op,params)
            if(Adapter.loads==1 && Adapter.reads==0)signal("inbox_no_read")
            result
        }
        setContent {
            MaterialTheme {
                if(nav.stacks[nav.selected].last()==menuFr[6]){
                    Column {
                        Text(menuFr[6])
                        // Independent of system PendingIntent cancellation and task reuse.
                        TextButton(onClick={
                            val action=checkNotNull(next.action)
                            val duplicate=Intent(this@MainActivity,MainActivity::class.java)
                                .setAction(action)
                                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            signal("replay_dispatched")
                            startActivity(duplicate)
                        }) { Text("Replay") }
                    }
                    LaunchedEffect(Unit){
                        check(Adapter.valid(this@MainActivity,p)&&Adapter.reads==1&&Adapter.loads==2&&Adapter.permits==1)
                        signal("task_authorized")
                    }
                }else{
                    NoticeInbox(true,source,p.session){kind->
                        check(Adapter.valid(this@MainActivity,p))
                        val menuLabels=menuFr
                        val navigation=nav
                        fun route(fr:String,en:String)=fr
                        when{kind.startsWith("task_")->navigation.open(menuLabels[6]);kind=="minutes_published"->{navigation.select(3,true)};kind=="periodic_report"->navigation.open(menuLabels[4]);kind=="subscription_expiring"->navigation.open(menuLabels[7]);kind=="company_news"->navigation.open(route("Actualités","News"));kind=="company_announcement"->navigation.open("company-announcements");else->{navigation.select(1,true)}}
                    }
                }
            }
        }
    }
}
