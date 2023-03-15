package lang;

import constants.Constants;
import io.db.DataManager;
import lang.time.Session;
import net.dv8tion.jda.api.entities.Activity;

import java.io.IOException;
import java.time.OffsetDateTime;

public class GuildMaintenance implements Runnable {

    private static volatile boolean running = true;
    private static volatile boolean paused = false;
    private static int index = 0;
    private static final Object reloader = new Object();

    @Override
    public synchronized void run() {

        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime tomorrow = now.minusHours(now.getHour()).minusMinutes(now.getMinute()).minusSeconds(now.getSecond()).plusDays(1);

        int i = 0, j = 0, k = 0, l = 0, m = 0;
        while (running) {
            synchronized(reloader) {
                if(paused) {
                    try {
                        synchronized(reloader) {
                            reloader.wait();
                        }
                    } catch (InterruptedException ignored) {
                    }
                }
            }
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
                    now = OffsetDateTime.now();
                    if(now.isAfter(tomorrow)) {
                        onNewDay();
                        tomorrow = tomorrow.plusDays(1);
                    }
                }
                if (j >= Constants.BACKUP_TIME) {
                    j = 0;
                    DataManager.createBackup();
                }
                if (k >= Constants.UPDATE_TIME) {
                    k = 0;
                    DataManager.updateData();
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
            catch (InterruptedException | IOException e) {
                e.printStackTrace();
                run();
            }
        }
        run();
    }

    public synchronized void onNewDay() {
        for(Server server : Server.servers.values()) {
            server.onNewDay();
        }
        DataManager.storeMessages();
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        synchronized (reloader) {
            paused = false;
            reloader.notifyAll();
        }
    }

    public void changeActivity() {
        String key = PurityBot.stats.statsMap.keySet().stream().toList().get(index);
        PurityBot.jda.getPresence().setActivity(Activity.playing(key.formatted(PurityBot.stats.statsMap.get(key))));
        index = (index + 1)%PurityBot.stats.statsMap.size();
    }
}
