package lang.executable.command;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

public interface CommandFactory {

    Command newInstance(SlashCommandInteractionEvent event);

}
