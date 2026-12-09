package io.messenger;

import constants.BotConfig;
import constants.Constants;
import java.awt.Color;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import lang.Clan;
import lang.Server;
import lang.User;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.command.clan_commands.ClanCommand;
import lang.executable.command.clan_commands.ClanJobCommand;
import lang.executable.command.info_commands.BalanceShowCommand;
import lang.executable.command.info_commands.CooldownsShowCommand;
import lang.executable.command.info_commands.InventoryShowCommand;
import lang.executable.command.info_commands.LeaderboardCommand;
import lang.executable.command.info_commands.RateShowCommand;
import lang.executable.command.info_commands.ShopCommand;
import lang.executable.command.info_commands.UserInfoCommand;
import lang.executable.command.info_commands.XpShowCommand;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.event_items.EventBadge;
import lang.executable.item.items.functional_items.Ring;
import lang.executable.item.items.self_items.ColorChooser3;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import lang.time.Cooldown;
import lang.time.Giveaway;
import lang.time.Poll;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import util.EmbedUtil;
import util.UserUtil;

public class EmbedFactory {

    public static MessageEmbed produceDefaultEmbed(
            Command command,
            @Nullable String title,
            String description,
            Color color,
            @Nullable String thumbnailUrl,
            @Nullable String imageUrl) {

        String author =
                command.getClass().getAnnotation(CommandProperties.class).embed()
                        + " von %s".formatted(command.getEvent().getUser().getName());

        if (thumbnailUrl == null && command.getClass() == UseItemCommand.class) {
            UseItemCommand useItemCommand = (UseItemCommand) command;
            thumbnailUrl = Item.imageUrl(useItemCommand.getItem().getClass());
        }

        return new EmbedBuilder()
                .setAuthor(author, null, command.getEvent().getUser().getEffectiveAvatarUrl())
                .setThumbnail(thumbnailUrl)
                .addField(title == null ? "" : title, description, true)
                .setImage(imageUrl == null ? Constants.EMBED_FIXED_WIDTH_IMAGE_URL : imageUrl)
                .setColor(color)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON)
                .build();
    }

    public static MessageEmbed errorResponse(Command command, Messages.Errors error, @Nullable Object... objects) {
        String description =
                objects == null ? error.getMessage() : error.getMessage().formatted(objects);
        description = "%s %s".formatted(Constants.ARROW_EMOTE, description);

        return produceDefaultEmbed(
                command, Constants.ERROR_EMOTES, description, Constants.COLOR_PINK, Constants.ERROR_IMAGE_URL, null);
    }

    public static MessageEmbed askResponse(Command command, ResponseMessage message, @Nullable Object... objects) {
        String description =
                objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(Constants.ARROW_EMOTE, description);

        return produceDefaultEmbed(command, Constants.CONFIRM_EMOTES, description, Constants.COLOR_YELLOW, null, null);
    }

    public static MessageEmbed successResponse(Command command, ResponseMessage message, @Nullable Object... objects) {
        String description =
                objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(Constants.ARROW_EMOTE, description);

        return produceDefaultEmbed(command, Constants.SUCCESS_EMOTES, description, Constants.COLOR_CYAN, null, null);
    }

    public static MessageEmbed canceledResponse(Command command, ResponseMessage message, @Nullable Object... objects) {
        String description =
                objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(Constants.ARROW_EMOTE, description);

        return produceDefaultEmbed(command, Constants.CANCELED_EMOTES, description, Constants.COLOR_RED, null, null);
    }

    public static MessageEmbed cancelResponse(Command command) {
        String description = "%s %s".formatted(Constants.ARROW_EMOTE, Messages.CANCEL.getMessage());

        return produceDefaultEmbed(
                command, Constants.CANCELED_EMOTES, description, Constants.COLOR_RED, Constants.CANCEL_IMAGE_URL, null);
    }

    public static MessageEmbed event(
            String author,
            @Nullable String title,
            @Nullable String miniIconUrl,
            Messages.Events message,
            Object... objects) {
        String description =
                objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(Constants.ARROW_EMOTE, description);

        return new EmbedBuilder()
                .setAuthor(author, null, miniIconUrl)
                .addField(title == null ? Constants.EVENT_EMOTES : title, description, true)
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(Constants.COLOR_GOLD)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON)
                .build();
    }

    public static MessageEmbed balanceEmbed(BalanceShowCommand command) {
        String author =
                command.getClass().getAnnotation(CommandProperties.class).embed()
                        + " von %s".formatted(command.getMentionedUserD().getName());
        String description = Messages.BALANCE_SHOW
                .getMessage()
                .formatted(
                        Constants.CURRENCY_EMOTE,
                        command.getMentionedUserD().getAsMention(),
                        command.getMentionedUser().getBalance());

        return new EmbedBuilder()
                .setAuthor(author, null, command.getMentionedUserD().getEffectiveAvatarUrl())
                .setTitle(Constants.BALANCE_EMOTES)
                .setDescription(description)
                .setThumbnail(BotConfig.text("image.balanceEmbed.thumbnail", null))
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(Constants.COLOR_LIGHT_BLUE)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON)
                .build();
    }

    public static MessageEmbed teamEmbed(Command command, ResponseMessage message, @Nullable Object... objects) {
        String description =
                objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(Constants.ARROW_EMOTE, description);
        String author =
                command.getClass().getAnnotation(CommandProperties.class).embed()
                        + " von %s".formatted(command.getEvent().getUser().getName());

        return new EmbedBuilder()
                .setAuthor(author, null, command.getEvent().getUser().getEffectiveAvatarUrl())
                .setDescription(description)
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(Constants.COLOR_INVISIBLE)
                .build();
    }

    public static MessageEmbed teamEmbed(String title, ResponseMessage message, @Nullable Object... objects) {
        String description =
                objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(Constants.ARROW_EMOTE, description);

        return new EmbedBuilder()
                .setAuthor(title)
                .setDescription(description)
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(Constants.COLOR_INVISIBLE)
                .build();
    }

    public static MessageEmbed teamEmbed(
            String type, net.dv8tion.jda.api.entities.User user, ResponseMessage message, @Nullable Object... objects) {
        String description =
                objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(Constants.ARROW_EMOTE, description);
        String author = type + " von %s".formatted(user.getName());

        return new EmbedBuilder()
                .setAuthor(author, null, user.getEffectiveAvatarUrl())
                .setDescription(description)
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(Constants.COLOR_INVISIBLE)
                .build();
    }

    public static MessageEmbed log(
            String author, @Nullable String imageUrl, ResponseMessage message, @Nullable Object... objects) {
        String description =
                objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(Constants.ARROW_EMOTE, description);

        return new EmbedBuilder()
                .setAuthor(author, null, imageUrl)
                .setDescription("\n" + description)
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(Constants.COLOR_INVISIBLE)
                .build();
    }

    public static MessageEmbed repostMessage(
            Message message,
            String title,
            @Nullable String title2,
            Color color,
            @Nullable String thumbnailUrl,
            boolean anon,
            @Nullable String imageUrl) {

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(title)
                .setDescription(message.getContentRaw())
                .setImage(imageUrl == null ? Constants.EMBED_FIXED_WIDTH_IMAGE_URL : imageUrl)
                .setThumbnail(thumbnailUrl)
                .setColor(color);

        if (!anon) {
            eb.setFooter(message.getAuthor().getName(), message.getAuthor().getEffectiveAvatarUrl());
        }
        if (title2 != null) {
            eb.setTitle(title2);
        }

        return eb.build();
    }

    public static MessageEmbed highlight(Message message, boolean isGold) {
        String author = "Highlight von %s".formatted(message.getAuthor().getName());
        String description = "";

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, message.getAuthor().getEffectiveAvatarUrl())
                .setTitle(Constants.HIGHLIGHT_EMOTES)
                .setColor(isGold ? Constants.COLOR_GOLD : Constants.COLOR_INVISIBLE)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON);

        if (message.getEmbeds().size() >= 1) {
            description = description.concat(message.getEmbeds().stream()
                    .map(MessageEmbed::getDescription)
                    .collect(Collectors.joining("\n\n")));
            for (MessageEmbed.Field field : message.getEmbeds().get(0).getFields()) {
                eb.addField(field);
            }
        }
        if (message.getContentRaw().equals("")) {
            description = description.concat("\n\n[**Nachrichtenlink**](" + message.getJumpUrl() + ")");
        } else {
            description = description.concat("\"%s\"".formatted(message.getContentRaw()) + "\n\n[**Nachrichtenlink**]("
                    + message.getJumpUrl() + ")");
        }
        if (!message.getAuthor().isBot()) {
            eb.setThumbnail(message.getAuthor().getEffectiveAvatarUrl());
        }
        if (!message.getAttachments().isEmpty()) {
            if (message.getAttachments().size() == 1
                    && message.getAttachments().get(0).isImage()) {
                eb.setImage(message.getAttachments().get(0).getUrl());
            } else {
                for (Message.Attachment attachment : message.getAttachments()) {
                    if (attachment.isImage()) {
                        description = description.concat("\n[**Bildlink**](%s)".formatted(attachment.getUrl()));
                    } else if (attachment.isVideo()) {
                        description = description.concat("\n[**Videolink**](%s)".formatted(attachment.getUrl()));
                    } else {
                        description = description.concat("\n[**Medialink**](%s)".formatted(attachment.getUrl()));
                    }
                }
            }
        } else {
            eb.setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL);
        }
        eb.setDescription(description);

        return eb.build();
    }

    public static MessageEmbed privateMessage(Command command, ResponseMessage message, @Nullable Object... objects) {
        String description =
                objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(Constants.ARROW_EMOTE, description);

        return new EmbedBuilder()
                .setTitle(command.getClass()
                        .getAnnotation(CommandProperties.class)
                        .embed())
                .addField("", description, true)
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(Constants.COLOR_RED)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON)
                .build();
    }

    public static MessageEmbed xpDisplay(XpShowCommand command, User user, net.dv8tion.jda.api.entities.User userD) {
        String author =
                command.getClass().getAnnotation(CommandProperties.class).embed()
                        + " von %s auf %s"
                                .formatted(
                                        userD.getName(),
                                        command.getEvent().getGuild().getName());
        int level = user.getLevel();
        Server server = command.getServer();
        String roleA = "", roleB = "";
        try {
            long roleIdA = server.getRoleMap().get(Server.IdKeys.ROLE_LEVEL_MAP).get(String.valueOf(level / 5));
            roleA = command.getEvent().getGuild().getRoleById(roleIdA).getAsMention();
            long roleIdB = 0;
            switch (level % 5) {
                case 0 -> roleIdB =
                        server.getRoleMap().get(Server.IdKeys.ROLE_LEVEL_MAP).get("V");
                case 1 -> roleIdB =
                        server.getRoleMap().get(Server.IdKeys.ROLE_LEVEL_MAP).get("IV");
                case 2 -> roleIdB =
                        server.getRoleMap().get(Server.IdKeys.ROLE_LEVEL_MAP).get("III");
                case 3 -> roleIdB =
                        server.getRoleMap().get(Server.IdKeys.ROLE_LEVEL_MAP).get("II");
                case 4 -> roleIdB =
                        server.getRoleMap().get(Server.IdKeys.ROLE_LEVEL_MAP).get("I");
            }
            roleB = command.getEvent().getGuild().getRoleById(roleIdB).getAsMention();
        } catch (Exception ignored) {
        }

        return new EmbedBuilder()
                .setAuthor(author, null, userD.getEffectiveAvatarUrl())
                .setTitle(Constants.OVERVIEW_EMOTES)
                .addField(
                        Constants.DOT_EMOTE + " %s | STUFE:".formatted(Constants.YELLOW_LEVEL_EMOTE),
                        "```fix\n%d```".formatted(level),
                        true)
                .addField(Constants.DOT_EMOTE + " %s | PRESTIGE:".formatted(Constants.PRESTIGE_EMOTE), roleA, true)
                .addField(Constants.DOT_EMOTE + " %s | RANG:".formatted(Constants.RANK_EMOTE), roleB, true)
                .addField(
                        Constants.DOT_EMOTE + " %s | CLAN-XP:".formatted(Constants.YELLOW_XP_EMOTE),
                        "```fix\n%1$,.2f```".formatted(UserUtil.getTotalXpAmountBad(user)),
                        true)
                .addField(
                        Constants.DOT_EMOTE + " %s | MULTIPLIER:".formatted(Constants.MULTIPLIER_EMOTE),
                        "```fix\n%1$,.2fx```".formatted(user.getXpMultiplier()),
                        true)
                .addField(
                        Constants.DOT_EMOTE + " %s | BAD REP:".formatted(Constants.BADREP_EMOTE),
                        "```fix\n%d```".formatted(user.getBadReputationLevel()),
                        true)
                .addField(
                        Constants.DOT_EMOTE + " %s | FORTSCHRITT:".formatted(Constants.PROGRESS_EMOTE),
                        "```fix\n%1$,.2f / %2$,.2f```"
                                .formatted(user.getXpAmount(), Constants.XP_REQUIRED_LEVEL_UP.get(level + 1)),
                        false)
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(Constants.COLOR_YELLOW)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON)
                .build();
    }

    public static MessageEmbed userInfo(UserInfoCommand command, User user, net.dv8tion.jda.api.entities.User userD) {
        Member member = command.getEvent()
                .getGuild()
                .retrieveMemberById(user.getUserId())
                .complete();
        String author =
                command.getClass().getAnnotation(CommandProperties.class).embed()
                        + " von %s auf %s"
                                .formatted(
                                        userD.getName(),
                                        command.getEvent().getGuild().getName());
        String birthday = user.getBirthday() == null ? "Nicht gesetzt" : UserUtil.getBirthdayString(user.getBirthday());
        String effects = "⠀⠀";
        MessageEmbed.Field partnerField;
        if (user.getMarriedUserId() != 0) {
            try {
                Member marriedUserD = command.getEvent()
                        .getGuild()
                        .retrieveMemberById(user.getMarriedUserId())
                        .complete();
                partnerField = new MessageEmbed.Field(
                        Constants.BLUEDOT_EMOTE + "%s | PARTNER: ".formatted(Constants.HEART_EMOTE),
                        marriedUserD.getAsMention()
                                + "\n\n`%s`".formatted(UserUtil.getEuropeanDate(user.getMarriageDate())),
                        true);
            } catch (Exception e) {
                user.setMarriedUserId(0);
                partnerField = new MessageEmbed.Field(
                        Constants.BLUEDOT_EMOTE + "%s | PARTNER: ".formatted(Constants.UNMARRIED_EMOTE),
                        "⠀⠀`...`",
                        true);
            }
        } else {
            partnerField = new MessageEmbed.Field(
                    Constants.BLUEDOT_EMOTE + "%s | PARTNER: ".formatted(Constants.UNMARRIED_EMOTE), "⠀⠀`...`", true);
        }
        for (var entry : Constants.ACTIVE_EFFECTS.entrySet()) {
            if (user.getCooldowns().containsKey(entry.getKey())) {
                effects = effects.concat(entry.getValue() + " ");
            }
        }
        String owningClan = null;
        List<String> clans = new ArrayList<>();
        for (Clan clan : user.getClans()) {
            String cl = "***%s***%s"
                    .formatted(clan.getName(), clan.getTag() == null ? "" : " (`%s`)".formatted(clan.getTag()));
            if (clan.getOwnerId() == user.getUserId() && user.getClans().size() >= 2) {
                owningClan = "%s ".formatted(Constants.CROWN_EMOTE).concat(cl + ", ");
            } else if (clan.getOwnerId() == user.getUserId()) {
                owningClan = "%s ".formatted(Constants.CROWN_EMOTE).concat(cl);
            } else {
                clans.add(cl);
            }
        }
        String clanString = owningClan == null ? "" : owningClan;
        clanString = clanString.concat(clans.stream().collect(Collectors.joining(", ")));

        List<Item> badgeList = new ArrayList<>();
        for (Item item : user.getInventory()) {
            if (item.getClass().getSuperclass().getSimpleName() == EventBadge.class.getSimpleName()) {
                badgeList.add(item);
            }
        }

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, userD.getEffectiveAvatarUrl())
                .setTitle(Constants.PROFILE_EMOTES)
                .setThumbnail(userD.getAvatarUrl())
                .addField(
                        Constants.BLUEDOT_EMOTE + " %s | STUFE:".formatted(Constants.LEVEL_EMOTE),
                        "```%d```".formatted(user.getLevel()),
                        true)
                .addField(
                        Constants.BLUEDOT_EMOTE + " %s | CURRENCY:".formatted(Constants.CURRENCY_EMOTE),
                        "```%1$,.2f```".formatted(user.getBalance()),
                        true)
                .addField(Constants.BLUEDOT_EMOTE + " %s | EFFEKTE:".formatted(Constants.EFFECTS_EMOTE), effects, true)
                .addField(
                        Constants.BLUEDOT_EMOTE + " %s | MSGs:".formatted(Constants.MESSAGES_EMOTE),
                        "```Gesamt: %1$,d\nHeute: %2$,d```"
                                .formatted(user.getMessageCount(), user.getDailyMessageCount()),
                        true)
                .addField(
                        Constants.BLUEDOT_EMOTE + " %s | VC-MIN:".formatted(Constants.VOICE_EMOTE),
                        "```Gesamt: %1$,d\nHeute: %2$,d```"
                                .formatted(user.getVoiceMinutesCount(), user.getDailyVoiceMinutesCount()),
                        true)
                .addField(partnerField)
                .addField(
                        Constants.BLUEDOT_EMOTE + " %s | BEITRITT:".formatted(Constants.DATE_EMOTE),
                        "`%1$s`".formatted(UserUtil.getEuropeanDateTime(member.getTimeJoined())),
                        true)
                .addField(
                        Constants.BLUEDOT_EMOTE + " %s | ERSTELLT:".formatted(Constants.DATE_EMOTE),
                        "`%1$s`".formatted(UserUtil.getEuropeanDateTime(member.getTimeCreated())),
                        true)
                .addField(
                        Constants.BLUEDOT_EMOTE + " %s | B-DAY:".formatted(Constants.CAKE_EMOTE),
                        "`%s`".formatted(birthday),
                        true)
                .addField(
                        Constants.BLUEDOT_EMOTE + " %s | WERBE-ZAHL:".formatted(Constants.REDEEM_EMOTE),
                        "```%d```".formatted(user.getRedeemCount()),
                        true)
                .addField(Constants.BLUEDOT_EMOTE + " %s | CLAN:".formatted(Constants.CLAN_EMOTE), clanString, true)
                .setColor(Constants.COLOR_LIGHT_BLUE)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON);

        if (!badgeList.isEmpty()) {
            eb.addField(
                    Constants.BLUEDOT_EMOTE + " %s | BADGES:".formatted(Constants.BADGES_EMOTE),
                    EmbedUtil.itemsToStringLineWithoutAmount(EmbedUtil.sortItemList(badgeList)),
                    false);
        }

        return eb.build();
    }

    public static MessageEmbed clanInfo(ClanCommand command, Clan clan) {
        SlashCommandInteractionEvent event = command.getEvent();
        String author = "Clanübersicht von Clan %s".formatted(clan.getName());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, event.getUser().getEffectiveAvatarUrl())
                .setTitle(Constants.CLANINFO_EMOTES)
                .addField(
                        Constants.DOT_EMOTE + " %s | NAME:".formatted(Constants.CLANNAME_EMOTE),
                        "***%s*** %s"
                                .formatted(
                                        clan.getName(), clan.getTag() == null ? "" : "(`%s`)".formatted(clan.getTag())),
                        true)
                .setColor(
                        clan.getRoleId() == 0
                                ? Constants.COLOR_YELLOW
                                : command.getEvent()
                                        .getGuild()
                                        .getRoleById(clan.getRoleId())
                                        .getColor())
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON);

        String roleString = "`Nicht gesetzt`";
        if (clan.getRoleId() != 0) {
            Role role = event.getGuild().getRoleById(clan.getRoleId());
            roleString = "%s".formatted(role.getAsMention());
            if (role.getIcon() != null) {
                eb.setThumbnail(role.getIcon().getIconUrl());
            }
        }

        eb.addField(Constants.DOT_EMOTE + " %s | TAG:".formatted(Constants.CLANTAG_EMOTE), roleString, true)
                .addField(
                        Constants.DOT_EMOTE + " %s | PLÄTZE:".formatted(Constants.MEMBERCOUNT_EMOTE),
                        "`%d / %d`".formatted(clan.getClanMemberMap().size(), clan.getUserLimit()),
                        true)
                .addField(
                        Constants.DOT_EMOTE + " %s | JOB:".formatted(Constants.CLANJOB_EMOTE),
                        "`%s`".formatted(clan.getCurrentClanJob().getName()),
                        true)
                .addField(
                        Constants.DOT_EMOTE + " %s | ANSEHEN:".formatted(Constants.YELLOW_XP_EMOTE),
                        "`%1$,.2f`".formatted(clan.getClanXpAmount()),
                        true)
                .addField(
                        Constants.DOT_EMOTE + " %s | ERSTELLT:".formatted(Constants.YELLOW_DATE_EMOTE),
                        "`%1$s`".formatted(UserUtil.getEuropeanDateTime(clan.getCreationDate())),
                        true);

        if (clan.getTextMessageChannelId() != 0) {
            String channelString = "<#%d>".formatted(clan.getTextMessageChannelId());
            eb.addField(
                    Constants.DOT_EMOTE + " %s | CHANNEL:".formatted(Constants.CLANCHANNEL_EMOTE),
                    channelString,
                    false);
        }

        String bossString = "<@%d>".formatted(clan.getOwnerId());
        String modString = clan.getClanMemberMap().keySet().stream()
                .filter(x -> clan.getClanMemberMap().get(x) == Clan.ClanRoles.MOD)
                .map("<@%d>"::formatted)
                .collect(Collectors.joining(", "));
        String suppString = clan.getClanMemberMap().keySet().stream()
                .filter(x -> clan.getClanMemberMap().get(x) == Clan.ClanRoles.SUPP)
                .map("<@%d>"::formatted)
                .collect(Collectors.joining(", "));
        String userString = clan.getClanMemberMap().keySet().stream()
                .filter(x -> clan.getClanMemberMap().get(x) == Clan.ClanRoles.USER)
                .map("<@%d>"::formatted)
                .collect(Collectors.joining(", "));
        String memberString = "`BOSS`: %s %s\n`FÜHRUNGSRIEGE`: %s\n`VETERAN`: %s\n`MITGLIED`: %s"
                .formatted(bossString, Constants.CROWN_EMOTE, modString, suppString, userString);
        return eb.addField(
                        Constants.DOT_EMOTE + " %s | MITGLIEDER:".formatted(Constants.YELLOW_MEMBER_EMOTE),
                        memberString,
                        false)
                .build();
    }

    public static MessageEmbed inventoryShow(
            InventoryShowCommand command, User user, net.dv8tion.jda.api.entities.User userD) {
        String author =
                command.getClass().getAnnotation(CommandProperties.class).embed()
                        + " von %s".formatted(userD.getName());
        String description = "\n";

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, userD.getEffectiveAvatarUrl())
                .setTitle(Constants.INVENTORY_EMOTES)
                .setColor(Constants.COLOR_LIGHT_BLUE)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON);

        if (!user.getInventory().isEmpty()) {
            description = description.concat(
                    EmbedUtil.itemsToStringFormatted(EmbedUtil.sortItemList(user.getInventory()), true));
        } else {
            description = " ";
        }

        return eb.setDescription(description).build();
    }

    public static MessageEmbed cooldownsShow(
            CooldownsShowCommand command, User user, net.dv8tion.jda.api.entities.User userD) {
        String author =
                command.getClass().getAnnotation(CommandProperties.class).embed()
                        + " von %s".formatted(userD.getName());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, userD.getEffectiveAvatarUrl())
                .setTitle(Constants.INFO_EMOTES)
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(Constants.COLOR_LIGHT_BLUE)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON);

        String cooldowns = "";
        OffsetDateTime now = OffsetDateTime.now();
        for (Cooldown.Type type : List.of(
                Cooldown.Type.CHECK_IN,
                Cooldown.Type.CLAN_WORK,
                Cooldown.Type.XP_BOOST,
                Cooldown.Type.STEROIDS,
                Cooldown.Type.IMAGE_PERMISSION,
                Cooldown.Type.BAD_REP,
                Cooldown.Type.BUY_VALUABLES)) {
            if (user.getCooldowns().containsKey(type)) {
                if (user.getCooldown(type).isExpired()) {
                    cooldowns = cooldowns.concat(
                            "\n" + Constants.BLUEDOT_EMOTE + " `%s-Cooldown`: **Verfügbar**".formatted(type.getName()));
                } else {
                    cooldowns = cooldowns.concat("\n" + Constants.REDDOT_EMOTE
                            + " `%s-Cooldown`: <t:%d:%s>"
                                    .formatted(
                                            type.getName(),
                                            user.getCooldown(type)
                                                    .getExpireTime()
                                                    .toEpochSecond(),
                                            (user.getCooldown(type)
                                                            .getExpireTime()
                                                            .isAfter(now.plusDays(1)
                                                                    .minusHours(now.getHour())
                                                                    .minusMinutes(now.getMinute()))
                                                    ? "f"
                                                    : "R")));
                }
            }
        }
        for (Clan clan : user.getClans()) {
            if (clan.getOwnerId() == user.getUserId()
                    || clan.getClanMemberMap().get(user.getUserId()).equals(Clan.ClanRoles.MOD)) {
                if (clan.getClanJobSelectCooldown() == null
                        || clan.getClanJobSelectCooldown().isExpired()) {
                    cooldowns = cooldowns.concat("\n" + Constants.BLUEDOT_EMOTE
                            + " `%s-Cooldown von Clan %s`: **Verfügbar**"
                                    .formatted(Cooldown.Type.CLAN_JOB_SELECT.getName(), clan.getName()));
                } else {
                    cooldowns = cooldowns.concat("\n" + Constants.REDDOT_EMOTE
                            + " `%s-Cooldown von Clan %s`: <t:%d:%s>"
                                    .formatted(
                                            clan.getClanJobSelectCooldown()
                                                    .getCooldownType()
                                                    .getName(),
                                            clan.getName(),
                                            clan.getClanJobSelectCooldown()
                                                    .getExpireTime()
                                                    .toEpochSecond(),
                                            (clan.getClanJobSelectCooldown()
                                                            .getExpireTime()
                                                            .isAfter(now.plusDays(1)
                                                                    .minusHours(now.getHour())
                                                                    .minusMinutes(now.getMinute()))
                                                    ? "f"
                                                    : "R")));
                }
            }
        }

        return eb.addField("", cooldowns, false).build();
    }

    public static MessageEmbed shopEmbed(ShopCommand command, int page, int maxPage) {
        String author =
                command.getClass().getAnnotation(CommandProperties.class).embed()
                        + " aufgerufen von %s"
                                .formatted(command.getEvent().getUser().getName());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, command.getEvent().getUser().getEffectiveAvatarUrl())
                .setTitle(Constants.SHOP_EMOTES)
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(Constants.COLOR_LIGHT_BLUE)
                .setFooter(Constants.FOOTER_MESSAGE + " • Seite %d/%d".formatted(page, maxPage), Constants.LOAD_ICON);

        Server.RateManager rateManager = command.getServer().getRateManager();

        for (int i = 1; i < 7 && i + 6 * (page - 1) <= Constants.SHOP_ITEM_ORDER.size(); i++) {
            Item item = Constants.SHOP_ITEM_ORDER.get(i + 6 * (page - 1));
            String name = "%s `%s`"
                    .formatted(
                            Item.emoji(item.getClass()),
                            item.getClass().getAnnotation(ItemProperties.class).name());
            String label =
                    Constants.BUY_EMOTE + " Preis:\n```%1$,.2f```\n" + Constants.SELL_EMOTE + " Ankauf:\n```%2$,.2f```";
            switch (item.getClass().getSimpleName()) {
                case "Junk" -> label = label.formatted(rateManager.getJunkRate() * 1.6, rateManager.getJunkRate());
                case "Metal" -> label = label.formatted(rateManager.getMetalRate() * 1.35, rateManager.getMetalRate());
                case "Jewelry" -> label =
                        label.formatted(rateManager.getJewelryRate() * 1.20, rateManager.getJewelryRate());
                default -> label = label.formatted(
                        item.getClass().getAnnotation(ItemProperties.class).shopPrice(),
                        item.getClass().getAnnotation(ItemProperties.class).sellValue());
            }
            eb.addField(name, label, true);
        }

        return eb.build();
    }

    public static MessageEmbed rateShow(RateShowCommand command) {
        Server server = command.getServer();
        String author =
                command.getClass().getAnnotation(CommandProperties.class).embed()
                        + " auf %s".formatted(command.getEvent().getGuild().getName());

        return new EmbedBuilder()
                .setAuthor(author, null, command.getEvent().getUser().getEffectiveAvatarUrl())
                .setTitle(Constants.RATES_EMOTES)
                .addField(
                        "%1$s %2$s:"
                                .formatted(
                                        Item.emoji(Junk.class),
                                        Junk.class
                                                .getAnnotation(ItemProperties.class)
                                                .name()),
                        "(`%1$d`)\n```%2$,.2f```"
                                .formatted(
                                        server.getRateManager().getTotalJunkAmount(),
                                        server.getRateManager().getJunkRate()),
                        true)
                .addField(
                        "%1$s %2$s:"
                                .formatted(
                                        Item.emoji(Metal.class),
                                        Metal.class
                                                .getAnnotation(ItemProperties.class)
                                                .name()),
                        "(`%1$d`)\n```%2$,.2f```"
                                .formatted(
                                        server.getRateManager().getTotalMetalAmount(),
                                        server.getRateManager().getMetalRate()),
                        true)
                .addField(
                        "%1$s %2$s:"
                                .formatted(
                                        Item.emoji(Jewelry.class),
                                        Jewelry.class
                                                .getAnnotation(ItemProperties.class)
                                                .name()),
                        "(`%1$d`)\n```%2$,.2f```"
                                .formatted(
                                        server.getRateManager().getTotalJewelryAmount(),
                                        server.getRateManager().getJewelryRate()),
                        true)
                .setColor(Constants.COLOR_LIGHT_BLUE)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON)
                .build();
    }

    public static MessageEmbed clanJobEmbed(ClanJobCommand command, @Nullable Clan.ClanJobs selectedOption) {
        Clan clan = command.getClan();
        String author =
                command.getClass().getAnnotation(CommandProperties.class).embed()
                        + " von %s vom Clan %s"
                                .formatted(command.getEvent().getUser().getName(), clan.getName());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, command.getEvent().getUser().getEffectiveAvatarUrl())
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(selectedOption == null ? Constants.COLOR_YELLOW : selectedOption.getColor())
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON);

        if (selectedOption != null) {
            eb.setTitle(Constants.OVERVIEW_EMOTES)
                    .addField(
                            Constants.DOT_EMOTE + " " + selectedOption.getName(),
                            selectedOption.getDescription(),
                            true);

            if (selectedOption != Clan.ClanJobs.DEFAULT) {
                if (selectedOption == clan.getCurrentClanJob()) {
                    eb.addField(
                            Constants.DOT_EMOTE + " Vorraussichtlich beendet:",
                            "<t:%d:F>"
                                    .formatted(clan.getCurrentClanJobEnd()
                                            .getExpireTime()
                                            .toEpochSecond()),
                            false);
                } else {
                    Duration duration = Duration.ofMinutes(selectedOption.getDuration());
                    eb.addField(
                            Constants.DOT_EMOTE + " Arbeitsdauer:",
                            "%d Tage, %d Stunden, %d Minuten"
                                    .formatted(duration.toDaysPart(), duration.toHoursPart(), duration.toMinutesPart()),
                            false);
                }

                eb.addField(
                        Constants.DOT_EMOTE + " Belohnung pro Mitglied:",
                        "`%1$d` %2$s Credits, `%3$d` %4$s %5$s, `%6$d` %7$s %8$s, `%9$d` %10$s %11$s"
                                .formatted(
                                        selectedOption.getMoneyAmount(),
                                        Constants.CURRENCY_EMOTE,
                                        selectedOption.getJunkAmount(),
                                        Item.emoji(Junk.class),
                                        Junk.class
                                                .getAnnotation(ItemProperties.class)
                                                .name(),
                                        selectedOption.getMetalAmount(),
                                        Item.emoji(Metal.class),
                                        Metal.class
                                                .getAnnotation(ItemProperties.class)
                                                .name(),
                                        selectedOption.getJewelryAmount(),
                                        Item.emoji(Jewelry.class),
                                        Jewelry.class
                                                .getAnnotation(ItemProperties.class)
                                                .name()),
                        false);
            }

        } else {
            eb.addField(
                    Constants.OVERVIEW_EMOTES,
                    Constants.ARROW_EMOTE
                            + " Aktuell wird kein Job von %s gearbeitet. Wähl unten einen aus, um Informationen über ihn zu erhalten."
                                    .formatted(clan.getName()),
                    false);
        }

        return eb.build();
    }

    public static MessageEmbed colorChooseEmbed(Constants.ColorRoles colorRole, Item item) {
        String author = item.getCommand()
                        .getClass()
                        .getAnnotation(CommandProperties.class)
                        .embed()
                + " von %s".formatted(item.getCommand().getEvent().getUser().getName());
        String roleMention = item.getEvent()
                .getGuild()
                .getRoleById(item.getServer()
                        .getRoleMap()
                        .get(Server.IdKeys.ROLE_COLOR_MAP)
                        .get(colorRole.toString()))
                .getAsMention();

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, item.getCommand().getEvent().getUser().getEffectiveAvatarUrl())
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(colorRole.getColor())
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON);

        eb.addField("", Constants.ARROW_EMOTE + " Namen in ausgewählter Farbe färben?", false)
                .addField(
                        Constants.ARROW_EMOTE + " Ausgewählte Farbe:",
                        "%s %s".formatted(colorRole.getEmote(), roleMention),
                        false);

        return eb.build();
    }

    public static MessageEmbed colorChoose3Question(UseItemCommand command, ColorChooser3 cc3) {

        String author = "Farbwähler 3 Verwendung von %s"
                .formatted(command.getEvent().getUser().getName());

        String description;

        if (cc3.getRole() == null) {
            description = " Möchtest du die in der Vorschau dargestellte Rolle erstellen?";
        } else {
            description = " Möchtest du deine Rolle " + cc3.getRole().getAsMention()
                    + " in die in der Vorschau dargestellten Rolle bearbeiten?";
        }

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, cc3.getCommand().getEvent().getUser().getEffectiveAvatarUrl())
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .addField(Constants.CONFIRM_EMOTES, Constants.ARROW_EMOTE + description, true)
                .setThumbnail(Item.imageUrl(cc3.getClass()))
                .setColor(Constants.COLOR_YELLOW)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON);

        if (!cc3.getInputErrorList().isEmpty()) {
            eb.addField(
                    "\nGefundene Fehler während der Eingabe:",
                    cc3.getInputErrorList().stream()
                            .map(Messages.Errors::getMessage)
                            .collect(Collectors.joining("")),
                    false);
        }

        return eb.build();
    }

    public static MessageEmbed colorChoose3Preview(ColorChooser3 cc3) {

        final String inputAccepted = Constants.YES_EMOTE_NAME;
        final String inputDenied = Constants.NO_EMOTE_NAME;
        final String inputEmpty = " ⠀**[** ◼️ **]**";
        String author = "Farbwähler 3 Rollen Vorschau";

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, cc3.getCommand().getEvent().getUser().getEffectiveAvatarUrl())
                .setTitle(Constants.PREVIEW_EMOTES)
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(cc3.getColor() == null ? Color.BLACK : cc3.getColor())
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON);

        String[] preview = new String[3];

        if (cc3.getRole() == null) {
            preview[0] = cc3.getName() == null
                    ? cc3.getNameOption() != null && cc3.getNameOption().equals("invalid")
                            ? inputDenied + "\n ⠀`default`"
                            : inputAccepted + "\n ⠀`default`"
                    : inputAccepted + "\n ⠀`%s`".formatted(cc3.getName());
            preview[1] = cc3.getColor() == null
                    ? cc3.getHexOption() != null && cc3.getHexOption().equals("invalid")
                            ? inputDenied + "\n ⠀`#000001`"
                            : inputAccepted + "\n ⠀`#000001`"
                    : inputAccepted + "\n ⠀`%s`".formatted(cc3.getHexOption());
            preview[2] = cc3.getIcon() == null
                    ? cc3.getEmoteOption() != null && cc3.getEmoteOption().equals("invalid")
                            ? inputDenied + "\n  ⠀`x`"
                            : cc3.getEmoteOption() == null
                                    ? inputEmpty + "\n ⠀ ⠀`x`"
                                    : inputAccepted + "\n ⠀ ⠀%s".formatted(cc3.getEmoteOption())
                    : inputAccepted
                            + "\n ⠀ %s"
                                    .formatted(EmbedUtil.tempEmoteEmbed(
                                                    cc3.getEmoji().asCustom(), "preview")
                                            .getFormatted());
        } else {
            preview[0] = cc3.getName() == null
                    ? cc3.getNameOption() != null && cc3.getNameOption().equals("invalid")
                            ? inputDenied + "\n ⠀`%s`".formatted(cc3.getRole().getName())
                            : inputEmpty + "\n ⠀`%s`".formatted(cc3.getRole().getName())
                    : inputAccepted + "\n ⠀`%s`".formatted(cc3.getName());
            preview[1] = cc3.getColor() == null
                    ? cc3.getHexOption() != null && cc3.getHexOption().equals("invalid")
                            ? inputDenied
                                    + String.format(
                                            "\n ⠀`#%06x`",
                                            0xFFFFFF & cc3.getRole().getColor().getRGB())
                            : inputEmpty
                                    + String.format(
                                            "\n ⠀`#%06x`",
                                            0xFFFFFF & cc3.getRole().getColor().getRGB())
                    : inputAccepted + "\n ⠀`%s`".formatted(cc3.getHexOption());
            preview[2] = cc3.getIcon() == null
                    ? cc3.getEmoteOption() != null && cc3.getEmoteOption().equals("invalid")
                            ? inputDenied
                                    + (cc3.getRole().getIcon() == null
                                            ? "\n ⠀ ⠀`x`"
                                            : "\n ⠀%s"
                                                    .formatted(cc3.getRole()
                                                            .getIcon()
                                                            .getEmoji()))
                            : cc3.getEmoteOption() == null
                                    ? inputEmpty
                                            + (cc3.getRole().getIcon() == null
                                                    ? "\n ⠀ ⠀`x`"
                                                    : "\n ⠀%s"
                                                            .formatted(cc3.getRole()
                                                                    .getIcon()
                                                                    .getEmoji()))
                                    : inputAccepted + "\n  ⠀⠀%s".formatted(cc3.getEmoteOption())
                    : inputAccepted
                            + "\n ⠀ %s"
                                    .formatted(EmbedUtil.tempEmoteEmbed(
                                                    cc3.getEmoji().asCustom(), "preview")
                                            .getFormatted());
        }

        eb.addField("Rollenname", preview[0], true)
                .addField("Farbcode", preview[1], true)
                .addField("Zeichen", preview[2], true);

        return eb.build();
    }

    public static MessageEmbed profileBorderEmbed(Constants.BorderRoles borderRole, Item item) {
        String author = item.getCommand()
                        .getClass()
                        .getAnnotation(CommandProperties.class)
                        .embed()
                + " von %s".formatted(item.getCommand().getEvent().getUser().getName());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, item.getCommand().getEvent().getUser().getEffectiveAvatarUrl())
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(Constants.COLOR_YELLOW)
                .setThumbnail(Item.imageUrl(item.getClass()))
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON);

        Map<String, Long> roleBorderMap = item.getServer().getRoleMap().get(Server.IdKeys.ROLE_BORDER_MAP);
        Guild guild = item.getEvent().getGuild();

        eb.addField("", Constants.DOT_EMOTE + " Ausgewählten Profilrahmen nehmen?", false)
                .addField(
                        Constants.DOT_EMOTE + " Obere Rolle:",
                        guild.getRoleById(roleBorderMap.get(borderRole.toString() + "1"))
                                .getName(),
                        false)
                .addField(
                        Constants.DOT_EMOTE + " Mittlere Rolle:",
                        guild.getRoleById(roleBorderMap.get(borderRole.toString() + "2"))
                                .getName(),
                        false)
                .addField(
                        Constants.DOT_EMOTE + " Untere Rolle:",
                        guild.getRoleById(roleBorderMap.get(borderRole.toString() + "4"))
                                .getName(),
                        false);

        return eb.build();
    }

    public static MessageEmbed violetEmbed(
            Command command,
            @Nullable String title,
            ResponseMessage message,
            String thumbnailUrl,
            @Nullable Object... objects) {
        String description =
                objects == null ? message.getMessage() : message.getMessage().formatted(objects);
        description = "%s %s".formatted(Constants.ARROW_EMOTE, description);

        return produceDefaultEmbed(command, title, description, Constants.COLOR_VIOLET, thumbnailUrl, null);
    }

    public static MessageEmbed propose(Ring ring, boolean after) {
        String author = "Heiratsantrag von %s an %s"
                .formatted(
                        ring.getEvent().getUser().getName(),
                        ring.getProposedUserD().getName());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, ring.getCommand().getEvent().getUser().getEffectiveAvatarUrl())
                .setTitle(Constants.PROPOSE_EMOTES)
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(Constants.COLOR_VIOLET)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON);

        String description = "%s macht dir einen Heiratsantrag! Nimmst du ihn an?"
                .formatted(ring.getEvent().getUser().getAsMention());

        if (after) {
            description = "Der Heiratsantrag wurde abgelehnt...";
        } else {
            eb.addField(
                            Constants.ARROW_EMOTE + " Antragsnachricht:",
                            "\"*%s*\"".formatted(ring.getProposeMessage()),
                            false)
                    .setThumbnail(Item.imageUrl(ring.getClass()));
        }

        return eb.setDescription(description).build();
    }

    public static MessageEmbed marriage(Ring ring, OffsetDateTime marriageDate) {
        String author = "Hochzeit von %s und %s"
                .formatted(
                        ring.getProposedUserD().getName(),
                        ring.getEvent().getUser().getName());
        String description =
                "Herzlichen Glückwunsch %s und %s!\nIhr beide habt euch hier zusammen gefunden und geheiratet. Euch erwarten in Zukunft nun einige Vorteile wie z.B ein Bonus bei `/checkin` für den Partner!"
                        .formatted(
                                ring.getProposedUserD().getAsMention(),
                                ring.getEvent().getUser().getAsMention());

        EmbedBuilder eb = new EmbedBuilder()
                .setAuthor(author, null, ring.getCommand().getEvent().getUser().getEffectiveAvatarUrl())
                .setTitle(Constants.MARRIAGE_EMOTES)
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setDescription(description)
                .addField(
                        Constants.DOT_EMOTE + " Antragssteller:",
                        ring.getCommand().getEvent().getUser().getAsMention(),
                        true)
                .addField(
                        Constants.DOT_EMOTE + " Hochzeitsdatum:",
                        "<t:%d:F>".formatted(marriageDate.toEpochSecond()),
                        true)
                .addField(
                        Constants.DOT_EMOTE + " Ehepartner:",
                        ring.getProposedUserD().getAsMention(),
                        true)
                .addField(
                        Constants.ARROW_EMOTE + " Antragsnachricht:",
                        "\"*%s*\"".formatted(ring.getProposeMessage()),
                        false)
                .setColor(Constants.COLOR_GOLD)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON);

        return eb.build();
    }

    public static MessageEmbed welcome(GuildMemberJoinEvent event, Server server, boolean isReturn) {
        String author = "Serverbeitritt von %s".formatted(event.getUser().getName());
        String template = isReturn
                ? BotConfig.text("welcome.returning", "Willkommen zurück, %s auf %s!")
                : BotConfig.text("welcome.first", "Willkommen, %s auf %s!");
        String description = template.formatted(
                event.getUser().getAsMention(), event.getGuild().getName());

        return new EmbedBuilder()
                .setAuthor(author, null, event.getUser().getEffectiveAvatarUrl())
                .setThumbnail(event.getUser().getEffectiveAvatarUrl())
                .setImage(BotConfig.text("image.welcome.image", null))
                .setTitle(Constants.WELCOME_EMOTES)
                .setColor(Constants.COLOR_VIOLET)
                .setDescription(description)
                .build();
    }

    public static MessageEmbed giveawayEmbed(Giveaway giveaway) {

        int entryAmount = giveaway.getParticipants().isEmpty()
                ? 0
                : (int) giveaway.getParticipants().values().stream()
                        .mapToDouble(Double::doubleValue)
                        .sum();

        EmbedBuilder eb = new EmbedBuilder()
                .setDescription(Constants.ARROW_EMOTE + " " + giveaway.getDescription() + " " + Constants.ARROW2_EMOTE)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON);

        if (!giveaway.isActive()) {
            String winners =
                    giveaway.getWinnerIds().stream().map("<@%d>"::formatted).collect(Collectors.joining(", "));
            eb.setTitle(Constants.GIVEAWAY_EMOTES_G)
                    .setColor(Constants.COLOR_CYAN)
                    .setThumbnail(BotConfig.text("image.giveawayEmbed.thumbnail", null))
                    .addField(Constants.GREENDOT_EMOTE + " Entries:", "`%d`".formatted(entryAmount), true)
                    .addField(
                            Constants.GREENDOT_EMOTE + " Mindeststufe:",
                            "`%d`".formatted(giveaway.getRequiredLevel()),
                            true)
                    .addField(Constants.GREENDOT_EMOTE + " Gewinner:", "%s".formatted(winners), false)
                    .addField(
                            Constants.GREENDOT_EMOTE + " Auflösung:",
                            "<t:%d:F>"
                                    .formatted(giveaway.getCooldown()
                                            .getExpireTime()
                                            .toEpochSecond()),
                            false)
                    .addField(
                            Constants.GREENDOT_EMOTE + " Bonus Entries:",
                            "・`WERBEZÄHLER` ・`USER PLUS` ・`WHITELISTED`\n・`EINMALIG GEBOOSTET`・`AKTUELLE BOOSTER`",
                            false);
        } else {
            eb.setTitle(Constants.GIVEAWAY_EMOTES_V)
                    .setColor(Constants.COLOR_VIOLET)
                    .setThumbnail(BotConfig.text("image.giveawayEmbed.thumbnail", null))
                    .addField(Constants.VIOLETDOT_EMOTE + " Entries:", "`%d`".formatted(entryAmount), true)
                    .addField(
                            Constants.VIOLETDOT_EMOTE + " Mindeststufe:",
                            "`%d`".formatted(giveaway.getRequiredLevel()),
                            true)
                    .addField(
                            Constants.VIOLETDOT_EMOTE + " Anzahl an Gewinner:",
                            "`%d`".formatted(giveaway.getWinnerAmount()),
                            false)
                    .addField(
                            Constants.VIOLETDOT_EMOTE + " Auflösung:",
                            "<t:%d:F>"
                                    .formatted(giveaway.getCooldown()
                                            .getExpireTime()
                                            .toEpochSecond()),
                            false)
                    .addField(
                            Constants.VIOLETDOT_EMOTE + " Bonus Entries:",
                            "・`WERBEZÄHLER` ・`USER PLUS` ・`WHITELISTED`\n・`EINMALIG GEBOOSTET`・`AKTUELLE BOOSTER`",
                            false);
        }
        return eb.build();
    }

    public static MessageEmbed pollEmbed(Poll poll) {

        EmbedBuilder eb = new EmbedBuilder()
                .setDescription(poll.getDescription()
                        + (poll.getVotes() > 1 ? "\n(***%d** Antworten möglich*)".formatted(poll.getVotes()) : ""))
                .setColor(Constants.COLOR_CYAN)
                .setThumbnail(BotConfig.text("image.poll", null))
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setFooter(Constants.FOOTER_MESSAGE, Constants.LOAD_ICON);

        int totalVotes = poll.getParticipantsMap().isEmpty()
                ? 0
                : poll.getParticipantsMap().values().stream()
                        .mapToInt(List::size)
                        .sum();
        int i = 0;
        List<Integer> winner = new ArrayList<>();
        String votes = " ⠀";
        String choice = "";

        if (!poll.isActive()) {
            for (int k : poll.getVoteCount().keySet()) {
                if (poll.getVoteCount().values().stream().mapToInt(v -> v).max().orElseThrow()
                        == poll.getVoteCount().get(k)) {
                    winner.add(i);
                }
                i++;
            }
            i = 0;
        }

        for (String ch : poll.getChoices().keySet()) {
            String bar = " ";
            double p;
            double per =
                    p = totalVotes == 0.0 ? 0.0 : (double) poll.getVoteCount().get(i) / (double) totalVotes * 100.0;
            for (int j = 1; j <= 10; j++) {
                if (per >= 10) {
                    bar = bar.concat(Constants.POLL_FULL_EMOTE);
                    per -= 10.0;
                } else if (per >= 5.0) {
                    bar = bar.concat(Constants.POLL_HALF_EMOTE);
                    per -= 5.0;
                } else {
                    bar = bar.concat(Constants.POLL_EMPTY_EMOTE);
                }
            }
            String emote = poll.getChoices().get(ch);
            String ch2 =
                    (winner.contains(i) ? Constants.ARROW_EMOTE + "%s ・ **%s**" : "%s ・ *%s*").formatted(emote, ch);
            ch2 = ch2.concat("\n %s\n".formatted(bar));
            choice = choice.concat(ch2);
            votes = votes.concat(
                    "\n**%d** (*%.1f*%%)\n".formatted(poll.getVoteCount().get(i), p));
            i++;
        }

        eb.setTitle(Constants.POLL_EMOTES)
                .addField(
                        Constants.GREENDOT_EMOTE + " Stimmen insgesamt:",
                        "%d (*von **%d** Person%s*)"
                                .formatted(
                                        totalVotes,
                                        poll.getParticipantsMap().keySet().size(),
                                        poll.getParticipantsMap().keySet().size() != 1 ? "en" : ""),
                        false)
                .addField(Constants.GREENDOT_EMOTE + " Antworten:", choice, true)
                .addField(Constants.GREENDOT_EMOTE + " Stimmen:", votes, true)
                .addField(
                        Constants.GREENDOT_EMOTE + " Abstimmungsende:",
                        "<t:%d:F>".formatted(poll.getCooldown().getExpireTime().toEpochSecond()),
                        false);

        return eb.build();
    }

    public static MessageEmbed topicEmbed(String topic, @Nullable Member member) {

        EmbedBuilder eb = new EmbedBuilder()
                .setTitle(Constants.TOPIC_EMOTES)
                .setDescription("**Neues Chat-Topic**%s\n\n"
                                .formatted(member == null ? " (anonym)" : " (von %s)".formatted(member.getAsMention()))
                        + Constants.ARROW_EMOTE
                        + "%s".formatted(topic))
                .setColor(Constants.COLOR_YELLOW)
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setThumbnail(BotConfig.text("image.topicEmbed.thumbnail", null));

        return eb.build();
    }

    public static MessageEmbed leaderboardEmbed(LeaderboardCommand command) {

        int maxPage = 1;

        String[] info = new String[] {"", "", "", ""};
        if (command.getSelectedOption() == LeaderboardCommand.Options.CLAN) {
            info[0] = "Clan";
            info[1] = "%s Gesamtansehen".formatted(Constants.XP_EMOTE);
            List<Clan> clans = command.getServer().getClans().values().stream()
                    .sorted(Comparator.comparingDouble(Clan::getClanXpAmount).reversed())
                    .collect(Collectors.toList());
            if (clans.size() >= 1) {
                maxPage = (int) Math.ceil(clans.size() / 6.0);
            }
            for (int i = (command.getPage() - 1) * 6; i <= 6 * (command.getPage() - 1) + 5; i++) {
                int j = command.getSortOption() == LeaderboardCommand.Options.HIGHEST ? i : clans.size() - i - 1;
                if (clans.size() >= j + 1 && j >= 0) {
                    Clan c = clans.get(j);
                    info[2] = info[2].concat("%s**%d.** %s `%s`\n> %s <@%d>\n"
                            .formatted(
                                    j >= 3
                                            ? ""
                                            : j == 0
                                                    ? Constants.RANKGOLD_EMOTE + " "
                                                    : j == 1
                                                            ? Constants.RANKSILVER_EMOTE + " "
                                                            : Constants.RANKBRONZE_EMOTE + " ",
                                    j + 1,
                                    c.getName(),
                                    c.getTag() == null ? "-" : c.getTag(),
                                    Constants.CROWN_EMOTE,
                                    c.getOwnerId()));
                    info[3] = info[3].concat("`%,.2f`\n\n".formatted(c.getClanXpAmount()));
                } else if (j >= 0) {
                    break;
                }
            }
        } else {
            info[0] = "User (%s)".formatted(Constants.LEVEL_EMOTE);
            info[1] = command.getSelectedOption() == LeaderboardCommand.Options.XP
                    ? "%s Ansehen".formatted(Constants.XP_EMOTE)
                    : "%s Credits".formatted(Constants.CURRENCY_EMOTE);
            List<User> users = command.getServer().getUsers().values().stream()
                    .filter(x -> !x.isBanned())
                    .sorted(Comparator.comparingDouble(
                                    command.getSelectedOption() == LeaderboardCommand.Options.XP
                                            ? UserUtil::getTotalXpAmount
                                            : User::getBalance)
                            .reversed())
                    .collect(Collectors.toList());
            if (users.size() >= 1) {
                maxPage = (int) Math.ceil(users.size() / 6.0);
            }
            for (int i = (command.getPage() - 1) * 6; i <= 6 * (command.getPage() - 1) + 5; i++) {
                int j = command.getSortOption() == LeaderboardCommand.Options.HIGHEST ? i : users.size() - i - 1;
                if (users.size() >= j + 1 && j >= 0) {
                    User u = users.get(j);
                    info[2] = info[2].concat("%s**%d.** <@%d> (**%d**)\n>%s\n"
                            .formatted(
                                    j >= 3
                                            ? ""
                                            : j == 0
                                                    ? Constants.RANKGOLD_EMOTE + " "
                                                    : j == 1
                                                            ? Constants.RANKSILVER_EMOTE + " "
                                                            : Constants.RANKBRONZE_EMOTE + " ",
                                    j + 1,
                                    u.getUserId(),
                                    u.getLevel(),
                                    command.getSelectedOption() == LeaderboardCommand.Options.XP
                                            ? " %s `%d` | %s `%d`"
                                                    .formatted(
                                                            Constants.MESSAGES_EMOTE,
                                                            u.getMessageCount(),
                                                            Constants.VOICE_EMOTE,
                                                            u.getVoiceMinutesCount())
                                            : " ⠀"));
                    info[3] = info[3].concat("`%,.2f`\n\n"
                            .formatted(
                                    command.getSelectedOption() == LeaderboardCommand.Options.XP
                                            ? UserUtil.getTotalXpAmount(u)
                                            : u.getBalance()));
                } else if (j >= 0) {
                    break;
                }
            }
        }
        EmbedBuilder eb = new EmbedBuilder()
                .setDescription("Die Bestenliste von **%s** *%s*."
                        .formatted(
                                command.getSelectedOption().toString(),
                                command.getSortOption().toString()))
                .addField(info[0], info[2], true)
                .addField(info[1], info[3], true)
                .setThumbnail(BotConfig.text("image.leaderboardEmbed.thumbnail", null))
                .setTitle(Constants.RANKING_EMOTES)
                .setImage(Constants.EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(Constants.COLOR_LIGHT_BLUE)
                .setFooter(
                        Constants.FOOTER_MESSAGE + " • Seite %d/%d".formatted(command.getPage(), maxPage),
                        Constants.LOAD_ICON);

        return eb.build();
    }
}
