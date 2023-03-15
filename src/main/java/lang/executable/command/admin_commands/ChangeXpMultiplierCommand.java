package lang.executable.command.admin_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "xpmulti",
        permissions = Executable.Permissions.ADMIN,
        description = "[ADMIN-Befehl]",
        optionType = OptionType.NUMBER,
        optionName = "multi",
        optionDesc = "Multiplier",
        optionRequired = true,
        embed = "XpMultiplier"
)
public class ChangeXpMultiplierCommand extends AdminCommand {

    private Double amount;

    public ChangeXpMultiplierCommand() {}

    public ChangeXpMultiplierCommand(SlashCommandInteractionEvent event) {
        super(event);
        amount = event.getOptionsByName("multi").get(0).getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new ChangeXpMultiplierCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        server.setXpMultiplier(amount);
        response = EmbedFactory.teamEmbed(this, Messages.Team.XPMULTI, amount);
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
