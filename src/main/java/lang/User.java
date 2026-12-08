package lang;

import constants.Constants;
import lang.executable.Executable;
import lang.executable.item.Item;
import lang.time.Cooldown;

import javax.annotation.Nullable;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class User
{
    private long userId = 0;
    private List<Executable.Permissions> permissions = new ArrayList<>();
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
    private Constants.ColorRoles previousColorRole = Constants.ColorRoles.I_CYAN;
    private OffsetDateTime birthday = null;
    private int badReputationLevel = 0;
    private List<String> pastNames = new ArrayList<>();
    private Map<Cooldown.Type, Cooldown> cooldowns = new ConcurrentHashMap<>(); {{
        cooldowns.put(Cooldown.Type.CHAT_XP, new Cooldown(Cooldown.Type.CHAT_XP, Duration.ofSeconds(1)));
        cooldowns.put(Cooldown.Type.CHECK_IN, new Cooldown(Cooldown.Type.CHECK_IN, Duration.ofSeconds(1)));
        cooldowns.put(Cooldown.Type.CLAN_WORK, new Cooldown(Cooldown.Type.CLAN_WORK, Duration.ofSeconds(1)));
    }}

    public User() {}

    public User(long userId) {
        this.userId = userId;
        this.permissions.add(Executable.Permissions.USER);
        this.previousColorRole = getRandomStartColor();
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

    public static Constants.ColorRoles getRandomStartColor() {
        return Constants.ColorRoles.grade1.get(new Random().nextInt(Constants.ColorRoles.grade1.size()));
    }

    public void addMessageCount() {
        messageCount++;
        dailyMessageCount++;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public List<Executable.Permissions> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<Executable.Permissions> permissions) {
        this.permissions = permissions;
    }

    /** The guild owner ID comes from the current JDA guild, never from a saved user or command option. */
    public boolean hasCommandPermission(long guildOwnerId, Executable.Permissions... required) {
        if (guildOwnerId > 0 && userId == guildOwnerId) return true;
        for (var permission : required) {
            if (permission != Executable.Permissions.OWNER && permissions.contains(permission)) return true;
        }
        return false;
    }

    public void addPermission(Executable.Permissions permission) {
        this.permissions.add(permission);
    }

    public void removePermission(Executable.Permissions permission) {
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

    public void setMarriageDate(@Nullable OffsetDateTime marriageDate) {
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

    public Map<Cooldown.Type, Cooldown> getCooldowns() {
        return cooldowns;
    }

    public void setCooldowns(Map<Cooldown.Type, Cooldown> cooldowns) {
        this.cooldowns = cooldowns;
    }

    public Cooldown getCooldown(Cooldown.Type type) {
        return cooldowns.get(type);
    }

    public Constants.ColorRoles getPreviousColorRole() {
        return previousColorRole;
    }

    public void setPreviousColorRole(Constants.ColorRoles previousColorRole) {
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
