package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "claninfo",
        permissions = Permissions.USER,
        description = "Lasse dir eine Übersicht über einen Clan anzeigen.",
        optionType = OptionType.STRING,
        optionName = "clan",
        optionDesc = "(Optional) Der Clan, dessen Übersicht du sehen willst",
        embed = "Clanübersicht"
)
public class ClanInfoCommand extends ClanCommand {

    public ClanInfoCommand() {}

    public ClanInfoCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanInfoCommand(event);
    }

    @Override
    public boolean isEligible() {
        return clanExists();
    }

    @Override
    public boolean use() {
        Messenger.respond(event, EmbedFactory.clanInfo(this, clan), false);
        return true;
    }
}
