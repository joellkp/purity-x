package lang.executable.command.admin_commands;

import io.listeners.BoosterListener;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@CommandProperties(
        names = "boostupdate",
        permissions = { Permissions.ADMIN },
        description = "[ADMIN-Befehl]",
        embed = "Boost Belohnungen"
)
public class GiveBoostRewardsCommand extends AdminCommand {

    public GiveBoostRewardsCommand() {}

    public GiveBoostRewardsCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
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
