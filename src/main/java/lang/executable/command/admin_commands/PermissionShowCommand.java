package lang.executable.command.admin_commands;

import lang.Server;
import lang.User;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.util.stream.Collectors;

@CommandProperties(
        names = "perms",
        permissions = { Permissions.ADMIN, Permissions.TESTER },
        description = "[ADMIN-Befehl]",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "User"
)
public class PermissionShowCommand extends AdminCommand {

    public PermissionShowCommand() {}

    public PermissionShowCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new PermissionShowCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        User user;
        String name;
        String permissions;
        Server server = Server.servers.get(event.getGuild().getIdLong());

        if( event.getOptionsByName("user").isEmpty() ) {
            user = server.getUsers().get( event.getUser().getIdLong() );
            name = event.getUser().getName();
        } else {
            user = server.getUsers().get(event.getOptionsByName("user").get(0).getAsLong());
            name = event.getOptionsByName("user").get(0).getAsUser().getName();
        }

        permissions = user.getPermissions().stream().map(Permissions::toString).collect(Collectors.joining("`, `"));
        event.reply("Hinweis 162" + name + "Hinweis 163" + permissions + "`.").queue();

        return true;

    }

    @Override
    public void reply() {

    }
}
