package cm.naxa.kiosko

// Resources for isolated compilation only. No path to the release-update transport.
class MainActivity : invalid.lab.hub.Destination()
internal object BuildConfig { const val KIOSKO_FIREBASE_PUSH=true; const val VERSION_CODE=19 }
internal object KioskoUpdateActions { const val VIEW="unusedView"; const val INSTALL="unusedInstall" }
internal object KioskoArabicCopy { fun translate(s:String):String=error("fixture french only") }
internal class KioskoAppearancePreferences(c:android.content.Context) {
    fun read()=this
    val language get()=this
    val code get()="fr"
}
