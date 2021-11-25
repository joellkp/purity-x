package lang.executable.command.moderation_commands;

import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import lang.executable.cooldown.CooldownType;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "unban",
        permissions = { Permissions.ADMIN, Permissions.MODERATOR },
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

    public UnbanCommand(SlashCommandEvent event) {
        super(event);
        userId = event.getOptionsByName("userid").get(0).getAsString();
        reason = event.getOptionsByName("grund").get(0).getAsString();
        mentionedUser = server.getUsers().get(Long.parseLong(userId));
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new UnbanCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        mentionedUser.setBanned(false);
        mentionedUser.getCooldowns().remove(CooldownType.TEMPBAN);
        event.getGuild().unban(userId).queue();

        event.reply("Hinweis 223" + userId + "Hinweis 224" + reason + "**").queue();
        return true;
    }
}
