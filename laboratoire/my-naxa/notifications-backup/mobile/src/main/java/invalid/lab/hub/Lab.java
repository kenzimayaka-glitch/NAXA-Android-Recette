package invalid.lab.hub;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.widget.TextView;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.JSONObject;

// Synthetic emulator applications only. No permission request, network, token, user or real endpoint.
public class Lab extends Activity {
    NotificationManager manager;
    SharedPreferences state;
    String brand, channel, project, app, route;
    int icon;

    void require(boolean ok) { if (!ok) throw new IllegalStateException(); }
    void setup() {
        require(BuildConfig.DEBUG);
        String pack = getPackageName();
        require(pack.equals("invalid.lab.kiosko") || pack.equals("invalid.lab.widemeet"));
        boolean kiosko = pack.endsWith(".kiosko");
        brand = kiosko ? "Kiosko" : "WideMeet";
        channel = kiosko ? "kiosko_attention" : "widemeet-notices";
        route = kiosko ? "workspace" : "inbox";
        icon = kiosko ? android.R.drawable.stat_notify_more : android.R.drawable.ic_dialog_info;
        app = kiosko ? "fixture-kiosko" : "fixture-widemeet";
        project = "fixture-lab-" + (kiosko?"kiosko":"widemeet") + "-project";
        manager = getSystemService(NotificationManager.class);
        state = getSharedPreferences("qa",MODE_PRIVATE);
        require(brand.contentEquals(getApplicationInfo().loadLabel(getPackageManager())));
    }
    void report(String label) {
        TextView v = new TextView(this);
        v.setText(brand+" · "+label);
        v.setTextSize(24f);
        setContentView(v);
        try (FileOutputStream out=openFileOutput("result",MODE_PRIVATE)) {
            out.write(label.getBytes(StandardCharsets.US_ASCII));
        } catch(Exception ex) { throw new IllegalStateException(); }
    }
    JSONObject packet(String name) throws Exception {
        try (BufferedReader in=new BufferedReader(new InputStreamReader(getAssets().open(name+".json"),StandardCharsets.UTF_8))) {
            return new JSONObject(in.readLine());
        }
    }
    boolean allowed() {
        return (Build.VERSION.SDK_INT < 33 || checkSelfPermission("android.permission.POST_NOTIFICATIONS")==PackageManager.PERMISSION_GRANTED)
            && manager.areNotificationsEnabled() && manager.getNotificationChannel(channel)!=null
            && manager.getNotificationChannel(channel).getImportance()!=NotificationManager.IMPORTANCE_NONE;
    }
    boolean audience(JSONObject meta, JSONObject data) throws Exception {
        return data.length()==2 && app.equals(data.getString("app_id"))
            && project.equals(meta.getString("project")) && getPackageName().equals(meta.getString("package"))
            && route.equals(meta.getString("route")) && channel.equals(meta.getString("channel"))
            && brand.equals(meta.getString("brand")) && getResources().getResourceEntryName(icon).equals(meta.getString("icon"));
    }
    PendingIntent pending(String id) {
        return PendingIntent.getActivity(this, id.hashCode(), new Intent(this,Destination.class)
            .setAction("lab.open."+id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    }
    boolean post(JSONObject meta,JSONObject data) throws Exception {
        if (!audience(meta,data)||!allowed()||!state.getBoolean("owner",true)) return false;
        String id = data.getString("notification_id");
        require(UUID.fromString(id).toString().equals(id));
        if (state.contains("seen:"+id)) return false;
        require(state.edit().putBoolean("seen:"+id,true).putString("live",id)
               .putLong("deadline",SystemClock.elapsedRealtime()+115000).commit());
        Notification notification=new Notification.Builder(this,channel)
            .setSmallIcon(icon).setContentTitle(brand).setContentText("Test local")
            .setVisibility(Notification.VISIBILITY_SECRET).setOnlyAlertOnce(true)
            .setTimeoutAfter(115000).setContentIntent(pending(id)).setAutoCancel(true).build();
        manager.notify(1,notification);
        return true;
    }
    void single() throws Exception {
        for(int i=0;i<40 && manager.getActiveNotifications().length!=1;i++) Thread.sleep(40);
        android.service.notification.StatusBarNotification[] list=manager.getActiveNotifications();
        require(list.length==1 && list[0].getPackageName().equals(getPackageName()));
        Notification n=list[0].getNotification();
        require(n.icon==icon && n.getChannelId().equals(channel));
        require(n.contentIntent.getCreatorPackage().equals(getPackageName()));
        require(brand.contentEquals(n.extras.getCharSequence(Notification.EXTRA_TITLE)));
        require("Test local".contentEquals(n.extras.getCharSequence(Notification.EXTRA_TEXT)));
        require(n.visibility==Notification.VISIBILITY_SECRET);
    }
    void empty() throws Exception {
        for(int i=0;i<40 && manager.getActiveNotifications().length!=0;i++) Thread.sleep(40);
        require(manager.getActiveNotifications().length==0);
    }
    void run(String cmd) throws Exception {
        JSONObject local=packet("local"), data=local.getJSONObject("data"), second=local.getJSONObject("second");
        if ("start".equals(cmd)) {
            manager.createNotificationChannel(new NotificationChannel(channel,brand,NotificationManager.IMPORTANCE_LOW));
            JSONObject foreign=packet("foreign");
            require(!post(foreign,foreign.getJSONObject("data")) && !post(local,foreign.getJSONObject("data")));
            require(!post(new JSONObject(local.toString()).put("project",foreign.getString("project")),data));
            require(!post(new JSONObject(local.toString()).put("route","external"),data));
            empty();
            if (Build.VERSION.SDK_INT>=33) {
                require(checkSelfPermission("android.permission.POST_NOTIFICATIONS")==PackageManager.PERMISSION_DENIED);
                require(!post(local,data));
                empty();
                report("permission_denied");
            } else {
                require(post(local,data) && !post(local,data));
                single();
                report("posted_"+getResources().getResourceEntryName(icon));
            }
        } else if ("replay".equals(cmd)) {
            require(!post(local,data));
            empty();
            pending(data.getString("notification_id")).send();
        } else if ("switch".equals(cmd)) {
            require(post(local,second));
            single();
            PendingIntent old=manager.getActiveNotifications()[0].getNotification().contentIntent;
            require(state.edit().putBoolean("owner",false).remove("live").commit());
            manager.cancelAll();
            empty();
            old.send();
        } else if ("blocked".equals(cmd)) {
            require(state.edit().putBoolean("owner",true).commit());
            require(allowed());
            manager.createNotificationChannel(new NotificationChannel(channel,brand,NotificationManager.IMPORTANCE_NONE));
            require(manager.getNotificationChannel(channel).getImportance()==NotificationManager.IMPORTANCE_NONE);
            JSONObject fresh=new JSONObject(data.toString()).put("notification_id",UUID.randomUUID().toString());
            require(!post(local,fresh));
            empty();
            report("channel_denied");
        } else throw new IllegalStateException();
    }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        try { setup(); run(getIntent().getStringExtra("mode")); }
        catch(Exception e) { report("fail"+e.getStackTrace()[0].getLineNumber()); }
    }
}
