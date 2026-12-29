package cm.naxa.collect

import java.io.File
import java.util.Base64
import java.util.UUID
import java.security.KeyStore
import java.security.cert.CertificateFactory
import javax.net.ssl.*

internal object BuildConfig {
    const val FIRST_JOIN=true
    const val BUILD_TYPE="release"
    const val DEBUG=false
    const val PILOT_PROJECT=""
    const val PILOT_PUBLIC=""
    const val PILOT_SITE=""
    const val ORG_PROJECT=""
    const val ORG_PUBLIC=""
    const val ORG_SITE=""
    var JOIN_HOST=""
    var JOIN_SPKI=""
}
internal object LocalTransport { const val endpoint="" }
internal class RemoteFailure(val code:Int):Exception()

fun main(args:Array<String>){
    fun sync(s:String){println(s);check(readLine()=="go")}
    check(PilotTarget.configured()==null && JoinService.configured()==null)
    sync("UNCONFIGURED")
    val dir=File(args[0])
    val phrase=File(dir,"transient").readText().toCharArray()
    val store=KeyStore.getInstance("PKCS12")
    File(dir,"client.p12").inputStream().use{store.load(it,phrase)}
    check(store.isKeyEntry("lab"))
    val km=KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
    km.init(store,phrase)
    val roots=KeyStore.getInstance("PKCS12")
    roots.load(null,null)
    File(dir,"ca.crt").inputStream().use{
        roots.setCertificateEntry("lab",CertificateFactory.getInstance("X.509").generateCertificate(it))
    }
    val tm=TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
    tm.init(roots)
    val ssl=SSLContext.getInstance("TLS")
    ssl.init(km.keyManagers,tm.trustManagers,null)
    HttpsURLConnection.setDefaultSSLSocketFactory(ssl.socketFactory)
    BuildConfig.JOIN_HOST="localhost:"+args[1]
    BuildConfig.JOIN_SPKI=Base64.getEncoder().encodeToString(File(dir,"authority.der").readBytes())
    val service=checkNotNull(JoinService.configured())
    val id=UUID.randomUUID().toString()
    check(service.fetch(id,true)==null && service.fetch(id,true)==null)
    sync("PENDING")
    val first=checkNotNull(service.fetch(id,false))
    check(first.fresh() && first.target.restricted)
    ActiveJoin.enter(first)
    check(PilotTarget.configured()===first.target)
    with(first.target){
        check(first.matches(url,key,site,first.actor) && allowedSite(url,key,site))
        check(!first.matches(url,key,site,UUID.randomUUID().toString()))
        check(!allowedSite(url,key,UUID.randomUUID().toString()))
    }
    sync("LOGIN")
    check(runCatching{service.fetch(id,false)}.exceptionOrNull() is IllegalArgumentException)
    sync("STALE")
    check(runCatching{service.fetch(id,false)}.exceptionOrNull() is IllegalArgumentException)
    sync("ALTERED")
    val renewed=checkNotNull(service.fetch(id,false))
    check(renewed.binding==first.binding)
    ActiveJoin.enter(renewed)
    sync("FRESH")
    check(runCatching{service.fetch(id,false)}.exceptionOrNull() is Withdrawn)
    ActiveJoin.leave(renewed)
    check(PilotTarget.configured()==null)
    sync("WITHDRAWN")
}