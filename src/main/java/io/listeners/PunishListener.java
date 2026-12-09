package io.listeners;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import javax.annotation.Nonnull;
import lang.Server;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.guild.GuildBanEvent;
import net.dv8tion.jda.api.events.guild.member.update.GuildMemberUpdateTimeOutEvent;
import net.dv8tion.jda.api.events.guild.voice.GuildVoiceGuildMuteEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

public class PunishListener extends ListenerAdapter {

    @Override
    public void onGuildBan(@NotNull GuildBanEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        MessageEmbed embed = EmbedFactory.teamEmbed(
                "User gebannt", Messages.Team.BAN_EVENT, event.getUser().getAsMention());
        Messenger.log(server, embed);
    }

    @Override
    public void onGuildMemberUpdateTimeOut(@Nonnull GuildMemberUpdateTimeOutEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        MessageEmbed embed = EmbedFactory.teamEmbed(
                "User getimeoutet",
                Messages.Team.TIMEOUT_EVENT,
                event.getUser().getAsMention(),
                event.getNewTimeOutEnd().toEpochSecond());
        Messenger.log(server, embed);
    }

    @Override
    public void onGuildVoiceGuildMute(@Nonnull GuildVoiceGuildMuteEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        MessageEmbed embed = EmbedFactory.teamEmbed(
                "User gestummt", Messages.Team.VC_MUTE_EVENT, event.getMember().getAsMention());
        Messenger.log(server, embed);
    }
}
