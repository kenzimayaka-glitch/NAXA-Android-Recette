package cm.naxa.qa.keystoreprobe;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.view.WindowManager;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ProbeActivity extends Activity {
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private volatile boolean closed;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
        int padding=Math.round(16*getResources().getDisplayMetrics().density);box.setPadding(padding,padding,padding,padding);
        TextView title=new TextView(this);title.setText("Diagnostic temporaire KeyStore");title.setTextSize(22);box.addView(title);
        TextView notice=new TextView(this);notice.setText("Application QA indépendante. Aucun compte, aucun réseau, aucune clé Kiosko. Démarrer uniquement avec l’accord du propriétaire. Ne partager que les résultats techniques affichés.");box.addView(notice);
        Button run=new Button(this);run.setText("Exécuter les sondes locales A / B / C");box.addView(run);
        ScrollView scroll=new ScrollView(this);TextView output=new TextView(this);output.setText("En attente de lancement.");output.setTextIsSelectable(true);scroll.addView(output);box.addView(scroll,new LinearLayout.LayoutParams(-1,0,1f));setContentView(box);
        run.setOnClickListener(v->{
            run.setEnabled(false);output.setText("Vérifications locales en cours…");
            worker.execute(()->{
                String safe;
                try { safe=ProbeEngine.run().publicText(); }
                catch(Exception ignored) {safe="QA OT — résultat non confirmé.";}
                final String result=safe;
                runOnUiThread(()->{if(!closed){output.setText(result);}});

            });
        });
    }
    @Override protected void onDestroy(){closed=true;worker.shutdown();super.onDestroy();}
}
