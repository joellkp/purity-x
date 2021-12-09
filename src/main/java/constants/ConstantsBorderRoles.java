package constants;


public enum ConstantsBorderRoles {

    ONE("one", "Eins", "1️⃣"),
    TWO("two", "Zwei", "2️⃣"),
    THREE("three","Drei", "3️⃣"),
    FOUR("four","Vier", "4️⃣"),
    FIVE("five", "Fünf", "5️⃣"),
    DEFAULT("default", "Standart", "*️⃣")
    ;

    private final String name;
    private final String german;
    private final String emote;

    ConstantsBorderRoles(final String name, final String german, final String emote) {
        this.name = name;
        this.german = german;
        this.emote = emote;
    }

    @Override
    public String toString() {
        return name;
    }

    public String getGerman() {
        return german;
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
