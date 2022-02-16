package lang;

import constants.ConstantsBorderRoles;
import constants.ConstantsColorRoles;
import constants.ConstantsReactionRoles;
import io.listeners.BoosterListener;
import io.messenger.EmbedFactory;
import io.messenger.EventMessages;
import io.messenger.Messenger;
import lang.clans.Clan;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownChecker;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.RateManager;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import lang.xp.XpManager;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Role;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Server {

    public static Map<Long, Server> servers = new ConcurrentHashMap<>();
    private long serverId = 0;
    private Map<Long, User> users = new ConcurrentHashMap<>();
    private transient boolean antiRaid = false;
    private transient XpManager xpManager;
    private transient CooldownChecker cdChecker;
    private List<Long> teamMemberIds = new ArrayList<>();
    private List<Long> boosterIds = new ArrayList<>();
    private List<Long> xpChannelIds = new ArrayList<>();
    private List<Long> botChannelIds = new ArrayList<>();
    private List<Long> filterChannelIds = new ArrayList<>();
    private List<Long> mediaChannelIds = new ArrayList<>();
    private List<Long> feedbackChannelIds = new ArrayList<>();
    private List<Long> voiceChannelIds = new ArrayList<>();
    private long eventChannelId = 0;
    private long welcomeChannelId = 0;
    private long logChannelId = 0;
    private long highlightChannelId = 0;
    private long voiceCreateChannelId = 0;
    private long supportChannelId = 0;
    private long buttonRolesChannelId = 0;
    private long rulesChannelId = 0;
    private long infoChannelId = 0;
    private long teamChannelId = 0;
    private long clanCategoryId = 0;
    private long ticketCategoryId = 0;
    private long userCountChannelId = 0;
    private long dateChannelId = 0;
    private Map<String, Clan> clanMap = new ConcurrentHashMap<>();
    private transient Map<Long, Clan> clanIdMap = new ConcurrentHashMap<>();
    private transient Map<String, Clan> clanTagMap = new ConcurrentHashMap<>();
    private Map<String, Long> roleColorMap = new HashMap<>();
    private Map<String, Long> roleBorderMap = new HashMap<>();
    private Map<String, Long> roleLevelMap = new HashMap<>();
    private Map<String, Long> roleButtonMap = new HashMap<>();
    private transient Map<Long, Long> supportTicketMap = new HashMap<>();
    private int day = 1;
    private long teamRoleId = 0;
    private long jailRoleId = 0;
    private long muteRoleId = 0;
    private long birthdayRoleId = 0;
    private long userPlusRoleId = 0;
    private List<Long> birthdayPeopleIds = new ArrayList<>();
    private transient RateManager rateManager;
    private double xpMultiplier = 1.0;
    private transient int totalJunkAmount = 0;
    private transient int totalMetalAmount = 0;
    private transient int totalJewelryAmount = 0;

    public Server() {}

    public Server(long serverId) {
        this.serverId = serverId;
        servers.put(serverId, this);
    }

    public void initialize() {
        for(var entry : clanMap.entrySet()) {
            clanIdMap.put(entry.getValue().getOwnerId(), entry.getValue());
            if(entry.getValue().getTag() != null) {
                clanTagMap.put(entry.getValue().getTag(), entry.getValue());
            }
            for(var userId : entry.getValue().getClanMemberMap().keySet()) {
                users.get(userId).getClans().add(entry.getValue());
            }
        }
        if(roleColorMap.isEmpty()) {
            for(ConstantsColorRoles r : ConstantsColorRoles.values()) {
                roleColorMap.put(r.toString(), 0L);
            }
        }
        if(roleBorderMap.isEmpty()) {
            for(ConstantsBorderRoles r : ConstantsBorderRoles.values()) {
                roleBorderMap.put(r.toString(), 0L);
            }
        }
        if(roleButtonMap.size() < ConstantsReactionRoles.values().length) {
            for(ConstantsReactionRoles r : ConstantsReactionRoles.values()) {
                if(!roleButtonMap.containsKey(r.toString())) {
                    roleButtonMap.put(r.toString(), 0L);
                }
            }
        }
        xpManager = new XpManager(this);
        cdChecker = new CooldownChecker(this);
        rateManager = new RateManager(this);
        rateManager.changeRateValues();
        checkBirthdays();
        if(day != OffsetDateTime.now().getDayOfMonth()) {
            onNewDay();
            day = OffsetDateTime.now().getDayOfMonth();
        }
    }

    public void update() {
        totalJunkAmount = 0;
        totalMetalAmount = 0;
        totalJewelryAmount = 0;
        for(User user : users.values()) {
            cdChecker.checkCooldowns(user);
            if(!user.isBanned()) {
                totalJunkAmount += user.getItemAmount(new Junk());
                totalMetalAmount += user.getItemAmount(new Metal());
                totalJewelryAmount += user.getItemAmount(new Jewelry());
            }
        }
        for(Clan clan : clanMap.values()) {
            clan.recalculateXpAmount(users);
            clan.checkJobStatus(users);
        }
        if(eventChannelId != 0 && PurityBot.jda.getGuildById(serverId) != null) {
            BoosterListener.onBoostUpdate(PurityBot.jda.getGuildById(serverId), this);
        }
    }

    public void onNewDay() {
        checkBirthdays();
        for(User user : users.values()) {
            if(user != null && !user.isBanned()) {
                user.setDailyVoiceMinutesCount(0);
                user.setDailyMessageCount(0);
                if(user.getCooldowns().containsKey(CooldownType.VOICE_XP)) {
                    user.getCooldowns().remove(CooldownType.VOICE_XP);
                    user.getCooldowns().put(CooldownType.VOICE_XP, new Cooldown(CooldownType.VOICE_XP));
                }
            }
        }
        if(dateChannelId != 0) {
            String date = OffsetDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            PurityBot.jda.getVoiceChannelById(dateChannelId).getManager().setName("%s, %s".formatted(OffsetDateTime.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.GERMAN), date)).queue();
        }
    }

    public void checkBirthdays() {
        OffsetDateTime now = OffsetDateTime.now();
        Role birthdayRole = PurityBot.jda.getGuildById(serverId).getRoleById(birthdayRoleId);
        Guild guild = PurityBot.jda.getGuildById(serverId);
        for(long userId : birthdayPeopleIds) {
            guild.removeRoleFromMember(userId, birthdayRole).complete();
        }
        birthdayPeopleIds = new ArrayList<>();
        for(User user : users.values()) {
            if(user != null && !user.isBanned()) {
                if(user.getBirthday() != null && user.getBirthday().getMonth().equals(now.getMonth()) && user.getBirthday().getDayOfMonth() == now.getDayOfMonth()) {
                    birthdayPeopleIds.add(user.getUserId());
                    guild.addRoleToMember(user.getUserId(), birthdayRole).complete();
                    String mention = guild.retrieveMemberById(user.getUserId()).complete().getAsMention();
                    Messenger.postEvent(false, mention,this, EmbedFactory.event("Geburtstag", null, null, EventMessages.BIRTHDAY, mention));
                }
            }
        }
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

    public List<Long> getXpChannelIds() {
        return xpChannelIds;
    }

    public void setXpChannelIds(List<Long> xpChannelIds) {
        this.xpChannelIds = xpChannelIds;
    }

    public List<Long> getBotChannelIds() {
        return botChannelIds;
    }

    public void setBotChannelIds(List<Long> botChannelIds) {
        this.botChannelIds = botChannelIds;
    }

    public List<Long> getFilterChannelIds() {
        return filterChannelIds;
    }

    public void setFilterChannelIds(List<Long> filterChannelIds) {
        this.filterChannelIds = filterChannelIds;
    }

    public List<Long> getFeedbackChannelIds() {
        return feedbackChannelIds;
    }

    public void setFeedbackChannelIds(List<Long> feedbackChannelIds) {
        this.feedbackChannelIds = feedbackChannelIds;
    }

    public Map<Long, User> getUsers() {
        return users;
    }

    public void setUsers(Map<Long, User> users) {
        this.users = users;
    }

    public CooldownChecker getCdChecker() {
        return cdChecker;
    }

    public void setCdChecker(CooldownChecker cdChecker) {
        this.cdChecker = cdChecker;
    }

    public List<Long> getTeamMemberIds() {
        return teamMemberIds;
    }

    public void setTeamMemberIds(List<Long> teamMemberIds) {
        this.teamMemberIds = teamMemberIds;
    }

    public Map<String, Clan> getClanMap() {
        return clanMap;
    }

    public void setClanMap(Map<String, Clan> clanMap) {
        this.clanMap = clanMap;
    }

    public long getEventChannelId() {
        return eventChannelId;
    }

    public void setEventChannelId(long eventChannelId) {
        this.eventChannelId = eventChannelId;
    }

    public long getWelcomeChannelId() {
        return welcomeChannelId;
    }

    public void setWelcomeChannelId(long welcomeChannelId) {
        this.welcomeChannelId = welcomeChannelId;
    }

    public long getLogChannelId() {
        return logChannelId;
    }

    public void setLogChannelId(long logChannelId) {
        this.logChannelId = logChannelId;
    }

    public long getHighlightChannelId() {
        return highlightChannelId;
    }

    public void setHighlightChannelId(long highlightChannelId) {
        this.highlightChannelId = highlightChannelId;
    }

    public long getVoiceCreateChannelId() {
        return voiceCreateChannelId;
    }

    public void setVoiceCreateChannelId(long voiceCreateChannelId) {
        this.voiceCreateChannelId = voiceCreateChannelId;
    }

    public long getClanCategoryId() {
        return clanCategoryId;
    }

    public void setClanCategoryId(long clanCategoryId) {
        this.clanCategoryId = clanCategoryId;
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
        return xpMultiplier;
    }

    public void setXpMultiplier(double xpMultiplier) {
        this.xpMultiplier = xpMultiplier;
    }

    public Map<String, Long> getRoleColorMap() {
        return roleColorMap;
    }

    public void setRoleColorMap(Map<String, Long> roleColorMap) {
        this.roleColorMap = roleColorMap;
    }

    public Map<String, Long> getRoleBorderMap() {
        return roleBorderMap;
    }

    public void setRoleBorderMap(Map<String, Long> roleBorderMap) {
        this.roleBorderMap = roleBorderMap;
    }

    public Map<String, Long> getRoleLevelMap() {
        return roleLevelMap;
    }

    public void setRoleLevelMap(Map<String, Long> roleLevelMap) {
        this.roleLevelMap = roleLevelMap;
    }

    public RateManager getRateManager() {
        return rateManager;
    }

    public void setRateManager(RateManager rateManager) {
        this.rateManager = rateManager;
    }

    public int getTotalJunkAmount() {
        return totalJunkAmount;
    }

    public void setTotalJunkAmount(int totalJunkAmount) {
        this.totalJunkAmount = totalJunkAmount;
    }

    public int getTotalMetalAmount() {
        return totalMetalAmount;
    }

    public void setTotalMetalAmount(int totalMetalAmount) {
        this.totalMetalAmount = totalMetalAmount;
    }

    public int getTotalJewelryAmount() {
        return totalJewelryAmount;
    }

    public void setTotalJewelryAmount(int totalJewelryAmount) {
        this.totalJewelryAmount = totalJewelryAmount;
    }

    public long getJailRoleId() {
        return jailRoleId;
    }

    public void setJailRoleId(long jailRoleId) {
        this.jailRoleId = jailRoleId;
    }

    public long getMuteRoleId() {
        return muteRoleId;
    }

    public void setMuteRoleId(long muteRoleId) {
        this.muteRoleId = muteRoleId;
    }

    public boolean isAntiRaid() {
        return antiRaid;
    }

    public void setAntiRaid(boolean antiRaid) {
        this.antiRaid = antiRaid;
    }

    public long getBirthdayRoleId() {
        return birthdayRoleId;
    }

    public void setBirthdayRoleId(long birthdayRoleId) {
        this.birthdayRoleId = birthdayRoleId;
    }

    public List<Long> getBirthdayPeopleIds() {
        return birthdayPeopleIds;
    }

    public void setBirthdayPeopleIds(List<Long> birthdayPeopleIds) {
        this.birthdayPeopleIds = birthdayPeopleIds;
    }

    public List<Long> getBoosterIds() {
        return boosterIds;
    }

    public void setBoosterIds(List<Long> boosterIds) {
        this.boosterIds = boosterIds;
    }

    public long getTeamRoleId() {
        return teamRoleId;
    }

    public void setTeamRoleId(long teamRoleId) {
        this.teamRoleId = teamRoleId;
    }

    public long getSupportChannelId() {
        return supportChannelId;
    }

    public void setSupportChannelId(long supportChannelId) {
        this.supportChannelId = supportChannelId;
    }

    public long getButtonRolesChannelId() {
        return buttonRolesChannelId;
    }

    public void setButtonRolesChannelId(long buttonRolesChannelId) {
        this.buttonRolesChannelId = buttonRolesChannelId;
    }

    public Map<String, Long> getRoleButtonMap() {
        return roleButtonMap;
    }

    public void setRoleButtonMap(Map<String, Long> roleButtonMap) {
        this.roleButtonMap = roleButtonMap;
    }

    public long getRulesChannelId() {
        return rulesChannelId;
    }

    public void setRulesChannelId(long rulesChannelId) {
        this.rulesChannelId = rulesChannelId;
    }

    public long getInfoChannelId() {
        return infoChannelId;
    }

    public void setInfoChannelId(long infoChannelId) {
        this.infoChannelId = infoChannelId;
    }

    public long getTicketCategoryId() {
        return ticketCategoryId;
    }

    public void setTicketCategoryId(long ticketCategoryId) {
        this.ticketCategoryId = ticketCategoryId;
    }

    public Map<Long, Long> getSupportTicketMap() {
        return supportTicketMap;
    }

    public void setSupportTicketMap(Map<Long, Long> supportTicketMap) {
        this.supportTicketMap = supportTicketMap;
    }

    public long getTeamChannelId() {
        return teamChannelId;
    }

    public void setTeamChannelId(long teamChannelId) {
        this.teamChannelId = teamChannelId;
    }

    public long getUserPlusRoleId() {
        return userPlusRoleId;
    }

    public void setUserPlusRoleId(long userPlusRoleId) {
        this.userPlusRoleId = userPlusRoleId;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public List<Long> getMediaChannelIds() {
        return mediaChannelIds;
    }

    public void setMediaChannelIds(List<Long> mediaChannelIds) {
        this.mediaChannelIds = mediaChannelIds;
    }

    public List<Long> getVoiceChannelIds() {
        return voiceChannelIds;
    }

    public void setVoiceChannelIds(List<Long> voiceChannelIds) {
        this.voiceChannelIds = voiceChannelIds;
    }

    public long getUserCountChannelId() {
        return userCountChannelId;
    }

    public void setUserCountChannelId(long userCountChannelId) {
        this.userCountChannelId = userCountChannelId;
    }

    public long getDateChannelId() {
        return dateChannelId;
    }

    public void setDateChannelId(long dateChannelId) {
        this.dateChannelId = dateChannelId;
    }
}
