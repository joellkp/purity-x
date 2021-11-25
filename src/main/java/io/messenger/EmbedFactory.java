package io.messenger;

import constants.Constants;
import lang.Server;
import lang.User;
import lang.clans.Clan;
import lang.clans.ClanJobs;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.command.clan_commands.ClanInfoCommand;
import lang.executable.command.clan_commands.ClanJobCommand;
import lang.executable.command.info_commands.RateShowCommand;
import lang.executable.command.info_commands.UserInfoCommand;
import lang.executable.command.info_commands.XpShowCommand;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.clan_items.ClanFounder;
import lang.executable.item.items.clan_items.QuarterExpansion;
import lang.executable.item.items.clan_items.QuarterLicense;
import lang.executable.item.items.functional_items.*;
import lang.executable.item.items.self_items.ColorChooser1;
import lang.executable.item.items.self_items.ColorChooser2;
import lang.executable.item.items.self_items.ProfileBorder;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import util.UserUtil;

import javax.annotation.Nullable;
import java.awt.*;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EmbedFactory {

    public static final String WELCOME_MESSAGE_IMAGE = " ";
    public static final String FOOTER_MESSAGE = "Hinweis 16";
    public static final String BOT_ICON = "https://example.invalid/resource/8";
    public static final String LOAD_ICON = "https://example.invalid/resource/301";
    public static final String EMBED_FIXED_WIDTH_IMAGE_URL = "https://example.invalid/resource/9";
    public static final String EMBED_FIXED_WIDTH_IMAGE_LIGHT_BLUE = "https://example.invalid/resource/10";
    public static final String ERROR_IMAGE_URL = "https://example.invalid/resource/302";
    public static final String CANCEL_IMAGE_URL = "https://example.invalid/resource/303";
    public static final String PROPOSE_THUMBNAIL_URL = "https://example.invalid/resource/11";
    public static final String ERROR_EMOTES = "Hinweis 304";
    public static final String SUCCESS_EMOTES = "Hinweis 305";
    public static final String CANCELED_EMOTES = "Hinweis 306";
    public static final String OVERVIEW_EMOTES = "Hinweis 307";
    public static final String PROFILE_EMOTES = "Hinweis 308";
    public static final String INFO_EMOTES = "Hinweis 309";
    public static final String ARROW_EMOTE = "<a:icon_400149:400149>";
    public static final String HEART_EMOTE = "<:icon_400174:400174>";
    public static final Map<CooldownType, String> ACTIVE_EFFECTS = new HashMap<>();
    public static final Color COLOR_CYAN = new Color(0,255,159);
    public static final Color COLOR_YELLOW = new Color(252, 236, 12);
    public static final Color COLOR_VIOLET = new Color(189, 0, 255);
    public static final Color COLOR_PINK = new Color(254, 0, 127);
    public static final Color COLOR_LIGHT_BLUE = new Color(0, 184, 255);
    public static final Color COLOR_RED = new Color(219, 18, 79);
    public static final Color COLOR_INVISIBLE = new Color(47, 49, 54);
    public static final Map<Integer, Item> SHOP_ITEM_ORDER = new HashMap<>();
    static {
        ACTIVE_EFFECTS.put(CooldownType.IMAGE_PERMISSION, "\uD83D\uDCDC");
        ACTIVE_EFFECTS.put(CooldownType.XP_BOOST, "\uD83E\uDDEA");
        ACTIVE_EFFECTS.put(CooldownType.BAD_REP, "\uD83D\uDCA2");
        SHOP_ITEM_ORDER.put(1, new Junk());
        SHOP_ITEM_ORDER.put(2, new Metal());
        SHOP_ITEM_ORDER.put(3, new Jewelry());
        SHOP_ITEM_ORDER.put(4, new Pin());
        SHOP_ITEM_ORDER.put(5, new ImageLicense());
        SHOP_ITEM_ORDER.put(6, new XpBoost());
        SHOP_ITEM_ORDER.put(7, new ProfileBorder());
        SHOP_ITEM_ORDER.put(8, new Ring());
        SHOP_ITEM_ORDER.put(9, new Lootbox());
        SHOP_ITEM_ORDER.put(10, new PinBox());
        SHOP_ITEM_ORDER.put(11, new ImageLicenseBox());
        SHOP_ITEM_ORDER.put(12, new ColorChooser1());
        SHOP_ITEM_ORDER.put(13, new GoldenPin());
        SHOP_ITEM_ORDER.put(14, new ImagePermission());
        SHOP_ITEM_ORDER.put(15, new ColorChooser2());
        SHOP_ITEM_ORDER.put(16, new ClanFounder());
        SHOP_ITEM_ORDER.put(17, new QuarterLicense());
        SHOP_ITEM_ORDER.put(18, new QuarterExpansion());
    }

    public static MessageEmbed produceDefaultEmbed(Command command, @Nullable String title, String description, Color color, @Nullable String thumbnailUrl, @Nullable String imageUrl) {

        String author = command.getClass().getAnnotation(CommandProperties.class).embed() + " von %s".formatted(command.getEvent().getUser().getName());

        return new EmbedBuilder()
                .setAuthor(author, null, command.getEvent().getUser().getEffectiveAvatarUrl())
                .setThumbnail(thumbnailUrl)
                .addField(title == null ? "" : title, description, true)
                .setImage(imageUrl == null ? EMBED_FIXED_WIDTH_IMAGE_URL : imageUrl)
                .setColor(color)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON)
                .build();
    }

    public static MessageEmbed errorResponse(Command command, ErrorMessages error, @Nullable Object... objects) {
        String description = objects == null ? error.getMessage() : error.getMessage().formatted(objects);
        description = "%s %s".formatted(ARROW_EMOTE, description);

        return produceDefaultEmbed(command, ERROR_EMOTES, description, COLOR_PINK, ERROR_IMAGE_URL, null);
    }

    public static MessageEmbed askResponse(Command command, ResponseMessage message, @Nullable Object... objects) {
        String description = objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(ARROW_EMOTE, description);

        return produceDefaultEmbed(command, null, description, COLOR_YELLOW, null, null);
    }

    public static MessageEmbed successResponse(Command command, ResponseMessage message, @Nullable Object... objects) {
        String description = objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(ARROW_EMOTE, description);

        return produceDefaultEmbed(command, SUCCESS_EMOTES, description, COLOR_CYAN, null, null);
    }

    public static MessageEmbed canceledResponse(Command command, ResponseMessage message, @Nullable Object... objects) {
        String description = objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(ARROW_EMOTE, description);

        return produceDefaultEmbed(command, CANCELED_EMOTES, description, COLOR_RED, null, null);
    }

    public static MessageEmbed cancelResponse(Command command) {
        String description = "%s %s".formatted(ARROW_EMOTE, Messages.CANCEL.getMessage());

        return produceDefaultEmbed(command, CANCELED_EMOTES, description, COLOR_RED, CANCEL_IMAGE_URL, null);
    }

    public static MessageEmbed displayResponse(Command command, ResponseMessage message, @Nullable Object... objects) {
        String description = objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(ARROW_EMOTE, description);

        return produceDefaultEmbed(command, INFO_EMOTES, description, COLOR_LIGHT_BLUE, null, null);
    }

    public static MessageEmbed teamEmbed(Command command, ResponseMessage message, @Nullable Object... objects) {
        String description = objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(ARROW_EMOTE, description);
        String author = command.getClass().getAnnotation(CommandProperties.class).embed() + " von %s".formatted(command.getEvent().getUser().getName());

        return new EmbedBuilder()
                .setAuthor(author, null, command.getEvent().getUser().getEffectiveAvatarUrl())
                .addField("", description, true)
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(COLOR_INVISIBLE)
                .build();
    }

    public static MessageEmbed repostMessage(Message message, @Nullable String title, String title2, Color color, @Nullable String thumbnailUrl, boolean anon) {

        EmbedBuilder eb = new EmbedBuilder()
                .setTitle(title)
                .addField(title2, message.getContentDisplay(), true)
                .setThumbnail(thumbnailUrl)
                .setColor(color)
                .setTimestamp(OffsetDateTime.now());

        if(anon) {
            eb.setFooter(FOOTER_MESSAGE, LOAD_ICON);
        } else {
            eb.setFooter(message.getAuthor().getName(), message.getAuthor().getEffectiveAvatarUrl());
        }

        return eb.build();
    }

    public static MessageEmbed privateMessage(Command command, ResponseMessage message, @Nullable Object... objects) {
        String description = objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(ARROW_EMOTE, description);

        return new EmbedBuilder()
                .setTitle(command.getClass().getAnnotation(CommandProperties.class).embed())
                .addField("", description, true)
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(COLOR_RED)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON)
                .build();
    }

    public static MessageEmbed xpDisplay(XpShowCommand command, User user, net.dv8tion.jda.api.entities.User userD) {
        String author = command.getClass().getAnnotation(CommandProperties.class).embed() + " von %s auf %s".formatted(userD.getName(), command.getEvent().getGuild().getName());
        int level = user.getLevel();
        Server server = command.getServer();
        long roleIdA = server.getRoleLevelMap().get(String.valueOf(level / 5));
        String roleA = command.getEvent().getGuild().getRoleById(roleIdA).getAsMention();
        long roleIdB = 0;
        switch (level % 5) {
            case 0 -> roleIdB = server.getRoleLevelMap().get("V");
            case 1 -> roleIdB = server.getRoleLevelMap().get("I");
            case 2 -> roleIdB = server.getRoleLevelMap().get("II");
            case 3 -> roleIdB = server.getRoleLevelMap().get("III");
            case 4 -> roleIdB = server.getRoleLevelMap().get("IV");
        }
        String roleB = command.getEvent().getGuild().getRoleById(roleIdB).getAsMention();

        return new EmbedBuilder()
                .setAuthor(author, null, userD.getEffectiveAvatarUrl())
                .setTitle(OVERVIEW_EMOTES)
                .addField(ARROW_EMOTE + "Hinweis 310", "```fix\n%d```".formatted(level), true)
                .addField(ARROW_EMOTE + "Hinweis 311", roleA, true)
                .addField(ARROW_EMOTE + "Hinweis 312", roleB, true)
                .addField(ARROW_EMOTE + "Hinweis 313", "```fix\n%1$,.2f```".formatted(UserUtil.getTotalXpAmountBad(user)), true)
                .addField(ARROW_EMOTE + "Hinweis 314", "```fix\n%1$,.2fx```".formatted(user.getXpMultiplier()), true)
                .addField(ARROW_EMOTE + "Hinweis 315", "```fix\n%d```".formatted(user.getBadReputationLevel()), true)
                .addField(ARROW_EMOTE + "Hinweis 316", "```fix\n%1$,.2f / %2$,.2f```".formatted(user.getXpAmount(), Constants.XP_REQUIRED_LEVEL_UP.get(level+1)), false)
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(COLOR_YELLOW)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON)
                .build();
    }

    public static MessageEmbed userInfo(UserInfoCommand command, User user, net.dv8tion.jda.api.entities.User userD) {
        Member member = command.getEvent().getGuild().retrieveMemberById(user.getUserId()).complete();
        String author = command.getClass().getAnnotation(CommandProperties.class).embed() + " von %s auf %s".formatted(userD.getName(), command.getEvent().getGuild().getName());
        String birthday = user.getBirthday() == null ? "Nicht gesetzt" : UserUtil.getBirthdayString(user.getBirthday());
        String effects = "";
        MessageEmbed.Field partnerField;
        if(user.getMarriedUserId() != 0) {
            Member marriedUserD = command.getEvent().getGuild().retrieveMemberById(user.getMarriedUserId()).complete();
            partnerField = new MessageEmbed.Field(ARROW_EMOTE + "Hinweis 317", HEART_EMOTE.concat(" " + marriedUserD.getAsMention() + "\n\n`%s`".formatted(UserUtil.getEuropeanDate(user.getMarriageDate()))), true);
        } else {
            partnerField = new MessageEmbed.Field(ARROW_EMOTE + "Hinweis 317", "", true);
        }
        for(var entry : ACTIVE_EFFECTS.entrySet()) {
            if (user.getCooldowns().containsKey(entry.getKey())) {
                effects = effects.concat(entry.getValue() + " ");
            }
        }
        String owningClan = null;
        List<String> clans = new ArrayList<>();
        for(Clan clan : user.getClans()) {
            String cl = "%s %s".formatted(clan.getName(), clan.getTag());
            if(clan.getOwnerId() == user.getUserId()) {
                owningClan = "Hinweis 318".concat(cl);
            } else {
                clans.add(cl);
            }
        }
        String clanString = owningClan == null ? "" : owningClan;
        clanString = clanString.concat(clans.stream().collect(Collectors.joining(", ")));

        EmbedBuilder builder = new EmbedBuilder()
                .setAuthor(author, null, userD.getEffectiveAvatarUrl())
                .setTitle(PROFILE_EMOTES)
                .setThumbnail(userD.getAvatarUrl())
                .addField(ARROW_EMOTE + "Hinweis 310", "```%d```".formatted(user.getLevel()), true)
                .addField(ARROW_EMOTE + "%s".formatted(Constants.CURRENCY_WITH_EMOTE), "```%1$,.2f```".formatted(user.getBalance()), true)
                .addField(ARROW_EMOTE + "Hinweis 319", effects, true)
                .addField(ARROW_EMOTE + "Hinweis 320", "```Gesamt: %1$,d\nHeute: %2$,d```".formatted(user.getMessageCount(), user.getDailyMessageCount()), true)
                .addField(ARROW_EMOTE + "Hinweis 321", "```Gesamt: %1$,d\nHeute: %2$,d```".formatted(user.getVoiceMinutesCount(), user.getDailyVoiceMinutesCount()), true)
                .addField(partnerField)
                .addField(ARROW_EMOTE + "Hinweis 322", "`%1$s`".formatted(UserUtil.getEuropeanDateTime(member.getTimeJoined())), true)
                .addField(ARROW_EMOTE + "Hinweis 323", "`%1$s`".formatted(UserUtil.getEuropeanDateTime(member.getTimeCreated())), true)
                .addField(ARROW_EMOTE + "Hinweis 324", "`%s`".formatted(birthday), true)
                .addField(ARROW_EMOTE + "Hinweis 325", clanString, false)
                .setColor(COLOR_LIGHT_BLUE)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON);

        return builder.build();
    }

    public static MessageEmbed userInfo(ClanInfoCommand command, Clan clan) {
        return null;
    }

    public static MessageEmbed rateShow(RateShowCommand command, Server server) {
        String author = command.getClass().getAnnotation(CommandProperties.class).embed() + " auf %s".formatted(command.getEvent().getGuild().getName());

        return new EmbedBuilder()
                .setAuthor(author, null, command.getEvent().getUser().getEffectiveAvatarUrl())
                .setTitle(INFO_EMOTES)
                .addField("%1$s %2$s %3$s".formatted(ARROW_EMOTE, Junk.class.getAnnotation(ItemProperties.class).emote(), Junk.class.getAnnotation(ItemProperties.class).name()), "(`%1$d`)\n```%2$,.2f```".formatted(server.getTotalJunkAmount(), server.getRateManager().getJunkRate()), true)
                .addField("%1$s %2$s %3$s".formatted(ARROW_EMOTE, Metal.class.getAnnotation(ItemProperties.class).emote(), Metal.class.getAnnotation(ItemProperties.class).name()), "(`%1$d`)\n```%2$,.2f```".formatted(server.getTotalMetalAmount(), server.getRateManager().getMetalRate()), true)
                .addField("%1$s %2$s %3$s".formatted(ARROW_EMOTE, Jewelry.class.getAnnotation(ItemProperties.class).emote(), Jewelry.class.getAnnotation(ItemProperties.class).name()), "(`%1$d`)\n```%2$,.2f```".formatted(server.getTotalJewelryAmount(), server.getRateManager().getJewelryRate()), true)
                .setColor(COLOR_LIGHT_BLUE)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON)
                .build();
    }

    public static MessageEmbed clanJobEmbed(ClanJobCommand command, @Nullable ClanJobs selectedOption) {
        Clan clan = command.getClan();
        String author = command.getClass().getAnnotation(CommandProperties.class).embed() + " von %s vom Clan %s".formatted(command.getEvent().getUser().getName(), clan.getName());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, command.getEvent().getUser().getEffectiveAvatarUrl())
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(COLOR_YELLOW)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON);

        if(selectedOption != null) {
            eb.setTitle(OVERVIEW_EMOTES)
                .setThumbnail(command.getEvent().getJDA().getEmoteById(selectedOption.getEmoteId()).getImageUrl())
                .addField(ARROW_EMOTE + " " + selectedOption.getName(), selectedOption.getDescription(), true);

                if(selectedOption != ClanJobs.DEFAULT) {
                    if(selectedOption == clan.getCurrentClanJob()) {
                        eb.addField(ARROW_EMOTE + " Vorraussichtlich beendet:", "<t:%d:F>".formatted(clan.getCurrentClanJobEnd().getExpireTime().toEpochSecond()), false);
                    } else {
                        Duration duration = Duration.ofMinutes(selectedOption.getDuration());
                        eb.addField(ARROW_EMOTE + " Arbeitsdauer:", "%d Tage, %d Stunden, %d Minuten".formatted(duration.toDaysPart(), duration.toHoursPart(), duration.toMinutesPart()), false);
                    }

                    eb.addField(ARROW_EMOTE + " Belohnung pro Mitglied:", "%1$d %2$d %3$s %4$s %5$d %6$s %7$s %8$d %9$s %10$s".formatted(selectedOption.getMoneyAmount(),
                            selectedOption.getJunkAmount(), Junk.class.getAnnotation(ItemProperties.class).emote(), Junk.class.getAnnotation(ItemProperties.class).name(),
                            selectedOption.getMetalAmount(), Metal.class.getAnnotation(ItemProperties.class).emote(), Metal.class.getAnnotation(ItemProperties.class).name(),
                            selectedOption.getJewelryAmount(), Jewelry.class.getAnnotation(ItemProperties.class).emote(), Jewelry.class.getAnnotation(ItemProperties.class).name()), false);
                }

        } else {
            eb.addField(OVERVIEW_EMOTES, ARROW_EMOTE + " Aktuell wird kein Job von %s gearbeitet. Wähl unten einen aus, um Informationen über ihn zu erhalten.".formatted(clan.getName()), false);
        }

        return eb.build();

    }
}
