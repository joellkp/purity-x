package lang.executable;

public enum Permissions {

    JAILED("JAILED"),
    USER("USER"),
    USERPLUS("USERPLUS"),
    CHATSUPPORTER("CHATSUPPORTER"),
    MODERATOR("MODERATOR"),
    TEAM("TEAM"),
    ADMIN("ADMIN"),
    OWNER("OWNER"),
    BOOSTER("BOOSTER"),
    TESTER("TESTER")
    ;

    private final String name;

    Permissions(final String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
