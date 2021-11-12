package lang;

import lang.clans.Clan;
import lang.clans.ClanJobs;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.RateManager;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import lang.xp.XpManager;
import net.dv8tion.jda.api.entities.Role;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Server {

    public static Map<Long, Server> servers = new ConcurrentHashMap<>();
    private long serverId;
    private Map<Long, User> users = new ConcurrentHashMap<>();
    private transient boolean antiRaid = false;
    private transient XpManager xpManager;
    private List<Long> xpChannelIds;
    private List<Long> botChannelIds;
    private List<Long> filterChannelIds;
    private List<Long> feedbackChannelIds;
    private long eventChannelId = 0;
    private long welcomeChannelId = 0;
    private long logChannelId = 0;
    private long highlightChannelId = 0;
    private long voiceCreateChannelId = 0;
    private long clanCategoryId = 0;
    private Map<String, Clan> clanMap = new ConcurrentHashMap<>();
    private transient Map<Long, Clan> clanIdMap = new ConcurrentHashMap<>();
    private transient Map<String, Clan> clanTagMap = new ConcurrentHashMap<>();
    private Map<String, Long> roleColorMap;
    private Map<String, Long> roleBorderMap;
    private Map<String, Long> roleLevelMap;
    private long jailRoleId = 0;
    private long muteRoleId = 0;
    private long voiceMuteRoleId = 0;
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
        xpManager = new XpManager(this);
        rateManager = new RateManager(this);
        rateManager.changeRateValues();
    }

    public void update() {
        totalJunkAmount = 0;
        totalMetalAmount = 0;
        totalJewelryAmount = 0;
        for(User user : users.values()) {
            if(user.getCooldowns().containsKey(CooldownType.VOICE_XP) && user.getCooldown(CooldownType.VOICE_XP).expired()) {
                xpManager.manageVoice(user);
            }
            if(user.getCooldowns().containsKey(CooldownType.XP_BOOST) && user.getCooldown(CooldownType.XP_BOOST).expired()) {
                user.getCooldowns().remove(CooldownType.XP_BOOST);
                user.setXpMultiplier(user.getXpMultiplier() / 1.5);
            }
            if(user.getCooldowns().containsKey(CooldownType.IMAGE_PERMISSION) && user.getCooldown(CooldownType.IMAGE_PERMISSION).expired()) {
                user.getCooldowns().remove(CooldownType.IMAGE_PERMISSION);
            }
            if(user.getBadReputationLevel() > 0 && user.getCooldown(CooldownType.BAD_REP).expired()) {
                user.getCooldowns().remove(CooldownType.BAD_REP);
            }
            if(user.getCooldowns().containsKey(CooldownType.MUTE) && user.getCooldown(CooldownType.MUTE).expired()) {
                user.getCooldowns().remove(CooldownType.MUTE);
                Role muteRole = PurityBot.jda.getGuildById(serverId).getRoleById(muteRoleId);
                PurityBot.jda.getGuildById(serverId).removeRoleFromMember(user.getUserId(), muteRole).queue();
            }
            if(user.getCooldowns().containsKey(CooldownType.TEMPBAN) && user.getCooldown(CooldownType.TEMPBAN).expired()) {
                PurityBot.jda.getGuildById(serverId).unban(String.valueOf(user.getUserId())).queue();
                user.setBanned(false);
                user.getCooldowns().remove(CooldownType.TEMPBAN);
            }
            if(!user.isBanned()) {
                totalJunkAmount += user.getItemAmount(new Junk());
                totalMetalAmount += user.getItemAmount(new Metal());
                totalJewelryAmount += user.getItemAmount(new Jewelry());
            }
        }
        for(Clan clan : clanMap.values()) {
            if(clan.getCurrentClanJobEnd() != null && clan.getCurrentClanJobEnd().expired()) {
                ClanJobs job = clan.getCurrentClanJob();
                for(Long id : clan.getClanMemberMap().keySet()) {
                    User user = users.get(id);
                    user.setBalance(user.getBalance() + job.getMoneyAmount());
                    user.addItemToInventory(new Junk(), job.getJunkAmount());
                    user.addItemToInventory(new Metal(), job.getMetalAmount());
                    user.addItemToInventory(new Jewelry(), job.getJewelryAmount());
                }
                clan.setCurrentClanJob(ClanJobs.DEFAULT);
            }
        }
    }

    public void recalculateClanXpAmount() {
        for(var entry : clanMap.entrySet()) {
            entry.getValue().recalculateXpAmount(users);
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

    public long getVoiceMuteRoleId() {
        return voiceMuteRoleId;
    }

    public void setVoiceMuteRoleId(long voiceMuteRoleId) {
        this.voiceMuteRoleId = voiceMuteRoleId;
    }

    public boolean isAntiRaid() {
        return antiRaid;
    }

    public void setAntiRaid(boolean antiRaid) {
        this.antiRaid = antiRaid;
    }
}
