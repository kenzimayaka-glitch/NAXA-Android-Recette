package com.jobly.android

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.UUID

// JSONObject.getInt silently truncates fractions and accepts numeric strings.
// Jobly quotes whole, positive XAF amounts.
private fun JSONObject.positiveXaf(key:String):Int?=when(val raw=opt(key)){
    is Int->raw.takeIf{it>0}
    is Long->raw.takeIf{it in 1L..Int.MAX_VALUE.toLong()}?.toInt()
    else->null
}

internal fun checkedCheckout(result:JSONObject,amount:Int?=null,product:String="TALENT"):JSONObject{
    val payment=result.getJSONObject("payment")
    val order=result.getJSONObject("checkout")
    val plan=result.getJSONObject("subscription")
    check(product in setOf("TALENT","RECRUITER") && plan.field("productType")==product && plan.field("status")=="PENDING")
    check(payment.field("status") in setOf("PENDING","CREATED"))
    check(localId(payment.getString("id"))==order.field("paymentReference"))
    check(payment.field("currency")=="XAF" && order.field("currency")=="XAF")
    val price=checkNotNull(order.positiveXaf("amount"))
    check(payment.positiveXaf("amount")==price && (amount==null || amount==price))
    if(payment.has("subscriptionId"))check(payment.field("subscriptionId").isNotBlank() &&
        payment.field("subscriptionId")==plan.field("id"))
    if(payment.has("smsMerchantAccount"))check(payment.field("smsMerchantAccount")==order.field("merchantAccount"))
    if(payment.has("payerPhone"))check(payment.field("payerPhone")==order.field("payerPhone"))
    check(order.field("provider") in setOf("SMS_MTN","SMS_ORANGE") && payment.field("provider")==order.field("provider"))
    check(order.field("paymentCode").isNotBlank() && order.field("merchantAccount").isNotBlank())
    return order
}

// Tracking does not require live payment instructions. A revoked receiver must
// hide its USSD code without erasing the identity of an outstanding payment.
internal data class PendingTalentPayment(
    val id:String, val amount:Int, val provider:String, val merchant:String, val payer:String
)

internal fun pendingTalentPayment(result:JSONObject,product:String="TALENT"):PendingTalentPayment?=runCatching{
    if(!result.isNull("checkout")){
        val order=checkedCheckout(result,product=product)
        PendingTalentPayment(order.field("paymentReference"),checkNotNull(order.positiveXaf("amount")),
            order.field("provider"),order.field("merchantAccount"),order.field("payerPhone"))
    }else{
        val plan=result.getJSONObject("subscription")
        val payment=result.getJSONObject("payment")
        check(product in setOf("TALENT","RECRUITER") && plan.field("productType")==product && plan.field("status")=="PENDING")
        check(plan.field("id").isNotBlank() && payment.field("subscriptionId")==plan.field("id"))
        check(payment.field("status") in setOf("PENDING","CREATED") && payment.field("currency")=="XAF")
        check(payment.field("provider") in setOf("SMS_MTN","SMS_ORANGE"))
        check(payment.field("smsMerchantAccount").isNotBlank() && payment.field("payerPhone").isNotBlank())
        PendingTalentPayment(localId(payment.field("id")),checkNotNull(payment.positiveXaf("amount")),
            payment.field("provider"),payment.field("smsMerchantAccount"),payment.field("payerPhone"))
    }
}.getOrNull()

// An active entitlement may still be the old plan. Match the operator
// receipt and the independently reloaded subscription to the same order.
internal fun talentPaymentConfirmed(pending:JSONObject,reply:JSONObject,fresh:JSONObject?,product:String="TALENT"):Boolean{
    val order=pendingTalentPayment(pending,product)?:return false
    val request=pending.getJSONObject("subscription")
    val expected=request.field("requestedPlan")
    val id=request.field("id")
    if(id.isBlank() || expected !in setOf("START","PREMIUM","PRO"))return false
    val payment=reply.optJSONObject("payment")?:return false
    val active=fresh?.optJSONObject("subscription")?:return false
    return reply.opt("accepted")==true && reply.opt("matched")==true &&
        payment.field("id")==order.id && payment.field("status")=="SUCCESSFUL" &&
        payment.field("subscriptionId")==id && payment.field("currency")=="XAF" &&
        payment.positiveXaf("amount")==order.amount &&
        payment.field("provider")==order.provider &&
        payment.field("smsMerchantAccount")==order.merchant &&
        (order.payer.isBlank() || payment.field("payerPhone")==order.payer) &&
        active.field("id")==id && active.field("productType")==product &&
        active.field("status")=="ACTIVE" && active.field("plan")==expected &&
        (!active.has("planCode") || active.field("planCode")==expected)
}

