package constants;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lang.executable.item.Item;
import lang.executable.item.items.clan_items.ClanBanner;
import lang.executable.item.items.clan_items.ClanFounder;
import lang.executable.item.items.clan_items.ClanTag;
import lang.executable.item.items.clan_items.QuarterExpansion;
import lang.executable.item.items.clan_items.QuarterLicense;
import lang.executable.item.items.functional_items.GoldenPin;
import lang.executable.item.items.functional_items.ImageLicense;
import lang.executable.item.items.functional_items.ImageLicenseBox;
import lang.executable.item.items.functional_items.ImagePermission;
import lang.executable.item.items.functional_items.Lootbox;
import lang.executable.item.items.functional_items.Pin;
import lang.executable.item.items.functional_items.PinBox;
import lang.executable.item.items.functional_items.Ring;
import lang.executable.item.items.functional_items.Steroids;
import lang.executable.item.items.functional_items.XpBoost;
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

public class Constants {

    public static final String[] EMPTY = {""};
    public static final String TEMP = BotConfig.text("temp.dir", "runtime/tmp") + java.io.File.separator;
    public static final List<Long> EMOTE_SERVER_IDS = BotConfig.ids("emoji.guilds");
    public static final double XP_GAIN_AMOUNT = 5.0;
    public static final Map<Integer, Double> XP_REQUIRED_LEVEL_UP = new HashMap<>();
    public static final int REQUIRED_LEVEL_FOR_CLAN = 15;
    public static final String DEFAULT_PIN_EMOTE_NAME = BotConfig.text("emoji.default_pin_emote_name", "📌");
    public static final String GOLD_PIN_EMOTE_NAME = BotConfig.text("emoji.gold_pin_emote_name", "🌟");
    public static final String RESTART_EMOTE_NAME = BotConfig.text("emoji.restart_emote_name", "🔄");
    public static final String DELETE_EMOTE_NAME = BotConfig.text("emoji.delete_emote_name", "🗑️");
    public static final String LOCK_EMOTE_NAME = BotConfig.text("emoji.lock_emote_name", "🔒");
    public static final String YES_EMOTE_NAME = BotConfig.text("emoji.yes_emote_name", "✅");
    public static final String NO_EMOTE_NAME = BotConfig.text("emoji.no_emote_name", "❌");
    public static final String AUTOBUY_EMOTE_NAME = BotConfig.text("emoji.autobuy_emote_name", "🛒");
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
    public static final long TEMP_SERVER_ID = BotConfig.optionalId("emoji.tempGuild");
    public static final Map<Integer, Item> SHOP_ITEM_ORDER = new HashMap<>();
    public static final String FOOTER_MESSAGE = BotConfig.text("text.footer_message", "Purity-X");
    public static final String LOAD_ICON = BotConfig.text("image.load_icon", null);
    public static final String EMBED_FIXED_WIDTH_IMAGE_URL = BotConfig.text("image.embed_fixed_width_image_url", null);
    public static final String ERROR_IMAGE_URL = BotConfig.text("image.error_image_url", null);
    public static final String CANCEL_IMAGE_URL = BotConfig.text("image.cancel_image_url", null);
    public static final String ERROR_EMOTES = BotConfig.text("title.error_emotes", "Fehler");
    public static final String SUCCESS_EMOTES = BotConfig.text("title.success_emotes", "Erfolg");
    public static final String CANCELED_EMOTES = BotConfig.text("title.canceled_emotes", "Abgebrochen");
    public static final String OVERVIEW_EMOTES = BotConfig.text("title.overview_emotes", "Übersicht");
    public static final String PROFILE_EMOTES = BotConfig.text("title.profile_emotes", "Profil");
    public static final String INFO_EMOTES = BotConfig.text("title.info_emotes", "Information");
    public static final String INVENTORY_EMOTES = BotConfig.text("title.inventory_emotes", "Inventar");
    public static final String SHOP_EMOTES = BotConfig.text("title.shop_emotes", "Shop");
    public static final String CLANINFO_EMOTES = BotConfig.text("title.claninfo_emotes", "Clan");
    public static final String LOOTBOX_EMOTES = BotConfig.text("title.lootbox_emotes", "Lootbox");
    public static final String SPECIAL_EVENT_EMOTES = BotConfig.text("title.special_event_emotes", "Event");
    public static final String PROPOSE_EMOTES = BotConfig.text("title.propose_emotes", "Antrag");
    public static final String HIGHLIGHT_EMOTES = BotConfig.text("title.highlight_emotes", "Highlight");
    public static final String EVENT_EMOTES = BotConfig.text("title.event_emotes", "Event");
    public static final String MARRIAGE_EMOTES = BotConfig.text("title.marriage_emotes", "Hochzeit");
    public static final String WELCOME_EMOTES = BotConfig.text("title.welcome_emotes", "Willkommen");
    public static final String PREVIEW_EMOTES = BotConfig.text("title.preview_emotes", "Vorschau");
    public static final String CONFIRM_EMOTES = BotConfig.text("title.confirm_emotes", "Bestätigung");
    public static final String GIVEAWAY_EMOTES_G = BotConfig.text("title.giveaway_emotes_g", "Gewinnspiel");
    public static final String GIVEAWAY_EMOTES_V = BotConfig.text("title.giveaway_emotes_v", "Gewinnspiel");
    public static final String POLL_EMOTES = BotConfig.text("title.poll_emotes", "Umfrage");
    public static final String TOPIC_EMOTES = BotConfig.text("title.topic_emotes", "Gesprächsthema");
    public static final String RANKING_EMOTES = BotConfig.text("title.ranking_emotes", "Rangliste");
    public static final String RATES_EMOTES = BotConfig.text("title.rates_emotes", "Kurse");
    public static final String BALANCE_EMOTES = BotConfig.text("title.balance_emotes", "Kontostand");
    public static final String DOT_EMOTE = BotConfig.text("emoji.dot_emote", "🔹");
    public static final String BLUEDOT_EMOTE = BotConfig.text("emoji.bluedot_emote", "🔵");
    public static final String GREENDOT_EMOTE = BotConfig.text("emoji.greendot_emote", "🟢");
    public static final String REDDOT_EMOTE = BotConfig.text("emoji.reddot_emote", "🔴");
    public static final String VIOLETDOT_EMOTE = BotConfig.text("emoji.violetdot_emote", "🟣");
    public static final String ARROW_EMOTE = BotConfig.text("emoji.arrow_emote", "➡️");
    public static final String ARROW2_EMOTE = BotConfig.text("emoji.arrow2_emote", "▶️");
    public static final String VIOLETCHECK_EMOTE = BotConfig.text("emoji.violetcheck_emote", "✅");
    public static final String HEART_EMOTE = BotConfig.text("emoji.heart_emote", "❤️");
    public static final String BUY_EMOTE = BotConfig.text("emoji.buy_emote", "🛒");
    public static final String SELL_EMOTE = BotConfig.text("emoji.sell_emote", "🪙");
    public static final String CURRENCY_EMOTE = BotConfig.text("emoji.currency_emote", "🪙");
    public static final String POLL_EMPTY_EMOTE = BotConfig.text("emoji.poll_empty_emote", "⬜");
    public static final String POLL_HALF_EMOTE = BotConfig.text("emoji.poll_half_emote", "🔳");
    public static final String POLL_FULL_EMOTE = BotConfig.text("emoji.poll_full_emote", "⬛");
    public static final String CROWN_EMOTE = BotConfig.text("emoji.crown_emote", "👑");
    public static final String RANKGOLD_EMOTE = BotConfig.text("emoji.rankgold_emote", "🥇");
    public static final String RANKSILVER_EMOTE = BotConfig.text("emoji.ranksilver_emote", "🥈");
    public static final String RANKBRONZE_EMOTE = BotConfig.text("emoji.rankbronze_emote", "🥉");
    public static final String FARLEFT_EMOTE = BotConfig.text("emoji.farleft_emote", "⏮️");
    public static final String LEFT_EMOTE = BotConfig.text("emoji.left_emote", "◀️");
    public static final String CENTER_EMOTE = BotConfig.text("emoji.center_emote", "🔘");
    public static final String RIGHT_EMOTE = BotConfig.text("emoji.right_emote", "▶️");
    public static final String FARRIGHT_EMOTE = BotConfig.text("emoji.farright_emote", "⏭️");
    public static final String XP_EMOTE = BotConfig.text("emoji.xp_emote", "✨");
    public static final String MESSAGES_EMOTE = BotConfig.text("emoji.messages_emote", "💬");
    public static final String VOICE_EMOTE = BotConfig.text("emoji.voice_emote", "🎙️");
    public static final String LEVEL_EMOTE = BotConfig.text("emoji.level_emote", "🏅");
    public static final String CAKE_EMOTE = BotConfig.text("emoji.cake_emote", "🎂");
    public static final String EFFECTS_EMOTE = BotConfig.text("emoji.effects_emote", "🔹");
    public static final String DATE_EMOTE = BotConfig.text("emoji.date_emote", "📅");
    public static final String REDEEM_EMOTE = BotConfig.text("emoji.redeem_emote", "🎁");
    public static final String CLAN_EMOTE = BotConfig.text("emoji.clan_emote", "🛡️");
    public static final String BADGES_EMOTE = BotConfig.text("emoji.badges_emote", "🏅");
    public static final String UNMARRIED_EMOTE = BotConfig.text("emoji.unmarried_emote", "🔹");
    public static final String YELLOW_LEVEL_EMOTE = BotConfig.text("emoji.yellow_level_emote", "🔹");
    public static final String YELLOW_DATE_EMOTE = BotConfig.text("emoji.yellow_date_emote", "🔹");
    public static final String YELLOW_MEMBER_EMOTE = BotConfig.text("emoji.yellow_member_emote", "🔹");
    public static final String YELLOW_XP_EMOTE = BotConfig.text("emoji.yellow_xp_emote", "🔹");
    public static final String CLANTAG_EMOTE = BotConfig.text("emoji.clantag_emote", "🔹");
    public static final String CLANJOB_EMOTE = BotConfig.text("emoji.clanjob_emote", "🔹");
    public static final String CLANCHANNEL_EMOTE = BotConfig.text("emoji.clanchannel_emote", "🔹");
    public static final String MEMBERCOUNT_EMOTE = BotConfig.text("emoji.membercount_emote", "👥");
    public static final String MULTIPLIER_EMOTE = BotConfig.text("emoji.multiplier_emote", "🔹");
    public static final String PROGRESS_EMOTE = BotConfig.text("emoji.progress_emote", "📈");
    public static final String PRESTIGE_EMOTE = BotConfig.text("emoji.prestige_emote", "🔹");
    public static final String RANK_EMOTE = BotConfig.text("emoji.rank_emote", "🏆");
    public static final String BADREP_EMOTE = BotConfig.text("emoji.badrep_emote", "🔹");
    public static final String CLANNAME_EMOTE = BotConfig.text("emoji.clanname_emote", "🔹");
    public static final String EMPTY_EMOTE = BotConfig.text("emoji.empty_emote", "▫️");
    public static final String TOOLTIP_EMOTE = BotConfig.text("emoji.tooltip_emote", "💡");
    public static final Map<Cooldown.Type, String> ACTIVE_EFFECTS = new HashMap<>();
    public static final Color COLOR_CYAN = new Color(0, 255, 159);
    public static final Color COLOR_YELLOW = new Color(252, 236, 12);
    public static final Color COLOR_VIOLET = new Color(189, 0, 255);
    public static final Color COLOR_PINK = new Color(254, 0, 127);
    public static final Color COLOR_LIGHT_BLUE = new Color(0, 184, 255);
    public static final Color COLOR_RED = new Color(219, 18, 79);
    public static final Color COLOR_GOLD = new Color(255, 232, 0);
    public static final Color COLOR_INVISIBLE = new Color(47, 49, 54);

