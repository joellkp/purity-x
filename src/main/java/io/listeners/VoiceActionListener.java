package io.listeners;

import lang.Server;
import lang.User;
import lang.executable.Executable;
import lang.time.Cooldown;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
import net.dv8tion.jda.api.entities.channel.middleman.AudioChannel;
import net.dv8tion.jda.api.events.guild.voice.GuildVoiceUpdateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.concurrent.TimeUnit;

public class VoiceActionListener extends ListenerAdapter {

    @Override
    public void onGuildVoiceUpdate(@NotNull GuildVoiceUpdateEvent event) {
        if(event.getChannelJoined() != null) {
            if(event.getChannelLeft() != null) {
                onGuildVoiceMove(event);
            } else {
                onGuildVoiceJoin(event);
            }
        } else { onGuildVoiceLeave(event); }
    }

    public void onGuildVoiceJoin(@NotNull GuildVoiceUpdateEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        VoiceChannel createVoiceChannel = event.getGuild().getVoiceChannelById(server.getId(Server.IdKeys.VOICE_CREATE_CHANNEL));
        User user = server.getUsers().get(event.getMember().getIdLong());

        event.getMember().mute(user.getCooldowns().containsKey(Cooldown.Type.VC_MUTE) || event.getMember().getVoiceState().isGuildMuted()).queue();

        if(event.getChannelJoined().getIdLong() == server.getId(Server.IdKeys.VOICE_CREATE_CHANNEL)) {
            createVoice(user, event.getMember(), createVoiceChannel, event.getGuild());
        }

        if(!user.getCooldowns().containsKey(Cooldown.Type.VOICE_XP) || (user.getCooldowns().containsKey(Cooldown.Type.VOICE_XP)) && user.getCooldown(Cooldown.Type.VOICE_XP).isExpired()) {
            user.getCooldowns().put(Cooldown.Type.VOICE_XP, new Cooldown(Cooldown.Type.VOICE_XP));
        }
    }

    public void onGuildVoiceLeave(@NotNull GuildVoiceUpdateEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        VoiceChannel createVoiceChannel = event.getGuild().getVoiceChannelById(server.getId(Server.IdKeys.VOICE_CREATE_CHANNEL));
        User user = server.getUsers().get(event.getMember().getIdLong());
        user.getCooldowns().remove(Cooldown.Type.VOICE_XP);

        checkIfChannelEmpty(event.getChannelLeft(), createVoiceChannel, server);
    }

    public void onGuildVoiceMove(@NotNull GuildVoiceUpdateEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(event.getMember().getIdLong());
        VoiceChannel createVoiceChannel = event.getGuild().getVoiceChannelById(server.getId(Server.IdKeys.VOICE_CREATE_CHANNEL));

        if(event.getChannelJoined().getIdLong() == server.getId(Server.IdKeys.VOICE_CREATE_CHANNEL)) {
            createVoice(user, event.getMember(), createVoiceChannel, event.getGuild());
        } else if(event.getChannelJoined().getMembers().size() == 1 && !server.getIds(Server.IdKeys.VOICE_CHANNEL).contains(event.getChannelJoined().getIdLong())) {
            user.setVoiceChannelId(event.getChannelJoined().getIdLong());
            event.getChannelJoined().getPermissionContainer().getManager().putMemberPermissionOverride(user.getUserId(), EnumSet.of(Permission.MANAGE_CHANNEL), null).queueAfter(500, TimeUnit.MILLISECONDS);
        }

        if(!user.getCooldowns().containsKey(Cooldown.Type.VOICE_XP) || (user.getCooldowns().containsKey(Cooldown.Type.VOICE_XP)) && user.getCooldown(Cooldown.Type.VOICE_XP).isExpired()) {
            user.getCooldowns().put(Cooldown.Type.VOICE_XP, new Cooldown(Cooldown.Type.VOICE_XP));
        }

        checkIfChannelEmpty(event.getChannelLeft(), createVoiceChannel, server);
    }

    public void createVoice(User user, Member member, VoiceChannel createVoiceChannel, Guild guild) {
        if(user.getPermissions().contains(Executable.Permissions.USER)) {
            String voiceName = member.getEffectiveName() + "'s Voicechannel";

            guild.createVoiceChannel(voiceName, createVoiceChannel.getParentCategory()).queue((voiceChannel) ->
            {
                guild.moveVoiceMember(member, voiceChannel).queue();
            });
        }
    }

    public void checkIfChannelEmpty(AudioChannel channel, VoiceChannel createVoiceChannel, Server server) {
        if(!server.getIds(Server.IdKeys.VOICE_CHANNEL).contains(channel.getIdLong()) && channel.getMembers().isEmpty() && createVoiceChannel.getIdLong() != channel.getIdLong()) {
            channel.delete().queue();
        }
    }
}
