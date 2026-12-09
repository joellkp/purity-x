package lang.time;

import constants.Constants;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import javax.annotation.Nullable;
import lang.Server;
import lang.User;

public class Giveaway {

    private final long serverId;
    private final long channelId;
    private String description = "";
    private boolean active = true;
    private final Cooldown cooldown = new Cooldown(Cooldown.Type.GIVEAWAY);
    private Map<Long, Double> participants = new HashMap<>();
    private int winnerAmount = 1;
    private int requiredLevel = 0;
    private List<Long> winnerIds = new ArrayList<>();
    private transient boolean update = false;
    private transient TreeMap<Double, Long> entryMap = new TreeMap<>();
    private transient double entryAmount = 0.0d;

    public static final transient Random random = new Random();

    public Giveaway(
            long serverId,
            long channelId,
            String description,
            int winnerAmount,
            int requiredLevel,
            @Nullable Duration duration,
            @Nullable OffsetDateTime date) {
        this.serverId = serverId;
        this.channelId = channelId;
        this.description = description;
        this.winnerAmount = winnerAmount;
        this.requiredLevel = requiredLevel;
        if (duration != null) {
            cooldown.setExpireTime(OffsetDateTime.now());
            cooldown.extend(duration);
        } else if (date != null) {
            cooldown.setExpireTime(date);
        }
    }

    public void addParticipant(User user, Server server) {
        double entries = 1;

        if (user.hasBoosted()) {
            entries++;
        }
        if (user.getRedeemCount() > 0) {
            entries += user.getRedeemCount() * 0.2;
        }
        if (server.getIds(Server.IdKeys.BOOSTER_MEMBER).contains(user.getUserId())) {
            entries++;
        }
        if (user.getLevel() >= Constants.VIP_ROLE_LEVEL) {
            entries++;
        }
        if (server.getIds(Server.IdKeys.WHITELISTED_MEMBER).contains(user.getUserId())) {
            entries += 2;
        }

        participants.put(user.getUserId(), entries);
        update = true;
    }

    public void drawWinner() {
        calculateChances();
        for (int i = 0; i < winnerAmount && entryMap.size() > 0; i++) {
            double rand = entryAmount * random.nextDouble();
            winnerIds.add(entryMap.ceilingEntry(rand).getValue());
            calculateChances();
        }
        active = false;
        cooldown.setExpireTime(OffsetDateTime.now().plus(Duration.ofDays(3)));
        update = true;
    }

    public void calculateChances() {
        Server server = Server.servers.get(serverId);
        entryMap = new TreeMap<>();
        entryAmount = 0.0d;
        for (long id : participants.keySet()) {
            if (!server.getIds(Server.IdKeys.BLACKLISTED_MEMBER).contains(id) && !winnerIds.contains(id)) {
                entryMap.put(entryAmount += participants.get(id), id);
            }
        }
    }

    public void restart() {
        winnerIds = new ArrayList<>();
        cooldown.setExpireTime(OffsetDateTime.now().plus(Duration.ofSeconds(5)));
        active = true;
        update = true;
    }

    public void delete(long messageId) {
        Server server = Server.servers.get(serverId);
        server.getGiveaways().remove(messageId);
    }

    public long getServerId() {
        return serverId;
    }

    public long getChannelId() {
        return channelId;
    }

    public String getDescription() {
        return description;
    }

    public Cooldown getCooldown() {
        return cooldown;
    }

    public Map<Long, Double> getParticipants() {
        return participants;
    }

    public int getWinnerAmount() {
        return winnerAmount;
    }

    public int getRequiredLevel() {
        return requiredLevel;
    }

    public List<Long> getWinnerIds() {
        return winnerIds;
    }

    public boolean isUpdate() {
        return update;
    }

    public void setUpdate(boolean update) {
        this.update = update;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isActive() {
        return active;
    }
}
