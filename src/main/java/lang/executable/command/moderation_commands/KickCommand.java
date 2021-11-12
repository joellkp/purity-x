package lang.executable.command.moderation_commands;

import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.util.concurrent.TimeUnit;

@CommandProperties(
        names = "kick",
        permissions = { Permissions.ADMIN, Permissions.MODERATOR },
        description = "[MOD-Befehl]",
        optionType = { OptionType.USER, OptionType.STRING },
        optionName = { "user", "reason" },
        optionDesc = { "User", "reason" },
        optionRequired = { true, true }
)
public class KickCommand extends ModerationCommand {

    private User kickUser = null;
    private String reason = null;

    public KickCommand() {}

    public KickCommand(SlashCommandEvent event) {
        super(event);
        kickUser = event.getOptionsByName("user").get(0).getAsUser();
        reason = event.getOptionsByName("reason").get(0).getAsString();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new KickCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        kickUser.openPrivateChannel().queue(channel -> {
            channel.sendMessage("Hinweis 219" + reason + "**").queue();
        });

        try {
            TimeUnit.MILLISECONDS.sleep(200);
        } catch (InterruptedException ignored) {}

        event.getGuild().kick(kickUser.getId()).queue();
        event.reply("Hinweis 162" + kickUser.getName() + "Hinweis 220" + reason + "**").queue();
        return true;
    }

    @Override
    public void reply() {

    }
}
