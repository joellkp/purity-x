package io.listeners;

import java.util.EnumSet;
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

public class VoiceActionListener extends ListenerAdapter {

    @Override
    public void onGuildVoiceUpdate(@NotNull GuildVoiceUpdateEvent event) {
        if (event.getChannelJoined() != null) {
            if (event.getChannelLeft() != null) {
                onGuildVoiceMove(event);
            } else {
                onGuildVoiceJoin(event);
            }
        } else {
            onGuildVoiceLeave(event);
        }
    }

    public void onGuildVoiceJoin(@NotNull GuildVoiceUpdateEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        if (server == null) return;
        long createId = server.getId(Server.IdKeys.VOICE_CREATE_CHANNEL);
        VoiceChannel createVoiceChannel =
                createId == 0 ? null : event.getGuild().getVoiceChannelById(createId);
        User user = server.getUsers().get(event.getMember().getIdLong());
        if (user == null) return;

        event.getMember()
                .mute(user.getCooldowns().containsKey(Cooldown.Type.VC_MUTE)
                        || event.getMember().getVoiceState().isGuildMuted())
                .queue();

        if (createVoiceChannel != null && event.getChannelJoined().getIdLong() == createId) {
            createVoice(server, user, event.getMember(), createVoiceChannel, event.getGuild());
        }

        if (!user.getCooldowns().containsKey(Cooldown.Type.VOICE_XP)
                || (user.getCooldowns().containsKey(Cooldown.Type.VOICE_XP))
                        && user.getCooldown(Cooldown.Type.VOICE_XP).isExpired()) {
            user.getCooldowns().put(Cooldown.Type.VOICE_XP, new Cooldown(Cooldown.Type.VOICE_XP));
        }
    }

    public void onGuildVoiceLeave(@NotNull GuildVoiceUpdateEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        if (server == null) return;
        long createId = server.getId(Server.IdKeys.VOICE_CREATE_CHANNEL);
        VoiceChannel createVoiceChannel =
                createId == 0 ? null : event.getGuild().getVoiceChannelById(createId);
        User user = server.getUsers().get(event.getMember().getIdLong());
        if (user == null) return;
        user.getCooldowns().remove(Cooldown.Type.VOICE_XP);

        checkIfChannelEmpty(event.getChannelLeft(), createVoiceChannel, server);
    }

    public void onGuildVoiceMove(@NotNull GuildVoiceUpdateEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        if (server == null) return;
        User user = server.getUsers().get(event.getMember().getIdLong());
        if (user == null) return;
        long createId = server.getId(Server.IdKeys.VOICE_CREATE_CHANNEL);
        VoiceChannel createVoiceChannel =
                createId == 0 ? null : event.getGuild().getVoiceChannelById(createId);

        if (createVoiceChannel != null && event.getChannelJoined().getIdLong() == createId) {
            createVoice(server, user, event.getMember(), createVoiceChannel, event.getGuild());
        }

        if (!user.getCooldowns().containsKey(Cooldown.Type.VOICE_XP)
                || (user.getCooldowns().containsKey(Cooldown.Type.VOICE_XP))
                        && user.getCooldown(Cooldown.Type.VOICE_XP).isExpired()) {
            user.getCooldowns().put(Cooldown.Type.VOICE_XP, new Cooldown(Cooldown.Type.VOICE_XP));
        }

        checkIfChannelEmpty(event.getChannelLeft(), createVoiceChannel, server);
    }

    private void createVoice(Server server, User user, Member member, VoiceChannel createVoiceChannel, Guild guild) {
        if (user.getPermissions().contains(Executable.Permissions.USER)) {
            String voiceName = member.getEffectiveName() + "'s Voicechannel";

            guild.createVoiceChannel(voiceName, createVoiceChannel.getParentCategory())
                    .queue((voiceChannel) -> {
                        long id = voiceChannel.getIdLong();
                        server.registerTemporaryVoiceChannel(id);
                        guild.moveVoiceMember(member, voiceChannel)
                                .queue(
                                        ignored -> {
                                            user.setVoiceChannelId(id);
                                            voiceChannel
                                                    .getPermissionContainer()
                                                    .getManager()
                                                    .putMemberPermissionOverride(
                                                            user.getUserId(),
                                                            EnumSet.of(Permission.MANAGE_CHANNEL),
                                                            null)
                                                    .queue();
                                        },
                                        failure -> checkIfChannelEmpty(voiceChannel, createVoiceChannel, server));
                    });
        }
    }

    public void checkIfChannelEmpty(AudioChannel channel, VoiceChannel createVoiceChannel, Server server) {
        if (channel != null
                && createVoiceChannel != null
                && server.canRemoveTemporaryVoiceChannel(
                        channel.getIdLong(), channel.getMembers().isEmpty())) {
            channel.delete().queue(ignored -> server.forgetTemporaryVoiceChannel(channel.getIdLong()));
        }
    }
}
