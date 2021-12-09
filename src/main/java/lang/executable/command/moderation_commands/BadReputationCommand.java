package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import io.messenger.TeamMessages;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.time.Duration;

@CommandProperties(
        names = "badrep",
        permissions = { Permissions.ADMIN, Permissions.MODERATOR, Permissions.TEAM },
        description = "[MOD-Befehl]",
        optionType = { OptionType.USER, OptionType.INTEGER, OptionType.INTEGER },
        optionName = { "user", "grad", "dauer" },
        optionDesc = { "User", "Grad", "Dauer (in h)" },
        optionRequired = { true, true, false },
        embed = "Berüchtigkeitsgrad"
)
public class BadReputationCommand extends ModerationCommand {

    private int degree = 0;
    private Duration duration = null;

    public BadReputationCommand() {}

    public BadReputationCommand(SlashCommandEvent event) {
        super(event);
        degree = (int) event.getOptionsByName("grad").get(0).getAsDouble();
        duration = event.getOptionsByName("dauer").isEmpty() ? null : Duration.ofHours(event.getOptionsByName("dauer").get(0).getAsLong());
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new BadReputationCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if(degree < 0) {
            mentionedUser.setBadReputationLevel(0);
            mentionedUser.getCooldowns().remove(CooldownType.BAD_REP);
            Messenger.respond(event, EmbedFactory.teamEmbed(this, TeamMessages.BADREPREMOVE, mentionedUserD.getAsMention()), true);
            return true;
        } else if(mentionedUser.getBadReputationLevel() > 0) {
            mentionedUser.setBadReputationLevel(mentionedUser.getBadReputationLevel() + degree);
            if(duration != null) {
                mentionedUser.getCooldown(CooldownType.BAD_REP).extend(duration);
            }
        } else {
            mentionedUser.setBadReputationLevel(degree);
            if(duration == null) {
                mentionedUser.getCooldowns().put(CooldownType.BAD_REP, new Cooldown(CooldownType.BAD_REP));
            } else {
                mentionedUser.getCooldowns().put(CooldownType.BAD_REP, new Cooldown(CooldownType.BAD_REP, duration));
            }
        }
        response = EmbedFactory.teamEmbed(this, TeamMessages.BADREP, mentionedUserD.getAsMention(), user.getBadReputationLevel(), mentionedUser.getCooldown(CooldownType.BAD_REP).getExpireTime().toEpochSecond());
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
