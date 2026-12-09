package lang;

import io.db.DataManager;
import io.listeners.BoosterListener;
import io.listeners.InteractionListener;
import io.listeners.MessageListener;
import io.listeners.NameChangeListener;
import io.listeners.NewUserListener;
import io.listeners.PunishListener;
import io.listeners.VoiceActionListener;
import java.util.EnumSet;
import java.util.Map;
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

public class PurityBot {

    public static JDA jda;
    public static GuildMaintenance timer = new GuildMaintenance();
    public static Thread timerThread = null;
    public static Stats stats = new Stats();

    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !"--connect".equals(args[0])) {
            throw new IllegalArgumentException("Starting the bot requires --connect and DISCORD_BOT_TOKEN");
        }
        String token = System.getenv("DISCORD_BOT_TOKEN");
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("DISCORD_BOT_TOKEN is required");
        }
        ItemHandler.updateItemList();
        Lootbox.initializeItemTreeMap();
        stats = DataManager.loadStats();
        jda = JDABuilder.create(token, EnumSet.allOf(GatewayIntent.class))
                .setMemberCachePolicy(MemberCachePolicy.ALL)
                .setStatus(OnlineStatus.IDLE)
                .build();
        try {
            jda.awaitReady();
            loadData();
            CommandHandler.updateCommandList();
            jda.addEventListener(
                    new NameChangeListener(),
                    new NewUserListener(),
                    new MessageListener(),
                    new VoiceActionListener(),
                    new BoosterListener(),
                    new PunishListener(),
                    new InteractionListener());
            timerThread = new Thread(timer, "guild-maintenance");
            timerThread.start();
        } catch (Exception failure) {
            jda.shutdownNow();
            throw failure;
        }
    }

    private static void loadData() throws Exception {
        for (Guild guild : jda.getGuilds()) {
            Server server = DataManager.loadServer(guild.getIdLong());
            for (Member member : guild.loadMembers().get()) {
                User user = server.getUsers().computeIfAbsent(member.getIdLong(), User::new);
                if (member.getVoiceState() != null && member.getVoiceState().inAudioChannel()) {
                    user.getCooldowns().put(Cooldown.Type.VOICE_XP, new Cooldown(Cooldown.Type.VOICE_XP));
                } else {
                    user.getCooldowns().remove(Cooldown.Type.VOICE_XP);
                }
                user.setBanned(false);
            }
            server.initialize();
            Server.servers.put(guild.getIdLong(), server);
        }
    }

    public static class Stats {

        private Long amountUsedCommands = 0L;
        private Long amountItemsGenerated = 0L;
        private Long amountLootboxOpened = 0L;
        private Long amountUserStored = 0L;
        private transient Map<String, Long> statsMap = new java.util.LinkedHashMap<>();

        public Stats() {
            makeMap();
        }

        public Stats(
                Long amountUsedCommands, Long amountItemsGenerated, Long amountLootboxOpened, Long amountUserStored) {
            this.amountUsedCommands = amountUsedCommands;
            this.amountItemsGenerated = amountItemsGenerated;
            this.amountLootboxOpened = amountLootboxOpened;
            this.amountUserStored = amountUserStored;
            makeMap();
        }

        public synchronized Map<String, Long> activityCounts() {
            return new java.util.LinkedHashMap<>(statsMap);
        }

        public synchronized void makeMap() {
            statsMap = new java.util.LinkedHashMap<>();
            statsMap.put("| %d Befehle ausgeführt", this.amountUsedCommands);
            statsMap.put("| %d Items generiert", this.amountItemsGenerated);
            statsMap.put("| %d Lootboxen geöffnet", this.amountLootboxOpened);
            statsMap.put("| %d User gespeichert", this.amountUserStored);
        }

        public synchronized void addAmountUsedCommands(long amount) {
            this.amountUsedCommands += amount;
            makeMap();
        }

        public synchronized void addAmountItemsGenerated(long amount) {
            this.amountItemsGenerated += amount;
            makeMap();
        }

        public synchronized void addAmountLootboxOpened(long amount) {
            this.amountLootboxOpened += amount;
            makeMap();
        }

        public synchronized void addAmountUserStored(long amount) {
            this.amountUserStored += amount;
            makeMap();
        }

        public Long getAmountUsedCommands() {
            return amountUsedCommands;
        }

        public synchronized void setAmountUsedCommands(Long amountUsedCommands) {
            this.amountUsedCommands = amountUsedCommands;
            makeMap();
        }

        public Long getAmountItemsGenerated() {
            return amountItemsGenerated;
        }

        public synchronized void setAmountItemsGenerated(Long amountItemsGenerated) {
            this.amountItemsGenerated = amountItemsGenerated;
            makeMap();
        }

        public Long getAmountLootboxOpened() {
            return amountLootboxOpened;
        }

        public synchronized void setAmountLootboxOpened(Long amountLootboxOpened) {
            this.amountLootboxOpened = amountLootboxOpened;
            makeMap();
        }

        public Long getAmountUserStored() {
            return amountUserStored;
        }

        public synchronized void setAmountUserStored(Long amountUserStored) {
            this.amountUserStored = amountUserStored;
            makeMap();
        }
    }
}
