package lang.executable.command.user_commands;

import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.User;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Cooldown;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

@CommandProperties(
        names = "checkin",
        permissions = Executable.Permissions.USER,
        description = "Täglicher Checkin zum Geld verdienen.",
        embed = "CheckIn")
public class CheckInCommand extends UserCommand {

    public CheckInCommand() {}

    public CheckInCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new CheckInCommand(event);
    }

    @Override
    public boolean isEligible() {
        return cooldownUp(user.getCooldown(Cooldown.Type.CHECK_IN));
    }

    @Override
    public boolean use() {
        double amount = 100 + 10 * user.getLevel();

        user.setBalance(user.getBalance() + amount);
        String marriedString = "";
        if (user.getMarriedUserId() != 0) {
            User marriedUser = server.getUsers().get(user.getMarriedUserId());
            net.dv8tion.jda.api.entities.User marriedUserD = event.getGuild()
                    .retrieveMemberById(user.getMarriedUserId())
                    .complete()
                    .getUser();
            double marriedAmount = 0.25 * amount;
            marriedUser.setBalance(marriedUser.getBalance() + marriedAmount);
            marriedString = "\n> **Ehebonus** für %s: `+%,.2f` %s"
                    .formatted(marriedUserD.getAsMention(), marriedAmount, Constants.CURRENCY_EMOTE);
        }
        Messenger.respond(
                event,
                EmbedFactory.successResponse(
                        this,
                        Messages.CHECKIN_SUCCESS,
                        amount,
                        Constants.CURRENCY_EMOTE,
                        marriedString,
                        user.getBalance(),
                        Constants.CURRENCY_EMOTE),
                false);
        user.getCooldowns().put(Cooldown.Type.CHECK_IN, new Cooldown(Cooldown.Type.CHECK_IN));

        return true;
    }
}
