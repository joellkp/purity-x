package lang.clans;

public enum ClanRoles {

    OWNER("OWNER"),
    MOD("MOD"),
    USER("USER"),
    ;

    private final String name;

    ClanRoles(final String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }

}
