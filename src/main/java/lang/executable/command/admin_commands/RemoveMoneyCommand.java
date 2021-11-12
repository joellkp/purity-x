package lang.executable.command.admin_commands;

import constants.ConstantsEmbed;
import lang.Server;
import lang.User;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.math.BigDecimal;

@CommandProperties(
        names = "option_166",
        permissions = { Permissions.ADMIN, Permissions.TESTER },
        description = "[ADMIN-Befehl]",
        optionType = { OptionType.USER, OptionType.STRING, OptionType.INTEGER },
        optionName = { "user", "item", "amount" },
        optionDesc = { "User", "Item", "Amount" },
        optionRequired = { true, true, true }
)
public class RemoveMoneyCommand extends AdminCommand {

    public RemoveMoneyCommand() {}

    public RemoveMoneyCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new RemoveMoneyCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(event.getOptionsByName("user").get(0).getAsLong());
        double amount = event.getOptionsByName("amount").get(0).getAsDouble();

        user.setBalance(user.getBalance() - amount);

        event.reply("Hinweis 167" + (new BigDecimal(amount).toPlainString()) + "** " + ConstantsEmbed.CURRENCY_NAME + "Hinweis 165" + event.getOptionsByName("user").get(0).getAsUser().getAsMention() + ".").queue();

        return true;

    }

    @Override
    public void reply() {

    }
}
