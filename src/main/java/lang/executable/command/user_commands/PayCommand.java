package lang.executable.command.user_commands;

import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import util.CommandUtil;

@CommandProperties(
        names = "pay",
        permissions = Executable.Permissions.USER,
        description = "Überweise Geld an einen anderen User.",
        optionType = {OptionType.USER, OptionType.NUMBER},
        optionName = {"user", "menge"},
        optionDesc = {"Der User, dem du Geld überweisen willst", "Die Menge an Geld, die du überweisen willst"},
        optionRequired = {true, true},
        optionRange = {"", "1,"},
        embed = "Überweisung")
public class PayCommand extends UserCommand {

    private double amount = 0.0;
    private User mentionedUserD = null;

    public PayCommand() {}

    public PayCommand(SlashCommandInteractionEvent event) {
        super(event);
        mentionedUserD = event.getOptionsByName("user").get(0).getAsUser();
        amount = CommandUtil.round2(event.getOptionsByName("menge").get(0).getAsDouble());
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new PayCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsNotSelf(mentionedUser.getUserId())
                && userIsNotBot()
                && amountIsPositive(amount)
                && hasEnoughMoney(amount);
    }

    @Override
    public boolean use() {
        if (!server.transferBalance(user, mentionedUser, amount)) {
            event.reply("Die Überweisung konnte nicht ausgeführt werden.")
                    .setEphemeral(true)
                    .queue();
            return false;
        }

        Messenger.respond(
                event,
                EmbedFactory.successResponse(
                        this,
                        Messages.PAY_SUCCESS,
                        amount,
                        Constants.CURRENCY_EMOTE,
                        mentionedUserD.getAsMention(),
                        user.getBalance(),
                        Constants.CURRENCY_EMOTE),
                false);
        return true;
    }
}
