package lang.executable.command.info_commands;

import lang.User;
import lang.executable.command.Command;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

public abstract class InfoCommand extends Command {

    protected User mentionedUser = null;
    protected net.dv8tion.jda.api.entities.User mentionedUserD = null;

    public InfoCommand() {}

    public InfoCommand(SlashCommandInteractionEvent event) {
        super(event);
        if (event.getOptionsByName("user").isEmpty()) {
            mentionedUserD = event.getUser();
            mentionedUser = user;
        } else {
            mentionedUserD = event.getOptionsByName("user").get(0).getAsUser();
            mentionedUser = server.getUsers().get(mentionedUserD.getIdLong());
        }
    }

    public User getMentionedUser() {
        return mentionedUser;
    }

    public void setMentionedUser(User mentionedUser) {
        this.mentionedUser = mentionedUser;
    }

    public net.dv8tion.jda.api.entities.User getMentionedUserD() {
        return mentionedUserD;
    }

    public void setMentionedUserD(net.dv8tion.jda.api.entities.User mentionedUserD) {
        this.mentionedUserD = mentionedUserD;
    }
}
