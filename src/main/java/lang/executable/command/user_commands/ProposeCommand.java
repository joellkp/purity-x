package lang.executable.command.user_commands;

import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "propose",
        permissions = Executable.Permissions.USER,
        description = "Stell einen Heiratsantrag an eine Person, die dir wichtig ist! Benötigt Ring.",
        optionType = { OptionType.USER, OptionType.STRING },
        optionName = { "user", "nachricht" },
        optionDesc = { "User", "Antragsnachricht (maximal. 1000 Zeichen)" },
        optionRequired = { true, true }
)
public class ProposeCommand extends UseItemCommand {

    public ProposeCommand() {}

    public ProposeCommand(SlashCommandInteractionEvent event) {
        super(event);
        itemName = "ring";
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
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
