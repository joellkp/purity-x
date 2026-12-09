package lang;

import constants.Constants;
import io.listeners.BoosterListener;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import lang.executable.Executable;
import lang.executable.Executable.Permissions;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.functional_items.GoldenPin;
import lang.executable.item.items.functional_items.ImageLicenseBox;
import lang.executable.item.items.functional_items.ImagePermission;
import lang.executable.item.items.functional_items.Lootbox;
import lang.executable.item.items.functional_items.PinBox;
import lang.executable.item.items.functional_items.XpBoost;
import lang.executable.item.items.self_items.ColorChooser1;
import lang.executable.item.items.self_items.ColorChooser2;
import lang.executable.item.items.self_items.ProfileBorder;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import lang.time.Cooldown;
import lang.time.Giveaway;
import lang.time.Poll;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.UserSnowflake;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import util.EmbedUtil;
import util.MathUtil;

public class Server {

    public static Map<Long, Server> servers = new ConcurrentHashMap<>();

    private long serverId = 0;
    private Map<Long, User> users = new ConcurrentHashMap<>();
    private Map<String, Clan> clans = new ConcurrentHashMap<>();
    private int day = 1;
    private int tooltipCounter = 0;
    private Map<IdKeys, LinkedList<Long>> idMap = new ConcurrentHashMap<>();
    private Map<IdKeys, Map<String, Long>> roleMap = new ConcurrentHashMap<>();
    private Cooldown bumpCooldown = null;
    private Map<Long, Giveaway> giveaways = new ConcurrentHashMap<>();
    private Map<Long, Poll> polls = new ConcurrentHashMap<>();
    private final transient java.util.Set<Long> activeDropMessages = new java.util.HashSet<>();
    private transient Cooldown topicCooldown = new Cooldown(Cooldown.Type.TOPIC, OffsetDateTime.now());

    private transient Cooldown tooltipCooldown = new Cooldown(Cooldown.Type.TOOLTIP, OffsetDateTime.now());
    private transient Map<Long, Clan> clanIdMap = new ConcurrentHashMap<>();
    private transient Map<String, Clan> clanTagMap = new ConcurrentHashMap<>();
    private transient Map<Long, Long> supportTicketMap = new ConcurrentHashMap<>();
    private transient XpManager xpManager;
    private transient CooldownManager cooldownManager;
    private transient RateManager rateManager;

    private List<Long> birthdayPeopleIds = new ArrayList<>();

    // Discord assigns a fresh channel ID on creation. Historical IDs do not prove ownership.
    private final transient java.util.Set<Long> temporaryVoiceChannels = ConcurrentHashMap.newKeySet();

    public void registerTemporaryVoiceChannel(long id) {
        temporaryVoiceChannels.add(id);
    }

    public boolean ownsTemporaryVoiceChannel(long id) {
        return temporaryVoiceChannels.contains(id);
    }

    public void forgetTemporaryVoiceChannel(long id) {
        temporaryVoiceChannels.remove(id);
    }

    public boolean canRemoveTemporaryVoiceChannel(long id, boolean empty) {
        long creator = getId(IdKeys.VOICE_CREATE_CHANNEL);
        return creator != 0
                && creator != id
                && empty
                && ownsTemporaryVoiceChannel(id)
                && !getIds(IdKeys.VOICE_CHANNEL).contains(id);
    }

    public User commandMember(long memberId, long discordOwnerId) {
        if (discordOwnerId > 0 && memberId == discordOwnerId) {
            return users.computeIfAbsent(memberId, User::new);
        }
        return users.get(memberId);
    }

    public enum PermissionChange {
        GRANTED,
        REVOKED,
        DENIED
    }

    public synchronized PermissionChange toggleStaffPermission(
            long guildOwnerId, User actor, User target, Permissions permission) {
        if (guildOwnerId <= 0
                || actor == null
                || target == null
                || actor == target
                || target.getUserId() == guildOwnerId
                || users.get(actor.getUserId()) != actor
                || users.get(target.getUserId()) != target
                || permission == null) {
            return PermissionChange.DENIED;
        }
        boolean guildOwner = actor.getUserId() == guildOwnerId;
        if (!guildOwner
                && (!actor.getPermissions().contains(Permissions.ADMIN)
                        || target.getPermissions().contains(Permissions.ADMIN))) {
            return PermissionChange.DENIED;
        }
        boolean assignable =
                switch (permission) {
                    case ADMIN -> guildOwner;
                    case ANALYST, CHATSUPPORTER, MODERATOR, TEAM, TESTER -> true;
                    default -> false;
                };
        if (!assignable) return PermissionChange.DENIED;
        boolean revoked = target.getPermissions().removeIf(permission::equals);
        if (!revoked) target.addPermission(permission);
        if (permission == Permissions.TEAM) {
            var members = getIds(IdKeys.TEAM_MEMBER);
            members.removeIf(id -> id == target.getUserId());
            if (!revoked) addId(IdKeys.TEAM_MEMBER, target.getUserId());
        }
        return revoked ? PermissionChange.REVOKED : PermissionChange.GRANTED;
    }

