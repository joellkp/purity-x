package lang.clans;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import lang.User;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import util.UserUtil;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

public class Clan {

    private String name;
    private long ownerId;
    private int userLimit = 5;
    private Map<Long, ClanRoles> clanMemberMap = new HashMap<>();
    private double clanXpAmount = 0.0;
    private long textMessageChannelId = 0;
    private String tag = null;
    private long roleId = 0;
    private OffsetDateTime creationDate = null;
    private ClanJobs currentClanJob = ClanJobs.DEFAULT;
    private Cooldown currentClanJobEnd = null;
    private Cooldown clanJobSelectCooldown = null;

    public Clan() {}

    public Clan(String name, long ownerId) {
        this.name = name;
        this.ownerId = ownerId;
        this.creationDate = OffsetDateTime.now();
        clanMemberMap.put(ownerId, ClanRoles.OWNER);
    }

    public void recalculateXpAmount(Map<Long, User> userMap) {
        clanXpAmount = 0;
        for(Long userId : clanMemberMap.keySet()) {
            User user = userMap.get(userId);
            if(user.getBadReputationLevel() > 0) {
                clanXpAmount += UserUtil.getTotalXpAmountBad(user);
            } else {
                clanXpAmount += UserUtil.getTotalXpAmount(user);
            }
        }
    }

    public void checkJobStatus(Map<Long, User> users) {
        if(currentClanJobEnd != null && currentClanJobEnd.expired()) {
            for(Long id : clanMemberMap.keySet()) {
                User user = users.get(id);
                user.setBalance(user.getBalance() + currentClanJob.getMoneyAmount());
                if(currentClanJob.getJunkAmount() > 0) {
                    user.addItemToInventory(new Junk(), currentClanJob.getJunkAmount());
                }
                if(currentClanJob.getMetalAmount() > 0) {
                    user.addItemToInventory(new Metal(), currentClanJob.getMetalAmount());
                }
                if(currentClanJob.getJewelryAmount() > 0) {
                    user.addItemToInventory(new Jewelry(), currentClanJob.getJewelryAmount());
                }
            }
            currentClanJob = ClanJobs.DEFAULT;
        }
    }

    public static class ClanAdapter extends TypeAdapter<Clan> {

        @Override
        public Clan read(JsonReader in) throws IOException {
            in.beginObject();
            Clan clan = new Clan();
            long userId;
            boolean clanMemberBool = true;

            while (in.hasNext()) {
                switch(in.nextName()) {
                    case "name" -> clan.setName(in.nextString());
                    case "owner_id" -> clan.setOwnerId(in.nextLong());
                    case "user_limit" -> clan.setUserLimit(in.nextInt());
                    case "clan_member" -> {
                        in.beginArray();
                        while(clanMemberBool) {
                            switch (in.peek()) {
                                case BEGIN_OBJECT -> {
                                    in.beginObject();
                                    in.nextName();
                                    userId = in.nextLong();
                                    in.nextName();
                                    clan.getClanMemberMap().put(userId, ClanRoles.valueOf(in.nextString()));
                                    in.endObject();
                                }
                                case END_ARRAY -> {
                                    clanMemberBool = false;
                                    in.endArray();
                                }
                            }
                        }
                    }
                    case "clan_xp_amount" -> clan.setClanXpAmount(in.nextDouble());
                    case "text_message_channel_id" -> clan.setTextMessageChannelId(in.nextLong());
                    case "tag" -> clan.setTag(in.nextString());
                    case "role_id" -> clan.setRoleId(in.nextLong());
                    case "creation_date" -> clan.setCreationDate(OffsetDateTime.parse(in.nextString()));
                    case "clan_job" -> clan.setCurrentClanJob(ClanJobs.valueOf(in.nextString()));
                    case "clan_job_duration" -> clan.setCurrentClanJobEnd(new Cooldown(CooldownType.CLAN_JOB, OffsetDateTime.parse(in.nextString())));
                    case "clan_job_select_cooldown" -> clan.setClanJobSelectCooldown(new Cooldown(CooldownType.CLAN_JOB_SELECT, OffsetDateTime.parse(in.nextString())));
                }
            }
            in.endObject();
            return clan;
        }

