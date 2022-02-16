package lang.executable.cooldown;

import java.time.Duration;

public enum CooldownType {

    CHECK_IN("CheckIn", Duration.ofDays(1)),
    XP_BOOST("Ansehens-Boost Ablauf", Duration.ofDays(1)),
    IMAGE_PERMISSION("Hinweis 253", Duration.ofDays(30)),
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
    BOOST("30 Tage Boost", Duration.ofDays(30)),
    BUY_VALUABLES("Wertgüter Einkauf", Duration.ofHours(12)),
    ;

    private final String name;
    private final Duration duration;

    CooldownType(final String name, final Duration duration) {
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
