package lang.executable.command.info_commands;

import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@CommandProperties(
        names = "leaderboard",
        permissions = Permissions.USER,
        description = "Hinweis 451",
        embed = "Rangliste"
)
public class LeaderboardCommand extends InfoCommand {

    private int selectedOption = 0;  

    public LeaderboardCommand() {}

    public LeaderboardCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new LeaderboardCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        return true;
    }

}
