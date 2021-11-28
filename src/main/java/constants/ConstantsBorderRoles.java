package constants;


public enum ConstantsBorderRoles {

    ONE("one", "1️⃣"),
    TWO("two", "2️⃣"),
    THREE("three", "3️⃣"),
    FOUR("four", "4️⃣"),
    FIVE("five", "5️⃣"),
    DEFAULT("default", "*️⃣")
    ;

    private final String name;
    private final String emote;

    ConstantsBorderRoles(final String name, final String emote) {
        this.name = name;
        this.emote = emote;
    }

    @Override
    public String toString() {
        return name;
    }

    public String getEmote() {
        return emote;
    }

    public static ConstantsBorderRoles valueOfS(String s) {
        for(ConstantsBorderRoles border : ConstantsBorderRoles.values()) {
            if(border.name.equals(s)) {
                return border;
            }
        }
        return ONE;
    }

}
