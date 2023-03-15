package lang;

import io.db.DataManager;
import io.listeners.*;
import lang.executable.command.CommandHandler;
import lang.executable.item.ItemHandler;
import lang.executable.item.items.functional_items.Lootbox;
import lang.time.Cooldown;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.MemberCachePolicy;

import javax.security.auth.login.LoginException;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

public class PurityBot {

    public static JDA jda;
    public static GuildMaintenance timer = new GuildMaintenance();
    public static Thread timerThread = null;
    public static Stats stats = new Stats();

    public static void main(String[] args)
    {
        ItemHandler.updateItemList();
        Lootbox.initializeItemTreeMap();
        try
        {
            jda = JDABuilder.create(args[0], EnumSet.allOf(GatewayIntent.class))
                    .setMemberCachePolicy(MemberCachePolicy.ALL)
                    .setStatus(OnlineStatus.IDLE)
                    .addEventListeners(
                            new NameChangeListener(),
                            new NewUserListener(),
                            new MessageListener(),
                            new VoiceActionListener(),
                            new BoosterListener(),
                            new PunishListener(),
                            new InteractionListener())
                    .build();
            jda.awaitReady();
        }
        catch (InterruptedException | LoginException e) { e.printStackTrace(); }
        loadData();
        CommandHandler.updateCommandList();
        timerThread = new Thread(timer);
        try { Thread.sleep(6000); }
        catch (InterruptedException ignored) {}
        timerThread.start();
    }

    private synchronized static void loadData() {
        for(Guild g : jda.getGuilds()) {
            try {
                Server server = DataManager.loadServer(g.getIdLong());
                for(Member member : g.loadMembers().get()) {
                    if(!server.getUsers().containsKey(member.getIdLong())) {
                        User user = new User(member.getIdLong());
                        server.getUsers().put(member.getIdLong(), user);
                    } else {
                        User user = server.getUsers().get(member.getIdLong());
                        if(member.getVoiceState().inAudioChannel()) {
                            user.getCooldowns().put(Cooldown.Type.VOICE_XP, new Cooldown(Cooldown.Type.VOICE_XP));
                        } else {
                            user.getCooldowns().remove(Cooldown.Type.VOICE_XP);
                        }
                        if(user.isBanned()) {
                            user.setBanned(false);
                        }
                    }
                }
                server.initialize();
                Server.servers.put(g.getIdLong(), server);
            } catch (Exception e) {
                e.printStackTrace();

                Server server = new Server(g.getIdLong());
                DataManager.storeServer(server);
                for(Member member : g.loadMembers().get()) {
                    if(!server.getUsers().containsKey(member.getIdLong())) {
                        User user = new User(member.getIdLong());
                        server.getUsers().put(member.getIdLong(), user);
                    }
                }
                server.initialize();
                Server.servers.put(g.getIdLong(), server);
            }
        }
        try {
            stats = DataManager.loadStats();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static class Stats {

        private Long amountUsedCommands = 0L;
        private Long amountItemsGenerated = 0L;
        private Long amountLootboxOpened = 0L;
        private Long amountUserStored = 0L;
        public transient Map<String, Long> statsMap = new HashMap<>();

        public Stats() { makeMap(); }

        public Stats(Long amountUsedCommands, Long amountItemsGenerated, Long amountLootboxOpened, Long amountUserStored) {
            this.amountUsedCommands = amountUsedCommands;
            this.amountItemsGenerated = amountItemsGenerated;
            this.amountLootboxOpened = amountLootboxOpened;
            this.amountUserStored = amountUserStored;
            makeMap();
        }

        public void makeMap() {
            statsMap = new HashMap<>();
            statsMap.put("| %d Befehle ausgeführt", this.amountUsedCommands);
            statsMap.put("| %d Items generiert", this.amountItemsGenerated);
            statsMap.put("| %d Lootboxen geöffnet", this.amountLootboxOpened);
            statsMap.put("| %d User gespeichert", this.amountUserStored);
        }

        public void addAmountUsedCommands(long amount) {
            this.amountUsedCommands += amount;
            makeMap();
        }

        public void addAmountItemsGenerated(long amount) {
            this.amountItemsGenerated += amount;
            makeMap();
        }

        public void addAmountLootboxOpened(long amount) {
            this.amountLootboxOpened += amount;
            makeMap();
        }

        public void addAmountUserStored(long amount) {
            this.amountUserStored += amount;
            makeMap();
        }

        public Long getAmountUsedCommands() {
            return amountUsedCommands;
        }

        public void setAmountUsedCommands(Long amountUsedCommands) {
            this.amountUsedCommands = amountUsedCommands;
        }

        public Long getAmountItemsGenerated() {
            return amountItemsGenerated;
        }

        public void setAmountItemsGenerated(Long amountItemsGenerated) {
            this.amountItemsGenerated = amountItemsGenerated;
        }

        public Long getAmountLootboxOpened() {
            return amountLootboxOpened;
        }

        public void setAmountLootboxOpened(Long amountLootboxOpened) {
            this.amountLootboxOpened = amountLootboxOpened;
        }

        public Long getAmountUserStored() {
            return amountUserStored;
        }

        public void setAmountUserStored(Long amountUserStored) {
            this.amountUserStored = amountUserStored;
        }
    }
}
