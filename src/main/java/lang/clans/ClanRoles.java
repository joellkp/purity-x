package lang.clans;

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
        for(ClanRoles e : ClanRoles.values()) {
            if(e.getValue() == value) {
                return e;
            }
        }
        return USER;
    }
}
