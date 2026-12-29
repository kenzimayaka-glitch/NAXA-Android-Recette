package com.jobly.android

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

/** Instrumented JUnit4 entry point: org.json and java.time from the device. No network or intents. */
class TalentOfferReadingTest {
    @Test fun detailTakesPriorityAndKeepsSingleCopy(){
        val job=JSONObject("""{
          "displayTitle":"<strong>Gestionnaire</strong>",
          "description":"Une copie non structurée",
          "detailSections":{"description":["Gestionnaire","Bureau de Douala","• Préparer les dossiers","Préparer les dossiers Négocier"],
              "missions":["Préparer les dossiers","Négocier","négocier"],
              "profile":["Autonomie"],"formation":["Master"],"benefits":["Transport"],"application":["Joindre son CV"]},
          "normalizedContent":{"sections":{"missions":["Ancien texte"],"skills":["Français","Anglais"]}}
        }""")
        val parts=offerParts(job,offerHeadline(job,job))
        assertEquals(listOf("description","missions","profile","education","skills","benefits","application"),parts.keys.toList())
        assertEquals(listOf("Bureau de Douala"),parts["description"])
        assertEquals(listOf("Préparer les dossiers","Négocier"),parts["missions"])
        assertEquals(listOf("Master"),parts["education"])
        assertEquals(listOf("Français","Anglais"),parts["skills"])
    }

    @Test fun shortAndMissingAreNotFilledIn(){
        val job=JSONObject("""{"title":"Chargé de suivi","description":"Suivi des opérations.","createdAt":"2026-12-28","salary":null}""")
        assertEquals(mapOf("description" to listOf("Suivi des opérations.")),offerParts(job,"Chargé de suivi"))
        assertEquals("",offerSalary(job,DeskLanguage(false)))
        assertEquals("",offerPublication(job,"discovery"))
        assertEquals("2026-12-28",offerPublication(job,"recruiter"))
        job.put("description","<p> </p>").put("detailSections",JSONObject("""{"benefits":[" "]}"""))
        assertTrue(offerParts(job,"").isEmpty())
    }

    @Test fun explicitHeadingsAndBulletsOnly(){
        val raw="""<style>.x{color:red}</style><p>Un poste à Yaoundé.</p>
            <h2>Missions</h2><ul><li>Négocier</li><li>Organiser</li></ul>
            Profil recherché : Autonomie &bull; Organisation
            Conditions et avantages : Transport
            Comment postuler : Envoyer un CV.
            <script>ignore()</script>"""
        val parts=offerParts(JSONObject().put("description",raw),"")
        assertEquals(listOf("Un poste à Yaoundé."),parts["description"])
        assertEquals(listOf("Négocier","Organiser"),parts["missions"])
        assertEquals(listOf("Autonomie","Organisation"),parts["profile"])
        assertEquals(listOf("Transport"),parts["benefits"])
        assertEquals(listOf("Envoyer un CV."),parts["application"])
    }

    @Test fun mixedScriptsAndUnknownLabelsStayVerbatim(){
        val raw="""Equipe : QA
            Responsibilities: Follow up.
            المهارات： التفاوض
            كيفية التقديم: إرسال السيرة الذاتية"""
        val parts=offerParts(JSONObject().put("description",raw),"")
        assertEquals(listOf("Equipe : QA"),parts["description"])
        assertEquals(listOf("Follow up."),parts["missions"])
        assertEquals(listOf("التفاوض"),parts["skills"])
        assertEquals(listOf("إرسال السيرة الذاتية"),parts["application"])
    }

    @Test fun longCopyIsLossless(){
        val raw=(1..84).joinToString(" "){"المهمة "+it+" · Douala. Suivi "+it+"."}
        val lines=offerParagraphs(raw)
        assertTrue(lines.size>3)
        assertTrue(lines.all{it.length<=320})
        assertEquals(raw,lines.joinToString(" "))
        val uninterrupted="ا".repeat(720)
        assertEquals(listOf(uninterrupted),offerParagraphs(uninterrupted))
    }

    @Test fun estimatedAndInvalidDatesAreNotSourceDates(){
        val job=JSONObject("""{"publishedAt":"2026-12-15","publicationDateEstimated":true}""")
        assertEquals("",offerPublication(job,"discovery"))
        job.put("sourcePublishedAt","2026-12-10")
        assertEquals("2026-12-10",offerPublication(job,"discovery"))
        assertEquals("",offerDate("2026-02-30",DeskLanguage(true),true))
        assertEquals("10 décembre 2026",offerDate("2026-12-10",DeskLanguage(false),false))
        assertEquals("10 December 2026",offerDate("2026-12-10",DeskLanguage(true),true))
        assertTrue(offerDate("2026-12-10",DeskLanguage(false,true),false).contains("ديسمبر"))
    }

    private fun external(url:String)=JSONObject()
        .put("sourceUrl","https://jobs.example.test/openings/42")
        .put("applicationReady",true)
        .put("applicationProfile",JSONObject().put("channel","EXTERNAL").put("applicationUrl",url))

    @Test fun sourceAloneNeverBecomesAForm(){
        val job=external("https://jobs.example.test/apply/42").put("applicationReady",false)
        assertNotNull(offerSource(job.getString("sourceUrl")))
        assertNull(offerExternalForm(job,"discovery"))
        job.put("applicationReady",true)
        val profile=job.getJSONObject("applicationProfile")
        profile.put("channel","SOURCE_ONLY")
        assertNull(offerExternalForm(job,"discovery"))
        profile.put("channel","EMAIL")
        assertNull(offerExternalForm(job,"discovery"))
        profile.put("channel","LINK").put("applicationAvailability","SOURCE_ONLY")
        assertNull(offerExternalForm(job,"discovery"))
    }

    @Test fun partnerFormIsDistinctAndExplicit(){
        val url="https://jobs.example.test/apply/42?utm_source=jobly"
        val job=external(url)
        assertEquals(url,offerExternalForm(job,"discovery")?.toASCIIString())
        assertNull(offerExternalForm(job,"recruiter"))
        assertNull(offerExternalForm(external(url).put("offerStatus","EXPIRED"),"discovery"))
        assertNull(offerExternalForm(external(url).put("sourceUrl","https://www.jobs.example.test/apply/42/"),"discovery"))
        job.getJSONObject("applicationProfile").put("applyUrl","https://jobs.example.test/apply/41")
        assertNull(offerExternalForm(job,"discovery"))
    }

    @Test fun ambiguousGenericOrUnsafeRoutesStayUnavailable(){
        listOf("https://jobs.example.test","https://jobs.example.test/careers","https://jobs.example.test/apply",
            "https://jobs.example.test/jobs/42","https://jobs.example.test/apply/42?redirect=https://other.example.test",
            "http://jobs.example.test/apply/42","https://user@jobs.example.test/apply/42",
            "https://jobs.example.test/../apply/42","https://jobs.example.test/%2f/apply/42",
            "https://127.0.0.1/apply/42","javascript:alert(1)").forEach{
                assertNull(it,offerExternalForm(external(it),"discovery"))
            }
    }
}
