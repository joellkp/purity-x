package lang;

import constants.Constants;
import io.db.DataManager;
import lang.executable.item.RateManager;

import java.io.IOException;

public class GuildMaintenance implements Runnable {

    public static boolean running = true;

    @Override
    public void run() {

        int j = 0, k = 0, l = 0;
        while (running) {
            try {
                Thread.sleep(1000);
                j++;k++;l++;
                for(Server server : Server.servers.values()) {
                    server.update();
                    server.recalculateClanXpAmount();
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
                    RateManager.changeServerRates();
                }
            }
            catch (InterruptedException | IOException ignored) {}
        }
    }
}
