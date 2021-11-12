package lang.executable.command.user_commands;

import lang.User;
import lang.executable.command.Command;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

public abstract class UserCommand extends Command {

    protected User mentionedUser = null;

    public UserCommand() {}

    public UserCommand(SlashCommandEvent event) {
        super(event);
        mentionedUser = event.getOptionsByName("user").isEmpty() ? null : server.getUsers().get(event.getOptionsByName("user").get(0).getAsUser().getIdLong());
    }

    public abstract boolean use();

    public abstract boolean isEligible();

    public abstract void reply();


}
