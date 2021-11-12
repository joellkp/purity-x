package lang.executable.command.user_commands;

import io.messenger.EmbedFactory;
import lang.Server;
import lang.User;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "rank",
        permissions = Permissions.USER,
        description = "Hinweis 236",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "Hinweis 237"
)
public class XpShowCommand extends Command {

    public XpShowCommand() {}

    public XpShowCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new XpShowCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        User user;
        String mention;
        Server server = Server.servers.get(event.getGuild().getIdLong());

        if(event.getOptionsByName("user").isEmpty()) {
            user = server.getUsers().get( event.getUser().getIdLong() );
            mention = event.getUser().getAsMention();
        } else {
            user = server.getUsers().get(event.getOptionsByName("user").get(0).getAsLong());
            mention = event.getOptionsByName("user").get(0).getAsUser().getAsMention();
        }
        event.replyEmbeds(EmbedFactory.embedDisplayUserXp(event.getUser(), user, mention))
            .queue();
        return true;
    }

    @Override
    public void reply() {

    }
}
