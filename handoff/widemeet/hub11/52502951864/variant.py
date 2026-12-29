from pathlib import Path
import hashlib
root=Path("../apps/android/widemeet/src")
assert (root/"debug/java/cm/naxa/widemeet/HubGateActivity.kt").is_file()
source=root/"main/java/cm/naxa/widemeet/PushPreferences.kt"
b=source.read_bytes()
assert hashlib.sha1(b'blob '+str(len(b)).encode()+b'\0'+b).hexdigest()=="d58ee437f50d8a27fe01c984a4d69ae7d3bbce56"
text=b.decode()
i=text.index("  val intent=PendingIntent.getActivity(context,0,Intent(context,MainActivity::class.java)")
j=text.index("  val n=Notification.Builder",i)
assert "FLAG_UPDATE_CURRENT" in text[i:j]
edited=text[:i]+"  val intent=LabReceipt.ticket(context,id,remaining)?:return\n"+text[j:]
source.write_text(edited)
print("WM_TEST_VARIANT",hashlib.sha256(source.read_bytes()).hexdigest())
