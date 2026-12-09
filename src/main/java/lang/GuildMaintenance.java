package lang;

import constants.Constants;
import io.db.DataManager;
import java.io.IOException;
import java.time.LocalDate;
import lang.time.Session;
import net.dv8tion.jda.api.entities.Activity;

public class GuildMaintenance implements Runnable {

    private static final int DAY_CHECK_INTERVAL_SECONDS = 5;

    private int activityIndex;

    @Override
    public void run() {
        LocalDate processedDate = LocalDate.now();
        boolean archivePending = false;

        int secondsSinceDayCheck = 0;
        int secondsSinceBackup = 0;
        int secondsSinceSave = 0;
        int secondsSinceRateChange = 0;
        int secondsSinceActivityChange = 0;
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(1000);
                secondsSinceDayCheck++;
                secondsSinceBackup++;
                secondsSinceSave++;
                secondsSinceRateChange++;
                secondsSinceActivityChange++;

                for (Server server : Server.servers.values()) {
                    try {
                        server.update();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                Session.checkSessionExpireTime();
                if (secondsSinceDayCheck >= DAY_CHECK_INTERVAL_SECONDS) {
                    secondsSinceDayCheck = 0;
                    LocalDate today = LocalDate.now();
                    if (today.isAfter(processedDate)) {
                        processedDate = today;
                        archivePending = true;
                        onNewDay();
                    }
                }
                if (secondsSinceBackup >= Constants.BACKUP_TIME) {
                    secondsSinceBackup = 0;
                    DataManager.createBackup();
                }
                if (secondsSinceSave >= Constants.UPDATE_TIME) {
                    secondsSinceSave = 0;
                    DataManager.updateData();
                    if (archivePending) {
                        DataManager.storeMessages();
                        archivePending = false;
                    }
                }
                if (secondsSinceRateChange >= Constants.RATE_CHANGE_TIME) {
                    secondsSinceRateChange = 0;
                    Server.RateManager.changeServerRates();
                }
                if (secondsSinceActivityChange >= Constants.CHANGE_ACTIVITY_TIME) {
                    secondsSinceActivityChange = 0;
                    changeActivity();
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } catch (IOException | RuntimeException error) {
                System.err.println(
                        "Guild maintenance failed (" + error.getClass().getSimpleName() + ")");
            }
        }
    }

    void onNewDay() {
        for (Server server : Server.servers.values()) {
            try {
                server.onNewDay();
            } catch (RuntimeException error) {
                System.err.println(
                        "Daily guild update failed (" + error.getClass().getSimpleName() + ")");
            }
        }
    }

    public void changeActivity() {
        var entries = java.util.List.copyOf(PurityBot.stats.activityCounts().entrySet());
        var entry = entries.get(activityIndex % entries.size());
        PurityBot.jda.getPresence().setActivity(Activity.playing(entry.getKey().formatted(entry.getValue())));
        activityIndex = (activityIndex + 1) % entries.size();
    }
}
