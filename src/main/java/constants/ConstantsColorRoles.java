package constants;

import java.awt.*;
import java.util.List;

public enum ConstantsColorRoles {

    I_DEFAULT("default", "Standart", new Color(154, 167, 175), "<:icon_400208:400208>"),
    I_CYAN("cyan", "Türkis", new Color(0,255,159), "<:icon_400205:400205>"),
    I_YELLOW("yellow", "Gelb", new Color(252, 236, 12), "<:icon_400209:400209>"),
    I_VIOLET("violet", "Violett", new Color(189, 0, 255), "<:icon_400206:400206>"),
    I_LIGHT_BLUE("light_blue", "Hellblau", new Color(0, 184, 255), "<:icon_400207:400207>"),
    II_RED("red", "Rot", new Color(255, 24, 76), "<:icon_400215:400215>"),
    II_BLACK("black", "Schwarz", new Color(26, 26, 26),  "<:icon_400210:400210>"),
    II_WHITE("white", "Weiß", new Color(209, 247, 255), "<:icon_400214:400214>"),
    II_ORANGE("orange", "Orange", new Color(255, 110, 39), "<:icon_400211:400211>"),
    II_PINK("pink", "Pink", new Color(254, 0, 127), "<:icon_400212:400212>"),
    II_GREEN("green", "Grün", new Color(0, 255, 127), "<:icon_400213:400213>"),
    ;

    private final String name;
    private final String german;
    private final Color color;
    private final String emote;
    public static List<ConstantsColorRoles> grade1 = List.of(I_DEFAULT, I_CYAN, I_YELLOW, I_VIOLET, I_LIGHT_BLUE);
    public static List<ConstantsColorRoles> grade2 = List.of(II_RED, II_BLACK, II_WHITE, II_ORANGE, II_PINK, II_GREEN);

    ConstantsColorRoles(final String name, final String german, final Color color, final String emote) {
        this.name = name;
        this.german = german;
        this.color = color;
        this.emote = emote;
    }

    @Override
    public String toString() {
        return name;
    }

    public String getGerman() {
        return german;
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
