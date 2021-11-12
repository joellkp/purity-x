package lang.executable.command.admin_commands;

import lang.executable.command.Command;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

public abstract class AdminCommand extends Command {

    public AdminCommand() {}

    public AdminCommand(SlashCommandEvent event) {
        super(event);
    }

    public abstract boolean use();

    public abstract boolean isEligible();

    public abstract void reply();
}
