package lang.executable.command.admin_commands;

import constants.ConstantsEmbed;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.math.BigDecimal;

@CommandProperties(
        names = "addmoney",
        permissions = { Permissions.ADMIN, Permissions.TESTER },
        description = "[ADMIN-Befehl]",
        optionType = { OptionType.USER, OptionType.NUMBER },
        optionName = { "user", "amount" },
        optionDesc = { "User", "Menge" },
        optionRequired = { true, true }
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
        user.setBalance(user.getBalance() + amount);
        event.reply("Hinweis 153" + (new BigDecimal(amount).toPlainString()) + "** " + ConstantsEmbed.CURRENCY_NAME + "Hinweis 152" + event.getOptionsByName("user").get(0).getAsUser().getAsMention() + ".").queue();
        return true;
    }

    @Override
    public void reply() {

    }
}
