package lang.executable.command;

import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

public interface CommandFactory {

    Command newInstance(SlashCommandEvent event);

}
