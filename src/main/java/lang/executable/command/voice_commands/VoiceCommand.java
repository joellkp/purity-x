package lang.executable.command.voice_commands;

import io.messenger.EmbedFactory;
import io.messenger.ErrorMessages;
import lang.clans.Clan;
import lang.executable.command.Command;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.VoiceChannel;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

import javax.annotation.Nullable;

public abstract class VoiceCommand extends Command {

    protected Long voiceChannelId;
    protected VoiceChannel voiceChannel;

    public VoiceCommand() {}

    public VoiceCommand(SlashCommandEvent event) {
        super(event);
        this.voiceChannelId = user.getVoiceChannelId();
        this.voiceChannel = voiceChannelId == 0 ? null : event.getGuild().getVoiceChannelById(user.getVoiceChannelId());
    }

    public boolean hasVoiceChannel() {
        if(voiceChannel != null) {
            return true;
        }
        VoiceChannel voiceChannel = event.getGuild().getVoiceChannelById(server.getVoiceCreateChannelId());
        response = EmbedFactory.errorResponse(this, ErrorMessages.NO_VOICECHANNEL, voiceChannel.getAsMention());
        return false;
    }

    public boolean userInVoiceChannel(Member member) {
        if(voiceChannel.getMembers().contains(member)) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.USER_NOT_IN_CHANNEL, member.getAsMention());
        return false;
    }

    public boolean clanExists(@Nullable Clan clan) {
        if((!event.getOptionsByName("clan").isEmpty() && clan != null) || event.getOptionsByName("clan").isEmpty()) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.CLAN_NOT_EXIST);
        return false;
    }
}
