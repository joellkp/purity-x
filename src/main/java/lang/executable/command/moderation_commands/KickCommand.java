package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "kick",
        permissions = {Executable.Permissions.ADMIN, Executable.Permissions.MODERATOR, Executable.Permissions.TEAM},
        description = "[MOD-Befehl]",
        optionType = {OptionType.USER, OptionType.STRING},
        optionName = {"user", "grund"},
        optionDesc = {"User", "grund"},
        optionRequired = {true, true},
        embed = "Kick")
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
        return userIsNotSelf(kickUser.getIdLong()) && userIsNotBot();
    }

    @Override
    public boolean use() {

        confirmModeration(
                () -> event.getGuild().kick(kickUser).reason(reason),
                () -> {},
                () -> EmbedFactory.teamEmbed(
                        this,
                        Messages.Team.KICK,
                        kickUser.getAsMention(),
                        event.getUser().getAsMention(),
                        reason),
                () -> kickUser.openPrivateChannel()
                        .queue(channel -> channel.sendMessageEmbeds(EmbedFactory.privateMessage(
                                        this, Messages.KICK_DM, event.getGuild().getName(), reason))
                                .queue()));
        return true;
    }
}
