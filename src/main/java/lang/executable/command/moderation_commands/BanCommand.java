package lang.executable.command.moderation_commands;

import io.messenger.*;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.concurrent.TimeUnit;

@CommandProperties(
        names = "ban",
        permissions = { Permissions.ADMIN, Permissions.MODERATOR },
        description = "[MOD-Befehl]",
        optionType = { OptionType.USER, OptionType.STRING, OptionType.INTEGER, OptionType.INTEGER },
        optionName = { "user", "grund", "deletiondays", "dauer" },
        optionDesc = { "User", "Grund", "DeletionDays (max. 7)", "Dauer (in h)" },
        optionRequired = { true, true, false, false },
        embed = "Bann"
)
public class BanCommand extends ModerationCommand {

    private User banUser = null;
    private String reason = null;
    private int deletionDays = 0;
    private Duration duration = null;

    public BanCommand() {}

    public BanCommand(SlashCommandEvent event) {
        super(event);
        banUser = event.getOptionsByName("user").get(0).getAsUser();
        reason = event.getOptionsByName("grund").get(0).getAsString();
        deletionDays = event.getOptionsByName("deletiondays").isEmpty() ? 0 : (int) (event.getOptionsByName("deletiondays").get(0).getAsDouble());
        duration = event.getOptionsByName("dauer").isEmpty() ? null : Duration.ofHours(event.getOptionsByName("dauer").get(0).getAsLong());
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new BanCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        String expireDate = duration == null ? "permanent" : "bis zum <t:%d:F>".formatted(OffsetDateTime.now().plus(duration).toEpochSecond());

        banUser.openPrivateChannel().queue(channel -> {
            channel.sendMessageEmbeds(EmbedFactory.privateMessage(this, Messages.BAN_DM, event.getGuild().getName(), expireDate, reason)).queue();
        });
        try {
            TimeUnit.MILLISECONDS.sleep(200);
        } catch (InterruptedException ignored) {}
        event.getGuild().ban(banUser, deletionDays, reason).queue();

        mentionedUser.setBanned(true);

        if(duration != null) {
            mentionedUser.getCooldowns().put(CooldownType.TEMPBAN, new Cooldown(CooldownType.TEMPBAN, duration));
        }
        response = EmbedFactory.teamEmbed(this, TeamMessages.BAN, banUser.getAsMention(), expireDate, event.getUser().getAsMention());
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
