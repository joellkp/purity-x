package lang.executable.cooldown;

import java.time.Duration;
import java.time.OffsetDateTime;

public class Cooldown {

    private CooldownType cooldownType = null;
    private OffsetDateTime expireTime = null;
    private transient boolean expired = false;

    public Cooldown() {}

    public Cooldown(CooldownType type) {
        this.cooldownType = type;
        this.expireTime = OffsetDateTime.now().plus(cooldownType.getDuration());
    }

    public Cooldown(CooldownType type, Duration duration) {
        this.cooldownType = type;
        this.expireTime = OffsetDateTime.now().plus(duration);
    }

    public Cooldown(CooldownType type, OffsetDateTime time) {
        this.cooldownType = type;
        this.expireTime = time;
    }

    public void extend(Duration duration) {
        this.expireTime = expireTime.plus(duration);
        this.expired = !OffsetDateTime.now().isBefore(expireTime);
    }

    public void reduce(Duration duration) {
        this.expireTime = expireTime.minus(duration);
        this.expired = !OffsetDateTime.now().isBefore(expireTime);
    }

    public boolean expired() {
        return expired = OffsetDateTime.now().isAfter(expireTime);
    }

    public CooldownType getCooldownType() {
        return cooldownType;
    }

    public void setCooldownType(CooldownType cooldownType) {
        this.cooldownType = cooldownType;
    }

    public OffsetDateTime getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(OffsetDateTime expireTime) {
        this.expireTime = expireTime;
    }

    public boolean isExpired() {
        return expired || OffsetDateTime.now().isAfter(expireTime);
    }

    public void setExpired(boolean expired) {
        this.expired = expired;
    }
}
