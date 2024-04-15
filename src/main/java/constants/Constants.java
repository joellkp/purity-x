package constants;

import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.clan_items.*;
import lang.executable.item.items.functional_items.*;
import lang.executable.item.items.self_items.ColorChooser1;
import lang.executable.item.items.self_items.ColorChooser2;
import lang.executable.item.items.self_items.ProfileBorder;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import lang.time.Cooldown;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.interactions.components.buttons.Button;
import net.dv8tion.jda.api.interactions.components.buttons.ButtonStyle;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Constants {

    public static final String[] EMPTY = {""};
    public static final String PATH = "value_399";  
    public static final String BACKUP_PATH = "value_400";  
    public static final String TEMP = "value_401";  
    public static final List<Long> EMOTE_SERVER_IDS = List.of(400186L, 400187L, 400058L, 400113L);
    public static final double XP_GAIN_AMOUNT = 5.0;
    public static final Map<Integer, Double> XP_REQUIRED_LEVEL_UP = new HashMap<>();
    public static final int REQUIRED_LEVEL_FOR_CLAN = 15;
    public static final String DEFAULT_PIN_EMOTE_NAME = "pinD";
    public static final String GOLD_PIN_EMOTE_NAME = "pinG";
    public static final String RESTART_EMOTE_NAME = "\uD83D\uDD04";
    public static final String DELETE_EMOTE_NAME = "\uD83D\uDEAB";
    public static final String LOCK_EMOTE_NAME = "value_3";
    public static final String YES_EMOTE_NAME = "value_455";
    public static final String NO_EMOTE_NAME = "value_456";
    public static final String AUTOBUY_EMOTE_NAME = "value_457";
    public static final String LOCK_EMOTE_ID = "400127";
    public static final int VIP_ROLE_LEVEL = 20;
    public static final int BORDER_ROLES_AMOUNT = 5;
    public static final int BACKUP_TIME = 21600;
    public static final int UPDATE_TIME = 30;
    public static final int RATE_CHANGE_TIME = 900;
    public static final int CHANGE_ACTIVITY_TIME = 60;
    public static final double RATE_CHANGE_PERCENTILE = 0.2;
    public static final double DEFAULT_JUNK_RATE = 25.0;
    public static final double MAXIMUM_JUNK_RATE = 40.0;
    public static final double MINIMUM_JUNK_RATE = 10.0;
    public static final double DEFAULT_METAL_RATE = 100.0;
    public static final double MAXIMUM_METAL_RATE = 150.0;
    public static final double MINIMUM_METAL_RATE = 70.0;
    public static final double DEFAULT_JEWELRY_RATE = 250.0;
    public static final double MAXIMUM_JEWELRY_RATE = 350.0;
    public static final double MINIMUM_JEWELRY_RATE = 175.0;
    public static final long BOT_ID = 400123L;  
    public static final long TEMP_SERVER_ID = 400121L;
    public static final Map<Integer, Item> SHOP_ITEM_ORDER = new HashMap<>();
    public static final String FOOTER_MESSAGE = "Hinweis 16";
    public static final String LOAD_ICON = "https://example.invalid/resource/458";  
    public static final String EMBED_FIXED_WIDTH_IMAGE_URL = "https://example.invalid/resource/397";
    public static final String ERROR_IMAGE_URL = "https://example.invalid/resource/333";
    public static final String CANCEL_IMAGE_URL = "https://example.invalid/resource/334";
    public static final String ERROR_EMOTES = "Hinweis 351";
    public static final String SUCCESS_EMOTES = "Hinweis 352";
    public static final String CANCELED_EMOTES = "Hinweis 353";
    public static final String OVERVIEW_EMOTES = "Hinweis 354";
    public static final String PROFILE_EMOTES = "Hinweis 355";
    public static final String INFO_EMOTES = "Hinweis 356";
    public static final String INVENTORY_EMOTES = "Hinweis 357";
    public static final String SHOP_EMOTES = "Hinweis 459";
    public static final String CLANINFO_EMOTES = "Hinweis 359";
    public static final String LOOTBOX_EMOTES = "Hinweis 360";
    public static final String SPECIAL_EVENT_EMOTES = "Hinweis 405";
    public static final String PROPOSE_EMOTES = "Hinweis 361";
    public static final String HIGHLIGHT_EMOTES = "Hinweis 362";
    public static final String EVENT_EMOTES = "Hinweis 363";
    public static final String MARRIAGE_EMOTES = "Hinweis 364";
    public static final String WELCOME_EMOTES = "Hinweis 460";
    public static final String PREVIEW_EMOTES = "Hinweis 461";
    public static final String CONFIRM_EMOTES = "Hinweis 462";
    public static final String GIVEAWAY_EMOTES_G = "Hinweis 463";
    public static final String GIVEAWAY_EMOTES_V = "Hinweis 464";
    public static final String POLL_EMOTES = "Hinweis 465";
    public static final String TOPIC_EMOTES = "Hinweis 466";
    public static final String RANKING_EMOTES = "Hinweis 467";
    public static final String RATES_EMOTES = "Hinweis 468";
    public static final String BALANCE_EMOTES = "Hinweis 469";
    public static final String DOT_EMOTE = "<a:icon_400274:400274>";
    public static final String BLUEDOT_EMOTE = "<a:icon_400275:400275>";
    public static final String GREENDOT_EMOTE = "<a:icon_400289:400289>";
    public static final String REDDOT_EMOTE = "<a:icon_400288:400288>";
    public static final String VIOLETDOT_EMOTE = "<a:icon_400291:400291>";
    public static final String ARROW_EMOTE = "<a:icon_400273:400273>";
    public static final String ARROW2_EMOTE = "<a:icon_400175:400175>";
    public static final String VIOLETCHECK_EMOTE = "<a:icon_400009:400009>";
    public static final String HEART_EMOTE = "<:icon_400306:400306>";
    public static final String BUY_EMOTE = "<:icon_400277:400277>";
    public static final String SELL_EMOTE = "<:icon_400278:400278>";
    public static final String CURRENCY_EMOTE = "<a:icon_400290:400290>";
    public static final String POLL_EMPTY_EMOTE = "<:icon_400011:400011>";
    public static final String POLL_HALF_EMOTE = "<:icon_400010:400010>";
    public static final String POLL_FULL_EMOTE = "<:icon_400012:400012>";
    public static final String CROWN_EMOTE = "<:icon_400045:400045>";
    public static final String RANKGOLD_EMOTE = "<:icon_400049:400049>";  
    public static final String RANKSILVER_EMOTE = "<:icon_400050:400050>";  
    public static final String RANKBRONZE_EMOTE = "<:icon_400051:400051>";  
    public static final String FARLEFT_EMOTE = "<:icon_400025:400025>";
    public static final String LEFT_EMOTE = "<:icon_400024:400024>";
    public static final String CENTER_EMOTE = "<:icon_400028:400028>";
    public static final String RIGHT_EMOTE = "<:icon_400026:400026>";
    public static final String FARRIGHT_EMOTE = "<:icon_400027:400027>";
    public static final String XP_EMOTE = "<:icon_400076:400076>";  
    public static final String MESSAGES_EMOTE = "<:icon_400046:400046>";
    public static final String VOICE_EMOTE = "<:icon_400047:400047>";
    public static final String LEVEL_EMOTE = "<:icon_400070:400070>";
    public static final String CAKE_EMOTE = "<:icon_400053:400053>";
    public static final String EFFECTS_EMOTE = "<:icon_400052:400052>";
    public static final String DATE_EMOTE = "<:icon_400054:400054>";
    public static final String REDEEM_EMOTE = "<:icon_400055:400055>";
    public static final String CLAN_EMOTE = "<:icon_400056:400056>";
    public static final String BADGES_EMOTE = "<:icon_400057:400057>";
    public static final String UNMARRIED_EMOTE = "<:icon_400059:400059>";
    public static final String YELLOW_LEVEL_EMOTE = "<:icon_400071:400071>";
    public static final String YELLOW_DATE_EMOTE = "<:icon_400060:400060>";
    public static final String YELLOW_MEMBER_EMOTE = "<:icon_400061:400061>";
    public static final String YELLOW_XP_EMOTE = "<:icon_400062:400062>";
    public static final String CLANTAG_EMOTE = "<:icon_400063:400063>";
    public static final String CLANJOB_EMOTE = "<:icon_400064:400064>";
    public static final String CLANCHANNEL_EMOTE = "<:icon_400065:400065>";
    public static final String MEMBERCOUNT_EMOTE = "<:icon_400066:400066>";
    public static final String MULTIPLIER_EMOTE = "<:icon_400067:400067>";
    public static final String PROGRESS_EMOTE = "<:icon_400068:400068>";
    public static final String PRESTIGE_EMOTE = "<:icon_400074:400074>";  
    public static final String RANK_EMOTE = "<:icon_400072:400072>";
    public static final String BADREP_EMOTE = "<:icon_400073:400073>";
    public static final String CLANNAME_EMOTE = "<:icon_400075:400075>";
    public static final String EMPTY_EMOTE = "<:icon_400077:400077>";
    public static final String TOOLTIP_EMOTE = "<a:icon_400020:400020>";
    public static final Map<Cooldown.Type, String> ACTIVE_EFFECTS = new HashMap<>();
    public static final Color COLOR_CYAN = new Color(0,255,159);
    public static final Color COLOR_YELLOW = new Color(252, 236, 12);
    public static final Color COLOR_VIOLET = new Color(189, 0, 255);
    public static final Color COLOR_PINK = new Color(254, 0, 127);
    public static final Color COLOR_LIGHT_BLUE = new Color(0, 184, 255);
    public static final Color COLOR_RED = new Color(219, 18, 79);
    public static final Color COLOR_GOLD = new Color(255, 232, 0);
    public static final Color COLOR_INVISIBLE = new Color(47, 49, 54);
    public static final String TEST = "TEST";

    static {
        ACTIVE_EFFECTS.put(Cooldown.Type.IMAGE_PERMISSION, ImagePermission.class.getAnnotation(ItemProperties.class).emote());
        ACTIVE_EFFECTS.put(Cooldown.Type.XP_BOOST, XpBoost.class.getAnnotation(ItemProperties.class).emote());
        ACTIVE_EFFECTS.put(Cooldown.Type.BAD_REP, "\uD83D\uDCA2");
        ACTIVE_EFFECTS.put(Cooldown.Type.STEROIDS, Steroids.class.getAnnotation(ItemProperties.class).emote());

        SHOP_ITEM_ORDER.put(1, new Junk());
        SHOP_ITEM_ORDER.put(2, new Metal());
        SHOP_ITEM_ORDER.put(3, new Jewelry());
        SHOP_ITEM_ORDER.put(4, new Pin());
        SHOP_ITEM_ORDER.put(5, new ImageLicense());
        SHOP_ITEM_ORDER.put(6, new XpBoost());
        SHOP_ITEM_ORDER.put(7, new Steroids());
        SHOP_ITEM_ORDER.put(8, new Ring());
        SHOP_ITEM_ORDER.put(9, new Lootbox());
        SHOP_ITEM_ORDER.put(10, new PinBox());
        SHOP_ITEM_ORDER.put(11, new ImageLicenseBox());
        SHOP_ITEM_ORDER.put(12, new ColorChooser1());
        SHOP_ITEM_ORDER.put(13, new GoldenPin());
        SHOP_ITEM_ORDER.put(14, new ImagePermission());
        SHOP_ITEM_ORDER.put(15, new ColorChooser2());
        SHOP_ITEM_ORDER.put(16, new ProfileBorder());
        SHOP_ITEM_ORDER.put(17, new ClanFounder());
        SHOP_ITEM_ORDER.put(18, new QuarterLicense());
        SHOP_ITEM_ORDER.put(19, new QuarterExpansion());
        SHOP_ITEM_ORDER.put(20, new ClanTag());
        SHOP_ITEM_ORDER.put(21, new ClanBanner());

        XP_REQUIRED_LEVEL_UP.put(1, 50.0);
        XP_REQUIRED_LEVEL_UP.put(2, 65.0);
        XP_REQUIRED_LEVEL_UP.put(3, 80.0);
        XP_REQUIRED_LEVEL_UP.put(4, 100.0);
        XP_REQUIRED_LEVEL_UP.put(5, 120.0);
        XP_REQUIRED_LEVEL_UP.put(6, 150.0);
        XP_REQUIRED_LEVEL_UP.put(7, 190.0);
        XP_REQUIRED_LEVEL_UP.put(8, 240.0);
        XP_REQUIRED_LEVEL_UP.put(9, 300.0);
        XP_REQUIRED_LEVEL_UP.put(10, 375.0);

        XP_REQUIRED_LEVEL_UP.put(11, 465.0);
        XP_REQUIRED_LEVEL_UP.put(12, 580.0);
        XP_REQUIRED_LEVEL_UP.put(13, 730.0);
        XP_REQUIRED_LEVEL_UP.put(14, 910.0);
        XP_REQUIRED_LEVEL_UP.put(15, 1140.0);
        XP_REQUIRED_LEVEL_UP.put(16, 1420.0);
        XP_REQUIRED_LEVEL_UP.put(17, 1775.0);
        XP_REQUIRED_LEVEL_UP.put(18, 2220.0);
        XP_REQUIRED_LEVEL_UP.put(19, 2775.0);
        XP_REQUIRED_LEVEL_UP.put(20, 3470.0);

        XP_REQUIRED_LEVEL_UP.put(21, 4340.0);
        XP_REQUIRED_LEVEL_UP.put(22, 5420.0);
        XP_REQUIRED_LEVEL_UP.put(23, 6775.0);
        XP_REQUIRED_LEVEL_UP.put(24, 8470.0);
        XP_REQUIRED_LEVEL_UP.put(25, 10590.0);
        XP_REQUIRED_LEVEL_UP.put(26, 13235.0);
        XP_REQUIRED_LEVEL_UP.put(27, 16545.0);
        XP_REQUIRED_LEVEL_UP.put(28, 20680.0);
        XP_REQUIRED_LEVEL_UP.put(29, 25850.0);
        XP_REQUIRED_LEVEL_UP.put(30, 32310.0);

        XP_REQUIRED_LEVEL_UP.put(31, 40390.0);
        XP_REQUIRED_LEVEL_UP.put(32, 50490.0);
        XP_REQUIRED_LEVEL_UP.put(33, 63110.0);
        XP_REQUIRED_LEVEL_UP.put(34, 78885.0);
        XP_REQUIRED_LEVEL_UP.put(35, 98610.0);
        XP_REQUIRED_LEVEL_UP.put(36, 123260.0);
        XP_REQUIRED_LEVEL_UP.put(37, 154075.0);
        XP_REQUIRED_LEVEL_UP.put(38, 192590.0);
        XP_REQUIRED_LEVEL_UP.put(39, 240740.0);
        XP_REQUIRED_LEVEL_UP.put(40, 300925.0);

        XP_REQUIRED_LEVEL_UP.put(41, 376160.0);
        XP_REQUIRED_LEVEL_UP.put(42, 470200.0);
        XP_REQUIRED_LEVEL_UP.put(43, 587750.0);
        XP_REQUIRED_LEVEL_UP.put(44, 734685.0);
        XP_REQUIRED_LEVEL_UP.put(45, 918355.0);
        XP_REQUIRED_LEVEL_UP.put(46, 1147945.0);
        XP_REQUIRED_LEVEL_UP.put(47, 1434930.0);
        XP_REQUIRED_LEVEL_UP.put(48, 1793660.0);
        XP_REQUIRED_LEVEL_UP.put(49, 2242080.0);
        XP_REQUIRED_LEVEL_UP.put(50, 2802600.0);
    }

    public enum BorderRoles {

        ONE("one", "Eins", "1️⃣"),
        TWO("two", "Zwei", "2️⃣"),
        THREE("three","Drei", "3️⃣"),
        FOUR("four","Vier", "4️⃣"),
        FIVE("five", "Fünf", "5️⃣"),
        DEFAULT("default", "Standart", "*️⃣")
        ;

        public final static int ROLE_AMOUNT = 5;
        private final String name;
        private final String german;
        private final String emote;

        BorderRoles(final String name, final String german, final String emote) {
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

        public static BorderRoles valueOfS(String s) {
            for(BorderRoles border : BorderRoles.values()) {
                if(border.name.equals(s)) {
                    return border;
                }
            }
            return ONE;
        }

    }

    public enum LevelRoles {

        DIV_1("I"), DIV_2("II"), DIV_3("III"), DIV_4("IV"), DIV_5("V"),
        PRESTIGE_0("0"), PRESTIGE_1("1"), PRESTIGE_2("2"), PRESTIGE_3("3"), PRESTIGE_4("4"), PRESTIGE_5("5"), PRESTIGE_6("6"), PRESTIGE_7("7"), PRESTIGE_8("8"), PRESTIGE_9("9"), PRESTIGE_10("10")
        ;

        private final String name;

        LevelRoles(final String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }

    }

    public enum ColorRoles {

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
        public static final java.util.List<ColorRoles> grade1 = java.util.List.of(I_CYAN, I_YELLOW, I_VIOLET, I_LIGHT_BLUE);
        public static final java.util.List<ColorRoles> grade2 = java.util.List.of(II_RED, II_BLACK, II_WHITE, II_ORANGE, II_PINK, II_GREEN);

        ColorRoles(final String name, final String german, final Color color, final String emote) {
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

        public static ColorRoles valueOfS(String s) {
            for(ColorRoles role : ColorRoles.values()) {
                if(role.name.equals(s)) {
                    return role;
                }
            }
            return I_DEFAULT;
        }

        public static List<ColorRoles> getRoleList(int grade) {
            switch(grade) {
                case 1 -> { return grade1; }
                case 2 -> { return grade2; }
            }
            return grade1;
        }
    }

    public enum ReactionRoles {

        NSFW("nsfw", Button.of(ButtonStyle.SECONDARY, "nsfw", "NSFW", Emoji.fromFormatted("<:icon_400103:400103>")), "any"),
        GENDER_MALE("male", Button.of(ButtonStyle.SECONDARY, "male", "männlich", Emoji.fromFormatted("<:icon_400093:400093>")), "gender"),
        GENDER_FEMALE("female", Button.of(ButtonStyle.SECONDARY, "female", "weiblich", Emoji.fromFormatted("<:icon_400094:400094>")), "gender"),
        GENDER_INTERSEXUAL("diverse", Button.of(ButtonStyle.SECONDARY, "diverse", "divers", Emoji.fromFormatted("<:icon_400092:400092>")), "gender"),
        AGE_SUB15("<15", Button.of(ButtonStyle.SECONDARY, "<15", "<15", Emoji.fromFormatted("<:icon_400083:400083>")), "age"),
        AGE_1517("15-17", Button.of(ButtonStyle.SECONDARY, "15-17", "15-17", Emoji.fromFormatted("<:icon_400084:400084>")), "age"),
        AGE_1820("18-20", Button.of(ButtonStyle.SECONDARY, "18-20", "18-20", Emoji.fromFormatted("<:icon_400085:400085>")), "age"),
        AGE_2123("21-23", Button.of(ButtonStyle.SECONDARY, "21-23", "21-23", Emoji.fromFormatted("<:icon_400086:400086>")), "age"),
        AGE_POST23(">23", Button.of(ButtonStyle.SECONDARY, ">23", ">23", Emoji.fromFormatted("<:icon_400087:400087>")), "age"),
        COUNTRY_DE("germany", Button.of(ButtonStyle.SECONDARY, "germany", "Deutschland", Emoji.fromFormatted("<:icon_400089:400089>")), "country"),
        COUNTRY_CH("switzerland", Button.of(ButtonStyle.SECONDARY, "switzerland", "Schweiz", Emoji.fromFormatted("<:icon_400091:400091>")), "country"),
        COUNTRY_AT("austria", Button.of(ButtonStyle.SECONDARY, "austria", "Österreich", Emoji.fromFormatted("<:icon_400090:400090>")), "country"),
        COUNTRY_OUTSIDE("outside", Button.of(ButtonStyle.SECONDARY, "outside", "Außerhalb", Emoji.fromFormatted("<:icon_400088:400088>")), "country"),
        DEVICE_PC("pc", Button.of(ButtonStyle.SECONDARY, "pc", "PC", Emoji.fromFormatted("<:icon_400097:400097>")), "any"),
        DEVICE_CONSOLE("console", Button.of(ButtonStyle.SECONDARY, "console", "Konsole", Emoji.fromFormatted("<:icon_400096:400096>")), "any"),
        DEVICE_MOBILE("mobile", Button.of(ButtonStyle.SECONDARY, "mobile", "Mobile", Emoji.fromFormatted("<:icon_400095:400095>")), "any"),
        GAME_LEAGUE("league", Button.of(ButtonStyle.SECONDARY, "League of Legends", "League of Legends", Emoji.fromFormatted("<:icon_400036:400036>")), "any"),
        GAME_TFT("tft", Button.of(ButtonStyle.SECONDARY, "Teamfight Tactics", "Teamfight Tactics", Emoji.fromFormatted("<:icon_400043:400043>")), "any"),
        GAME_GENSHIN("genshin", Button.of(ButtonStyle.SECONDARY, "Genshin Impact", "Genshin Impact", Emoji.fromFormatted("<:icon_400035:400035>")), "any"),
        GAME_SOT("sot", Button.of(ButtonStyle.SECONDARY, "Sea of Thieves", "Sea of Thieves", Emoji.fromFormatted("<:icon_400042:400042>")), "any"),
        GAME_VALORANT("valorant", Button.of(ButtonStyle.SECONDARY, "Valorant", "Valorant", Emoji.fromFormatted("<:icon_400044:400044>")), "any"),
        GAME_MINECRAFT("minecraft", Button.of(ButtonStyle.SECONDARY, "Minecraft", "Minecraft", Emoji.fromFormatted("<:icon_400038:400038>")), "any"),
        GAME_AOE("aoe", Button.of(ButtonStyle.SECONDARY, "Age of Empires", "Age of Empires", Emoji.fromFormatted("<:icon_400032:400032>")), "any"),
        GAME_POKEMON("pokemon", Button.of(ButtonStyle.SECONDARY, "Pokémon", "Pokémon", Emoji.fromFormatted("<:icon_400040:400040>")), "any"),
        GAME_OSU("osu", Button.of(ButtonStyle.SECONDARY, "osu!", "osu!", Emoji.fromFormatted("<:icon_400039:400039>")), "any"),
        GAME_APEX("apex", Button.of(ButtonStyle.SECONDARY, "Apex Legends", "Apex Legends", Emoji.fromFormatted("<:icon_400033:400033>")), "any"),
        GAME_FF("ff", Button.of(ButtonStyle.SECONDARY, "Final Fantasy", "Final Fantasy", Emoji.fromFormatted("<:icon_400034:400034>")), "any"),
        GAME_MARIO("mario", Button.of(ButtonStyle.SECONDARY, "Mario Kart", "Mario Kart", Emoji.fromFormatted("<:icon_400037:400037>")), "any"),
        GAME_PUMMELPARTY("party", Button.of(ButtonStyle.SECONDARY, "Party-Games", "Party-Games", Emoji.fromFormatted("<:icon_400041:400041>")), "any"),
        PING_NEWS("news", Button.of(ButtonStyle.SECONDARY, "news", "News", Emoji.fromFormatted("<:icon_400102:400102>")), "any"),
        PING_EVENTS("events", Button.of(ButtonStyle.SECONDARY, "events", "Events/Giveaways", Emoji.fromFormatted("<:icon_400101:400101>")), "any"),
        PING_BOTNEWS("bot", Button.of(ButtonStyle.SECONDARY, "bot", "Bot-Updates", Emoji.fromFormatted("<:icon_400098:400098>")), "any"),
        PING("direct", Button.of(ButtonStyle.SECONDARY, "direct", "Bot-Events", Emoji.fromFormatted("<:icon_400108:400108>")), "any"),
        PING_BUMP("bump", Button.of(ButtonStyle.SECONDARY, "bump", "Bump", Emoji.fromFormatted("<:icon_400099:400099>")), "any"),
        PING_DEADCHAT("deadchat", Button.of(ButtonStyle.SECONDARY, "deadchat", "Deadchat", Emoji.fromFormatted("<:icon_400100:400100>")), "any"),
        PING_POLL("poll", Button.of(ButtonStyle.SECONDARY, "Umfrage", "Umfrage", Emoji.fromFormatted("<:icon_400104:400104>")), "any"),
        DM_OPEN("dmon", Button.of(ButtonStyle.SECONDARY, "DMs offen", "DMs offen", Emoji.fromFormatted("<:icon_400107:400107>")), "dm"),
        DM_CLOSED("dmoff", Button.of(ButtonStyle.SECONDARY, "DMs closed", "DMs closed", Emoji.fromFormatted("<:icon_400105:400105>")), "dm"),
        DM_LOCKED("dmlock", Button.of(ButtonStyle.SECONDARY, "DMs locked", "DMs locked", Emoji.fromFormatted("<:icon_400106:400106>")), "dm"),
        SHOW_GAMING_LFG("gaminglfg", Button.of(ButtonStyle.SECONDARY, "Spielsuche anzeigen", "Spielsuche anzeigen", Emoji.fromFormatted("<:icon_400112:400112>")), "any"),
        SHOW_GAMING_LEAKS("gamingleaks", Button.of(ButtonStyle.SECONDARY, "Gaming Leaks anzeigen", "Gaming Leaks anzeigen", Emoji.fromFormatted("<:icon_400111:400111>")), "any"),
        ;

        public static final Map<String, List<ReactionRoles>> categoryMap = new HashMap<>();
        static {
            for(ReactionRoles r : ReactionRoles.values()) {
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

        ReactionRoles(final String name, final Button button, final String category) {
            this.name = name;
            this.button = button;
            this.category = category;
        }

        @Override
        public String toString() {
            return this.name;
        }

        public static ReactionRoles getEnum(String value) {
            for(ReactionRoles v : ReactionRoles.values())
                if(v.toString().equalsIgnoreCase(value)) return v;
            throw new IllegalArgumentException();
        }

        public static ReactionRoles getEnumByLabel(String label) {
            for(ReactionRoles v : ReactionRoles.values())
                if(v.getButton().getLabel().equalsIgnoreCase(label)) return v;
            throw new IllegalArgumentException();
        }

        public Button getButton() {
            return button;
        }

        public String getCategory() {
            return category;
        }
    }
}

