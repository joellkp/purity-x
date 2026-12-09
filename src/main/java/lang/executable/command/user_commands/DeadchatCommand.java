package lang.executable.command.user_commands;

import constants.Constants;
import lang.Server;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Cooldown;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

@CommandProperties(
        names = "deadchat",
        permissions = Executable.Permissions.USER,
        description = "Pinge die Deadchat-Rolle, um den Chat wiederzubeleben!",
        embed = "Deadchat Ping")
public class DeadchatCommand extends UserCommand {

    public DeadchatCommand() {}

    public DeadchatCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new DeadchatCommand(event);
    }

    @Override
    public boolean isEligible() {
        return cooldownUp(Cooldown.Type.PING_COMMAND);
    }

    @Override
    public boolean use() {
        long id = server.getRoleMap()
                .get(Server.IdKeys.ROLE_BUTTON_MAP)
                .get(Constants.ReactionRoles.PING_DEADCHAT.toString());

        event.reply("<@&%d> (Deadchat)".formatted(id)).queue();
        user.getCooldowns().put(Cooldown.Type.PING_COMMAND, new Cooldown(Cooldown.Type.PING_COMMAND));
        return true;
    }
}
