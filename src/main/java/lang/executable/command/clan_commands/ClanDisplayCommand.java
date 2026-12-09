package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.stream.Collectors;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.ISnowflake;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "clanshowtag",
        permissions = Executable.Permissions.USER,
        description = "Lasse die Rolle von einen deiner Clans anzeigen oder ausblenden.",
        optionType = OptionType.STRING,
        optionName = "clan",
        optionDesc = "(Optional) Der Clan, dessen Tag du anzeigen oder ausblenden willst.",
        optionAutocomplete = {true},
        embed = "Clan-Tag anzeigen")
public class ClanDisplayCommand extends ClanCommand {

    public ClanDisplayCommand() {}

    public ClanDisplayCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new ClanDisplayCommand(event);
    }

    @Override
    public boolean isEligible() {
        return clanExists() && userInClan(user.getUserId()) && clanTagSet();
    }

    @Override
    public boolean use() {
        String st1 = "ausgeblendet";
        if (event.getMember().getRoles().stream()
                .map(ISnowflake::getIdLong)
                .collect(Collectors.toList())
                .contains(clan.getRoleId())) {
            event.getGuild()
                    .removeRoleFromMember(event.getMember(), event.getGuild().getRoleById(clan.getRoleId()))
                    .queue();
        } else {
            event.getGuild()
                    .addRoleToMember(event.getMember(), event.getGuild().getRoleById(clan.getRoleId()))
                    .queue();
            st1 = "angezeigt";
        }
        Messenger.respond(
                event,
                EmbedFactory.successResponse(this, Messages.CLAN_DISPLAY_TAG_SUCCESS, clan.getName(), st1),
                false);
        return true;
    }
}
