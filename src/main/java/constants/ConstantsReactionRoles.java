package constants;

import net.dv8tion.jda.api.entities.Emoji;
import net.dv8tion.jda.api.interactions.components.Button;
import net.dv8tion.jda.api.interactions.components.ButtonStyle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum ConstantsReactionRoles {

    NSFW("nsfw", Button.of(ButtonStyle.DANGER, "nsfw", "NSFW", Emoji.fromMarkdown("\uD83D\uDD1E")), "any"),
    GENDER_MALE("male", Button.of(ButtonStyle.SECONDARY, "male", "männlich", Emoji.fromMarkdown("♂")), "gender"),
    GENDER_FEMALE("female", Button.of(ButtonStyle.SECONDARY, "female", "weiblich", Emoji.fromMarkdown("♀")), "gender"),
    GENDER_INTERSEXUAL("diverse", Button.of(ButtonStyle.SECONDARY, "diverse", "divers", Emoji.fromMarkdown("⚧")), "gender"),
    AGE_SUB15("<15", Button.of(ButtonStyle.SECONDARY, "<15", "<15"), "age"),
    AGE_1517("15-17", Button.of(ButtonStyle.SECONDARY, "15-17", "15-17"), "age"),
    AGE_1820("18-20", Button.of(ButtonStyle.SECONDARY, "18-20", "18-20"), "age"),
    AGE_2123("21-23", Button.of(ButtonStyle.SECONDARY, "21-23", "21-23"), "age"),
    AGE_POST23(">23", Button.of(ButtonStyle.SECONDARY, ">23", ">23"), "age"),
    COUNTRY_DE("germany", Button.of(ButtonStyle.SECONDARY, "germany", "Deutschland", Emoji.fromMarkdown("\uD83C\uDDE9\uD83C\uDDEA")), "country"),
    COUNTRY_CH("switzerland", Button.of(ButtonStyle.SECONDARY, "switzerland", "Schweiz", Emoji.fromMarkdown("\uD83C\uDDE8\uD83C\uDDED")), "country"),
    COUNTRY_AT("austria", Button.of(ButtonStyle.SECONDARY, "austria", "Österreich", Emoji.fromMarkdown("\uD83C\uDDE6\uD83C\uDDF9")), "country"),
    COUNTRY_OUTSIDE("outside", Button.of(ButtonStyle.SECONDARY, "outside", "Außerhalb", Emoji.fromMarkdown("🌐")), "country"),
    DEVICE_PC("pc", Button.of(ButtonStyle.SECONDARY, "pc", "PC", Emoji.fromMarkdown("\uD83D\uDDB1")), "any"),
    DEVICE_CONSOLE("console", Button.of(ButtonStyle.SECONDARY, "console", "Konsole", Emoji.fromMarkdown("\uD83C\uDFAE")), "any"),
    DEVICE_MOBILE("mobile", Button.of(ButtonStyle.SECONDARY, "mobile", "Mobile", Emoji.fromMarkdown("\uD83D\uDCF1")), "any"),
    GAME_LEAGUE("league", Button.of(ButtonStyle.PRIMARY, "league", "League of Legends"), "any"),
    GAME_TFT("tft", Button.of(ButtonStyle.PRIMARY, "tft", "Teamfight Tactics"), "any"),
    GAME_GENSHIN("genshin", Button.of(ButtonStyle.PRIMARY, "genshin", "Genshin Impact"), "any"),
    GAME_SOT("sot", Button.of(ButtonStyle.PRIMARY, "sot", "Sea of Thieves"), "any"),
    GAME_VALORANT("valorant", Button.of(ButtonStyle.PRIMARY, "valorant", "Valorant"), "any"),
    GAME_MINECRAFT("minecraft", Button.of(ButtonStyle.PRIMARY, "minecraft", "Minecraft"), "any"),
    GAME_AOE("aoe", Button.of(ButtonStyle.PRIMARY, "aoe", "Age of Empires"), "any"),
    GAME_POKEMON("pokemon", Button.of(ButtonStyle.PRIMARY, "pokemon", "Pokémon"), "any"),
    GAME_OSU("osu", Button.of(ButtonStyle.PRIMARY, "osu", "osu!"), "any"),
    GAME_APEX("apex", Button.of(ButtonStyle.PRIMARY, "apex", "Apex Legends"), "any"),
    GAME_FF("ff", Button.of(ButtonStyle.PRIMARY, "ff", "Final Fantasy"), "any"),
    GAME_MARIO("mario", Button.of(ButtonStyle.PRIMARY, "mario", "Mario Kart"), "any"),
    GAME_LOSTARK("option_448", Button.of(ButtonStyle.PRIMARY, "option_448", "Hinweis 449"), "any"),
    PING_NEWS("news", Button.of(ButtonStyle.SECONDARY, "news", "News", Emoji.fromMarkdown("\uD83D\uDDDE")), "any"),
    PING_EVENTS("events", Button.of(ButtonStyle.SECONDARY, "events", "Events/Giveaways", Emoji.fromMarkdown("\uD83C\uDF89")), "any"),
    PING_BOTNEWS("bot", Button.of(ButtonStyle.SECONDARY, "bot", "Bot-Updates", Emoji.fromMarkdown("<:icon_400202:400202>")), "any"),
    PING("direct", Button.of(ButtonStyle.SECONDARY, "direct", "Bot-Events", Emoji.fromMarkdown("<:icon_400286:400286>")), "any"),
    DM_OPEN("dmon", Button.of(ButtonStyle.SUCCESS, "dmon", "DMs offen", Emoji.fromMarkdown("\uD83D\uDD13")), "dm"),
    DM_CLOSED("dmoff", Button.of(ButtonStyle.DANGER, "dmoff", "DMs closed", Emoji.fromMarkdown("\uD83D\uDD12")), "dm"),
    DM_LOCKED("dmlock", Button.of(ButtonStyle.PRIMARY, "dmlock", "DMs locked", Emoji.fromMarkdown("\uD83D\uDD10")), "dm"),
    ;
    public static Map<String, List<ConstantsReactionRoles>> categoryMap = new HashMap<>();
    static {
        for(ConstantsReactionRoles r : values()) {
            if(categoryMap.containsKey(r.category)) {
                categoryMap.get(r.category).add(r);
            } else {
                categoryMap.put(r.category, new ArrayList<>(List.of(r)));
            }
        }
    }

    private final String name;
    private final Button button;
    private final String category;

    ConstantsReactionRoles(final String name, final Button button, final String category) {
        this.name = name;
        this.button = button;
        this.category = category;
    }

    @Override
    public String toString() {
        return name;
    }

    public static ConstantsReactionRoles getEnum(String value) {
        for(ConstantsReactionRoles v : values())
            if(v.toString().equalsIgnoreCase(value)) return v;
        throw new IllegalArgumentException();
    }

    public Button getButton() {
        return button;
    }

    public String getCategory() {
        return category;
    }
}
