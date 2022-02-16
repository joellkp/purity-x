package io.listeners;

import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.Server;
import lang.User;
import lang.clans.Clan;
import lang.clans.ClanRoles;
import lang.executable.Permissions;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.items.functional_items.Lootbox;
import lang.executable.item.items.self_items.ColorChooser3;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.time.Duration;
import java.util.EnumSet;

public class NewUserListener extends ListenerAdapter {

    @Override
    public void onGuildMemberJoin(GuildMemberJoinEvent event) {

        long userId = event.getUser().getIdLong();
        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user;

        if(!server.getUsers().containsKey(userId)) {
            user = new User(userId);
            server.getUsers().put(userId, user);
            user.addItemToInventory(new Lootbox(), 5);

            event.getGuild().getTextChannelById(server.getWelcomeChannelId()).sendMessageEmbeds(EmbedFactory.welcome(event, server, false)).queue();
            Messenger.log(server, EmbedFactory.log("Serverbeitritt von " + event.getUser().getName(), event.getUser().getEffectiveAvatarUrl(), Messages.LOG_USER_FIRST_JOIN, event.getUser().getAsMention()));

        } else {

            user = server.getUsers().get(event.getUser().getIdLong());
            user.setBanned(false);
            if(user.getLevel() >= 15) {
                event.getGuild().addRoleToMember(user.getUserId(), event.getGuild().getRoleById(server.getUserPlusRoleId())).complete();
            }
            if(user.isJailed()) {
                event.getGuild().addRoleToMember(user.getUserId(), event.getGuild().getRoleById(server.getJailRoleId())).complete();
            }
            if(user.isLeftDuringPunishment()) {
                event.getGuild().addRoleToMember(user.getUserId(), event.getGuild().getRoleById(server.getMuteRoleId())).complete();
                user.setLeftDuringPunishment(false);
            }
            if(server.getClanIdMap().containsKey(user.getUserId())) {
                Clan clan = server.getClanIdMap().get(user.getUserId());
                clan.getClanMemberMap().put(user.getUserId(), ClanRoles.OWNER);
                if(clan.getTextMessageChannelId() != 0) {
                    event.getJDA().getTextChannelById(clan.getTextMessageChannelId()).getManager().putMemberPermissionOverride(user.getUserId(), EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND), null).complete();
                }
            }
            event.getGuild().getTextChannelById(server.getWelcomeChannelId()).sendMessageEmbeds(EmbedFactory.welcome(event, server, true)).queue();
            Messenger.log(server, EmbedFactory.log("Serverbeitritt von " + event.getUser().getName(), event.getUser().getEffectiveAvatarUrl(), Messages.LOG_USER_JOIN, event.getUser().getAsMention()));
        }
        Role colorRole = event.getGuild().getRoleById(server.getRoleColorMap().get(user.getPreviousColorRole().toString()));
        event.getGuild().addRoleToMember(user.getUserId(), colorRole).complete();
        server.getXpManager().giveLevelUpRoles(user);
        for(int i = 1; i <= Constants.BORDER_ROLES_AMOUNT; i++) {
            Role borderRole = event.getGuild().getRoleById(server.getRoleBorderMap().get("default" + i));
            event.getGuild().addRoleToMember(user.getUserId(), borderRole).complete();
        }
        updateChannelCount(event.getGuild());
    }

    @Override
    public void onGuildMemberRemove(GuildMemberRemoveEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        Messenger.log(server, EmbedFactory.log("Serverleave von " + event.getUser().getName(), event.getUser().getEffectiveAvatarUrl(), Messages.LOG_USER_LEAVE, event.getUser().getAsMention()));
        User user = server.getUsers().get(event.getUser().getIdLong());
        user.setBanned(true);
        if(user.getCooldowns().containsKey(CooldownType.MUTE) || user.isJailed() || user.getCooldowns().containsKey(CooldownType.VC_MUTE)) {
            user.setLeftDuringPunishment(true);
            user.setJailed(true);
            user.getCooldowns().put(CooldownType.MUTE, new Cooldown(CooldownType.MUTE, Duration.ofDays(1000)));
            user.getCooldowns().put(CooldownType.VC_MUTE, new Cooldown(CooldownType.VC_MUTE, Duration.ofDays(1000)));
        }
        if(user.getPermissions().contains(Permissions.TEAM)) {
            user.removePermission(Permissions.TEAM);
            user.removePermission(Permissions.MODERATOR);
            user.removePermission(Permissions.ADMIN);
        }
        for(Clan clan : user.getClans()) {
            clan.getClanMemberMap().remove(user.getUserId());
            user.getClans().remove(clan);
        }
        if(server.getBoosterIds().contains(user.getUserId())) {
            server.getBoosterIds().remove(user.getUserId());
            if(user.getItemAmount(new ColorChooser3()) >= 1) {
                user.removeItemFromInventory(new ColorChooser3(), user.getItemAmount(new ColorChooser3()));
            }
            server.getRoleColorMap().remove("custom " + user.getUserId());
            user.getCooldowns().remove(CooldownType.BOOST);
        }
        updateChannelCount(event.getGuild());
    }

    public void updateChannelCount(Guild guild) {
        Server server = Server.servers.get(guild.getIdLong());
        if(server.getUserCountChannelId() != 0) {
            guild.getVoiceChannelById(server.getUserCountChannelId()).getManager().setName("Mitgliederanzahl: %d".formatted(guild.getMembers().size())).queue();
        }
    }
}
