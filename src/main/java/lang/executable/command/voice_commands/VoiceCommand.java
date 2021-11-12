package lang.executable.command.voice_commands;

import lang.executable.command.Command;
import net.dv8tion.jda.api.entities.VoiceChannel;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

public abstract class VoiceCommand extends Command {

    protected Long voiceChannelId;
    protected VoiceChannel voiceChannel;

    public VoiceCommand() {}

    public VoiceCommand(SlashCommandEvent event) {
        super(event);
        this.voiceChannelId = user.getVoiceChannelId();
        this.voiceChannel = voiceChannelId == 0 ? null : event.getGuild().getVoiceChannelById(user.getVoiceChannelId());
    }

    public abstract boolean isEligible();

    public abstract boolean use();

    public abstract void reply();

}
