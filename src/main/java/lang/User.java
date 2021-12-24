package lang;

import constants.ConstantsColorRoles;
import lang.clans.Clan;
import lang.executable.Permissions;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.Item;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class User
{
    private long userId = 0;
    private List<Permissions> permissions = new ArrayList<>();
    private boolean banned = false;
    private boolean ping = false;
    private boolean jailed = false;
    private boolean hasBoosted = false;
    private boolean redeemed = false;
    private boolean leftDuringPunishment = false;
    private int messageCount = 0;
    private int voiceMinutesCount = 0;
    private int dailyMessageCount = 0;
    private int dailyVoiceMinutesCount = 0;
    private double xpAmount = 0.0;
    private int level = 0;
    private double xpMultiplier = 1.0;
    private double balance = 0.0;
    private List<Item> inventory = new ArrayList<>();
    private long marriedUserId = 0;
    private OffsetDateTime marriageDate = null;
    private int redeemCount = 0;
    private transient long voiceChannelId = 0;
    private transient List<Clan> clans = new ArrayList<>();
    private transient boolean removePin = false;
    private ConstantsColorRoles previousColorRole = ConstantsColorRoles.I_DEFAULT;
    private OffsetDateTime birthday = null;
    private int badReputationLevel = 0;
    private List<String> pastNames = new ArrayList<>();
    private Map<CooldownType, Cooldown> cooldowns = new ConcurrentHashMap<>(); {{
        cooldowns.put(CooldownType.CHAT_XP, new Cooldown(CooldownType.CHAT_XP, Duration.ofSeconds(1)));
        cooldowns.put(CooldownType.CHECK_IN, new Cooldown(CooldownType.CHECK_IN, Duration.ofSeconds(1)));
        cooldowns.put(CooldownType.CLAN_WORK, new Cooldown(CooldownType.CLAN_WORK, Duration.ofSeconds(1)));
    }}

    public User() {}

    public User(long userId) {
        this.userId = userId;
        this.permissions.add(Permissions.USER);
    }

    public int getItemAmount(Item item) {
        for(Item i : inventory) {
            if(i.getClass().equals(item.getClass())) {
                return i.getAmount();
            }
        }
        return 0;
    }

    public void removeItemFromInventory(Item item, int amount) {
        for(Item i : inventory) {
            if(i.getClass().equals(item.getClass())) {
                if(i.getAmount() <= amount) {
                    inventory.remove(i);
                } else {
                    i.setAmount(i.getAmount() - amount);
                }
                break;
            }
        }
    }

    public void addItemToInventory(Item item, int amount) {
        for(Item i : inventory) {
            if(i.getClass().equals(item.getClass())) {
                i.setAmount(i.getAmount() + amount);
                return;
            }
        }

        item.setAmount(amount);
        inventory.add(item);
    }

    public void addItemToInventory(Item item) {
        for(Item i : inventory) {
            if(i.getClass().equals(item.getClass())) {
                i.setAmount(i.getAmount() + item.getAmount());
                return;
            }
        }

        item.setAmount(item.getAmount());
        inventory.add(item);
    }

    public void addItemsToInventory(List<Item> items) {
        for(Item item : items) {
            addItemToInventory(item);
        }
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public List<Permissions> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<Permissions> permissions) {
        this.permissions = permissions;
    }

    public void addPermission(Permissions permission) {
        this.permissions.add(permission);
    }

    public void removePermission(Permissions permission) {
        this.permissions.remove(permission);
    }

    public boolean isPing() {
        return ping;
    }

    public void setPing(boolean ping) {
        this.ping = ping;
    }

    public boolean isJailed() {
        return jailed;
    }

    public void setJailed(boolean jailed) {
        this.jailed = jailed;
    }

    public int getMessageCount() {
        return messageCount;
    }

    public void setMessageCount(int messageCount) {
        this.messageCount = messageCount;
    }

    public int getVoiceMinutesCount() {
        return voiceMinutesCount;
    }

    public void setVoiceMinutesCount(int voiceMinutesCount) {
        this.voiceMinutesCount = voiceMinutesCount;
    }

    public int getDailyMessageCount() {
        return dailyMessageCount;
    }

    public void setDailyMessageCount(int dailyMessageCount) {
        this.dailyMessageCount = dailyMessageCount;
    }

    public int getDailyVoiceMinutesCount() {
        return dailyVoiceMinutesCount;
    }

    public void setDailyVoiceMinutesCount(int dailyVoiceMinutesCount) {
        this.dailyVoiceMinutesCount = dailyVoiceMinutesCount;
    }

    public double getXpAmount() {
        return xpAmount;
    }

    public void setXpAmount(double xpAmount) {
        this.xpAmount = xpAmount;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public double getXpMultiplier() {
        return xpMultiplier;
    }

    public void setXpMultiplier(double xpMultiplier) {
        this.xpMultiplier = xpMultiplier;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public List<Item> getInventory() {
        return inventory;
    }

    public void setInventory(List<Item> inventory) {
        this.inventory = inventory;
    }

    public long getMarriedUserId() {
        return marriedUserId;
    }

    public void setMarriedUserId(long marriedUserId) {
        this.marriedUserId = marriedUserId;
    }

    public OffsetDateTime getMarriageDate() {
        return marriageDate;
    }

    public void setMarriageDate(OffsetDateTime marriageDate) {
        this.marriageDate = marriageDate;
    }

    public long getVoiceChannelId() {
        return voiceChannelId;
    }

    public void setVoiceChannelId(long voiceChannelId) {
        this.voiceChannelId = voiceChannelId;
    }

    public List<Clan> getClans() {
        return clans;
    }

    public void setClans(List<Clan> clans) {
        this.clans = clans;
    }

    public List<String> getPastNames() {
        return pastNames;
    }

    public void setPastNames(List<String> pastNames) {
        this.pastNames = pastNames;
    }

    public Map<CooldownType, Cooldown> getCooldowns() {
        return cooldowns;
    }

    public void setCooldowns(Map<CooldownType, Cooldown> cooldowns) {
        this.cooldowns = cooldowns;
    }

    public Cooldown getCooldown(CooldownType type) {
        return cooldowns.get(type);
    }

    public ConstantsColorRoles getPreviousColorRole() {
        return previousColorRole;
    }

    public void setPreviousColorRole(ConstantsColorRoles previousColorRole) {
        this.previousColorRole = previousColorRole;
    }

    public OffsetDateTime getBirthday() {
        return birthday;
    }

    public void setBirthday(OffsetDateTime birthday) {
        this.birthday = birthday;
    }

    public int getBadReputationLevel() {
        return badReputationLevel;
    }

    public void setBadReputationLevel(int badReputationLevel) {
        this.badReputationLevel = badReputationLevel;
    }

    public boolean isBanned() {
        return banned;
    }

    public void setBanned(boolean banned) {
        this.banned = banned;
    }

    public boolean hasBoosted() {
        return hasBoosted;
    }

    public void setHasBoosted(boolean hasBoosted) {
        this.hasBoosted = hasBoosted;
    }

    public boolean isLeftDuringPunishment() {
        return leftDuringPunishment;
    }

    public void setLeftDuringPunishment(boolean leftDuringPunishment) {
        this.leftDuringPunishment = leftDuringPunishment;
    }

    public boolean isRemovePin() {
        return removePin;
    }

    public void setRemovePin(boolean removePin) {
        this.removePin = removePin;
    }

    public boolean isRedeemed() {
        return redeemed;
    }

    public void setRedeemed(boolean redeemed) {
        this.redeemed = redeemed;
    }

    public int getRedeemCount() {
        return redeemCount;
    }

    public void setRedeemCount(int redeemCount) {
        this.redeemCount = redeemCount;
    }
}
