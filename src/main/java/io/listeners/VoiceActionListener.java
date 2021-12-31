package io.listeners;

import lang.Server;
import lang.User;
import lang.executable.Permissions;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.VoiceChannel;
import net.dv8tion.jda.api.events.guild.voice.GuildVoiceJoinEvent;
import net.dv8tion.jda.api.events.guild.voice.GuildVoiceLeaveEvent;
import net.dv8tion.jda.api.events.guild.voice.GuildVoiceMoveEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.concurrent.TimeUnit;

public class VoiceActionListener extends ListenerAdapter {

    @Override
    public void onGuildVoiceJoin(@NotNull GuildVoiceJoinEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        VoiceChannel createVoiceChannel = event.getGuild().getVoiceChannelById(server.getVoiceCreateChannelId());
        User user = server.getUsers().get(event.getMember().getIdLong());

        event.getMember().mute(user.getCooldowns().containsKey(CooldownType.VC_MUTE)).queue();

        if(event.getChannelJoined().getIdLong() == server.getVoiceCreateChannelId()) {
            createVoice(user, event.getMember(), createVoiceChannel, event.getGuild());
        }

        if(!user.getCooldowns().containsKey(CooldownType.VOICE_XP) || (user.getCooldowns().containsKey(CooldownType.VOICE_XP)) && user.getCooldown(CooldownType.VOICE_XP).expired()) {
            user.getCooldowns().put(CooldownType.VOICE_XP, new Cooldown(CooldownType.VOICE_XP));
        }
    }

    @Override
    public void onGuildVoiceLeave(@NotNull GuildVoiceLeaveEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        VoiceChannel createVoiceChannel = event.getGuild().getVoiceChannelById(server.getVoiceCreateChannelId());
        User user = server.getUsers().get(event.getMember().getIdLong());
        user.getCooldowns().remove(CooldownType.VOICE_XP);

        checkIfChannelEmpty(event.getChannelLeft(), createVoiceChannel, server);
    }

    @Override
    public void onGuildVoiceMove(@NotNull GuildVoiceMoveEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(event.getMember().getIdLong());
        VoiceChannel createVoiceChannel = event.getGuild().getVoiceChannelById(server.getVoiceCreateChannelId());

        if(event.getChannelJoined().getIdLong() == server.getVoiceCreateChannelId()) {
            createVoice(user, event.getMember(), createVoiceChannel, event.getGuild());
        } else if(event.getChannelJoined().getMembers().size() == 1 && createVoiceChannel.getParent() == event.getChannelJoined().getParent() && !server.getVoiceChannelIds().contains(event.getChannelJoined().getIdLong())) {
            user.setVoiceChannelId(event.getChannelJoined().getIdLong());
            event.getChannelJoined().getManager().putMemberPermissionOverride(user.getUserId(), EnumSet.of(Permission.MANAGE_CHANNEL), null).queueAfter(500, TimeUnit.MILLISECONDS);
        }

        if(!user.getCooldowns().containsKey(CooldownType.VOICE_XP) || (user.getCooldowns().containsKey(CooldownType.VOICE_XP)) && user.getCooldown(CooldownType.VOICE_XP).expired()) {
            user.getCooldowns().put(CooldownType.VOICE_XP, new Cooldown(CooldownType.VOICE_XP));
        }

        checkIfChannelEmpty(event.getChannelLeft(), createVoiceChannel, server);
    }

    public void createVoice(User user, Member member, VoiceChannel createVoiceChannel, Guild guild) {
        if(user.getPermissions().contains(Permissions.USER)) {
            String voiceName = member.getEffectiveName() + "'s Voicechannel";

            guild.createVoiceChannel(voiceName, createVoiceChannel.getParent()).queue((voiceChannel) ->
            {
                guild.moveVoiceMember(member, voiceChannel).queue();
            });
        }
    }

    public void checkIfChannelEmpty(VoiceChannel channel, VoiceChannel createVoiceChannel, Server server) {
        if(!server.getVoiceChannelIds().contains(channel.getIdLong()) && channel.getMembers().isEmpty() && createVoiceChannel.getIdLong() != channel.getIdLong() && createVoiceChannel.getParent() == channel.getParent()) {
            channel.delete().queue();
        }
    }
}
