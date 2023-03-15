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
        names = "addmoney",
        permissions = { Executable.Permissions.ADMIN },
        description = "[ADMIN-Befehl]",
        optionType = { OptionType.USER, OptionType.NUMBER },
        optionName = { "user", "amount" },
        optionDesc = { "User", "Menge" },
        optionRequired = { true, true },
        embed = "AddMoney"
)
public class AddMoneyCommand extends AdminCommand {

    private Double amount;

    public AddMoneyCommand() {}

    public AddMoneyCommand(SlashCommandInteractionEvent event) {
        super(event);
        amount = event.getOptionsByName("amount").get(0).getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new AddMoneyCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        mentionedUser.setBalance(mentionedUser.getBalance() + amount);
        response = EmbedFactory.teamEmbed(this, Messages.Team.ADDMONEY, amount, mentionedUserD.getAsMention());
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
