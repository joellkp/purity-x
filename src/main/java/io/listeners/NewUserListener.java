package io.listeners;

import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.time.Duration;
import java.util.EnumSet;
import lang.Clan;
import lang.PurityBot;
import lang.Server;
import lang.User;
import lang.executable.Executable;
import lang.executable.item.items.functional_items.Lootbox;
import lang.executable.item.items.self_items.ColorChooser3;
import lang.time.Cooldown;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.UserSnowflake;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public class NewUserListener extends ListenerAdapter {

    @Override
    public void onGuildMemberJoin(GuildMemberJoinEvent event) {

        if (Constants.EMOTE_SERVER_IDS.contains(event.getGuild().getIdLong())
                || event.getUser().isBot()) {
            return;
        }

        long userId = event.getUser().getIdLong();
        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user;

        if (!server.getUsers().containsKey(userId)) {

            user = new User(userId);
            server.getUsers().put(userId, user);
            user.addItemToInventory(new Lootbox(), 5);
            PurityBot.stats.addAmountUserStored(1);

            event.getGuild()
                    .getTextChannelById(server.getId(Server.IdKeys.WELCOME_CHANNEL))
                    .sendMessageEmbeds(EmbedFactory.welcome(event, server, false))
                    .queue();
            Messenger.log(
                    server,
                    EmbedFactory.log(
                            "Serverbeitritt von " + event.getUser().getName(),
                            event.getUser().getEffectiveAvatarUrl(),
                            Messages.LOG_USER_FIRST_JOIN,
                            event.getUser().getAsMention()));

        } else {

            user = server.getUsers().get(event.getUser().getIdLong());
            user.setBanned(false);
            if (user.getLevel() >= Constants.VIP_ROLE_LEVEL) {
                event.getGuild()
                        .addRoleToMember(
                                event.getUser(), event.getGuild().getRoleById(server.getId(Server.IdKeys.VIP_ROLE)))
                        .complete();
            }
            if (user.isJailed()) {
                event.getGuild()
                        .addRoleToMember(
                                event.getUser(), event.getGuild().getRoleById(server.getId(Server.IdKeys.JAIL_ROLE)))
                        .complete();
            }
            if (user.isLeftDuringPunishment()) {
                event.getGuild()
                        .addRoleToMember(
                                event.getUser(), event.getGuild().getRoleById(server.getId(Server.IdKeys.MUTE_ROLE)))
                        .complete();
                user.setLeftDuringPunishment(false);
            }
            if (server.getClanIdMap().containsKey(user.getUserId())) {
                Clan clan = server.getClanIdMap().get(user.getUserId());
                clan.getClanMemberMap().put(user.getUserId(), Clan.ClanRoles.OWNER);
                if (clan.getTextMessageChannelId() != 0) {
                    event.getJDA()
                            .getTextChannelById(clan.getTextMessageChannelId())
                            .getManager()
                            .putMemberPermissionOverride(
                                    user.getUserId(),
                                    EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND),
                                    null)
                            .complete();
                }
                if (clan.getRoleId() != 0) {
                    event.getGuild()
                            .addRoleToMember(
                                    UserSnowflake.fromId(userId),
                                    event.getGuild().getRoleById(clan.getRoleId()))
                            .queue();
                }
            }
            event.getGuild()
                    .getTextChannelById(server.getId(Server.IdKeys.WELCOME_CHANNEL))
                    .sendMessageEmbeds(EmbedFactory.welcome(event, server, true))
                    .queue();
            Messenger.log(
                    server,
                    EmbedFactory.log(
                            "Serverbeitritt von " + event.getUser().getName(),
                            event.getUser().getEffectiveAvatarUrl(),
                            Messages.LOG_USER_JOIN,
                            event.getUser().getAsMention()));
        }
        Role colorRole = event.getGuild()
                .getRoleById(server.getRoleMap()
                        .get(Server.IdKeys.ROLE_COLOR_MAP)
                        .get(user.getPreviousColorRole().toString()));
        event.getGuild().addRoleToMember(event.getUser(), colorRole).complete();
        server.getXpManager().giveLevelUpRoles(user);
        for (int i = 1; i <= Constants.BORDER_ROLES_AMOUNT; i++) {
            Role borderRole = event.getGuild()
                    .getRoleById(server.getRoleMap()
                            .get(Server.IdKeys.ROLE_BORDER_MAP)
                            .get("default" + i));
            event.getGuild().addRoleToMember(event.getUser(), borderRole).complete();
        }
        updateChannelCount(event.getGuild());
    }

    @Override
    public void onGuildMemberRemove(GuildMemberRemoveEvent event) {

        if (Constants.EMOTE_SERVER_IDS.contains(event.getGuild().getIdLong())) {
            return;
        }

        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(event.getUser().getIdLong());

        Messenger.log(
                server,
                EmbedFactory.log(
                        "Serverleave von " + event.getUser().getName(),
                        event.getUser().getEffectiveAvatarUrl(),
                        Messages.LOG_USER_LEAVE,
                        event.getUser().getAsMention()));

        user.setBanned(true);

        if (user.getCooldowns().containsKey(Cooldown.Type.MUTE)
                || user.isJailed()
                || user.getCooldowns().containsKey(Cooldown.Type.VC_MUTE)) {
            user.setLeftDuringPunishment(true);
            user.setJailed(true);
            user.getCooldowns().put(Cooldown.Type.MUTE, new Cooldown(Cooldown.Type.MUTE, Duration.ofDays(1000)));
            user.getCooldowns().put(Cooldown.Type.VC_MUTE, new Cooldown(Cooldown.Type.VC_MUTE, Duration.ofDays(1000)));
        }
        if (user.getPermissions().contains(Executable.Permissions.TEAM)) {
            user.removePermission(Executable.Permissions.TEAM);
            user.removePermission(Executable.Permissions.MODERATOR);
            user.removePermission(Executable.Permissions.ADMIN);
        }
        for (Clan clan : user.getClans()) {
            clan.getClanMemberMap().remove(user.getUserId());
            user.getClans().remove(clan);
        }
        if (user.getMarriedUserId() != 0) {
            User marriedUser = server.getUsers().get(user.getMarriedUserId());
            user.setMarriageDate(null);
            user.setMarriedUserId(0);
            marriedUser.setMarriageDate(null);
            marriedUser.setMarriedUserId(0);
        }
        if (server.getIds(Server.IdKeys.BOOSTER_MEMBER).contains(user.getUserId())) {
            server.getIds(Server.IdKeys.BOOSTER_MEMBER).remove(user.getUserId());
            if (user.getItemAmount(new ColorChooser3()) >= 1) {
                user.removeItemFromInventory(new ColorChooser3(), user.getItemAmount(new ColorChooser3()));
            }
            server.getRoleMap().get(Server.IdKeys.ROLE_COLOR_MAP).remove("custom " + user.getUserId());
            user.getCooldowns().remove(Cooldown.Type.BOOST);
        }
        updateChannelCount(event.getGuild());
    }

    public void updateChannelCount(Guild guild) {
        Server server = Server.servers.get(guild.getIdLong());
        if (server.getId(Server.IdKeys.USER_COUNT_CHANNEL) != 0) {
            guild.getVoiceChannelById(server.getId(Server.IdKeys.USER_COUNT_CHANNEL))
                    .getManager()
                    .setName("Mitgliederanzahl: %d".formatted(guild.getMembers().size()))
                    .queue();
        }
    }
}
