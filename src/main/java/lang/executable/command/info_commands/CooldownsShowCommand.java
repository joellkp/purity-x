package lang.executable.command.info_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = { "cooldowns", "cd" },
        permissions = Executable.Permissions.USER,
        description = "Lasse deine Cooldowns oder die eines anderen Users anzeigen.",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "(Optional) User, dessen Cooldowns angezeigt werden soll.",
        embed = "Cooldowns"
)
public class CooldownsShowCommand extends InfoCommand {

    public CooldownsShowCommand() {}

    public CooldownsShowCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new CooldownsShowCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsNotBot();
    }

    @Override
    public boolean use() {
        Messenger.respond(event, EmbedFactory.cooldownsShow(this, mentionedUser, mentionedUserD), false);
        return true;
    }
}
