package lang.time;

import java.time.Duration;
import java.time.OffsetDateTime;

public class Cooldown {

    private Type type = null;
    private OffsetDateTime expireTime = null;

    public Cooldown() {}

    public Cooldown(Type type) {
        this.type = type;
        this.expireTime = OffsetDateTime.now().plus(this.type.getDuration());
    }

    public Cooldown(Type type, Duration duration) {
        this.type = type;
        this.expireTime = OffsetDateTime.now().plus(duration);
    }

    public Cooldown(Type type, OffsetDateTime time) {
        this.type = type;
        this.expireTime = time;
    }

    public void extend(Duration duration) {
        this.expireTime = expireTime.plus(duration);
    }

    public void reduce(Duration duration) {
        this.expireTime = expireTime.minus(duration);
    }

    public boolean isExpired() {
        return OffsetDateTime.now().isAfter(expireTime);
    }

    public Type getCooldownType() {
        return type;
    }

    public void setCooldownType(Type type) {
        this.type = type;
    }

    public OffsetDateTime getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(OffsetDateTime expireTime) {
        this.expireTime = expireTime;
    }

    public void setExpired(boolean expired) {
    }

    public enum Type {

        CHECK_IN("CheckIn", Duration.ofDays(1)),
        XP_BOOST("Ansehens-Boost Ablauf", Duration.ofDays(1)),
        IMAGE_PERMISSION("Medienrecht Ablauf", Duration.ofDays(30)),
        SESSION("Session Ablauf", Duration.ofMinutes(3)),
        CHAT_XP("Chat Ansehen", Duration.ofSeconds(15)),
        VOICE_XP("Voice Ansehen", Duration.ofMinutes(1)),
        CLAN_JOB("Clan Job Dauer", Duration.ofDays(1000)),
        CLAN_JOB_SELECT("Clan Job Auswahl", Duration.ofHours(8)),
        CLAN_WORK("Clan Arbeit", Duration.ofHours(1)),
        BAD_REP("Berüchtigkeitsgrad-Verfall", Duration.ofDays(7)),
        MUTE("Mute Ablauf", Duration.ofMinutes(5)),
        VC_MUTE("Voice Mute Ablauf", Duration.ofMinutes(5)),
        TEMPBAN("Ban Ablauf", Duration.ofDays(5)),
        BOOST("30 Tage Boost", Duration.ofDays(28)),
        BUY_VALUABLES("Wertgüter Einkauf", Duration.ofHours(12)),
        PING_COMMAND("Ping", Duration.ofSeconds(30)),
        BUMP_REMINDER("Bump Erinnerung", Duration.ofHours(2)),
        STEROIDS("Steroid-Wirkung Ablauf", Duration.ofDays(7)),
        GIVEAWAY("Giveaway", Duration.ofDays(1)),
        POLL("Umfrage", Duration.ofDays(3)),
        TOPIC("Topic", Duration.ofMinutes(5)),
        TOOLTIP("Tooltip", Duration.ofHours(2))
        ;

        private final String name;
        private final Duration duration;

        Type(final String name, final Duration duration) {
            this.name = name;
            this.duration = duration;
        }

        public String getName() {
            return name;
        }

        public Duration getDuration() {
            return duration;
        }
    }
}
