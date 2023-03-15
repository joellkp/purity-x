package lang.executable.command.admin_commands;

import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "say",
        permissions = { Executable.Permissions.ADMIN },
        description = "[ADMIN-Befehl]",
        optionType = { OptionType.STRING },
        optionName = { "text" },
        optionDesc = { "Text" },
        optionRequired = { true },
        embed = "Say"
)
public class SayCommand extends AdminCommand {

    private String text = "";

    public SayCommand() {}

    public SayCommand(SlashCommandInteractionEvent event) {
        super(event);
        text = event.getOption("text").getAsString();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new SayCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        event.reply("Nachricht gesendet.").setEphemeral(true).queue();
        event.getMessageChannel().sendMessage(text).queue();
        return true;
    }
}
