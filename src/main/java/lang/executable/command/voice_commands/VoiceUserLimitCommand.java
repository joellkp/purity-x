package lang.executable.command.voice_commands;

import lang.Server;
import lang.User;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.entities.VoiceChannel;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = {"voiceuserlimit"},
        permissions = Permissions.USER,
        description = "Hinweis 249",
        optionType = OptionType.NUMBER,
        optionName = "amount",
        optionDesc = "Anzahl",
        optionRequired = true
)
public class VoiceUserLimitCommand extends VoiceCommand {

    public VoiceUserLimitCommand() {}

    public VoiceUserLimitCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new VoiceUserLimitCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        if(user.getVoiceChannelId() != 0) {

            try {
                VoiceChannel voiceChannel = event.getGuild().getVoiceChannelById(user.getVoiceChannelId());
                int amount = (int) event.getOptionsByName("amount").get(0).getAsDouble();

                if(amount >= 0 && amount <= 99) {
                    voiceChannel.getManager().setUserLimit(amount).queue();
                    event.reply("Hinweis 250" + amount + "Hinweis 155").queue();
                } else {
                    event.reply("Hinweis 251").queue();
                }
            } catch (Exception ignored) {

                event.reply("Hinweis 240").queue();
            }
        }
        return true;
    }

    @Override
    public void reply() {

    }
}
