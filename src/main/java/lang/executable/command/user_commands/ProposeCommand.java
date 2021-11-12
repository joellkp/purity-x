package lang.executable.command.user_commands;

import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.item.ItemHandler;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "propose",
        permissions = Permissions.USER,
        description = "Hinweis 228",
        optionType = { OptionType.USER, OptionType.STRING },
        optionName = { "user", "message" },
        optionDesc = { "User", "Antragsnachricht" },
        optionRequired = { true, true }
)
public class ProposeCommand extends UseItemCommand {

    public ProposeCommand() {}

    public ProposeCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ProposeCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        itemName = "ring";

        super.use();
        return true;

    }

    @Override
    public void reply() {

    }
}
