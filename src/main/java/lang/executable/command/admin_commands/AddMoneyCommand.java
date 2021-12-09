package lang.executable.command.admin_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import io.messenger.TeamMessages;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "addmoney",
        permissions = { Permissions.ADMIN },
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

    public AddMoneyCommand(SlashCommandEvent event) {
        super(event);
        amount = event.getOptionsByName("amount").get(0).getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new AddMoneyCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        mentionedUser.setBalance(mentionedUser.getBalance() + amount);
        response = EmbedFactory.teamEmbed(this, TeamMessages.ADDMONEY, amount, mentionedUserD.getAsMention());
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
