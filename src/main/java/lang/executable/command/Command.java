package lang.executable.command;

import io.messenger.EmbedFactoryOld;
import lang.Server;
import lang.User;
import lang.executable.Executable;
import lang.executable.Permissions;
import lang.executable.cooldown.Cooldown;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.time.format.DateTimeFormatter;


@CommandProperties(
        names = { "name" },
        permissions = { Permissions.USER },
        description = "Description",
        optionType = { OptionType.USER },
        optionName = { "optionname" }, // has to be lowercase
        optionDesc = {"Option Description" },
        optionRequired = { false }
)
public abstract class Command extends Executable implements CommandFactory {

    protected SlashCommandEvent event;
    protected Server server;
    protected User user;

    public Command() {}

    public Command(SlashCommandEvent event) {
        super();
        this.event = event;
        this.server = Server.servers.get(event.getGuild().getIdLong());
        this.user = server.getUsers().get(event.getUser().getIdLong());
    }

    public boolean userIsNotSelf(Long userId) {
        if(user.getUserId() != userId) {
            return true;
        }
        event.replyEmbeds(EmbedFactoryOld.dummy("Hinweis 146"))
                .queue();
        return false;
    }

    public boolean userIsNotBot() {
        if(!event.getOptionsByName("user").isEmpty() && event.getOptionsByName("user").get(0).getAsUser().isBot()) {
            event.replyEmbeds(EmbedFactoryOld.dummy("Hinweis 147")).queue();
            return false;
        }
        return true;
    }

    public boolean cooldownUp(Cooldown cooldown) {
        if(cooldown.expired()) {
            return true;
        }
        event.replyEmbeds(EmbedFactoryOld.dummy("Hinweis 148" + cooldown.getCooldownType().getName() + "Hinweis 149" + cooldown.getExpireTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")))).queue();
        return false;
    }

    public SlashCommandEvent getEvent() {
        return event;
    }

    public void setEvent(SlashCommandEvent event) {
        this.event = event;
    }

    public Server getServer() {
        return server;
    }

    public void setServer(Server server) {
        this.server = server;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
