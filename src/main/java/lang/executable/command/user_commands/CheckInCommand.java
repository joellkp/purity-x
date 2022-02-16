package lang.executable.command.user_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.User;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@CommandProperties(
        names = "checkin",
        permissions = Permissions.USER,
        description = "Täglicher Checkin zum Geld verdienen.",
        embed = "CheckIn"
)
public class CheckInCommand extends UserCommand {

    public CheckInCommand() {}

    public CheckInCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new CheckInCommand(event);
    }

    @Override
    public boolean isEligible() {
        return cooldownUp(user.getCooldown(CooldownType.CHECK_IN));
    }

    @Override
    public boolean use() {

        double amount = 100 + 10 * user.getLevel();

        user.setBalance(user.getBalance() + amount);
        String marriedString = " ";
        if(user.getMarriedUserId() != 0) {
            User marriedUser = server.getUsers().get(user.getMarriedUserId());
            net.dv8tion.jda.api.entities.User marriedUserD = event.getGuild().retrieveMemberById(user.getMarriedUserId()).complete().getUser();
            double marriedAmount = 0.25 * amount;
            marriedUser.setBalance(marriedUser.getBalance() + marriedAmount);
            marriedString = "%s %2$,.2f".formatted(marriedUserD.getAsMention(), marriedAmount);
        }
        Messenger.respond(event, EmbedFactory.successResponse(this, Messages.CHECKIN_SUCCESS, amount, marriedString, user.getBalance(), EmbedFactory.CURRENCY_EMOTE), false);
        user.getCooldowns().put(CooldownType.CHECK_IN, new Cooldown(CooldownType.CHECK_IN));

        return true;
    }
}
