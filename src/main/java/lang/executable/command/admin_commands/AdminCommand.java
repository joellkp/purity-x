package lang.executable.command.admin_commands;

import lang.executable.command.info_commands.InfoCommand;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

public abstract class AdminCommand extends InfoCommand {

    public AdminCommand() {}

    public AdminCommand(SlashCommandEvent event) {
        super(event);
    }
}
