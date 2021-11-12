package lang.executable.command.user_commands;

import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "userinfo",
        permissions = Permissions.USER,
        description = "Hinweis 235",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "User"
)
public class UserInfoCommand extends UserCommand{

    public UserInfoCommand() {}

    public UserInfoCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new UserInfoCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsNotBot();
    }

    @Override
    public boolean use() {


        return true;
    }

    @Override
    public void reply() {

    }


}
