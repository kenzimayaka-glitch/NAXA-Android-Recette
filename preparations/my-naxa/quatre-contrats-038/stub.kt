package cm.naxa.collect
// Unit fixtures only. Never configured for release or hosted transport.
internal object BuildConfig {
 const val BUILD_TYPE="debug"
 const val FIRST_JOIN=true
 const val JOIN_HOST=""
 const val JOIN_SPKI=""
 const val PILOT_SITE=""
 const val PILOT_PROJECT=""
 const val PILOT_PUBLIC=""
 const val ORG_SITE=""
 const val ORG_PROJECT=""
 const val ORG_PUBLIC=""
}
internal val COLLECT_SIGNER="a".repeat(64)
