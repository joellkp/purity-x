package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.util.concurrent.TimeUnit;

@CommandProperties(
        names = "kick",
        permissions = { Executable.Permissions.ADMIN, Executable.Permissions.MODERATOR, Executable.Permissions.TEAM },
        description = "[MOD-Befehl]",
        optionType = { OptionType.USER, OptionType.STRING },
        optionName = { "user", "grund" },
        optionDesc = { "User", "grund" },
        optionRequired = { true, true },
        embed = "Kick"
)
public class KickCommand extends ModerationCommand {

    private User kickUser = null;
    private String reason = null;

    public KickCommand() {}

    public KickCommand(SlashCommandInteractionEvent event) {
        super(event);
        kickUser = event.getOptionsByName("user").get(0).getAsUser();
        reason = event.getOptionsByName("grund").get(0).getAsString();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new KickCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        kickUser.openPrivateChannel().queue(channel -> {
            channel.sendMessageEmbeds(EmbedFactory.privateMessage(this, Messages.KICK_DM, event.getGuild().getName(), reason)).queue();
        });

        try {
            TimeUnit.MILLISECONDS.sleep(200);
        } catch (InterruptedException ignored) {}

        event.getGuild().kick(kickUser).queue();
        response = EmbedFactory.teamEmbed(this, Messages.Team.KICK, mentionedUserD.getAsMention(), event.getUser().getAsMention(), reason);
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
