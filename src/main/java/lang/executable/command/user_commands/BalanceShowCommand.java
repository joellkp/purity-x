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
        names = "balance",
        permissions = Permissions.USER,
        description = "Hinweis 225",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "User"
)
public class BalanceShowCommand extends UserCommand {

    public BalanceShowCommand() {}

    public BalanceShowCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new BalanceShowCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        User user;
        String name;
        String mention;
        Server server = Server.servers.get(event.getGuild().getIdLong());

        if(event.getOptionsByName("user").isEmpty()) {
            name = event.getUser().getName();
            user = server.getUsers().get(event.getUser().getIdLong() );
            mention = event.getUser().getAsMention();
        } else {
            name = event.getOptionsByName("user").get(0).getAsUser().getName();
            user = server.getUsers().get(event.getOptionsByName("user").get(0).getAsLong());
            mention = event.getOptionsByName("user").get(0).getAsUser().getAsMention();
        }
        event.replyEmbeds(EmbedFactory.embedDisplayUserBalance(name, user, mention))
                .queue();

        return true;
    }

    @Override
    public void reply() {

    }
}
