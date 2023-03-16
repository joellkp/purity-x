package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Cooldown;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.concurrent.TimeUnit;

@CommandProperties(
        names = "ban",
        permissions = { Executable.Permissions.ADMIN, Executable.Permissions.MODERATOR },
        description = "[MOD-Befehl]",
        optionType = { OptionType.USER, OptionType.STRING, OptionType.NUMBER, OptionType.NUMBER },
        optionName = { "user", "grund", "deletiondays", "dauer" },
        optionDesc = { "User", "Grund", "DeletionDays (max. 7)", "Dauer (in h)" },
        optionRequired = { true, true, false, false },
        optionRange = { "", "", "1,", "1," },
        embed = "Bann"
)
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
        deletionDays = event.getOptionsByName("deletiondays").isEmpty() ? 0 : (int) (event.getOptionsByName("deletiondays").get(0).getAsDouble());
        duration = event.getOptionsByName("dauer").isEmpty() ? null : Duration.ofHours(event.getOptionsByName("dauer").get(0).getAsLong());
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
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

        event.getGuild().getMember(banUser).ban(deletionDays, TimeUnit.DAYS).reason(reason).queue();

        mentionedUser.setBanned(true);

        if(duration != null) {
            mentionedUser.getCooldowns().put(Cooldown.Type.TEMPBAN, new Cooldown(Cooldown.Type.TEMPBAN, duration));
        }
        response = EmbedFactory.teamEmbed(this, Messages.Team.BAN, banUser.getAsMention(), expireDate, event.getUser().getAsMention());
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
