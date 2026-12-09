package lang.executable.command.voice_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import javax.annotation.Nullable;
import lang.Clan;
import lang.Server;
import lang.executable.command.Command;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

public abstract class VoiceCommand extends Command {

    protected Long voiceChannelId;
    protected VoiceChannel voiceChannel;

    public VoiceCommand() {}

    public VoiceCommand(SlashCommandInteractionEvent event) {
        super(event);
        this.voiceChannelId = user.getVoiceChannelId();
        this.voiceChannel = server.ownsTemporaryVoiceChannel(voiceChannelId)
                ? event.getGuild().getVoiceChannelById(voiceChannelId)
                : null;
    }

    public boolean hasVoiceChannel() {
        if (voiceChannel != null) {
            return true;
        }
        long id = server.getId(Server.IdKeys.VOICE_CREATE_CHANNEL);
        VoiceChannel voiceChannel = id == 0 ? null : event.getGuild().getVoiceChannelById(id);
        response = EmbedFactory.errorResponse(
                this, Messages.Errors.NO_VOICECHANNEL, voiceChannel == null ? "–" : voiceChannel.getAsMention());
        return false;
    }

    public boolean userInVoiceChannel(Member member) {
        if (voiceChannel.getMembers().contains(member)) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.USER_NOT_IN_CHANNEL, member.getAsMention());
        return false;
    }

    public boolean clanExists(@Nullable Clan clan) {
        if ((!event.getOptionsByName("clan").isEmpty() && clan != null)
                || event.getOptionsByName("clan").isEmpty()) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.CLAN_NOT_EXIST);
        return false;
    }
}
