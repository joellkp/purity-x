package lang.executable.command.admin_commands;

import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "xpmulti",
        permissions = Permissions.ADMIN,
        description = "[ADMIN-Befehl]",
        optionType = OptionType.NUMBER,
        optionName = "multi",
        optionDesc = "Multiplier",
        optionRequired = { true }
)
public class ChangeXpMultiplierCommand extends AdminCommand {

    private Double amount;

    public ChangeXpMultiplierCommand() {}

    public ChangeXpMultiplierCommand(SlashCommandEvent event) {
        super(event);
        amount = event.getOptionsByName("multi").get(0).getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ChangeXpMultiplierCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        server.setXpMultiplier(amount);
        event.reply("Hinweis 154" + amount + "Hinweis 155").queue();
        return true;
    }

    @Override
    public void reply() {

    }
}
