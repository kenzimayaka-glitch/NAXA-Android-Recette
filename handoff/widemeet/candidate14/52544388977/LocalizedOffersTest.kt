package cm.naxa.widemeet

import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import org.junit.*

class LocalizedOffersTest {
 @get:Rule val ui=createAndroidComposeRule<ComponentActivity>()
 @Before fun secure(){ui.runOnUiThread{ui.activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)}}
 @Test fun newRatesEnglish(){prices(false)}
 @Test fun newRatesArabic(){prices(true)}
 private fun prices(ar:Boolean){
    val density=androidx.compose.ui.platform.LocalDensity
    var night by mutableStateOf(ar)
    ui.setContent{
     CompositionLocalProvider(LocalArabic provides ar,
       LocalMeetingMotion provides false,
       androidx.compose.ui.platform.LocalLayoutDirection provides if(ar) androidx.compose.ui.unit.LayoutDirection.Rtl else androidx.compose.ui.unit.LayoutDirection.Ltr,
       density provides androidx.compose.ui.unit.Density(density.current.density,2f)){
       androidx.compose.material3.MaterialTheme(colorScheme=meetingPalette(night),typography=localizedMeetingType(ar,night),shapes=meetingShapes){
        Column(Modifier.verticalScroll(rememberScrollState())){WideMeetQuote(!ar,"enterprise")}
       }
     }
    }
    fun checkText(m:String,y:String){
      val tag=ui.onNodeWithTag("wm-quote")
      tag.performScrollTo().assertIsDisplayed().assertTextEquals(if(ar)"\u2066$m FCFA\u2069/شهر · \u2066$y FCFA\u2069/سنة" else "$m FCFA/month · $y FCFA/year")
      val results=mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
      tag.performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult){it(results)}
      check(results.isNotEmpty()&&results.none{it.hasVisualOverflow})
      ui.onNodeWithTag("wm-order-prepare").assertDoesNotExist()
    }
    checkText("5 000","50 000")
    ui.onNodeWithText(if(ar)"Premium · إضافة ما يصل إلى 50 شخصًا" else "Premium · up to 50 added members").performScrollTo().performClick()
    checkText("20 000","100 000")
    ui.runOnIdle{night=!night}
    checkText("20 000","100 000")
 }
}
