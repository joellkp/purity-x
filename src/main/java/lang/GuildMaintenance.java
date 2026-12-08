package lang;

import constants.Constants;
import io.db.DataManager;
import lang.time.Session;
import net.dv8tion.jda.api.entities.Activity;

import java.io.IOException;
import java.time.LocalDate;

public class GuildMaintenance implements Runnable {

    private int index;

    @Override
    public void run() {
        LocalDate processedDate = LocalDate.now();
        boolean archivePending = false;

        int i = 0, j = 0, k = 0, l = 0, m = 0;
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(1000);
                j++;k++;l++;i++;m++;
                for(Server server : Server.servers.values()) {
                    try {
                        server.update();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                Session.checkSessionExpireTime();
                if(i >= 5) {
                    i = 0;
                    LocalDate today = LocalDate.now();
                    if (today.isAfter(processedDate)) {
                        processedDate = today;
                        archivePending = true;
                        onNewDay();
                    }
                }
                if (j >= Constants.BACKUP_TIME) {
                    j = 0;
                    DataManager.createBackup();
                }
                if (k >= Constants.UPDATE_TIME) {
                    k = 0;
                    DataManager.updateData();
                    if (archivePending) {
                        DataManager.storeMessages();
                        archivePending = false;
                    }
                }
                if(l >= Constants.RATE_CHANGE_TIME) {
                    l = 0;
                    Server.RateManager.changeServerRates();
                }
                if(m >= Constants.CHANGE_ACTIVITY_TIME) {
                    m = 0;
                    changeActivity();
                }
            }
            catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } catch (IOException | RuntimeException error) {
                System.err.println("Guild maintenance failed (" + error.getClass().getSimpleName() + ")");
            }
        }
    }

    void onNewDay() {
        for (Server server : Server.servers.values()) {
            try {
                server.onNewDay();
            } catch (RuntimeException error) {
                System.err.println("Daily guild update failed (" + error.getClass().getSimpleName() + ")");
            }
        }
    }

    public void changeActivity() {
        var entries = java.util.List.copyOf(PurityBot.stats.activityCounts().entrySet());
        var entry = entries.get(index % entries.size());
        PurityBot.jda.getPresence().setActivity(Activity.playing(entry.getKey().formatted(entry.getValue())));
        index = (index + 1) % entries.size();
    }
}
