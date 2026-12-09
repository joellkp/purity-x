package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.time.Duration;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Cooldown;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "badrep",
        permissions = {
            Executable.Permissions.ADMIN,
            Executable.Permissions.MODERATOR,
            Executable.Permissions.CHATSUPPORTER
        },
        description = "[MOD-Befehl]",
        optionType = {OptionType.USER, OptionType.NUMBER, OptionType.NUMBER},
        optionName = {"user", "grad", "dauer"},
        optionDesc = {"User", "Grad", "Dauer (in h)"},
        optionRequired = {true, true, false},
        optionRange = {"", ",50", "1,"},
        embed = "Berüchtigkeitsgrad")
public class BadReputationCommand extends ModerationCommand {

    private int degree = 0;
    private Duration duration = null;

    public BadReputationCommand() {}

    public BadReputationCommand(SlashCommandInteractionEvent event) {
        super(event);
        degree = (int) event.getOptionsByName("grad").get(0).getAsDouble();
        duration = event.getOptionsByName("dauer").isEmpty()
                ? null
                : Duration.ofHours(event.getOptionsByName("dauer").get(0).getAsLong());
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new BadReputationCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if (degree < 0) {
            mentionedUser.setBadReputationLevel(0);
            mentionedUser.getCooldowns().remove(Cooldown.Type.BAD_REP);
            Messenger.respond(
                    event,
                    EmbedFactory.teamEmbed(this, Messages.Team.BADREPREMOVE, mentionedUserD.getAsMention()),
                    true);
            return true;
        } else if (mentionedUser.getBadReputationLevel() > 0) {
            mentionedUser.setBadReputationLevel(mentionedUser.getBadReputationLevel() + degree);
            if (duration != null) {
                mentionedUser.getCooldown(Cooldown.Type.BAD_REP).extend(duration);
            }
        } else {
            mentionedUser.setBadReputationLevel(degree);
            if (duration == null) {
                mentionedUser.getCooldowns().put(Cooldown.Type.BAD_REP, new Cooldown(Cooldown.Type.BAD_REP));
            } else {
                mentionedUser.getCooldowns().put(Cooldown.Type.BAD_REP, new Cooldown(Cooldown.Type.BAD_REP, duration));
            }
        }
        response = EmbedFactory.teamEmbed(
                this,
                Messages.Team.BADREP,
                mentionedUserD.getAsMention(),
                user.getBadReputationLevel(),
                mentionedUser.getCooldown(Cooldown.Type.BAD_REP).getExpireTime().toEpochSecond());
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
