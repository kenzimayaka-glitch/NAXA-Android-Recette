package cm.naxa.naxasecurity

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import cm.naxa.shared.backup.ArchiveTransfer
import cm.naxa.shared.backup.SafArchiveDocuments
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import java.io.File
import java.security.MessageDigest
import java.util.UUID

// Only on the disposable test APK. No chooser, external provider or persistent grants.
class VigilInstitutionalSafTest {
    private val lab=ArchiveLab()
    private val root=File(lab.context.cacheDir,"archive-lab")
    private val doc=File(root,UUID.randomUUID().toString()+".bin")
    private val resolver=lab.context.contentResolver
    private val guard=ArchiveTransfer.Guard { bytes ->
        runBlocking { lab.primary.previewReport(bytes) }
    }
    private fun result()=Intent().setData(FileProvider.getUriForFile(lab.context,"cm.naxa.naxasecurity.test.archive",doc))
    private fun newDocument()=SafArchiveDocuments.newDocument(resolver,Activity.RESULT_OK,result())
    private fun read()=ArchiveTransfer.readForPreview(
        SafArchiveDocuments.existingDocument(resolver,Activity.RESULT_OK,result()),2097152,guard)
    @Before fun start() {
        lab.start()
        check((root.isDirectory || root.mkdir()) && !doc.exists())
    }
    @After fun close() { doc.delete(); lab.close() }
    @Test fun encryptedPrivateDocumentRoundtrip()=runBlocking {
        val report=lab.primary.report(true)
        val raw=lab.file().readBytes()
        check(!doc.exists())
        val dst=newDocument()
        val sha=ArchiveTransfer.exportNew(raw,2097152,guard,dst)
        assertArrayEquals(MessageDigest.getInstance("SHA-256").digest(raw),sha)
        assertArrayEquals(raw,doc.readBytes())
        denied { dst.openNew().close() }
        lab.primary.removeReport()
        val preview=read()
        assertEquals(report.toString(),lab.primary.previewReport(preview).toString())
        assertFalse(lab.file().exists())
        assertEquals(1,lab.count)
        preview.fill(0)
    }
    @Test fun revocationAndDamagedDocument()=runBlocking {
        lab.primary.report(true)
        val original=lab.file().readBytes()
        lab.role="observer"
        denied { ArchiveTransfer.exportNew(original,2097152,guard,newDocument()) }
        assertFalse(doc.exists())
        lab.role="owner"
        ArchiveTransfer.exportNew(original,2097152,guard,newDocument())
        lab.active=false
        denied { read() }
        lab.active=true
        doc.writeBytes(original.copyOf(original.size-1))
        denied { read() }
        assertArrayEquals(original,lab.file().readBytes())
    }
    @Test fun cancelledAndNonContentResultsAreInert()=runBlocking {
        val create=SafArchiveDocuments.createBackup("test.bin","application/octet-stream")
        val open=SafArchiveDocuments.selectBackup()
        assertEquals(Intent.ACTION_CREATE_DOCUMENT,create.action)
        assertEquals(Intent.ACTION_OPEN_DOCUMENT,open.action)
        assertEquals(0,(open.flags or create.flags) and Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        denied { SafArchiveDocuments.newDocument(resolver,Activity.RESULT_CANCELED,result()) }
        denied { SafArchiveDocuments.existingDocument(resolver,Activity.RESULT_CANCELED,result()) }
        denied { SafArchiveDocuments.existingDocument(resolver,Activity.RESULT_OK,Intent().setData(Uri.fromFile(doc))) }
        assertFalse(doc.exists())
        assertFalse(lab.file().exists())
    }
}