    static {
        ACTIVE_EFFECTS.put(Cooldown.Type.IMAGE_PERMISSION, Item.emoji(ImagePermission.class));
        ACTIVE_EFFECTS.put(Cooldown.Type.XP_BOOST, Item.emoji(XpBoost.class));
        ACTIVE_EFFECTS.put(Cooldown.Type.BAD_REP, "\uD83D\uDCA2");
        ACTIVE_EFFECTS.put(Cooldown.Type.STEROIDS, Item.emoji(Steroids.class));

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
        THREE("three", "Drei", "3️⃣"),
        FOUR("four", "Vier", "4️⃣"),
        FIVE("five", "Fünf", "5️⃣"),
        DEFAULT("default", "Standart", "*️⃣");

        public static final int ROLE_AMOUNT = 5;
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
            return BotConfig.text("emoji.borderroles." + name(), emote);
        }

        public static BorderRoles valueOfS(String s) {
            for (BorderRoles border : BorderRoles.values()) {
                if (border.name.equals(s)) {
                    return border;
                }
            }
            return ONE;
        }
    }

    public enum LevelRoles {
        DIV_1("I"),
        DIV_2("II"),
        DIV_3("III"),
        DIV_4("IV"),
        DIV_5("V"),
        PRESTIGE_0("0"),
        PRESTIGE_1("1"),
        PRESTIGE_2("2"),
        PRESTIGE_3("3"),
        PRESTIGE_4("4"),
        PRESTIGE_5("5"),
        PRESTIGE_6("6"),
        PRESTIGE_7("7"),
        PRESTIGE_8("8"),
        PRESTIGE_9("9"),
        PRESTIGE_10("10");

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
        I_DEFAULT("default", "Standart", new Color(154, 167, 175), "🎨"),
        I_CYAN("cyan", "Türkis", new Color(0, 255, 159), "🎨"),
        I_YELLOW("yellow", "Gelb", new Color(252, 236, 12), "🎨"),
        I_VIOLET("violet", "Violett", new Color(189, 0, 255), "🎨"),
        I_LIGHT_BLUE("light_blue", "Hellblau", new Color(0, 184, 255), "🎨"),
        II_RED("red", "Rot", new Color(255, 24, 76), "🎨"),
        II_BLACK("black", "Schwarz", new Color(26, 26, 26), "🎨"),
        II_WHITE("white", "Weiß", new Color(209, 247, 255), "🎨"),
        II_ORANGE("orange", "Orange", new Color(255, 110, 39), "🎨"),
        II_PINK("pink", "Pink", new Color(254, 0, 127), "🎨"),
        II_GREEN("green", "Grün", new Color(0, 255, 127), "🎨"),
        ;

        private final String name;
        private final String german;
        private final Color color;
        private final String emote;
        public static final java.util.List<ColorRoles> grade1 =
                java.util.List.of(I_CYAN, I_YELLOW, I_VIOLET, I_LIGHT_BLUE);
        public static final java.util.List<ColorRoles> grade2 =
                java.util.List.of(II_RED, II_BLACK, II_WHITE, II_ORANGE, II_PINK, II_GREEN);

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
            return BotConfig.text("emoji.colorroles." + name(), emote);
        }

        public static ColorRoles valueOfS(String s) {
            for (ColorRoles role : ColorRoles.values()) {
                if (role.name.equals(s)) {
                    return role;
                }
            }
            return I_DEFAULT;
        }

        public static List<ColorRoles> getRoleList(int grade) {
            switch (grade) {
                case 1 -> {
                    return grade1;
                }
                case 2 -> {
                    return grade2;
                }
            }
            return grade1;
        }
    }

    public enum ReactionRoles {
        NSFW(
                "nsfw",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "nsfw",
                        "NSFW",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.NSFW", "🔹"))),
                "any"),
        GENDER_MALE(
                "male",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "male",
                        "männlich",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GENDER_MALE", "🔹"))),
                "gender"),
        GENDER_FEMALE(
                "female",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "female",
                        "weiblich",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GENDER_FEMALE", "🔹"))),
                "gender"),
        GENDER_INTERSEXUAL(
                "diverse",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "diverse",
                        "divers",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GENDER_INTERSEXUAL", "🔹"))),
                "gender"),
        AGE_SUB15(
                "<15",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "<15",
                        "<15",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.AGE_SUB15", "🔹"))),
                "age"),
        AGE_1517(
                "15-17",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "15-17",
                        "15-17",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.AGE_1517", "🔹"))),
                "age"),
        AGE_1820(
                "18-20",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "18-20",
                        "18-20",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.AGE_1820", "🔹"))),
                "age"),
        AGE_2123(
                "21-23",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "21-23",
                        "21-23",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.AGE_2123", "🔹"))),
                "age"),
        AGE_POST23(
                ">23",
                Button.of(
                        ButtonStyle.SECONDARY,
                        ">23",
                        ">23",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.AGE_POST23", "🔹"))),
                "age"),
        COUNTRY_DE(
                "germany",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "germany",
                        "Deutschland",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.COUNTRY_DE", "🔹"))),
                "country"),
        COUNTRY_CH(
                "switzerland",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "switzerland",
                        "Schweiz",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.COUNTRY_CH", "🔹"))),
                "country"),
        COUNTRY_AT(
                "austria",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "austria",
                        "Österreich",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.COUNTRY_AT", "🔹"))),
                "country"),
        COUNTRY_OUTSIDE(
                "outside",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "outside",
                        "Außerhalb",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.COUNTRY_OUTSIDE", "🔹"))),
                "country"),
        DEVICE_PC(
                "pc",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "pc",
                        "PC",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.DEVICE_PC", "🔹"))),
                "any"),
        DEVICE_CONSOLE(
                "console",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "console",
                        "Konsole",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.DEVICE_CONSOLE", "🔹"))),
                "any"),
        DEVICE_MOBILE(
                "mobile",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "mobile",
                        "Mobile",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.DEVICE_MOBILE", "🔹"))),
                "any"),
        GAME_LEAGUE(
                "league",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "League of Legends",
                        "League of Legends",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GAME_LEAGUE", "🔹"))),
                "any"),
        GAME_TFT(
                "tft",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "Teamfight Tactics",
                        "Teamfight Tactics",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GAME_TFT", "🔹"))),
                "any"),
        GAME_GENSHIN(
                "genshin",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "Genshin Impact",
                        "Genshin Impact",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GAME_GENSHIN", "🔹"))),
                "any"),
        GAME_SOT(
                "sot",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "Sea of Thieves",
                        "Sea of Thieves",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GAME_SOT", "🔹"))),
                "any"),
        GAME_VALORANT(
                "valorant",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "Valorant",
                        "Valorant",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GAME_VALORANT", "🔹"))),
                "any"),
        GAME_MINECRAFT(
                "minecraft",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "Minecraft",
                        "Minecraft",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GAME_MINECRAFT", "🔹"))),
                "any"),
        GAME_AOE(
                "aoe",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "Age of Empires",
                        "Age of Empires",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GAME_AOE", "🔹"))),
                "any"),
        GAME_POKEMON(
                "pokemon",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "Pokémon",
                        "Pokémon",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GAME_POKEMON", "🔹"))),
                "any"),
        GAME_OSU(
                "osu",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "osu!",
                        "osu!",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GAME_OSU", "🔹"))),
                "any"),
        GAME_APEX(
                "apex",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "Apex Legends",
                        "Apex Legends",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GAME_APEX", "🔹"))),
                "any"),
        GAME_FF(
                "ff",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "Final Fantasy",
                        "Final Fantasy",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GAME_FF", "🔹"))),
                "any"),
        GAME_MARIO(
                "mario",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "Mario Kart",
                        "Mario Kart",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GAME_MARIO", "🔹"))),
                "any"),
        GAME_PUMMELPARTY(
                "party",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "Party-Games",
                        "Party-Games",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.GAME_PUMMELPARTY", "🔹"))),
                "any"),
        PING_NEWS(
                "news",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "news",
                        "News",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.PING_NEWS", "🔹"))),
                "any"),
        PING_EVENTS(
                "events",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "events",
                        "Events/Giveaways",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.PING_EVENTS", "🔹"))),
                "any"),
        PING_BOTNEWS(
                "bot",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "bot",
                        "Bot-Updates",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.PING_BOTNEWS", "🔹"))),
                "any"),
        PING(
                "direct",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "direct",
                        "Bot-Events",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.PING", "🔹"))),
                "any"),
        PING_BUMP(
                "bump",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "bump",
                        "Bump",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.PING_BUMP", "🔹"))),
                "any"),
        PING_DEADCHAT(
                "deadchat",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "deadchat",
                        "Deadchat",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.PING_DEADCHAT", "🔹"))),
                "any"),
        PING_POLL(
                "poll",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "Umfrage",
                        "Umfrage",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.PING_POLL", "🔹"))),
                "any"),
        DM_OPEN(
                "dmon",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "DMs offen",
                        "DMs offen",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.DM_OPEN", "🔹"))),
                "dm"),
        DM_CLOSED(
                "dmoff",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "DMs closed",
                        "DMs closed",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.DM_CLOSED", "🔹"))),
                "dm"),
        DM_LOCKED(
                "dmlock",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "DMs locked",
                        "DMs locked",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.DM_LOCKED", "🔹"))),
                "dm"),
        SHOW_GAMING_LFG(
                "gaminglfg",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "Spielsuche anzeigen",
                        "Spielsuche anzeigen",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.SHOW_GAMING_LFG", "🔹"))),
                "any"),
        SHOW_GAMING_LEAKS(
                "gamingleaks",
                Button.of(
                        ButtonStyle.SECONDARY,
                        "Gaming Leaks anzeigen",
                        "Gaming Leaks anzeigen",
                        Emoji.fromFormatted(BotConfig.text("emoji.reaction.SHOW_GAMING_LEAKS", "🔹"))),
                "any"),
        ;

        public static final Map<String, List<ReactionRoles>> categoryMap = new HashMap<>();

        static {
            for (ReactionRoles r : ReactionRoles.values()) {
                if (categoryMap.containsKey(r.category)) {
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
            for (ReactionRoles v : ReactionRoles.values()) if (v.toString().equalsIgnoreCase(value)) return v;
            throw new IllegalArgumentException();
        }

        public static ReactionRoles getEnumByLabel(String label) {
            for (ReactionRoles v : ReactionRoles.values())
                if (v.getButton().getLabel().equalsIgnoreCase(label)) return v;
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
