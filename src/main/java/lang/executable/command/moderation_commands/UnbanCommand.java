package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Cooldown;
import net.dv8tion.jda.api.entities.UserSnowflake;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "unban",
        permissions = { Executable.Permissions.ADMIN, Executable.Permissions.MODERATOR },
        description = "[MOD-Befehl]",
        optionType = { OptionType.STRING, OptionType.STRING },
        optionName = { "userid", "grund" },
        optionDesc = { "User ID", "Grund" },
        optionRequired = { true, true },
        embed = "Unban"
)
public class UnbanCommand extends ModerationCommand {

    private String userId = null;
    private String reason = null;

    public UnbanCommand() {}

    public UnbanCommand(SlashCommandInteractionEvent event) {
        super(event);
        userId = event.getOptionsByName("userid").get(0).getAsString();
        reason = event.getOptionsByName("grund").get(0).getAsString();
        mentionedUser = server.getUsers().get(Long.parseLong(userId));
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new UnbanCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        mentionedUser.setBanned(false);
        mentionedUser.getCooldowns().remove(Cooldown.Type.TEMPBAN);
        event.getGuild().unban(UserSnowflake.fromId(userId)).queue();

        response = EmbedFactory.teamEmbed(this, Messages.Team.UNBAN, String.valueOf(userId), reason);
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
