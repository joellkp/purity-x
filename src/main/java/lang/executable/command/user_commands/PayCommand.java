package lang.executable.command.user_commands;

import io.messenger.EmbedFactory;
import lang.Server;
import lang.User;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import util.CommandUtil;

@CommandProperties(
        names = "pay",
        permissions = Permissions.USER,
        description = "Überweise Geld an einen anderen User.",
        optionType = { OptionType.USER, OptionType.NUMBER },
        optionName = { "user", "amount" },
        optionDesc = { "User", "Menge" },
        optionRequired = { true, true }
)
public class PayCommand extends UserCommand {

    public PayCommand() {}

    public PayCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new PayCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsNotSelf(mentionedUser.getUserId())
                && userIsNotBot();
    }

    @Override
    public boolean use() {

        double amount = CommandUtil.round2(event.getOptionsByName("amount").get(0).getAsDouble());

        if(user.getBalance() >= amount) {
            user.setBalance(user.getBalance() - amount);
            mentionedUser.setBalance(mentionedUser.getBalance() + amount);

            event.replyEmbeds(EmbedFactory.embedPayMessage(event.getUser(), amount, event.getJDA().retrieveUserById(mentionedUser.getUserId()).complete().getAsMention())).queue();
        } else {
            event.replyEmbeds(EmbedFactory.embedNotEnoughCash()).queue();
        }
        return true;
    }

    @Override
    public void reply() {

    }
}
