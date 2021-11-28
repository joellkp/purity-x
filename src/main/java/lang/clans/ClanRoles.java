package lang.clans;

public enum ClanRoles {

    OWNER("OWNER", "BOSS"),
    MOD("MOD", "FÜHRUNGSRIEGE"),
    USER("USER", "MITGLIED"),
    ;

    private final String name;
    private final String german;

    ClanRoles(final String name, final String german) {
        this.name = name;
        this.german = german;
    }

    @Override
    public String toString() {
        return name;
    }

    public String getGerman() {
        return german;
    }
}
