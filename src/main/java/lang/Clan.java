package lang;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import constants.BotConfig;
import java.awt.Color;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import lang.time.Cooldown;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import util.UserUtil;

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

    public void calculateXpAmount(Map<Long, User> userMap) {
        clanXpAmount = 0;
        for (long userId : clanMemberMap.keySet()) {
            User user = userMap.get(userId);
            if (user.getBadReputationLevel() > 0) {
                clanXpAmount += UserUtil.getTotalXpAmountBad(user);
            } else {
                clanXpAmount += UserUtil.getTotalXpAmount(user);
            }
        }
    }

    public void checkJobStatus(Map<Long, User> users) {
        if (currentClanJobEnd != null && currentClanJobEnd.isExpired()) {
            for (long id : clanMemberMap.keySet()) {
                User user = users.get(id);
                user.setBalance(user.getBalance() + currentClanJob.getMoneyAmount());
                if (currentClanJob.getJunkAmount() > 0) {
                    user.addItemToInventory(new Junk(), currentClanJob.getJunkAmount());
                }
                if (currentClanJob.getMetalAmount() > 0) {
                    user.addItemToInventory(new Metal(), currentClanJob.getMetalAmount());
                }
                if (currentClanJob.getJewelryAmount() > 0) {
                    user.addItemToInventory(new Jewelry(), currentClanJob.getJewelryAmount());
                }
            }
            currentClanJob = ClanJobs.DEFAULT;
        }
    }

    public void delete(Server server) {
        for (long userId : clanMemberMap.keySet()) {
            User us = server.getUsers().get(userId);
            us.getClans().remove(this);
        }
        if (roleId != 0) {
            try {
                PurityBot.jda.getRoleById(roleId).delete().complete();
            } catch (Exception ignored) {
            }
        }
        if (textMessageChannelId != 0) {
            try {
                TextChannel channel = PurityBot.jda.getTextChannelById(textMessageChannelId);
                server.getIds(Server.IdKeys.BOT_CHANNEL).remove(channel.getIdLong());
                channel.delete().complete();
            } catch (Exception ignored) {
            }
        }
        server.getClans().remove(name);
        server.getClanIdMap().remove(ownerId);
        if (tag != null) {
            server.getClanTagMap().remove(tag);
        }
    }

    public static class ClanAdapter extends TypeAdapter<Clan> {
        @Override
        public Clan read(JsonReader in) throws IOException {
            in.beginObject();
            Clan clan = new Clan();

            while (in.hasNext()) {
                switch (in.nextName()) {
                    case "name" -> clan.setName(in.nextString());
                    case "owner_id" -> clan.setOwnerId(in.nextLong());
                    case "user_limit" -> clan.setUserLimit(in.nextInt());
                    case "clan_member" -> {
                        in.beginArray();
                        while (in.hasNext()) {
                            Long id = null;
                            ClanRoles role = null;
                            in.beginObject();
                            while (in.hasNext()) {
                                switch (in.nextName()) {
                                    case "user_id" -> id = in.nextLong();
                                    case "clan_role" -> role = ClanRoles.valueOf(in.nextString());
                                    default -> in.skipValue();
                                }
                            }
                            in.endObject();
                            if (id == null || role == null) throw new IOException("Incomplete clan member");
                            clan.getClanMemberMap().put(id, role);
                        }
                        in.endArray();
                    }
                    case "clan_xp_amount" -> clan.setClanXpAmount(in.nextDouble());
                    case "text_message_channel_id" -> clan.setTextMessageChannelId(in.nextLong());
                    case "tag" -> clan.setTag(in.nextString());
                    case "role_id" -> clan.setRoleId(in.nextLong());
                    case "creation_date" -> clan.setCreationDate(OffsetDateTime.parse(in.nextString()));
                    case "clan_job" -> clan.setCurrentClanJob(ClanJobs.valueOf(in.nextString()));
                    case "clan_job_duration" -> clan.setCurrentClanJobEnd(
                            new Cooldown(Cooldown.Type.CLAN_JOB, OffsetDateTime.parse(in.nextString())));
                    default -> in.skipValue();
                    case "clan_job_select_cooldown" -> clan.setClanJobSelectCooldown(
                            new Cooldown(Cooldown.Type.CLAN_JOB_SELECT, OffsetDateTime.parse(in.nextString())));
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
            for (var entry : clan.getClanMemberMap().entrySet()) {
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
            if (clan.getTag() != null) {
                jsonWriter.name("tag");
                jsonWriter.value(clan.getTag());
            }
            jsonWriter.name("role_id");
            jsonWriter.value(clan.getRoleId());
            jsonWriter.name("creation_date");
            jsonWriter.value(clan.getCreationDate().toString());
            jsonWriter.name("clan_job");
            jsonWriter.value(clan.getCurrentClanJob().name());
            if (clan.getCurrentClanJobEnd() != null) {
                jsonWriter.name("clan_job_duration");
                jsonWriter.value(clan.getCurrentClanJobEnd().getExpireTime().toString());
            }
            if (clan.getClanJobSelectCooldown() != null) {
                jsonWriter.name("clan_job_select_cooldown");
                jsonWriter.value(clan.getClanJobSelectCooldown().getExpireTime().toString());
            }
            jsonWriter.endObject();
        }
    }

    public enum ClanJobs {
        DEFAULT(
                "Kein Job ausgewählt",
                Color.decode("#fdf9e1"),
                "Wähl einen der Jobs unten im Menü aus.",
                0,
                0.0,
                0,
                0,
                0,
                0),
        LEVEL_1(
                "Im Schrott wühlen",
                Color.decode("#fff3c4"),
                "Schlichter Anfängerjob, wenn dies noch als \"Job\" bezeichnet werden kann..",
                300,
                5500.0,
                0,
                5,
                0,
                0),
        LEVEL_2(
                "Fabrik-Job",
                Color.decode("#fff484"),
                "Metallwaren Herstellung mit Mindestlohn.",
                480,
                25000.0,
                50,
                1,
                1,
                0),
        LEVEL_3(
                "Feinmechaniker",
                Color.decode("#ffc245"),
                "Mindestlohn, aber im Vergleich zur Fabrikarbeit bleiben mehr wertvolle Überreste da.",
                600,
                75000.0,
                50,
                3,
                2,
                0),
        LEVEL_4(
                "Stadtreinigung",
                Color.decode("#ffab4b"),
                "Unangenehme Düfte, doch für den Lohn bei schneller Bearbeitung definitiv lohnenswert.",
                4320,
                115000.0,
                450,
                5,
                0,
                0),
        LEVEL_5(
                "Organisierte Diebstähle",
                Color.decode("#ff8647"),
                "Wieso arbeiten, wenn man's nicht einfach nehmen kann?",
                1320,
                250000.0,
                50,
                0,
                3,
                1),
        LEVEL_6(
                "Cyberspinds hacken",
                Color.decode("#ff6d52"),
                "So mancher Spind mag wertvolle Güter enthalten.",
                6000,
                750000.0,
                100,
                0,
                0,
                3),
        LEVEL_7(
                "Waffenbeschaffung",
                Color.decode("#ff5457"),
                "Waffen, Munition, Messer, Knüppel. Nehmt alles mit, was ihr findet - so schnell wie möglich!",
                2880,
                1200000.0,
                500,
                10,
                4,
                0),
        LEVEL_8(
                "Schutzgeld erpressen",
                Color.decode("#ff1e22"),
                "Schutzgeld Erpressung findet tagtäglich statt, da dort gutes Geld mit gemacht wird.",
                14400,
                2000000.0,
                1000,
                0,
                0,
                1),
        LEVEL_9(
                "Illegale Exporte",
                Color.decode("#75101d"),
                "Exportiert Waren nach korrupte Staaten für einen hohen Lohn in Form von Geld und wertvollen Gütern.",
                20160,
                5000000.0,
                500,
                0,
                5,
                2),
        LEVEL_10(
                "Regierungsübernahme",
                Color.decode("#080000"),
                "Putschversuch... Jedoch lohnt sich der Aufwand aufgrund der Besitztümer, die dabei gewonnen werden.",
                14400,
                12000000.0,
                500,
                10,
                2,
                8);

        private final String name;
        private final Color color;
        private final String description;
        private final int duration; // in minutes
        private final double requiredXp;
        private final int moneyAmount;
        private final int junkAmount;
        private final int metalAmount;
        private final int jewelryAmount;

        ClanJobs(
                final String name,
                final Color color,
                final String description,
                final int duration,
                final Double requiredXp,
                final int moneyAmount,
                final int junkAmount,
                final int metalAmount,
                final int jewelryAmount) {
            this.name = name;
            this.color = color;
            this.description = description;
            this.duration = duration;
            this.requiredXp = requiredXp;
            this.moneyAmount = moneyAmount;
            this.junkAmount = junkAmount;
            this.metalAmount = metalAmount;
            this.jewelryAmount = jewelryAmount;
        }

        public String getName() {
            return name;
        }

        public String getEmoji() {
            return BotConfig.text("emoji.job." + name(), "🛠️");
        }

        public Color getColor() {
            return color;
        }

        public String getDescription() {
            return description;
        }

        public int getDuration() {
            return duration;
        }

        public Double getRequiredXp() {
            return requiredXp;
        }

        public int getMoneyAmount() {
            return moneyAmount;
        }

        public int getJunkAmount() {
            return junkAmount;
        }

        public int getMetalAmount() {
            return metalAmount;
        }

        public int getJewelryAmount() {
            return jewelryAmount;
        }
    }

    public enum ClanRoles {
        OWNER("OWNER", "BOSS", 4),
        MOD("MOD", "FÜHRUNGSRIEGE", 3),
        SUPP("SUPP", "VETERAN", 2),
        USER("USER", "MITGLIED", 1),
        ;

        private final String name;
        private final String german;
        private final int value;

        ClanRoles(final String name, final String german, final int value) {
            this.name = name;
            this.german = german;
            this.value = value;
        }

        @Override
        public String toString() {
            return name;
        }

        public String getGerman() {
            return german;
        }

        public int getValue() {
            return value;
        }

        public static ClanRoles getRoleByValue(int value) {
            for (ClanRoles e : ClanRoles.values()) {
                if (e.getValue() == value) {
                    return e;
                }
            }
            return USER;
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
