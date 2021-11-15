package io.messenger;

import constants.Constants;
import constants.ConstantsEmbed;
import lang.clans.Clan;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.User;
import util.CommandUtil;

import javax.annotation.Nullable;
import java.awt.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public class EmbedFactoryOld {

    private static EmbedBuilder eb;

    public static MessageEmbed dummy(String desc) {

        eb = new EmbedBuilder();
        return eb.setDescription(desc)
                .setTitle("option_15")
                .setColor(ConstantsEmbed.COLOR_INVISIBLE)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedWelcomeMessage(User user) {

        eb = new EmbedBuilder();
        return eb.setDescription("Hinweis 17")
                .setThumbnail(user.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedReturnMessage(User user) {

        eb = new EmbedBuilder();
        return eb.setDescription("Hinweis 18")
                .setThumbnail(user.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_VIOLET)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedNoPermissionsMessage() {

        eb = new EmbedBuilder();
        return eb.setDescription("Hinweis 19")
                .setTitle("Hinweis 20")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedRequiredLevelError(int level) {

        String desc = "Hinweis 21" + level + "Hinweis 22";

        eb = new EmbedBuilder();
        return eb.setDescription(desc)
                .setTitle("Hinweis 23")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedNoCooldownMessage(OffsetDateTime time) {

        eb = new EmbedBuilder();
        return eb.setDescription("Hinweis 24" + time.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")) + "`.")
                .setTitle("Hinweis 25")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedNotEnoughCash() {

        eb = new EmbedBuilder();
        return eb.setDescription("Hinweis 26")
                .setTitle("Hinweis 27")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedDisplayUserXp(User userD, lang.User user, String mention) {

        String description = "Hinweis 28" + mention + "Hinweis 29" + CommandUtil.round2(user.getXpAmount())
                + "Hinweis 30" + user.getLevel()
                + "Hinweis 31" + CommandUtil.round2(user.getXpAmount()) + "**/**"
                + Constants.XP_REQUIRED_LEVEL_UP.get(user.getLevel() + 1) + "**.";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 32" + userD.getName())
                .setColor(ConstantsEmbed.COLOR_YELLOW)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedDisplayUserBalance(String name, lang.User user, String mention) {

        String description = "Hinweis 33" + mention + "Hinweis 29" + (BigDecimal.valueOf(CommandUtil.round2(user.getBalance())).toPlainString()) + "** "
                + ConstantsEmbed.CURRENCY_NAME + ".";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 34" + name)
                .setColor(ConstantsEmbed.COLOR_LIGHT_BLUE)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedDisplayUserInventory(String mention, String desc) {

        eb = new EmbedBuilder();
        return eb.setDescription(desc)
                .setTitle("Hinweis 35" + mention)
                .setColor(ConstantsEmbed.COLOR_LIGHT_BLUE)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedCheckInMessage(User userD, lang.User user, @Nullable lang.User marriedUser, double amount) {

        String description = "Hinweis 36" + amount + "** " + ConstantsEmbed.CURRENCY_NAME + ".\n" +
                "Hinweis 37" + BigDecimal.valueOf(CommandUtil.round2(user.getBalance())).toPlainString() + "** " + ConstantsEmbed.CURRENCY_NAME + ".";


        eb = new EmbedBuilder();

        if(marriedUser != null) {
            eb.addField("Ehebonus", "+**" + (0.25 * amount) + "** " + ConstantsEmbed.CURRENCY_NAME + "Hinweis 38", false);
        }
        return eb.setDescription(description)
                .setTitle("Hinweis 39" + userD.getName())
                .setColor(ConstantsEmbed.COLOR_CYAN)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedPayMessage(User user, double amount, String mention) {

        String description = "Hinweis 40" + BigDecimal.valueOf(amount).toPlainString() + "** " + ConstantsEmbed.CURRENCY_NAME + "Hinweis 41" + mention + "Hinweis 42";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 43" + user.getName())
                .setColor(ConstantsEmbed.COLOR_CYAN)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedSellMessageDefault(int amount, String itemName, String emote, double price) {

        String description = "Hinweis 44" + amount + " `" + itemName + "` " + emote + "Hinweis 45" + BigDecimal.valueOf(CommandUtil.round2(price)).toPlainString() + "** " + ConstantsEmbed.CURRENCY_NAME + "Hinweis 46";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 47")
                .setColor(ConstantsEmbed.COLOR_YELLOW)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedSellMessageSuccess(int amount, String itemName, String emote, double price) {

        String description = amount + " `" + itemName + "` " + emote + "Hinweis 45" + price + "** " + ConstantsEmbed.CURRENCY_NAME + "Hinweis 48";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 47")
                .setColor(ConstantsEmbed.COLOR_CYAN)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedMessageCancel(String avatarUrl, String title) {

        String description = "Hinweis 49";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor(title, null, avatarUrl)
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedMessageCancel(String title) {

        String description = "Hinweis 49";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle(title)
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedSellMessageError() {

        String description = "Hinweis 50";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 47")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedItemUsageError(String description) {

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 51")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedProposeMessage(User user, User proposedUser, String proposeMessage) {

        String description = user.getName() + "Hinweis 52";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 53" + proposedUser.getName())
                .setColor(ConstantsEmbed.COLOR_YELLOW)
                .setThumbnail(ConstantsEmbed.PROPOSE_THUMBNAIL_URL)
                .addField("Hinweis 54", "\"*" + proposeMessage + "*\"", false)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .build();

    }

    public static MessageEmbed embedProposeError() {

        String description = "Hinweis 55";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 56")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .build();

    }

    public static MessageEmbed embedProposeSuccess(User user, User proposedUser, OffsetDateTime marriageDate) {

        String description = proposedUser.getAsMention() + "Hinweis 57" + user.getAsMention() + "Hinweis 58";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 59" + proposedUser.getName() + "Hinweis 57" + user.getName())
                .setColor(ConstantsEmbed.COLOR_CYAN)
                .setThumbnail(ConstantsEmbed.PROPOSE_THUMBNAIL_URL)
                .addField(" ", "**" + proposedUser.getName() + "**", true)
                .addField(" ", "value_60", true)
                .addField(" ", "**" + user.getName() + "**", true)
                .addField(" ", " ", false)
                .addField("value_61", "" + marriageDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm")) + "Hinweis 62", false)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .build();

    }

    public static MessageEmbed embedProposeFail(User proposedUser) {

        String description = "Hinweis 63";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 53" + proposedUser.getName())
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .build();

    }

    public static MessageEmbed embedDivorceMessage(User user, User divorce) {

        String description = "Hinweis 64" + divorce.getAsMention() + "Hinweis 65";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 66" + user.getName())
                .setColor(ConstantsEmbed.COLOR_YELLOW)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .build();

    }

    public static MessageEmbed embedDivorceSuccess(String name) {

        String description = "Hinweis 67";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 66" + name)
                .setColor(ConstantsEmbed.COLOR_CYAN)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .build();

    }

    public static MessageEmbed embedDivorceError() {

        String description = "Hinweis 68";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 69")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .build();

    }

    public static MessageEmbed embedProfileBorder(String mention) {

        String description = "Hinweis 70";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 71" + mention)
                .setColor(ConstantsEmbed.COLOR_INVISIBLE)
                .setTimestamp(OffsetDateTime.now())
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedProfileBorderState_0(String mention, String border) {

        String description = "Hinweis 72";

        eb = new EmbedBuilder();
        eb.addField("Hinweis 73", border, true);

        return eb.setDescription(description)
                .setTitle("Hinweis 71" + mention)
                .setColor(ConstantsEmbed.COLOR_INVISIBLE)
                .setTimestamp(OffsetDateTime.now())
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedProfileBorderSuccess(String mention) {

        String description = "Hinweis 74";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 71" + mention)
                .setColor(ConstantsEmbed.COLOR_INVISIBLE)
                .setTimestamp(OffsetDateTime.now())
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedColorChooser(String mention, int level) {

        String description = "Hinweis 75";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 76" + level + "Hinweis 77" + mention)
                .setColor(ConstantsEmbed.COLOR_INVISIBLE)
                .setTimestamp(OffsetDateTime.now())
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedColorChooserState_0(String mention, String emojiImageUrl, int level) {

        String description = "Hinweis 78";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 76" + level + "Hinweis 77" + mention)
                .setColor(ConstantsEmbed.COLOR_INVISIBLE)
                .setTimestamp(OffsetDateTime.now())
                .setThumbnail(emojiImageUrl)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedColorChooser3(String mention) {

        String description = "Hinweis 79";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 80" + mention)
                .setColor(ConstantsEmbed.COLOR_INVISIBLE)
                .setTimestamp(OffsetDateTime.now())
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedColorChooser3State_0(String mention, Color color) {

        String description = "Hinweis 81";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 80" + mention)
                .setColor(color)
                .setTimestamp(OffsetDateTime.now())
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedColorChooserSuccess(String mention, String emojiImageUrl, Color color, int level) {

        String description = "Hinweis 82";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 76" + level + "Hinweis 77" + mention)
                .setColor(color)
                .setTimestamp(OffsetDateTime.now())
                .setThumbnail(emojiImageUrl)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedLootboxItem(String mention, Item item) {

        String description = "Hinweis 83" + item.getClass().getAnnotation(ItemProperties.class).name() + "` " + item.getClass().getAnnotation(ItemProperties.class).emote() + "!";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle(mention + "Hinweis 84")
                .setColor(ConstantsEmbed.COLOR_INVISIBLE)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedAlreadyOwnClanError() {

        String description = "Hinweis 85";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 86")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedTooManyClans() {

        String description = "Hinweis 87";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 86")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedClanTagNotAvailable() {

        String description = "Hinweis 88";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 86")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedClanTagNotInFormat() {

        String description = "Hinweis 89";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 86")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedNoHexcode() {

        String description = "Hinweis 90";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 86")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedClanFounderName(User user, double userXp) {

        String description = "Hinweis 91";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 92" + user.getName(), null, user.getAvatarUrl())
                .addField("Clanname", "Hinweis 93", true)
                .addField("Mitgliederanzahl", "value_94", true)
                .addField("Tag", "Hinweis 93", true)
                .addField("Mitglieder", "Hinweis 95" + user.getAsTag() + "\n```", true)
                .addField("Ansehen", "value_96" + userXp + "\n```", true)
                .addField("Icon", "Hinweis 93", true)
                .setColor(ConstantsEmbed.COLOR_YELLOW)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedClanFounderMessage(String name, User user, double userXp) {

        String description = "Hinweis 97" + name + "Hinweis 98";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 92" + user.getName(), null, user.getAvatarUrl())
                .addField("Clanname", "value_99" + name + "\n```", true)
                .addField("Mitgliederanzahl", "value_94", true)
                .addField("Tag", "Hinweis 93", true)
                .addField("Mitglieder", "Hinweis 95" + user.getAsTag() + "\n```", true)
                .addField("Ansehen", "value_96" + userXp + "\n```", true)
                .addField("Icon", "Hinweis 93", true)
                .setColor(ConstantsEmbed.COLOR_YELLOW)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedClanFounderSuccess(String name, User user, double userXp) {

        String description = "Hinweis 100" + name + "Hinweis 101";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 92" + user.getName(), null, user.getAvatarUrl())
                .addField("Clanname", "value_99" + name + "\n```", true)
                .addField("Mitgliederanzahl", "value_94", true)
                .addField("Tag", "Hinweis 93", true)
                .addField("Mitglieder", "Hinweis 95" + user.getAsTag() + "\n```", true)
                .addField("Ansehen", "value_96" + userXp + "\n```", true)
                .addField("Icon", "Hinweis 93", true)
                .setColor(ConstantsEmbed.COLOR_CYAN)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedQuarterLicenseConfirm(Clan clan, User userD) {

        String description = "Hinweis 102" + clan.getName() + "Hinweis 103";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 104" + userD.getName(), null, userD.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_YELLOW)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedQuarterLicenseSuccess(Clan clan, User userD, String textChannel) {

        String description = "Hinweis 105" + clan.getName() + "Hinweis 106" + textChannel + ".";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 104" + userD.getName(), null, userD.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_CYAN)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedQuarterLicenseAlreadyUsed(Clan clan, User userD) {

        String description = "Hinweis 107" + clan.getName() + "Hinweis 108";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 104" + userD.getName(), null, userD.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedNotOwnClan(User userD) {

        String description = "Hinweis 109";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 110" + userD.getName(), null, userD.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedNoClantagSet(User userD) {

        String description = "Hinweis 111";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 110" + userD.getName(), null, userD.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedSetClantagSuccess(Clan clan, User userD) {

        String description = "Hinweis 112" + clan.getName() + "Hinweis 113" + clan.getTag() + "Hinweis 114";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 115" + userD.getName(), null, userD.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_CYAN)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedClanNotFoundError() {

        String description = "Hinweis 116";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 86")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedNotInClanError() {

        String description = "Hinweis 117";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 86")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedNoClanPermissionsError() {

        String description = "Hinweis 118";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 86")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedClanInvitedUserError() {

        String description = "Hinweis 119";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 86")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedClanUserlimitReachedError() {

        String description = "Hinweis 120";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setTitle("Hinweis 86")
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedClanInviteMessage(Clan clan, User userD) {

        String description = "Hinweis 121" + clan.getName() + "Hinweis 122";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 123" + userD.getName(), null, userD.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_YELLOW)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedClanInviteSuccess(Clan clan, User userD) {

        String description = "Hinweis 124" + clan.getName() + "Hinweis 125";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 123" + userD.getName(), null, userD.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_CYAN)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed embedClanInviteDecline(User userD) {

        String description = "Hinweis 126";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 123" + userD.getName(), null, userD.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }


    public static MessageEmbed embedSetClanRoleColorSuccess(Clan clan, User userD) {

        String description = "Hinweis 127" + clan.getName() + "Hinweis 128";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 115" + userD.getName(), null, userD.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_CYAN)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedQuarterExpansionConfirm(Clan clan, User userD) {

        String description = "Hinweis 102" + clan.getName() + "Hinweis 129";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 130" + userD.getName(), null, userD.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_YELLOW)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedQuarterExpansionSuccess(Clan clan, User userD) {

        String description = "Hinweis 105" + clan.getName() + "Hinweis 131";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 130" + userD.getName(), null, userD.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_CYAN)
                .setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedQuarterExpansionAlreadyUsed(Clan clan, User userD) {

        String description = "Hinweis 107" + clan.getName() + "Hinweis 132";

        eb = new EmbedBuilder();
        return eb.setDescription(description)
                .setAuthor("Hinweis 130" + userD.getName(), null, userD.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }

    public static MessageEmbed highlightRepost(Message message, boolean isGold) {

        String description = message.getContentDisplay() + "\n\n[**Nachrichtenlink**](" + message.getJumpUrl() + ")\n";

        eb = new EmbedBuilder();

        if(!message.getAttachments().isEmpty()) {
            eb.setImage(message.getAttachments().get(0).getUrl());
        } else {
            eb.setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL);
        }

        return eb.setDescription(description)
                .setTitle("Hinweis 133" + message.getAuthor().getName())
                .setThumbnail(message.getAuthor().getAvatarUrl())
                .setColor(isGold ? ConstantsEmbed.COLOR_YELLOW : ConstantsEmbed.COLOR_INVISIBLE)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }


}
