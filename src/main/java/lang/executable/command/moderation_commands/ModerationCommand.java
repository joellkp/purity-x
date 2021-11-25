package lang.executable.command.moderation_commands;

import lang.executable.command.info_commands.InfoCommand;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

public abstract class ModerationCommand extends InfoCommand {

    public ModerationCommand() {}

    public ModerationCommand(SlashCommandEvent event) {
        super(event);
    }
}
