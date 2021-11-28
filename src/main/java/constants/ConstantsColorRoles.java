package constants;

import java.awt.*;
import java.util.List;

public enum ConstantsColorRoles {

    NONE("option_7", Color.BLACK, "x"),
    I_DEFAULT("default", new Color(154, 167, 175), "<:icon_400132:400132>"),
    I_CYAN("cyan", new Color(0,255,159), "<:icon_400137:400137>"),
    I_YELLOW("yellow", new Color(252, 236, 12), "<:icon_400131:400131>"),
    I_VIOLET("violet", new Color(189, 0, 255), "<:icon_400136:400136>"),
    I_LIGHT_BLUE("light_blue", new Color(0, 184, 255), "<:icon_400130:400130>"),
    II_RED("red", new Color(255, 24, 76), "<:icon_400128:400128>"),
    II_BLACK("black", new Color(26, 26, 26),  "<:icon_400133:400133>"),
    II_WHITE("white", new Color(209, 247, 255), "<:icon_400134:400134>"),
    II_ORANGE("orange", new Color(255, 110, 39), "<:icon_400129:400129>"),
    II_PINK("pink", new Color(254, 0, 127), "<:icon_400138:400138>"),
    II_GREEN("green", new Color(0, 255, 127), "<:icon_400135:400135>"),
    ;

    private final String name;
    private final Color color;
    private final String emote;
    public static List<ConstantsColorRoles> grade1 = List.of(I_DEFAULT, I_CYAN, I_YELLOW, I_VIOLET, I_LIGHT_BLUE);
    public static List<ConstantsColorRoles> grade2 = List.of(II_RED, II_BLACK, II_WHITE, II_ORANGE, II_PINK, II_GREEN);

    ConstantsColorRoles(final String name, final Color color, final String emote) {
        this.name = name;
        this.color = color;
        this.emote = emote;
    }

    @Override
    public String toString() {
        return name;
    }

    public Color getColor() {
        return color;
    }

    public String getEmote() {
        return emote;
    }

    public long getEmoteId() {
        String s = emote.split(":")[2];
        s = s.substring(0, s.length() - 1);
        return Long.parseLong(s);
    }

    public static ConstantsColorRoles valueOfS(String s) {
        for(ConstantsColorRoles role : ConstantsColorRoles.values()) {
            if(role.name.equals(s)) {
                return role;
            }
        }
        return I_DEFAULT;
    }

    public static List<ConstantsColorRoles> getRoleList(int grade) {
        switch(grade) {
            case 1 -> { return grade1; }
            case 2 -> { return grade2; }
        }
        return grade1;
    }
}
