package invalid.lab.hub;
public final class Destination extends Lab {
    @Override void run(String ignored) throws Exception {
        String id=state.getString("live","");
        boolean owner=state.getBoolean("owner",true);
        if (!owner || id.isEmpty() || !("lab.open."+id).equals(getIntent().getAction()) ||
            !allowed() || SystemClockCheck.expired(state)) {
            report(owner?"reject_replay":"reject_account");
            return;
        }
        require(state.edit().remove("live").commit());
        manager.cancelAll();
        report("opened_"+route);
    }
    static class SystemClockCheck {
        static boolean expired(android.content.SharedPreferences prefs) {
            return android.os.SystemClock.elapsedRealtime()>=prefs.getLong("deadline",0);
        }
    }
}
