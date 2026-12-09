package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.concurrent.TimeUnit;
import lang.Server;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Cooldown;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "ban",
        permissions = {Executable.Permissions.ADMIN, Executable.Permissions.MODERATOR},
        description = "[MOD-Befehl]",
        optionType = {OptionType.USER, OptionType.STRING, OptionType.NUMBER, OptionType.NUMBER},
        optionName = {"user", "grund", "deletiondays", "dauer"},
        optionDesc = {"User", "Grund", "DeletionDays (max. 7)", "Dauer (in h)"},
        optionRequired = {true, true, false, false},
        optionRange = {"", "", "1,", "1,"},
        embed = "Bann")
public class BanCommand extends ModerationCommand {

    private User banUser = null;
    private String reason = null;
    private int deletionDays = 0;
    private Duration duration = null;

    public BanCommand() {}

    public BanCommand(SlashCommandInteractionEvent event) {
        super(event);
        banUser = event.getOptionsByName("user").get(0).getAsUser();
        reason = event.getOptionsByName("grund").get(0).getAsString();
        deletionDays = event.getOptionsByName("deletiondays").isEmpty()
                ? 0
                : (int) (event.getOptionsByName("deletiondays").get(0).getAsDouble());
        duration = event.getOptionsByName("dauer").isEmpty()
                ? null
                : Duration.ofHours(event.getOptionsByName("dauer").get(0).getAsLong());
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new BanCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsNotSelf(banUser.getIdLong()) && userIsNotBot();
    }

    @Override
    public boolean use() {

        String expireDate = duration == null
                ? "permanent"
                : "bis zum <t:%d:F>"
                        .formatted(OffsetDateTime.now().plus(duration).toEpochSecond());

        confirmModeration(
                () -> event.getGuild()
                        .getMember(banUser)
                        .ban(deletionDays, TimeUnit.DAYS)
                        .reason(reason),
                () -> recordBan(event.getGuild().getIdLong(), banUser.getIdLong(), duration),
                () -> EmbedFactory.teamEmbed(
                        this,
                        Messages.Team.BAN,
                        banUser.getAsMention(),
                        expireDate,
                        event.getUser().getAsMention()),
                () -> banUser.openPrivateChannel()
                        .queue(channel -> channel.sendMessageEmbeds(EmbedFactory.privateMessage(
                                        this, Messages.BAN_DM, event.getGuild().getName(), expireDate, reason))
                                .queue()));
        return true;
    }

    static void recordBan(long guildId, long targetId, Duration duration) {
        // A restore may replace the guild and all of its profiles while the Discord request is pending.
        Server.servers.computeIfPresent(guildId, (id, current) -> {
            synchronized (current) {
                var member = current.getUsers().computeIfAbsent(targetId, lang.User::new);
                member.setBanned(true);
                if (duration == null) member.getCooldowns().remove(Cooldown.Type.TEMPBAN);
                else member.getCooldowns().put(Cooldown.Type.TEMPBAN, new Cooldown(Cooldown.Type.TEMPBAN, duration));
            }
            return current;
        });
    }
}
