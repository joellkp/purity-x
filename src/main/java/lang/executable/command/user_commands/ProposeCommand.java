package lang.executable.command.user_commands;

import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "propose",
        permissions = Permissions.USER,
        description = "Stell einen Heiratsantrag an eine Person, die dir wichtig ist! Benötigt Ring.",
        optionType = { OptionType.USER, OptionType.STRING },
        optionName = { "user", "nachricht" },
        optionDesc = { "User", "Antragsnachricht (maximal. 1000 Zeichen)" },
        optionRequired = { true, true }
)
public class ProposeCommand extends UseItemCommand {

    public ProposeCommand() {}

    public ProposeCommand(SlashCommandEvent event) {
        super(event);
        itemName = "ring";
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
        if(super.isEligible()) {
            super.use();
        }
        return true;
    }
}