// The authenticated server is the source of the quote. Never create a new order
// from a partial grid, a stale deployment or a quote belonging to another product.
// Outstanding orders retain the recorded price, including previous schedules.
internal fun renewalQuotes(reply:JSONObject,product:String):List<JSONObject>?{
    val expected=when(product){
        "TALENT"->mapOf("START" to 1000,"PREMIUM" to 4000,"PRO" to 5000)
        "RECRUITER"->mapOf("START" to 2000,"PREMIUM" to 10000,"PRO" to 15000)
        else->return null
    }
    if(reply.optJSONObject("subscription")?.field("productType")!=product)return null
    val rows=reply.optJSONArray("options")?:return null
    if(rows.length()!=expected.size)return null
    return expected.map{(code,monthly)->
        val row=(0 until rows.length()).mapNotNull{rows.optJSONObject(it)}.singleOrNull{it.field("code")==code}?:return null
        if(row.field("currency")!="XAF" || row.positiveXaf("monthly")!=monthly || row.positiveXaf("annual")!=monthly*10)return null
        row
    }
}

@Composable internal fun TalentRenewal(session:JoblySession,t:DeskLanguage,expired:()->Unit){
    if(session.institutionOnly || session.owner.isBlank())return
    val product=when(session.role){"talent"->"TALENT";"recruiter"->"RECRUITER";else->return}
    val ticket=session.billingTicket(product)
    key(session,product,ticket){
        RenewalForm(session,t,expired,product,ticket)
    }
}

