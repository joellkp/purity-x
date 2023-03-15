package lang.executable.command.admin_commands;

import io.listeners.BoosterListener;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

@CommandProperties(
        names = "boostupdate",
        permissions = { Executable.Permissions.ADMIN },
        description = "[ADMIN-Befehl]",
        embed = "Boost Belohnungen"
)
public class GiveBoostRewardsCommand extends AdminCommand {

    public GiveBoostRewardsCommand() {}

    public GiveBoostRewardsCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new GiveBoostRewardsCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        BoosterListener.onBoostUpdate(event.getGuild(), server);
        return true;
    }

}
