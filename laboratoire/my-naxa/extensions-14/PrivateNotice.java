package cm.naxa.notices;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
import java.util.Map;


/** Install only in an admitted host. No exported receiver, no provider SDK.
 * The host supplies vetted string resources, a monochrome icon, an existing channel
 * and a non-exported Activity. Authorization calls must resolve against the server.
 */
public final class PrivateNotice {
    private PrivateNotice(){}
    public interface Session {
        String expectedPackage();
        boolean currentAndOptedIn();
        boolean claimOnServer(String handle);
        boolean openOnServer(String handle);

    }
    static boolean valid(String handle){return handle!=null && handle.matches("[0-9a-f]{32}");}
    static boolean usable(Context c, Session s, String channel) {
        if(Build.VERSION.SDK_INT<26 || !c.getPackageName().equals(s.expectedPackage()) || !s.currentAndOptedIn())return false;
        if(Build.VERSION.SDK_INT>=33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return false;
        NotificationManager m=c.getSystemService(NotificationManager.class);
        NotificationChannel n=m.getNotificationChannel(channel);
        if(!m.areNotificationsEnabled() || n==null || n.getImportance()==NotificationManager.IMPORTANCE_NONE)return false;
        if(Build.VERSION.SDK_INT>=28 && n.getGroup()!=null){
            NotificationChannelGroup g=m.getNotificationChannelGroup(n.getGroup());
            if(g==null||g.isBlocked())return false;
        }
        return true;
    }
    // Worker thread. Only a generic, localized line without variables leaves the app.
    public static boolean display(Context c, Session s, Map<String,String> data, String channel,
            int icon, int genericText, Class<? extends Activity> target, long remainingMs) {
        if(data.size()!=2 || !"1".equals(data.get("v")) || remainingMs<=0 || icon==0 || !usable(c,s,channel))return false;
        String h=data.get("notice");
        if(!valid(h))return false;
        Intent i=new Intent(c,target).setPackage(c.getPackageName()).setAction(c.getPackageName()+".PRIVATE."+h);
        try {
            if(c.getPackageManager().getActivityInfo(i.getComponent(),0).exported)return false;
        } catch(PackageManager.NameNotFoundException e){return false;}
        long start=android.os.SystemClock.elapsedRealtime();
        if(!s.claimOnServer(h)||!usable(c,s,channel))return false;
        long ttl=remainingMs-(android.os.SystemClock.elapsedRealtime()-start);
        if(ttl<=0)return false;
        PendingIntent pi=PendingIntent.getActivity(c,0,i,PendingIntent.FLAG_ONE_SHOT|PendingIntent.FLAG_IMMUTABLE);
        CharSequence title=c.getApplicationInfo().loadLabel(c.getPackageManager());
        Notification publicView=new Notification.Builder(c,channel).setSmallIcon(icon)
                .setContentTitle(title).setContentText(c.getText(genericText)).build();
        Notification msg=new Notification.Builder(c,channel).setSmallIcon(icon)
                .setContentTitle(title).setContentText(c.getText(genericText)).setPublicVersion(publicView)
                .setVisibility(Notification.VISIBILITY_PRIVATE).setContentIntent(pi).setTimeoutAfter(ttl)
                .setAutoCancel(true).setOnlyAlertOnce(true).build();
        try {c.getSystemService(NotificationManager.class).notify("notice."+h,1,msg);}
        catch(SecurityException e){pi.cancel();return false;}
        return true;
    }
    // Invoke from a private activity on a worker after unlocking. The host re-reads the object.
    public static boolean admit(Context c,Session s,Intent i,String channel){
        String a=i.getAction(), prefix=c.getPackageName()+".PRIVATE.";
        if(a==null||!a.startsWith(prefix)||i.getData()!=null||!usable(c,s,channel))return false;
        String h=a.substring(prefix.length());
        return valid(h)&&!c.getSystemService(KeyguardManager.class).isDeviceLocked()&&s.openOnServer(h)&&usable(c,s,channel);
    }
    public static void withdraw(Context c,String h){
        if(valid(h))c.getSystemService(NotificationManager.class).cancel("notice."+h,1);
    }
}