    public synchronized boolean buyItem(User member, Item item, int amount, double price) {
        if (member == null
                || users.get(member.getUserId()) != member
                || amount <= 0
                || !Double.isFinite(price)
                || price <= 0
                || !Double.isFinite(member.getBalance())
                || member.getBalance() < price
                || member.getItemAmount(item) > Integer.MAX_VALUE - amount) {
            return false;
        }
        member.addItemToInventory(item, amount);
        member.setBalance(member.getBalance() - price);
        return true;
    }

    public synchronized boolean sellItem(User member, Item item, int amount, double payout) {
        if (member == null
                || users.get(member.getUserId()) != member
                || amount <= 0
                || !Double.isFinite(payout)
                || payout <= 0
                || !Double.isFinite(member.getBalance() + payout)
                || member.getItemAmount(item) < amount) {
            return false;
        }
        member.removeItemFromInventory(item, amount);
        member.setBalance(member.getBalance() + payout);
        return true;
    }

    public synchronized boolean transferBalance(User from, User to, double amount) {
        if (from == null
                || to == null
                || from == to
                || !Double.isFinite(amount)
                || amount <= 0
                || users.get(from.getUserId()) != from
                || users.get(to.getUserId()) != to
                || from.getBalance() < amount
                || !Double.isFinite(to.getBalance() + amount)) {
            return false;
        }
        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);
        return true;
    }

    public Server() {}

    public Server(long serverId) {
        this.serverId = serverId;
        for (Server.IdKeys key : Server.IdKeys.values()) {
            if (!key.name().startsWith("ROLE_")) {
                LinkedList<Long> list = new LinkedList<>();
                list.add(0L);
                idMap.put(key, list);
            }
        }

        Map<String, Long> roleColorMap = new HashMap<>();
        Map<String, Long> roleBorderMap = new HashMap<>();
        Map<String, Long> roleLevelMap = new HashMap<>();
        Map<String, Long> roleButtonMap = new HashMap<>();
        Map<Object[], Map<String, Long>> roleMaps = Map.of(
                Constants.ColorRoles.values(),
                roleColorMap,
                Constants.BorderRoles.values(),
                roleBorderMap,
                Constants.ReactionRoles.values(),
                roleButtonMap,
                Constants.LevelRoles.values(),
                roleLevelMap);
        for (Object[] o : roleMaps.keySet()) {
            for (Object p : o) {
                if (!roleMaps.get(o).containsKey(p.toString())) {
                    roleMaps.get(o).put(p.toString(), 0L);
                }
            }
        }
        roleMap.put(IdKeys.ROLE_COLOR_MAP, roleColorMap);
        roleMap.put(IdKeys.ROLE_BORDER_MAP, roleBorderMap);
        roleMap.put(IdKeys.ROLE_BUTTON_MAP, roleButtonMap);
        roleMap.put(IdKeys.ROLE_LEVEL_MAP, roleLevelMap);
    }

    public void initialize() {
        if (idMap.size() != IdKeys.values().length) {
            for (Server.IdKeys key : Server.IdKeys.values()) {
                if (!idMap.containsKey(key)) {
                    LinkedList<Long> list = new LinkedList<>();
                    list.add(0L);
                    idMap.put(key, list);
                }
            }
        }
        for (var entry : clans.entrySet()) {
            clanIdMap.put(entry.getValue().getOwnerId(), entry.getValue());
            if (entry.getValue().getTag() != null) {
                clanTagMap.put(entry.getValue().getTag(), entry.getValue());
            }
            for (var userId : entry.getValue().getClanMemberMap().keySet()) {
                users.get(userId).getClans().add(entry.getValue());
            }
        }
        xpManager = new XpManager(this);
        cooldownManager = new CooldownManager(this);
        rateManager = new RateManager();
        rateManager.changeRateValues(getId(IdKeys.RATES_CHANNEL));
        cooldownManager.checkBirthdays(this);
        if (day != OffsetDateTime.now().getDayOfMonth()) {
            onNewDay();
            day = OffsetDateTime.now().getDayOfMonth();
        }
    }

    public synchronized void update() {
        // RESET RATE AMOUNT TO RECALCULATE
        List<Long> memberIdList = PurityBot.jda.getGuildById(serverId).getMembers().stream()
                .map(Member::getIdLong)
                .collect(Collectors.toList());
        rateManager.totalJunkAmount = 0;
        rateManager.totalMetalAmount = 0;
        rateManager.totalJewelryAmount = 0;

        // UPDATE BUMP REMINDER
        if (getId(IdKeys.BUMP_CHANNEL) != 0 && bumpCooldown != null) {
            cooldownManager.checkBumpReminder();
        }

        // UPDATE USER COOLDOWNS AND RATES
        for (User user : users.values()) {
            if (!user.isBanned() && memberIdList.contains(user.getUserId())) {
                cooldownManager.checkCooldowns(user);
                rateManager.update(user);
            }
        }

        // UPDATE CLANS XP AND JOB
        for (Clan clan : clans.values()) {
            clan.calculateXpAmount(users);
            clan.checkJobStatus(users);
        }

        // UPDATE ACTIVE GIVEAWAYS
        if (giveaways.size() >= 1) {
            for (long messageId : giveaways.keySet()) {
                Giveaway giveaway = giveaways.get(messageId);
                if (giveaway.isUpdate()) {
                    try {
                        MessageChannel channel = PurityBot.jda.getTextChannelById(giveaway.getChannelId());
                        channel.editMessageEmbedsById(messageId, EmbedFactory.giveawayEmbed(giveaway))
                                .queue();
                        giveaway.setUpdate(false);
                        if (!giveaway.isActive() && giveaway.getWinnerIds().size() >= 1) {
                            String winners = giveaway.getWinnerIds().stream()
                                    .map("<@%d>"::formatted)
                                    .collect(Collectors.joining(", "));
                            String str2 = giveaway.getWinnerIds().size() > 1 ? "Ihr habt" : "Du hast";
                            Message message =
                                    channel.retrieveMessageById(messageId).complete();
                            message.reply("Herzlichen Glückwunsch, %s! %s bei dem Gewinnspiel %s gewonnen!"
                                            .formatted(winners, str2, giveaway.getDescription()))
                                    .queue();
                            message.editMessageComponents().complete();
                        }
                    } catch (Exception ignored) {
                    }
                }
                cooldownManager.checkGiveaway(messageId, giveaway);
            }
        }

        // UPDATE ACTIVE POLLS
        if (polls.size() >= 1) {
            for (long messageId : polls.keySet()) {
                Poll poll = polls.get(messageId);
                try {
                    MessageChannel channel = PurityBot.jda.getTextChannelById(poll.getChannelId());
                    cooldownManager.checkPoll(messageId);
                    if (poll.isUpdate() && poll.isActive()) {
                        try {
                            channel.editMessageEmbedsById(messageId, EmbedFactory.pollEmbed(poll))
                                    .queue();
                            poll.setUpdate(false);
                        } catch (Exception ignored) {
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        }

        // UPDATE AND CHECK BOOSTER
        if (getId(IdKeys.EVENT_CHANNEL) != 0 && PurityBot.jda.getGuildById(serverId) != null) {
            BoosterListener.onBoostUpdate(PurityBot.jda.getGuildById(serverId), this);
        }
    }

    public void onNewDay() {
        for (User user : users.values()) {
            if (user != null && !user.isBanned()) {
                user.setDailyVoiceMinutesCount(0);
                user.setDailyMessageCount(0);
                if (user.getCooldowns().containsKey(Cooldown.Type.VOICE_XP)) {
                    user.getCooldowns().remove(Cooldown.Type.VOICE_XP);
                    user.getCooldowns().put(Cooldown.Type.VOICE_XP, new Cooldown(Cooldown.Type.VOICE_XP));
                }
            }
        }
        cooldownManager.checkBirthdays(this);
        if (getId(IdKeys.DATE_CHANNEL) != 0) {
            String date = OffsetDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            var channel = PurityBot.jda.getVoiceChannelById(getId(IdKeys.DATE_CHANNEL));
            if (channel == null) return;
            channel.getManager()
                    .setName("%s, %s"
                            .formatted(
                                    OffsetDateTime.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.GERMAN),
                                    date))
                    .queue();
        }
    }

    public enum IdKeys {
        XP_CHANNEL(true),
        BOT_CHANNEL(true),
        FILTER_CHANNEL(true),
        MEDIA_CHANNEL(true),
        FEEDBACK_CHANNEL(true),
        VOICE_CHANNEL(true),
        TEAM_MEMBER(true),
        BOOSTER_MEMBER(true),
        BIRTHDAY_MEMBER(true),
        EVENT_CHANNEL(false),
        WELCOME_CHANNEL(false),
        LOG_CHANNEL(false),
        HIGHLIGHT_CHANNEL(false),
        INFO_CHANNEL(false),
        RULES_CHANNEL(false),
        SUPPORT_CHANNEL(false),
        VOICE_CREATE_CHANNEL(false),
        ROLE_CHANNEL(false),
        TEAM_CHANNEL(false),
        USER_COUNT_CHANNEL(false),
        DATE_CHANNEL(false),
        CLAN_CATEGORY(false),
        TICKET_CATEGORY(false),
        TEAM_ROLE(false),
        BOOSTER_ROLE(false),
        JAIL_ROLE(false),
        MUTE_ROLE(false),
        BIRTHDAY_ROLE(false),
        VIP_ROLE(false),
        BUMP_CHANNEL(false),
        BUMP_REMINDER_ROLE(false),
        MAIN_CHANNEL(false),
        BLACKLISTED_MEMBER(true),
        WHITELISTED_MEMBER(true),
        ROLE_BORDER_MAP(true),
        ROLE_COLOR_MAP(true),
        ROLE_BUTTON_MAP(true),
        ROLE_LEVEL_MAP(true),
        RATES_CHANNEL(false);

        private final boolean multiValuesAllowed;

        IdKeys(final boolean multiValuesAllowed) {
            this.multiValuesAllowed = multiValuesAllowed;
        }

        public boolean isMultiValuesAllowed() {
            return multiValuesAllowed;
        }
    }

    public record CooldownManager(Server server) {

        public void checkBumpReminder() {
            if (server.bumpCooldown.isExpired()) {
                try {
                    if (server.getId(IdKeys.MAIN_CHANNEL) != 0) {
                        PurityBot.jda
                                .getTextChannelById(server.getId(IdKeys.MAIN_CHANNEL))
                                .sendMessage(
                                        "Der Server kann wieder gebumpt werden! Wenn du uns unterstützen möchtest, verwende den `/bump`-Befehl im <#%d>-Channel!"
                                                .formatted(server.getId(IdKeys.BUMP_CHANNEL)))
                                .queue();
                    }
                    if (server.getId(IdKeys.BUMP_REMINDER_ROLE) != 0) {
                        PurityBot.jda
                                .getTextChannelById(server.getId(IdKeys.BUMP_CHANNEL))
                                .sendMessage(Constants.ARROW_EMOTE
                                        + " **Der Server** ist wieder bump-bar! <@&%d>"
                                                .formatted(server.getId(IdKeys.BUMP_REMINDER_ROLE)))
                                .queue();
                    }
                } catch (Exception ignored) {
                }
                server.bumpCooldown = null;
            }
        }

        public synchronized void checkGiveaway(long messageId, Giveaway giveaway) {
            if (giveaway.getCooldown().isExpired()) {
                if (giveaway.isActive()) {
                    giveaway.drawWinner();
                } else {
                    giveaway.delete(messageId);
                }
            }
        }

        public synchronized void checkPoll(long messageId) {
            Poll poll = server.getPolls().get(messageId);
            if (poll.getCooldown().isExpired()) {
                if (poll.isActive()) {
                    Message message = PurityBot.jda
                            .getTextChannelById(poll.getChannelId())
                            .retrieveMessageById(messageId)
                            .complete();
                    poll.finish(server, message);
                }
            }
        }

        public void checkCooldowns(User user) {
            Map<Cooldown.Type, Cooldown> cooldowns = user.getCooldowns();

            if (cooldowns.containsKey(Cooldown.Type.VOICE_XP)
                    && cooldowns.get(Cooldown.Type.VOICE_XP).isExpired()) {
                server.getXpManager().manageVoiceActivity(user);
            }
            if (cooldowns.containsKey(Cooldown.Type.XP_BOOST)
                    && cooldowns.get(Cooldown.Type.XP_BOOST).isExpired()) {
                cooldowns.remove(Cooldown.Type.XP_BOOST);
                user.setXpMultiplier(user.getXpMultiplier() / 2.0);
            }
            if (cooldowns.containsKey(Cooldown.Type.STEROIDS)
                    && cooldowns.get(Cooldown.Type.STEROIDS).isExpired()) {
                cooldowns.remove(Cooldown.Type.STEROIDS);
            }
            if (cooldowns.containsKey(Cooldown.Type.IMAGE_PERMISSION)
                    && cooldowns.get(Cooldown.Type.IMAGE_PERMISSION).isExpired()) {
                cooldowns.remove(Cooldown.Type.IMAGE_PERMISSION);
            }
            if (user.getBadReputationLevel() > 0
                    && cooldowns.get(Cooldown.Type.BAD_REP).isExpired()) {
                cooldowns.remove(Cooldown.Type.BAD_REP);
                user.setBadReputationLevel(0);
            }
            if (cooldowns.containsKey(Cooldown.Type.BOOST)
                    && cooldowns.get(Cooldown.Type.BOOST).isExpired()) {
                Member member = PurityBot.jda
                        .getGuildById(server.getServerId())
                        .retrieveMemberById(user.getUserId())
                        .complete();
                Messenger.postEvent(
                        true,
                        member.getAsMention(),
                        server,
                        EmbedFactory.event(
                                "28 Tage lang geboostet",
                                null,
                                null,
                                Messages.Events.BOOSTER28,
                                member.getAsMention()));
                cooldowns.get(Cooldown.Type.BOOST).extend(Duration.ofDays(28));
                user.addItemToInventory(new PinBox(), 1);
                user.addItemToInventory(new ImageLicenseBox(), 2);
                user.addItemToInventory(new XpBoost(), 3);
                user.addItemToInventory(new Lootbox(), 10);
                user.addItemToInventory(new GoldenPin(), 1);
            }
            if (cooldowns.containsKey(Cooldown.Type.MUTE)
                    && cooldowns.get(Cooldown.Type.MUTE).isExpired()) {
                cooldowns.remove(Cooldown.Type.MUTE);
                if (!user.getPermissions().contains(Executable.Permissions.USER)) {
                    user.addPermission(Executable.Permissions.USER);
                }
                Role muteRole =
                        PurityBot.jda.getGuildById(server.getServerId()).getRoleById(server.getId(IdKeys.MUTE_ROLE));
                PurityBot.jda
                        .getGuildById(server.getServerId())
                        .removeRoleFromMember(UserSnowflake.fromId(user.getUserId()), muteRole)
                        .queue();
            }
            if (cooldowns.containsKey(Cooldown.Type.VC_MUTE)
                    && cooldowns.get(Cooldown.Type.VC_MUTE).isExpired()) {
                cooldowns.remove(Cooldown.Type.VC_MUTE);
                if (PurityBot.jda
                        .getGuildById(server.getServerId())
                        .retrieveMemberById(user.getUserId())
                        .complete()
                        .getVoiceState()
                        .inAudioChannel()) {
                    PurityBot.jda
                            .getGuildById(server.getServerId())
                            .retrieveMemberById(user.getUserId())
                            .complete()
                            .mute(false)
                            .complete();
                }
            }
            if (cooldowns.containsKey(Cooldown.Type.TEMPBAN)
                    && cooldowns.get(Cooldown.Type.TEMPBAN).isExpired()) {
                PurityBot.jda
                        .getGuildById(server.getServerId())
                        .unban(UserSnowflake.fromId(user.getUserId()))
                        .queue();
                user.setBanned(false);
                cooldowns.remove(Cooldown.Type.TEMPBAN);
            }
        }

        public void checkBirthdays(Server server) {
            if (server.getId(IdKeys.BIRTHDAY_ROLE) == 0L) {
                return;
            }

            OffsetDateTime now = OffsetDateTime.now();
            Guild guild = PurityBot.jda.getGuildById(server.serverId);
            if (guild == null) return;
            Role birthdayRole = guild.getRoleById(server.getId(IdKeys.BIRTHDAY_ROLE));
            if (birthdayRole == null) return;
            for (long userId : server.getIds(IdKeys.BIRTHDAY_MEMBER)) {
                if (userId != 0) {
                    guild.removeRoleFromMember(UserSnowflake.fromId(userId), birthdayRole)
                            .complete();
                }
            }
            server.idMap.put(IdKeys.BIRTHDAY_MEMBER, new LinkedList<>());
            for (User user : server.users.values()) {
                if (user != null && !user.isBanned()) {
                    if (user.getBirthday() != null
                            && user.getBirthday().getMonth().equals(now.getMonth())
                            && user.getBirthday().getDayOfMonth() == now.getDayOfMonth()) {
                        server.addId(IdKeys.BIRTHDAY_MEMBER, user.getUserId());
                        guild.addRoleToMember(UserSnowflake.fromId(user.getUserId()), birthdayRole)
                                .complete();
                        String mention = guild.retrieveMemberById(user.getUserId())
                                .complete()
                                .getAsMention();
                        Messenger.postEvent(
                                false,
                                mention,
                                server,
                                EmbedFactory.event("Geburtstag", null, null, Messages.Events.BIRTHDAY, mention));
                    }
                }
            }
        }

        public void checkTooltipCounter(Server server) {
            if (server.getId(IdKeys.MAIN_CHANNEL) == 0L) {
                return;
            }

            if (server.getTooltipCooldown().isExpired()) {
                server.setTooltipCounter(0);
                server.setTooltipCooldown(new Cooldown(Cooldown.Type.TOOLTIP));
            }
        }
    }

    public static class RateManager {

        private static final double JUNK_PURCHASE_MULTIPLIER = 1.60;
        private static final double METAL_PURCHASE_MULTIPLIER = 1.35;
        private static final double JEWELRY_PURCHASE_MULTIPLIER = 1.20;

        private double junkRate = Constants.DEFAULT_JUNK_RATE;
        private double metalRate = Constants.DEFAULT_METAL_RATE;
        private double jewelryRate = Constants.DEFAULT_JEWELRY_RATE;
        private transient int totalJunkAmount = 0;
        private transient int totalMetalAmount = 0;
        private transient int totalJewelryAmount = 0;
        private final Random random = new Random();

        public double quotePurchase(Item item, int amount) {
            return quote(item, amount, true);
        }

        public double quoteSale(Item item, int amount) {
            return quote(item, amount, false);
        }

        private double quote(Item item, int amount, boolean purchase) {
            if (item.getClass() == Junk.class) {
                return junkRate * amount * (purchase ? JUNK_PURCHASE_MULTIPLIER : 1);
            }
            if (item.getClass() == Metal.class) {
                return metalRate * amount * (purchase ? METAL_PURCHASE_MULTIPLIER : 1);
            }
            if (item.getClass() == Jewelry.class) {
                return jewelryRate * amount * (purchase ? JEWELRY_PURCHASE_MULTIPLIER : 1);
            }
            ItemProperties properties = item.properties();
            return (purchase ? properties.shopPrice() : properties.sellValue()) * amount;
        }

        public void update(User user) {
            totalJunkAmount += user.getItemAmount(new Junk());
            totalMetalAmount += user.getItemAmount(new Metal());
            totalJewelryAmount += user.getItemAmount(new Jewelry());
        }

        public void changeRateValues(long channelId) {
            junkRate = getRandomRate(junkRate, Constants.MAXIMUM_JUNK_RATE, Constants.MINIMUM_JUNK_RATE);
            metalRate = getRandomRate(metalRate, Constants.MAXIMUM_METAL_RATE, Constants.MINIMUM_METAL_RATE);
            jewelryRate = getRandomRate(jewelryRate, Constants.MAXIMUM_JEWELRY_RATE, Constants.MINIMUM_JEWELRY_RATE);
            if (channelId != 0L) {
                TextChannel channel = PurityBot.jda.getTextChannelById(channelId);
                if (channel != null) changeChannelDescription(channel);
            }
        }

        public double getRandomRate(double currentRate, double maximumRate, double minimumRate) {
            int s = random.nextBoolean() ? 1 : -1;
            double change = getChange(currentRate, s == 1 ? maximumRate : minimumRate);

            return currentRate + (s * change);
        }

        public Double getChange(double currentRate, double limit) {
            double difference = MathUtil.round2(Math.abs(currentRate - limit));
            return Constants.RATE_CHANGE_PERCENTILE * MathUtil.round2(Math.random()) * difference;
        }

        public static void changeServerRates() {
            for (var entry : servers.entrySet()) {
                RateManager manager = entry.getValue().getRateManager();
                manager.changeRateValues(entry.getValue().getId(IdKeys.RATES_CHANNEL));
            }
        }

        public void changeChannelDescription(TextChannel channel) {
            String ratesField = "<< **Aktuelle Rates**: "
                    + "%1$s %2$s: **%3$,.2f** "
                            .formatted(
                                    Item.emoji(Junk.class),
                                    Junk.class
                                            .getAnnotation(ItemProperties.class)
                                            .name(),
                                    junkRate)
                    + "%1$s %2$s: **%3$,.2f** "
                            .formatted(
                                    Item.emoji(Metal.class),
                                    Metal.class
                                            .getAnnotation(ItemProperties.class)
                                            .name(),
                                    metalRate)
                    + "%1$s %2$s: **%3$,.2f** >>"
                            .formatted(
                                    Item.emoji(Jewelry.class),
                                    Jewelry.class
                                            .getAnnotation(ItemProperties.class)
                                            .name(),
                                    jewelryRate);

            if (channel.getTopic().contains("{{RATES}}")) {
                channel.getManager()
                        .setTopic(channel.getTopic().replace("{{RATES}}", ratesField))
                        .queue();
            } else {
                String topic = channel.getTopic();
                if (topic.contains("<<") && topic.contains(">>")) {
                    String[] topic1 = topic.split("<<");
                    String before = topic1[0];
                    String after = topic1[1].split(">>").length > 1 ? topic1[1].split(">>")[1] : " ";
                    topic = before + ratesField + after;
                    channel.getManager().setTopic(topic).queue();
                }
            }
        }

        public void changeRate(Item item, int amount, boolean sold) {
            switch (item.getClass().getSimpleName()) {
                case "Junk" -> {
                    if (sold) {
                        junkRate += ((double) amount / (double) totalJunkAmount)
                                * Math.abs((Constants.MAXIMUM_JUNK_RATE - junkRate));
                        totalJunkAmount -= amount;
                    } else {
                        totalJunkAmount += amount;
                        junkRate -= ((double) amount / (double) totalJunkAmount)
                                * Math.abs((junkRate - Constants.MINIMUM_JUNK_RATE));
                    }
                    junkRate = MathUtil.round2(junkRate);
                }
                case "Metal" -> {
                    if (sold) {
                        metalRate += ((double) amount / (double) totalMetalAmount)
                                * Math.abs((Constants.MAXIMUM_METAL_RATE - metalRate));
                        totalMetalAmount -= amount;
                    } else {
                        totalMetalAmount += amount;
                        metalRate -= ((double) amount / (double) totalMetalAmount)
                                * Math.abs((metalRate - Constants.MINIMUM_METAL_RATE));
                    }
                    metalRate = MathUtil.round2(metalRate);
                }
                case "Jewelry" -> {
                    if (sold) {
                        jewelryRate += ((double) amount / (double) totalJewelryAmount)
                                * Math.abs((Constants.MAXIMUM_JEWELRY_RATE - jewelryRate));
                        totalJewelryAmount -= amount;
                    } else {
                        totalJewelryAmount += amount;
                        jewelryRate -= ((double) amount / (double) totalJewelryAmount)
                                * Math.abs((jewelryRate - Constants.MINIMUM_JEWELRY_RATE));
                    }
                    jewelryRate = MathUtil.round2(jewelryRate);
                }
            }
        }

        public double getJunkRate() {
            return junkRate;
        }

        public double getMetalRate() {
            return metalRate;
        }

        public double getJewelryRate() {
            return jewelryRate;
        }

        public int getTotalJunkAmount() {
            return totalJunkAmount;
        }

        public int getTotalMetalAmount() {
            return totalMetalAmount;
        }

        public int getTotalJewelryAmount() {
            return totalJewelryAmount;
        }
    }

    public static class XpManager {

        private final Server server;
        private double xpMultiplier = 1.0;

        public XpManager(Server server) {
            this.server = server;
        }

        public synchronized void manageChatEvent(User user) {
            if (user.getCooldown(Cooldown.Type.CHAT_XP).isExpired()) {
                user.getCooldowns().put(Cooldown.Type.CHAT_XP, new Cooldown(Cooldown.Type.CHAT_XP));
                addXp(user, Constants.XP_GAIN_AMOUNT);
            }
        }

        public synchronized void manageVoiceActivity(User user) {
            if (PurityBot.jda
                            .getGuildById(server.getServerId())
                            .retrieveMemberById(user.getUserId())
                            .complete()
                    == null) {
                return;
            }
            Member member = PurityBot.jda
                    .getGuildById(server.getServerId())
                    .retrieveMemberById(user.getUserId())
                    .complete();

            if (member.getVoiceState().inAudioChannel()) {
                if (member.getVoiceState().getChannel().getMembers().size() >= 2
                        && !member.getVoiceState().isMuted()) {
                    user.setVoiceMinutesCount(user.getVoiceMinutesCount() + 1);
                    user.setDailyVoiceMinutesCount(user.getDailyVoiceMinutesCount() + 1);
                    if (user.getDailyVoiceMinutesCount() == 15) {
                        user.addItemToInventory(new Lootbox(), 1);
                        Messenger.postEvent(
                                user.isPing(),
                                member.getAsMention(),
                                server,
                                EmbedFactory.event(
                                        "Täglicher Erfolg: 15 Voice-Minuten",
                                        null,
                                        null,
                                        Messages.Events.VOICEMINUTES15,
                                        member.getAsMention(),
                                        Item.emoji(Lootbox.class)));
                    }
                    addXp(user, 2 * Constants.XP_GAIN_AMOUNT);
                }
                user.getCooldowns().put(Cooldown.Type.VOICE_XP, new Cooldown(Cooldown.Type.VOICE_XP));
            } else {
                user.getCooldowns().remove(Cooldown.Type.VOICE_XP);
            }
        }

        public synchronized void addXp(User user, double amount) {
            user.setXpAmount(user.getXpAmount() + amount * user.getXpMultiplier() * server.getXpMultiplier());
            checkForLevelUp(user);
        }

        public synchronized void checkForLevelUp(User user) {
            double requiredXpForLevelUp = Constants.XP_REQUIRED_LEVEL_UP.get(user.getLevel() + 1);
            if (user.getXpAmount() >= requiredXpForLevelUp) {
                removeLevelRoles(user.getUserId());
                addLevel(user);
                giveLevelUpReward(user);
                giveLevelUpRoles(user);
            }
        }

        public synchronized void removeLevelRoles(Long userId) {
            JDA jda = PurityBot.jda;
            List<Long> roleList = jda.getGuildById(server.getServerId()).getMemberById(userId).getRoles().stream()
                    .map(Role::getIdLong)
                    .collect(Collectors.toList());
            List<Long> serverLevelRoles = new ArrayList<>(
                    server.getRoleMap().get(IdKeys.ROLE_LEVEL_MAP).values());
            roleList.retainAll(serverLevelRoles);
            for (long roleId : roleList) {
                Role roleRemove = jda.getGuildById(server.getServerId()).getRoleById(roleId);
                jda.getGuildById(server.getServerId())
                        .removeRoleFromMember(UserSnowflake.fromId(userId), roleRemove)
                        .complete();
            }
        }

        public synchronized void addLevel(User user) {
            user.setLevel(user.getLevel() + 1);
            user.setXpAmount(user.getXpAmount() - Constants.XP_REQUIRED_LEVEL_UP.get(user.getLevel()));
            checkForLevelUp(user);
        }

        public synchronized void giveLevelUpReward(User user) {
            List<Item> itemList = new ArrayList<>(List.of(new Lootbox(1)));

            switch (user.getLevel()) {
                case 5 -> itemList.add(new ColorChooser1(1));
                case 10 -> itemList.add(new PinBox(1));
                case 15 -> itemList.add(new ImageLicenseBox(1));
                case 20 -> {
                    user.getPermissions().add(Executable.Permissions.USERPLUS);
                    Guild guild = PurityBot.jda.getGuildById(server.getServerId());
                    guild.addRoleToMember(
                                    UserSnowflake.fromId(user.getUserId()),
                                    guild.getRoleById(server.getId(IdKeys.VIP_ROLE)))
                            .complete();
                }
                case 25 -> itemList.add(new GoldenPin());
                case 30 -> itemList.add(new ColorChooser2());
                case 35 -> {
                    itemList.remove(0);
                    itemList.add(new Lootbox(15));
                }
                case 40 -> itemList.add(new ImagePermission());
                case 45 -> {
                    itemList.remove(0);
                    itemList.add(new Lootbox(25));
                }
                case 50 -> itemList.add(new ProfileBorder());
            }

            user.addItemsToInventory(itemList);
            String itemString = EmbedUtil.itemsToStringLine(EmbedUtil.sortItemList(itemList));

            String mention = PurityBot.jda
                    .getGuildById(server.getServerId())
                    .retrieveMemberById(user.getUserId())
                    .complete()
                    .getAsMention();
            Messenger.postEvent(
                    user.isPing(),
                    mention,
                    server,
                    EmbedFactory.event(
                            "Level Up", null, null, Messages.Events.LEVELUP, mention, user.getLevel(), itemString));
        }

        public synchronized void giveLevelUpRoles(User user) {
            JDA jda = PurityBot.jda;
            int level = user.getLevel();
            long roleId = server.getRoleMap().get(IdKeys.ROLE_LEVEL_MAP).get(String.valueOf(level / 5));
            Role roleA = jda.getGuildById(server.getServerId()).getRoleById(roleId);

            jda.getGuildById(server.getServerId())
                    .addRoleToMember(UserSnowflake.fromId(user.getUserId()), roleA)
                    .complete();

            long roleIdB = 0;
            switch (level % 5) {
                case 0 -> roleIdB =
                        server.getRoleMap().get(IdKeys.ROLE_LEVEL_MAP).get("V");
                case 1 -> roleIdB =
                        server.getRoleMap().get(IdKeys.ROLE_LEVEL_MAP).get("IV");
                case 2 -> roleIdB =
                        server.getRoleMap().get(IdKeys.ROLE_LEVEL_MAP).get("III");
                case 3 -> roleIdB =
                        server.getRoleMap().get(IdKeys.ROLE_LEVEL_MAP).get("II");
                case 4 -> roleIdB =
                        server.getRoleMap().get(IdKeys.ROLE_LEVEL_MAP).get("I");
            }
            Role roleB = jda.getGuildById(server.getServerId()).getRoleById(roleIdB);
            jda.getGuildById(server.getServerId())
                    .addRoleToMember(UserSnowflake.fromId(user.getUserId()), roleB)
                    .complete();
        }
    }

    public int getTooltipCounter() {
        return tooltipCounter;
    }

    public void setTooltipCounter(int tooltipCounter) {
        this.tooltipCounter = tooltipCounter;
    }

    public long getServerId() {
        return serverId;
    }

    public void setServerId(long serverId) {
        this.serverId = serverId;
    }

    public XpManager getXpManager() {
        return xpManager;
    }

    public void setXpManager(XpManager xpManager) {
        this.xpManager = xpManager;
    }

    public Map<Long, User> getUsers() {
        return users;
    }

    public void setUsers(Map<Long, User> users) {
        this.users = users;
    }

    public Map<String, Clan> getClans() {
        return clans;
    }

    public void setClans(Map<String, Clan> clans) {
        this.clans = clans;
    }

    public Map<Long, Clan> getClanIdMap() {
        return clanIdMap;
    }

    public void setClanIdMap(Map<Long, Clan> clanIdMap) {
        this.clanIdMap = clanIdMap;
    }

    public Map<String, Clan> getClanTagMap() {
        return clanTagMap;
    }

    public void setClanTagMap(Map<String, Clan> clanTagMap) {
        this.clanTagMap = clanTagMap;
    }

    public double getXpMultiplier() {
        return xpManager.xpMultiplier;
    }

    public void setXpMultiplier(double xpMultiplier) {
        xpManager.xpMultiplier = xpMultiplier;
    }

    public RateManager getRateManager() {
        return rateManager;
    }

    public void setRateManager(RateManager rateManager) {
        this.rateManager = rateManager;
    }

    public Map<Long, Long> getSupportTicketMap() {
        return supportTicketMap;
    }

    public void setSupportTicketMap(Map<Long, Long> supportTicketMap) {
        this.supportTicketMap = supportTicketMap;
    }

    public Map<IdKeys, LinkedList<Long>> getIdMap() {
        return idMap;
    }

    public void setIdMap(Map<IdKeys, LinkedList<Long>> idMap) {
        this.idMap = idMap;
    }

    public List<Long> getIds(IdKeys key) {
        return idMap.get(key);
    }

    public Long getId(IdKeys key) {
        var ids = idMap.get(key);
        return ids == null || ids.isEmpty() ? 0L : ids.getFirst();
    }

    public void addId(IdKeys key, long id) {
        if (key.multiValuesAllowed) {
            idMap.get(key).add(id);
            if (idMap.get(key).size() != 1) {
                idMap.get(key).remove(0L);
            }
        } else {
            LinkedList<Long> list = new LinkedList<>();
            list.add(id);
            idMap.put(key, list);
        }
    }

    public void addId(IdKeys key, long id, String name) {
        Map<String, Long> map = roleMap.get(key);
        map.remove(name);
        map.put(name, id);
    }

    public Cooldown getBumpCooldown() {
        return bumpCooldown;
    }

    public void setBumpCooldown(Cooldown bumpCooldown) {
        this.bumpCooldown = bumpCooldown;
    }

    public Map<Long, Giveaway> getGiveaways() {
        return giveaways;
    }

    public void setGiveaways(Map<Long, Giveaway> giveaways) {
        this.giveaways = giveaways;
    }

    public Map<IdKeys, Map<String, Long>> getRoleMap() {
        return roleMap;
    }

    public void setRoleMap(Map<IdKeys, Map<String, Long>> roleMap) {
        this.roleMap = roleMap;
    }

    public Map<Long, Poll> getPolls() {
        return polls;
    }

    public void setPolls(Map<Long, Poll> polls) {
        this.polls = polls;
    }

    public Cooldown getTopicCooldown() {
        return topicCooldown;
    }

    public void setTopicCooldown(Cooldown topicCooldown) {
        this.topicCooldown = topicCooldown;
    }

    public synchronized boolean registerChatDrop(Messages.Random tip, long messageId) {
        return tip.isDrop() && activeDropMessages.add(messageId);
    }

    public synchronized boolean claimChatDrop(long messageId, User member) {
        if (member == null || users.get(member.getUserId()) != member || !activeDropMessages.remove(messageId)) {
            return false;
        }
        member.addItemToInventory(new Lootbox(), 1);
        return true;
    }

    public Cooldown getTooltipCooldown() {
        return tooltipCooldown;
    }

    public void setTooltipCooldown(Cooldown tooltipCooldown) {
        this.tooltipCooldown = tooltipCooldown;
    }
}