        @Override
        public void write(JsonWriter jsonWriter, Clan clan) throws IOException {
            jsonWriter.beginObject();
            jsonWriter.name("name");
            jsonWriter.value(clan.getName());
            jsonWriter.name("owner_id");
            jsonWriter.value(clan.getOwnerId());
            jsonWriter.name("user_limit");
            jsonWriter.value(clan.getUserLimit());
            jsonWriter.name("clan_member");
            jsonWriter.beginArray();
            for(var entry : clan.getClanMemberMap().entrySet()) {
                jsonWriter.beginObject();
                jsonWriter.name("user_id");
                jsonWriter.value(entry.getKey());
                jsonWriter.name("clan_role");
                jsonWriter.value(entry.getValue().toString());
                jsonWriter.endObject();
            }
            jsonWriter.endArray();
            jsonWriter.name("clan_xp_amount");
            jsonWriter.value(clan.getClanXpAmount());
            jsonWriter.name("text_message_channel_id");
            jsonWriter.value(clan.getTextMessageChannelId());
            if(clan.getTag() != null) {
                jsonWriter.name("tag");
                jsonWriter.value(clan.getTag());
            }
            jsonWriter.name("role_id");
            jsonWriter.value(clan.getRoleId());
            jsonWriter.name("creation_date");
            jsonWriter.value(clan.getCreationDate().toString());
            jsonWriter.name("clan_job");
            jsonWriter.value(clan.getCurrentClanJob().name());
            if(clan.getCurrentClanJobEnd() != null) {
                jsonWriter.name("clan_job_duration");
                jsonWriter.value(clan.getCurrentClanJobEnd().getExpireTime().toString());
            }
            if(clan.getClanJobSelectCooldown() != null) {
                jsonWriter.name("clan_job_select_cooldown");
                jsonWriter.value(clan.getClanJobSelectCooldown().getExpireTime().toString());
            }
            jsonWriter.endObject();
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(long ownerId) {
        this.ownerId = ownerId;
    }

    public int getUserLimit() {
        return userLimit;
    }

    public void setUserLimit(int userLimit) {
        this.userLimit = userLimit;
    }

    public Map<Long, ClanRoles> getClanMemberMap() {
        return clanMemberMap;
    }

    public void setClanMemberMap(Map<Long, ClanRoles> clanMemberMap) {
        this.clanMemberMap = clanMemberMap;
    }

    public long getTextMessageChannelId() {
        return textMessageChannelId;
    }

    public void setTextMessageChannelId(long textMessageChannelId) {
        this.textMessageChannelId = textMessageChannelId;
    }

    public double getClanXpAmount() {
        return clanXpAmount;
    }

    public void setClanXpAmount(double clanXpAmount) {
        this.clanXpAmount = clanXpAmount;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public OffsetDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(OffsetDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public long getRoleId() {
        return roleId;
    }

    public void setRoleId(long roleId) {
        this.roleId = roleId;
    }

    public ClanJobs getCurrentClanJob() {
        return currentClanJob;
    }

    public void setCurrentClanJob(ClanJobs currentClanJob) {
        this.currentClanJob = currentClanJob;
    }

    public Cooldown getCurrentClanJobEnd() {
        return currentClanJobEnd;
    }

    public void setCurrentClanJobEnd(Cooldown currentClanJobEnd) {
        this.currentClanJobEnd = currentClanJobEnd;
    }

    public Cooldown getClanJobSelectCooldown() {
        return clanJobSelectCooldown;
    }

    public void setClanJobSelectCooldown(Cooldown clanJobSelectCooldown) {
        this.clanJobSelectCooldown = clanJobSelectCooldown;
    }
}
