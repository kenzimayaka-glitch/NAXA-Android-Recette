package cm.naxa.qa.keystoreprobe.test;
import android.app.Activity;
import android.app.Instrumentation;
import android.os.Bundle;
import cm.naxa.qa.keystoreprobe.ProbeEngine;
import java.security.ProviderException;
import java.security.KeyStoreException;

public final class ProbeInstrumentation extends Instrumentation {
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    @Override public void onStart(){
        Bundle result=new Bundle();
        try {
            // Synthetic error classification must expose only fixed labels,
            // never the deliberately planted raw error.
            ProbeEngine.Event test=ProbeEngine.classifyForTest(new ProviderException("DO_NOT_EXPOSE",new KeyStoreException("DO_NOT_EXPOSE_CAUSE")));
            if(!test.line().contains("PV-JK")||test.line().contains("DO_NOT_EXPOSE"))throw new AssertionError();
            ProbeEngine.Report r=ProbeEngine.run();
            if(!r.attempted(ProbeEngine.Case.A)||!r.attempted(ProbeEngine.Case.B)||!r.cleanupConfirmed())throw new AssertionError();
            if(!r.passed(ProbeEngine.Case.A,ProbeEngine.Step.KG)||!r.passed(ProbeEngine.Case.A,ProbeEngine.Step.PK)||!r.passed(ProbeEngine.Case.A,ProbeEngine.Step.SV))throw new AssertionError();
            if(r.passed(ProbeEngine.Case.B,ProbeEngine.Step.KG)&&!r.passed(ProbeEngine.Case.B,ProbeEngine.Step.SV))throw new AssertionError();
            StringBuilder safe=new StringBuilder("PASS classifier, execution, A local signing and cleanup.\n");
            for(ProbeEngine.Event e:r.events()){
                String line=e.line();
                if(!line.matches("[ABC] [A-Z]{2} (OK|YES|NO|FAIL|SKIP)( [A-Z]{2}(-[A-Z]{2})?)? [0-9]{1,6}ms"))throw new AssertionError();
                safe.append(line).append('\n');
            }
            result.putString("stream",safe.toString()+"PASS QA probe instrumentation\n");finish(Activity.RESULT_OK,result);
        }catch(Throwable ignored){
            result.putString("stream","FAIL QA probe invariant\n");finish(Activity.RESULT_CANCELED,result);
        }
    }
}