@Composable private fun RenewalForm(session:JoblySession,t:DeskLanguage,expired:()->Unit,product:String,ticket:Long){
    fun active(){check(ticket==session.billingTicket(product))}
    var data by remember(session){mutableStateOf<JSONObject?>(null)}
    var busy by remember{mutableStateOf(false)}
    var notice by remember{mutableStateOf("")}
    val scope=rememberCoroutineScope()
    val focus=androidx.compose.ui.platform.LocalFocusManager.current
    fun act(block:suspend ()->Unit){
        if(busy)return
        focus.clearFocus(force=true)
        busy=true
        notice=""
        scope.launch{
            try{active();block();active()}
            catch(e:CancellationException){throw e}
            catch(e:Exception){
                if(e is JoblyFailure && e.status==401)expired()
                else{
                    data=null
                    notice=t.talentText("Statut non confirmé. Rechargez avant toute nouvelle opération.","Unconfirmed. Reload before another action.","حالة غير مؤكدة. أعد التحميل قبل أي عملية أخرى.")+" "+t.error(e)
                }
            }finally{busy=false}
        }
    }
    suspend fun refresh(){
        active()
        val reply=session.call("/subscription?productType="+product)
        active()
        check(reply.getJSONObject("subscription").field("productType")==product)
        data=reply
    }
    Button(onClick={act{refresh()}},enabled=!busy,modifier=Modifier.testTag("subscription-load")){
        Text(if(data==null)t.talentText("Renouveler ou suivre mon paiement","Renew or track my payment","تجديد الاشتراك أو متابعة الدفع") else t.talentText("Recharger mon abonnement","Reload subscription","تحديث اشتراكي"))
    }
    if(busy)LinearProgressIndicator()
    if(notice.isNotEmpty())Text(notice)
    val current=data?:return
    val sub=current.getJSONObject("subscription")
    Text(listOf(sub.field("plan"),statusLabel(sub.field("status"),t),deskLocalDate(sub.field("currentPeriodEnd"),t,showTime=false)).filter{it.isNotEmpty()}.joinToString(" · "))
    if(sub.field("status")=="PENDING"){
        val tracking=pendingTalentPayment(current,product)
        val order=current.optJSONObject("checkout")
        if(order==null){
            Text(t.talentText("Commande en attente. Ne payez pas sans coordonnées vérifiées.","Order pending. Do not pay without verified details.","طلب معلّق. لا تدفع من دون بيانات موثوقة."))
        }
        if(tracking==null){
            if(order!=null)Text(t.talentText("Commande non vérifiée. Rechargez avant de payer.","Unverified order. Reload before paying.","طلب غير متحقق منه. أعد التحميل قبل الدفع."))
            return
        }
        val id=tracking.id
        val requested=sub.field("requestedPlan")
        if(requested.isNotBlank())Text(t.talentText("Formule demandée","Requested plan","الباقة المطلوبة")+" · "+requested)
        Text(t.talentText("Montant exact","Exact amount","المبلغ المحدد")+" · "+tracking.amount+" XAF")
        SelectionContainer{Text(t.talentText("Référence Jobly","Jobly reference","مرجع Jobly")+" · "+id)}
        if(order!=null){
            Text(order.field("providerLabel")+" · "+order.field("merchantAccount"))
            SelectionContainer{Text(t.talentText("Code de paiement","Payment code","رمز الدفع")+" · "+order.field("paymentCode"))}
            Text(t.talentText("Validez sur le téléphone de paiement. Ne saisissez jamais votre PIN ici.","Approve on the payment phone. Never enter your PIN here.","أكّد الدفع على هاتف الدفع. لا تدخل رقمك السري هنا."))
        }
        var reference by remember(id){mutableStateOf("")}
        OutlinedTextField(reference,{reference=it.take(80)},Modifier.fillMaxWidth().keepFieldVisible(),enabled=!busy,singleLine=true,
            label={Text(t.talentText("Référence opérateur facultative","Optional operator reference","مرجع المشغّل (اختياري)"))})
        Button(enabled=!busy,onClick={act{
            val payload=JSONObject()
            if(reference.isNotBlank())payload.put("transactionId",reference.trim())
            val reply=session.call("/payments/"+localId(id)+"/verify","POST",payload)
            refresh()
            notice=if(talentPaymentConfirmed(current,reply,data,product))
                t.talentText("Paiement confirmé. Actualisez les droits.","Payment confirmed. Refresh entitlements.","تم تأكيد الدفع. حدّث صلاحياتك.")
            else t.talentText("Vérification demandée. Ne payez pas à nouveau. Si vous avez été débité, contactez l’assistance avec la référence Jobly.","Verification requested. Do not pay again. If you were charged, contact support with the Jobly reference.","طُلب التحقق. لا تدفع مرة أخرى. إن خُصم المبلغ، أرسل مرجع Jobly إلى الدعم.")+" "+id
        }}){Text(t.talentText("Vérifier le paiement","Check payment","التحقق من الدفع"))}
        return
    }
    if(product=="TALENT"){
        var promo by remember(current){mutableStateOf("")}
        OutlinedTextField(promo,{promo=it.take(48)},Modifier.fillMaxWidth().keepFieldVisible(),enabled=!busy,singleLine=true,
            label={Text(t.talentText("Code promotionnel","Promotion code","رمز ترويجي"))})
        ConfirmAction(t,t.talentText("Utiliser le code","Redeem code","استخدام الرمز"),promo.trim(),busy||promo.isBlank()){
            act{
                val response=session.call("/promo/redeem","POST",JSONObject().put("productType","TALENT").put("code",promo.trim()))
                check(response.getBoolean("activated") && response.field("productType")=="TALENT")
                refresh()
                notice=t.talentText("Code accepté. Actualisez les droits.","Code accepted. Refresh entitlements.","تم قبول الرمز. حدّث صلاحياتك.")
            }
        }
    }
    val available=current.optJSONArray("paymentProviders")
    val providers=mapOf("SMS_MTN" to "MTN MoMo","SMS_ORANGE" to "Orange Money").filterKeys { key ->
        // Older servers enforce availability on POST. An explicit empty or
        // invalid list must never show a payment form.
        !current.has("paymentProviders") || (available!=null && (0 until available.length()).any{available.opt(it)==key})
    }
    val options=current.optJSONArray("options")
    var selected by remember(current){mutableStateOf("")}
    var annual by remember(current){mutableStateOf(false)}
    var provider by remember(current){mutableStateOf("")}
    var phone by remember(current){mutableStateOf("")}
    val period=if(annual)"annual" else "monthly"
    val interval=if(annual)"ANNUAL" else "MONTHLY"
    val plans=renewalQuotes(current,product)
    if(plans==null || options==null){
        Text(t.talentText("Tarifs non confirmés. Rechargez votre abonnement.","Prices unconfirmed. Reload your subscription.","لم يتم تأكيد الأسعار. أعد تحميل الاشتراك."),
            Modifier.testTag("prices-unavailable"),color=MaterialTheme.colorScheme.error)
        return
    }
    Text(t.talentText("Choisir une formule","Choose a plan","اختر الباقة"),Modifier.semantics{heading()},style=MaterialTheme.typography.titleMedium)
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
        for(year in listOf(false,true)){
            FilterChip(annual==year,{
                if(annual!=year){annual=year;selected="";provider=""}
            },{Text(if(year)t.talentText("Annuel","Annual","سنوي") else t.talentText("Mensuel","Monthly","شهري"))},
                enabled=!busy,modifier=Modifier.weight(1f).heightIn(min=48.dp).testTag(if(year)"year" else "month"))
        }
    }
    if(annual)Text(t.talentText("12 mois au prix de 10","12 months for the price of 10","12 شهراً بسعر 10 أشهر"),style=MaterialTheme.typography.bodyMedium)
    for(option in plans){
        val name=option.field("code")
        val label=name.lowercase().replaceFirstChar{it.uppercase()}+" · "+option.field(period)+" FCFA"
        if(providers.isEmpty())Text(label,Modifier.testTag("quote-"+name))
        else FilterChip(selected==name,{selected=name},{Text(label)},enabled=!busy,
            modifier=Modifier.fillMaxWidth().heightIn(min=48.dp).testTag("quote-"+name))
    }
    if(providers.isEmpty()){
        Text(t.talentText("Mobile Money indisponible. Aucune commande ne sera créée.","Mobile Money unavailable. No order will be created.","الدفع عبر الهاتف غير متاح. لن يتم إنشاء طلب."),Modifier.testTag("no-checkout"))
        return
    }
    val amount=plans.firstOrNull{it.field("code")==selected}?.getInt(period)?:return
    providers.forEach{(code,label)->FilterChip(provider==code,{provider=code},{Text(label)},enabled=!busy)}
    OutlinedTextField(phone,{phone=it.take(22)},Modifier.testTag("payer").fillMaxWidth().keepFieldVisible(),singleLine=true,enabled=!busy,
        keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Phone),label={Text(t.talentText("Numéro du payeur","Payer phone number","رقم هاتف الدافع"))})
    val normalized=phone.replace(" ","").replace("-","")
    val enabled=provider in providers && normalized.matches(Regex("([+]?237)?[0-9]{9}"))
    val token=remember(current,selected,interval,normalized,provider,amount){UUID.randomUUID().toString()}
    val summary=selected+" · "+(if(annual)t.talentText("Un an","One year","سنة واحدة") else t.talentText("Un mois","One month","شهر واحد"))+
        " · "+amount+" XAF · "+providers[provider].orEmpty()+" · "+normalized
    ConfirmAction(t,t.talentText("Préparer le paiement","Prepare payment","تجهيز الدفع"),summary,!enabled||busy){
        val body=JSONObject().put("requestId",token).put("plan",selected).put("interval",interval)
            .put("phone",normalized).put("provider",provider).put("productType",product).put("quotedXaf",amount)
        act{
            val result=try{session.call("/subscription","POST",body)}
            catch(e:JoblyFailure){
                if(e.status!=409)throw e
                refresh()
                notice=t.talentText("Commande modifiée. Ne payez pas à nouveau. Vérifiez votre statut.","Order changed. Do not pay again. Check your status.","تغير الطلب. لا تدفع مجدداً. تحقق من حالة اشتراكك.")
                return@act
            }
            check(checkedCheckout(result,amount,product).field("provider")==body.field("provider"))
            check(result.getJSONObject("subscription").field("requestedPlan")==body.field("plan"))
            active()
            data=result
        }
    }
}
