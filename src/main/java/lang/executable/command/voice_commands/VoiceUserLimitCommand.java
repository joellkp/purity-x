package lang.executable.command.voice_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "voiceuserlimit",
        permissions = Executable.Permissions.USER,
        description = "Stell das Userlimit deines Voicechannels ein.",
        optionType = OptionType.NUMBER,
        optionName = "anzahl",
        optionDesc = "Der Wert des Voicechannel Userlimits",
        optionRequired = true,
        embed = "Sprachchannel-Userlimit Änderung")
public class VoiceUserLimitCommand extends VoiceCommand {

    private int amount = 0;

    public VoiceUserLimitCommand() {}

    public VoiceUserLimitCommand(SlashCommandInteractionEvent event) {
        super(event);
        amount = (int) event.getOptionsByName("anzahl").get(0).getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new VoiceUserLimitCommand(event);
    }

    @Override
    public boolean isEligible() {
        return hasVoiceChannel() && amountIsBetween(amount, 0, 99);
    }

    @Override
    public boolean use() {
        voiceChannel.getManager().setUserLimit(amount).queue();
        Messenger.respond(
                event,
                EmbedFactory.successResponse(
                        this, Messages.VOICE_USER_LIMIT_SUCCESS, voiceChannel.getAsMention(), amount),
                true);
        return true;
    }
}
