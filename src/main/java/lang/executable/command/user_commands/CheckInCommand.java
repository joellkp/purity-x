package lang.executable.command.user_commands;

import io.messenger.EmbedFactory;
import lang.Server;
import lang.User;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

import java.time.OffsetDateTime;

@CommandProperties(
        names = "checkin",
        permissions = Permissions.USER,
        description = "Täglicher Checkin zum Geld verdienen."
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
        return true;
    }

    @Override
    public boolean use() {

        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(event.getUser().getIdLong());

        if(user.getCooldown(CooldownType.CHECK_IN).expired()) {
            double amount = 100 + 10 * user.getLevel();

            user.setBalance(user.getBalance() + amount);
            User marriedUser = null;
            if(user.getMarriedUserId() != 0) {
                marriedUser = server.getUsers().get(user.getMarriedUserId());
                marriedUser.setBalance(marriedUser.getBalance() + 0.25 * amount);
            }
            event.replyEmbeds(EmbedFactory.embedCheckInMessage(event.getUser(), user, marriedUser, amount)).queue();
            user.getCooldowns().put(CooldownType.CHECK_IN, new Cooldown(CooldownType.CHECK_IN));
        } else {
            event.replyEmbeds(EmbedFactory.embedNoCooldownMessage(user.getCooldown(CooldownType.CHECK_IN).getExpireTime())).queue();
        }

        return true;
    }

    @Override
    public void reply() {

    }
}
