package lang.executable.command.admin_commands;

import lang.executable.command.info_commands.InfoCommand;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

public abstract class AdminCommand extends InfoCommand {

    public AdminCommand() {}

    public AdminCommand(SlashCommandInteractionEvent event) {
        super(event);
    }
}
