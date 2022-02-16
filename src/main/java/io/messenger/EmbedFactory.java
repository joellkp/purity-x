package io.messenger;

import constants.Constants;
import constants.ConstantsBorderRoles;
import constants.ConstantsColorRoles;
import constants.ConstantsEmbed;
import lang.Server;
import lang.User;
import lang.clans.Clan;
import lang.clans.ClanJobs;
import lang.clans.ClanRoles;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.command.clan_commands.ClanCommand;
import lang.executable.command.clan_commands.ClanJobCommand;
import lang.executable.command.info_commands.*;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.RateManager;
import lang.executable.item.items.clan_items.ClanFounder;
import lang.executable.item.items.clan_items.QuarterExpansion;
import lang.executable.item.items.clan_items.QuarterLicense;
import lang.executable.item.items.event_items.EventBadge;
import lang.executable.item.items.functional_items.*;
import lang.executable.item.items.self_items.ColorChooser1;
import lang.executable.item.items.self_items.ColorChooser2;
import lang.executable.item.items.self_items.ProfileBorder;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import util.EmbedUtil;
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

    public static final String FOOTER_MESSAGE = "Hinweis 16";
    public static final String LOAD_ICON = "https://example.invalid/resource/331";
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
    public static final String SHOP_EMOTES = "Hinweis 358";
    public static final String CLANINFO_EMOTES = "Hinweis 359";
    public static final String LOOTBOX_EMOTES = "Hinweis 360";
    public static final String SPECIAL_EVENT_EMOTES = "Hinweis 405";
    public static final String PROPOSE_EMOTES = "Hinweis 361";
    public static final String HIGHLIGHT_EMOTES = "Hinweis 362";
    public static final String EVENT_EMOTES = "Hinweis 363";
    public static final String MARRIAGE_EMOTES = "Hinweis 364";
    public static final String WELCOME_EMOTES = "Hinweis 365";
    public static final String DOT_EMOTE = "<a:icon_400274:400274>";
    public static final String BLUEDOT_EMOTE = "<a:icon_400275:400275>";
    public static final String GREENDOT_EMOTE = "<a:icon_400289:400289>";
    public static final String REDDOT_EMOTE = "<a:icon_400288:400288>";
    public static final String VIOLETDOT_EMOTE = "<a:icon_400291:400291>";
    public static final String ARROW_EMOTE = "<a:icon_400273:400273>";
    public static final String HEART_EMOTE = "<:icon_400306:400306>";
    public static final String BUY_EMOTE = "<:icon_400277:400277>";
    public static final String SELL_EMOTE = "<:icon_400278:400278>";
    public static final String CURRENCY_EMOTE = "<a:icon_400290:400290>";
    public static final Map<CooldownType, String> ACTIVE_EFFECTS = new HashMap<>();
    public static final Color COLOR_CYAN = new Color(0,255,159);
    public static final Color COLOR_YELLOW = new Color(252, 236, 12);
    public static final Color COLOR_VIOLET = new Color(189, 0, 255);
    public static final Color COLOR_PINK = new Color(254, 0, 127);
    public static final Color COLOR_LIGHT_BLUE = new Color(0, 184, 255);
    public static final Color COLOR_RED = new Color(219, 18, 79);
    public static final Color COLOR_GOLD = new Color(255, 232, 0);
    public static final Color COLOR_INVISIBLE = new Color(47, 49, 54);
    public static final Map<Integer, Item> SHOP_ITEM_ORDER = new HashMap<>();
    static {
        ACTIVE_EFFECTS.put(CooldownType.IMAGE_PERMISSION, ImagePermission.class.getAnnotation(ItemProperties.class).emote());
        ACTIVE_EFFECTS.put(CooldownType.XP_BOOST, XpBoost.class.getAnnotation(ItemProperties.class).emote());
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

        if(thumbnailUrl == null && command.getClass() == UseItemCommand.class) {
            UseItemCommand useItemCommand = (UseItemCommand) command;
            thumbnailUrl = useItemCommand.getItem().getClass().getAnnotation(ItemProperties.class).imageUrl();
        }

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

    public static MessageEmbed event(String author, @Nullable String title, @Nullable String miniIconUrl, EventMessages message, Object... objects) {
        String description = objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(ARROW_EMOTE, description);

        return new EmbedBuilder()
                .setAuthor(author, null, miniIconUrl)
                .addField(title == null ? EVENT_EMOTES : title, description, true)
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(COLOR_GOLD)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON)
                .build();
    }

    public static MessageEmbed displayResponse(Command command, net.dv8tion.jda.api.entities.User userD, ResponseMessage message, @Nullable Object... objects) {
        String author = command.getClass().getAnnotation(CommandProperties.class).embed() + " von %s".formatted(userD.getName());
        String description = objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(ARROW_EMOTE, description);

        return new EmbedBuilder()
                .setAuthor(author, null, userD.getEffectiveAvatarUrl())
                .addField(INFO_EMOTES, description, true)
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(COLOR_LIGHT_BLUE)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON)
                .build();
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

    public static MessageEmbed teamEmbed(String type, net.dv8tion.jda.api.entities.User user, ResponseMessage message, @Nullable Object... objects) {
        String description = objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(ARROW_EMOTE, description);
        String author = type + " von %s".formatted(user.getName());

        return new EmbedBuilder()
                .setAuthor(author, null, user.getEffectiveAvatarUrl())
                .addField("", description, true)
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(COLOR_INVISIBLE)
                .build();
    }



    public static MessageEmbed log(String author, @Nullable String imageUrl, ResponseMessage message, @Nullable Object... objects) {
        String description = objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(ARROW_EMOTE, description);

        return new EmbedBuilder()
                .setAuthor(author, null, imageUrl)
                .setDescription("\n" +  description)
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(COLOR_INVISIBLE)
                .build();
    }


    public static MessageEmbed repostMessage(Message message, String title, @Nullable String title2, Color color, @Nullable String thumbnailUrl, boolean anon, @Nullable String imageUrl) {

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(title)
                .setDescription(message.getContentRaw())
                .setImage(imageUrl == null ? EMBED_FIXED_WIDTH_IMAGE_URL : imageUrl)
                .setThumbnail(thumbnailUrl)
                .setColor(color);
        if(anon) {
            eb.setFooter(FOOTER_MESSAGE, LOAD_ICON);
        } else {
            eb.setFooter(message.getAuthor().getName(), message.getAuthor().getEffectiveAvatarUrl())
                    .setTimestamp(OffsetDateTime.now());
        }
        if(title2 != null) {
            eb.setTitle(title2);
        }

        return eb.build();
    }

    public static MessageEmbed highlight(Message message, boolean isGold) {
        String author = "Highlight von %s".formatted(message.getAuthor().getName());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, message.getAuthor().getEffectiveAvatarUrl())
                .setTitle(HIGHLIGHT_EMOTES)
                .setColor(isGold ? COLOR_GOLD : ConstantsEmbed.COLOR_INVISIBLE)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON);

        if(!message.getAttachments().isEmpty()) {
            eb.setImage(message.getAttachments().get(0).getUrl());
        } else {
            eb.setImage(ConstantsEmbed.EMBED_FIXED_WIDTH_IMAGE_URL);
        }
        if(message.getEmbeds().size() >= 1) {
            eb.setDescription(message.getEmbeds().get(0).getDescription());
            for(MessageEmbed.Field field : message.getEmbeds().get(0).getFields()) {
                eb.addField(field);
            }
        } else {
            String description;
            if(message.getContentRaw().equals("")) {
                description = "\n\n[**Nachrichtenlink**](" + message.getJumpUrl() + ")";
            } else {
                description = "\"%s\"".formatted(message.getContentRaw()) + "\n\n[**Nachrichtenlink**](" + message.getJumpUrl() + ")";
            }
            eb.setDescription(description);
        }
        if(message.getAuthor().getIdLong() != 400123L) {
            eb.setThumbnail(message.getAuthor().getEffectiveAvatarUrl());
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
                .addField(DOT_EMOTE + "Hinweis 310", "```fix\n%d```".formatted(level), true)
                .addField(DOT_EMOTE + "Hinweis 390", roleA, true)
                .addField(DOT_EMOTE + "Hinweis 312", roleB, true)
                .addField(DOT_EMOTE + "Hinweis 313", "```fix\n%1$,.2f```".formatted(UserUtil.getTotalXpAmountBad(user)), true)
                .addField(DOT_EMOTE + "Hinweis 314", "```fix\n%1$,.2fx```".formatted(user.getXpMultiplier()), true)
                .addField(DOT_EMOTE + "Hinweis 315", "```fix\n%d```".formatted(user.getBadReputationLevel()), true)
                .addField(DOT_EMOTE + "Hinweis 316", "```fix\n%1$,.2f / %2$,.2f```".formatted(user.getXpAmount(), Constants.XP_REQUIRED_LEVEL_UP.get(level+1)), false)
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
            partnerField = new MessageEmbed.Field(BLUEDOT_EMOTE + "Hinweis 398" + HEART_EMOTE, marriedUserD.getAsMention() + "\n\n`%s`".formatted(UserUtil.getEuropeanDate(user.getMarriageDate())), true);
        } else {
            partnerField = new MessageEmbed.Field(BLUEDOT_EMOTE + "Hinweis 317", "", true);
        }
        for(var entry : ACTIVE_EFFECTS.entrySet()) {
            if (user.getCooldowns().containsKey(entry.getKey())) {
                effects = effects.concat(entry.getValue() + " ");
            }
        }
        String owningClan = null;
        List<String> clans = new ArrayList<>();
        for(Clan clan : user.getClans()) {
            String cl = "%s %s".formatted(clan.getName(), clan.getTag() == null ? "" : " (`%s`)".formatted(clan.getTag()));
            if(clan.getOwnerId() == user.getUserId() && user.getClans().size() >= 2) {
                owningClan = "Hinweis 318".concat(cl + ", ");
            } else if(clan.getOwnerId() == user.getUserId()) {
                owningClan = "Hinweis 318".concat(cl);
            } else {
                clans.add(cl);
            }
        }
        String clanString = owningClan == null ? "" : owningClan;
        clanString = clanString.concat(clans.stream().collect(Collectors.joining(", ")));

        List<Item> badgeList = new ArrayList<>();
        for(Item item : user.getInventory()) {
           if(item.getClass().getSuperclass().getSimpleName() == EventBadge.class.getSimpleName()) {
               badgeList.add(item);
           }
        }

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, userD.getEffectiveAvatarUrl())
                .setTitle(PROFILE_EMOTES)
                .setThumbnail(userD.getAvatarUrl())
                .addField(BLUEDOT_EMOTE + "Hinweis 310", "```%d```".formatted(user.getLevel()), true)
                .addField(BLUEDOT_EMOTE + "%s".formatted(CURRENCY_EMOTE), "```%1$,.2f```".formatted(user.getBalance()), true)
                .addField(BLUEDOT_EMOTE + "Hinweis 319", effects, true)
                .addField(BLUEDOT_EMOTE + "Hinweis 320", "```Gesamt: %1$,d\nHeute: %2$,d```".formatted(user.getMessageCount(), user.getDailyMessageCount()), true)
                .addField(BLUEDOT_EMOTE + "Hinweis 321", "```Gesamt: %1$,d\nHeute: %2$,d```".formatted(user.getVoiceMinutesCount(), user.getDailyVoiceMinutesCount()), true)
                .addField(partnerField)
                .addField(BLUEDOT_EMOTE + "Hinweis 322", "`%1$s`".formatted(UserUtil.getEuropeanDateTime(member.getTimeJoined())), true)
                .addField(BLUEDOT_EMOTE + "Hinweis 323", "`%1$s`".formatted(UserUtil.getEuropeanDateTime(member.getTimeCreated())), true)
                .addField(BLUEDOT_EMOTE + "Hinweis 324", "`%s`".formatted(birthday), true)
                .addField(BLUEDOT_EMOTE + "Hinweis 406", "```%d```".formatted(user.getRedeemCount()), true)
                .addField(BLUEDOT_EMOTE + "Hinweis 325", clanString, true)
                .setColor(COLOR_LIGHT_BLUE)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON);

        if(!badgeList.isEmpty()) {
            eb.addField(BLUEDOT_EMOTE + "Hinweis 407", EmbedUtil.itemsToStringLineWithoutAmount(EmbedUtil.sortItemList(badgeList)), false);
        }

        return eb.build();
    }

    public static MessageEmbed clanInfo(ClanCommand command, Clan clan) {
        SlashCommandEvent event = command.getEvent();
        String author = "Clanübersicht von Clan %s".formatted(clan.getName());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, event.getUser().getEffectiveAvatarUrl())
                .setTitle(CLANINFO_EMOTES)
                .addField(DOT_EMOTE + "Hinweis 337", "%s %s".formatted(clan.getName(), clan.getTag() == null ? "" : "(`%s`)".formatted(clan.getTag())), true)
                .setTimestamp(OffsetDateTime.now())
                .setColor(clan.getRoleId() == 0 ? COLOR_YELLOW : command.getEvent().getGuild().getRoleById(clan.getRoleId()).getColor())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON);

        String roleString = "[Nicht gesetzt]";
        if(clan.getRoleId() != 0) {
            roleString = event.getGuild().getRoleById(clan.getRoleId()).getAsMention();
        }

        eb.addField(DOT_EMOTE + "Hinweis 338", roleString, true)
                .addField(DOT_EMOTE + "Hinweis 339", "`%d / %d`".formatted(clan.getClanMemberMap().size(), clan.getUserLimit()), true)
                .addField(DOT_EMOTE + "Hinweis 340", "%s".formatted(clan.getCurrentClanJob().getName()), true)
                .addField(DOT_EMOTE + "Hinweis 341", "`%1$,.2f`".formatted(clan.getClanXpAmount()), true)
                .addField(DOT_EMOTE + "Hinweis 323", "`%1$s`".formatted(UserUtil.getEuropeanDateTime(clan.getCreationDate())), true);

        if(clan.getTextMessageChannelId() != 0) {
            String channelString = event.getGuild().getTextChannelById(clan.getTextMessageChannelId()).getAsMention();
            eb.addField(DOT_EMOTE + "Hinweis 342", channelString, false);
        }

        String bossString = event.getGuild().retrieveMemberById(clan.getOwnerId()).complete().getAsMention();
        String modString = clan.getClanMemberMap().keySet().stream().filter(x -> clan.getClanMemberMap().get(x) == ClanRoles.MOD).map(x -> event.getGuild().retrieveMemberById(x).complete().getAsMention()).collect(Collectors.joining(", "));
        String suppString = clan.getClanMemberMap().keySet().stream().filter(x -> clan.getClanMemberMap().get(x) == ClanRoles.SUPP).map(x -> event.getGuild().retrieveMemberById(x).complete().getAsMention()).collect(Collectors.joining(", "));
        String userString = clan.getClanMemberMap().keySet().stream().filter(x -> clan.getClanMemberMap().get(x) == ClanRoles.USER).map(x -> event.getGuild().retrieveMemberById(x).complete().getAsMention()).collect(Collectors.joining(", "));
        String memberString = "%s %s %s %s".formatted(bossString, modString, suppString, userString);
        return eb.addField(DOT_EMOTE + "Hinweis 343", memberString, false).build();
    }

    public static MessageEmbed inventoryShow(InventoryShowCommand command, User user, net.dv8tion.jda.api.entities.User userD) {
        String author = command.getClass().getAnnotation(CommandProperties.class).embed() + " von %s".formatted(userD.getName());
        String description = "\n";

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, userD.getEffectiveAvatarUrl())
                .setTitle(INVENTORY_EMOTES)
                .setColor(COLOR_LIGHT_BLUE)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON);

        description = description.concat(EmbedUtil.itemsToStringFormatted(EmbedUtil.sortItemList(user.getInventory()), true));

        return eb.setDescription(description).build();
    }

    public static MessageEmbed cooldownsShow(CooldownsShowCommand command, User user, net.dv8tion.jda.api.entities.User userD) {
        String author = command.getClass().getAnnotation(CommandProperties.class).embed() + " von %s".formatted(userD.getName());
        String description = "%s".formatted(userD.getAsMention());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, userD.getEffectiveAvatarUrl())
                .addField(INFO_EMOTES, description, false)
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(COLOR_LIGHT_BLUE)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON);

        String cooldowns = "";
        OffsetDateTime now = OffsetDateTime.now();
        for(CooldownType type : List.of(CooldownType.CHECK_IN, CooldownType.CLAN_WORK, CooldownType.XP_BOOST, CooldownType.IMAGE_PERMISSION, CooldownType.BAD_REP, CooldownType.BUY_VALUABLES)) {
            if(user.getCooldowns().containsKey(type)) {
                if(user.getCooldown(type).expired()) {
                    cooldowns = cooldowns.concat("\n" + GREENDOT_EMOTE + "%s".formatted(type.getName()));
                } else {
                    cooldowns = cooldowns.concat("\n" + REDDOT_EMOTE + " `%s-Cooldown`: <t:%d:%s>".formatted(type.getName(), user.getCooldown(type).getExpireTime().toEpochSecond(), (user.getCooldown(type).getExpireTime().isAfter(now.plusDays(1).minusHours(now.getHour()).minusMinutes(now.getMinute())) ? "f" : "R")));
                }
            }
        }
        for(Clan clan : user.getClans()) {
            if(clan.getOwnerId() == user.getUserId() || clan.getClanMemberMap().get(user.getUserId()).equals(ClanRoles.MOD)) {
                if(clan.getClanJobSelectCooldown() == null ||  clan.getClanJobSelectCooldown().expired()) {
                    cooldowns = cooldowns.concat("\n" + GREENDOT_EMOTE + "%s %s".formatted(CooldownType.CLAN_JOB_SELECT.getName(), clan.getName()));
                } else {
                    cooldowns = cooldowns.concat("\n" + REDDOT_EMOTE + " `%s-Cooldown von Clan %s`: <t:%d:%s>".formatted(clan.getClanJobSelectCooldown().getCooldownType().getName(), clan.getName(), clan.getClanJobSelectCooldown().getExpireTime().toEpochSecond(), (clan.getClanJobSelectCooldown().getExpireTime().isAfter(now.plusDays(1).minusHours(now.getHour()).minusMinutes(now.getMinute())) ? "f" : "R")));
                }
            }
        }


        return eb.addField(ARROW_EMOTE + "Hinweis 366", cooldowns, false).build();
    }

    public static MessageEmbed shopEmbed(ShopCommand command, int page, int maxPage) {
        String author = command.getClass().getAnnotation(CommandProperties.class).embed() + " aufgerufen von %s".formatted(command.getEvent().getUser().getName());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, command.getEvent().getUser().getEffectiveAvatarUrl())
                .setTitle(SHOP_EMOTES)
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(COLOR_LIGHT_BLUE)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE + " • Seite %d/%d".formatted(page, maxPage), LOAD_ICON);

        RateManager rateManager = command.getServer().getRateManager();

        for(int i = 1; i < 7 && i + 6 * (page - 1) <= Constants.SHOP_ITEM_ORDER.size(); i++) {
            Item item = Constants.SHOP_ITEM_ORDER.get(i + 6 * (page - 1));
            String name = "%s `%s`".formatted(item.getClass().getAnnotation(ItemProperties.class).emote(), item.getClass().getAnnotation(ItemProperties.class).name());
            String label = BUY_EMOTE + "%1$,.2f" + SELL_EMOTE + "%2$,.2f";
            switch(item.getClass().getSimpleName()) {
                case "Junk" -> label = label.formatted(rateManager.getJunkRate() * 1.6, rateManager.getJunkRate());
                case "Metal" -> label = label.formatted(rateManager.getMetalRate() * 1.35, rateManager.getMetalRate());
                case "Jewelry" -> label = label.formatted(rateManager.getJewelryRate() * 1.20, rateManager.getJewelryRate());
                default -> label = label.formatted(item.getClass().getAnnotation(ItemProperties.class).shopPrice(), item.getClass().getAnnotation(ItemProperties.class).sellValue());
            }
            eb.addField(name, label, true);
        }

        return eb.build();
    }

    public static MessageEmbed rateShow(RateShowCommand command, Server server) {
        String author = command.getClass().getAnnotation(CommandProperties.class).embed() + " auf %s".formatted(command.getEvent().getGuild().getName());

        return new EmbedBuilder()
                .setAuthor(author, null, command.getEvent().getUser().getEffectiveAvatarUrl())
                .setTitle(INFO_EMOTES)
                .addField("%1$s %2$s:".formatted(Junk.class.getAnnotation(ItemProperties.class).emote(), Junk.class.getAnnotation(ItemProperties.class).name()), "(`%1$d`)\n```%2$,.2f```".formatted(server.getTotalJunkAmount(), server.getRateManager().getJunkRate()), true)
                .addField("%1$s %2$s:".formatted(Metal.class.getAnnotation(ItemProperties.class).emote(), Metal.class.getAnnotation(ItemProperties.class).name()), "(`%1$d`)\n```%2$,.2f```".formatted(server.getTotalMetalAmount(), server.getRateManager().getMetalRate()), true)
                .addField("%1$s %2$s:".formatted(Jewelry.class.getAnnotation(ItemProperties.class).emote(), Jewelry.class.getAnnotation(ItemProperties.class).name()), "(`%1$d`)\n```%2$,.2f```".formatted(server.getTotalJewelryAmount(), server.getRateManager().getJewelryRate()), true)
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
                .setThumbnail(command.getEvent().getJDA().getEmoteById(clan.getCurrentClanJob() == selectedOption ? 400202L : selectedOption.getEmoteId()).getImageUrl())
                .addField(DOT_EMOTE + " " + selectedOption.getName(), selectedOption.getDescription(), true);

                if(selectedOption != ClanJobs.DEFAULT) {
                    if(selectedOption == clan.getCurrentClanJob()) {
                        eb.addField(DOT_EMOTE + " Vorraussichtlich beendet:", "<t:%d:F>".formatted(clan.getCurrentClanJobEnd().getExpireTime().toEpochSecond()), false);
                    } else {
                        Duration duration = Duration.ofMinutes(selectedOption.getDuration());
                        eb.addField(DOT_EMOTE + " Arbeitsdauer:", "%d Tage, %d Stunden, %d Minuten".formatted(duration.toDaysPart(), duration.toHoursPart(), duration.toMinutesPart()), false);
                    }

                    eb.addField(DOT_EMOTE + " Belohnung pro Mitglied:", "`%1$d` %2$s Credits, `%3$d` %4$s %5$s, `%6$d` %7$s %8$s, `%9$d` %10$s %11$s".formatted(selectedOption.getMoneyAmount(),
                            CURRENCY_EMOTE,
                            selectedOption.getJunkAmount(), Junk.class.getAnnotation(ItemProperties.class).emote(), Junk.class.getAnnotation(ItemProperties.class).name(),
                            selectedOption.getMetalAmount(), Metal.class.getAnnotation(ItemProperties.class).emote(), Metal.class.getAnnotation(ItemProperties.class).name(),
                            selectedOption.getJewelryAmount(), Jewelry.class.getAnnotation(ItemProperties.class).emote(), Jewelry.class.getAnnotation(ItemProperties.class).name()), false);
                }

        } else {
            eb.addField(OVERVIEW_EMOTES, ARROW_EMOTE + " Aktuell wird kein Job von %s gearbeitet. Wähl unten einen aus, um Informationen über ihn zu erhalten.".formatted(clan.getName()), false);
        }

        return eb.build();

    }

    public static MessageEmbed colorChooseEmbed(ConstantsColorRoles colorRole, Item item) {
        String author = item.getCommand().getClass().getAnnotation(CommandProperties.class).embed() + " von %s".formatted(item.getCommand().getEvent().getUser().getName());
        String roleMention = item.getEvent().getGuild().getRoleById(item.getServer().getRoleColorMap().get(colorRole.toString())).getAsMention();

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, item.getCommand().getEvent().getUser().getEffectiveAvatarUrl())
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setThumbnail(item.getEvent().getJDA().getEmoteById(colorRole.getEmoteId()).getImageUrl())
                .setColor(colorRole.getColor())
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON);

        eb.addField("", ARROW_EMOTE + " Namen in ausgewählter Farbe färben?", false)
                .addField(ARROW_EMOTE + " Ausgewählte Farbe:", "%s %s".formatted(colorRole.getEmote(), roleMention), false);

        return eb.build();
    }

    public static MessageEmbed profileBorderEmbed(ConstantsBorderRoles borderRole, Item item) {
        String author = item.getCommand().getClass().getAnnotation(CommandProperties.class).embed() + " von %s".formatted(item.getCommand().getEvent().getUser().getName());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, item.getCommand().getEvent().getUser().getEffectiveAvatarUrl())
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(COLOR_YELLOW)
                .setTimestamp(OffsetDateTime.now())
                .setThumbnail(item.getClass().getAnnotation(ItemProperties.class).imageUrl())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON);

        Map<String, Long> roleBorderMap = item.getServer().getRoleBorderMap();
        Guild guild = item.getEvent().getGuild();

        eb.addField("", DOT_EMOTE + " Ausgewählten Profilrahmen nehmen?", false)
                .addField(DOT_EMOTE + " Obere Rolle:", guild.getRoleById(roleBorderMap.get(borderRole.toString() + "1")).getName(), false)
                .addField(DOT_EMOTE + " Mittlere Rolle:", guild.getRoleById(roleBorderMap.get(borderRole.toString() + "2")).getName(), false)
                .addField(DOT_EMOTE + " Untere Rolle:", guild.getRoleById(roleBorderMap.get(borderRole.toString() + "4")).getName(), false);

        return eb.build();
    }

    public static MessageEmbed violetEmbed(Command command, @Nullable String title, ResponseMessage message, String thumbnailUrl, @Nullable Object... objects) {
        String description = objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(ARROW_EMOTE, description);

        return produceDefaultEmbed(command, title, description, COLOR_VIOLET, thumbnailUrl, null);
    }

    public static MessageEmbed propose(Ring ring, boolean after) {
        String author = "Heiratsantrag von %s an %s".formatted(ring.getEvent().getUser().getName(), ring.getProposedUserD().getName());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, ring.getCommand().getEvent().getUser().getEffectiveAvatarUrl())
                .setTitle(PROPOSE_EMOTES)
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(COLOR_VIOLET)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON);

        String description = "%s macht dir einen Heiratsantrag! Nimmst du ihn an?".formatted(ring.getEvent().getUser().getAsMention());

        if(after) {
            description = "Der Heiratsantrag wurde abgelehnt...";
        } else {
            eb.addField(ARROW_EMOTE + " Antragsnachricht:", "\"*%s*\"".formatted(ring.getProposeMessage()), false)
                    .setThumbnail(ring.getClass().getAnnotation(ItemProperties.class).imageUrl());
        }

        return eb.setDescription(description).build();
    }

    public static MessageEmbed marriage(Ring ring, OffsetDateTime marriageDate) {
        String author = "Hochzeit von %s und %s".formatted(ring.getProposedUserD().getName(), ring.getEvent().getUser().getName());
        String description = "Herzlichen Glückwunsch %s und %s!\nIhr beide habt euch hier zusammen gefunden und geheiratet. Euch erwarten in Zukunft nun einige Vorteile wie z.B ein Bonus bei `/checkin` für den Partner!".formatted(ring.getProposedUserD().getAsMention(), ring.getEvent().getUser().getAsMention());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, ring.getCommand().getEvent().getUser().getEffectiveAvatarUrl())
                .setTitle(MARRIAGE_EMOTES)
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setDescription(description)
                .addField(DOT_EMOTE + " Antragssteller:", ring.getCommand().getEvent().getUser().getAsMention(), true)
                .addField(DOT_EMOTE + " Hochzeitsdatum:", "<t:%d:F>".formatted(marriageDate.toEpochSecond()), true)
                .addField(DOT_EMOTE + " Ehepartner:", ring.getProposedUserD().getAsMention(), true)
                .addField(ARROW_EMOTE + " Antragsnachricht:", "\"*%s*\"".formatted(ring.getProposeMessage()), false)
                .setColor(COLOR_GOLD)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON);

        return eb.build();
    }

    public static MessageEmbed welcome(GuildMemberJoinEvent event, Server server, boolean isReturn) {
        String author = "Serverbeitritt von %s".formatted(event.getUser().getName());
        String description = "%s %s %d %s %d %d %s %s %s %s %s"
                .formatted(event.getGuild().getName(), event.getUser().getAsMention(), event.getGuild().getMembers().size(), VIOLETDOT_EMOTE, server.getRulesChannelId(), server.getInfoChannelId(), VIOLETDOT_EMOTE, "<#400281>", VIOLETDOT_EMOTE, VIOLETDOT_EMOTE, Lootbox.class.getAnnotation(ItemProperties.class).emote());
        if(isReturn) {
            description = "%s %d %d"
                    .formatted(event.getUser().getAsMention(), server.getRulesChannelId(), server.getInfoChannelId());
        }

        return new EmbedBuilder()
                .setAuthor(author, null, event.getUser().getEffectiveAvatarUrl())
                .setThumbnail(event.getUser().getEffectiveAvatarUrl())
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setTitle(WELCOME_EMOTES)
                .setColor(COLOR_VIOLET)
                .setDescription(description)
                .setTimestamp(OffsetDateTime.now())
                .setFooter(FOOTER_MESSAGE, LOAD_ICON)
                .build();
    }




}
