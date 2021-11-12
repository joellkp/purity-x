package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import lang.Server;
import lang.clans.Clan;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.awt.*;

@CommandProperties(
        names = "option_206",
        permissions = { Permissions.USER },
        description = "Setze oder ändere die Farbe deiner Clanrolle.",
        optionType = { OptionType.STRING },
        optionName = { "hex" },
        optionDesc = { "Farbe" },
        optionRequired = { true }
)
public class ClanSetRoleColorCommand extends ClanCommand {

    public ClanSetRoleColorCommand() {}

    public ClanSetRoleColorCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanSetRoleColorCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        String hex = event.getOptionsByName("hex").get(0).getAsString();
        Server server = Server.servers.get(event.getGuild().getIdLong());

        if(server.getClanIdMap().containsKey(event.getUser().getIdLong())) {

            Clan clan = server.getClanIdMap().get(event.getUser().getIdLong());
            if(clan.getRoleId() == 0) {
                event.replyEmbeds(EmbedFactory.embedNoClantagSet(event.getUser())).queue();
                return true;
            }

            if(hex.startsWith("#")) {
                try {
                    hex = hex.substring(0, 7);
                    Color color = Color.decode(hex);

                    event.getGuild().getRoleById(clan.getRoleId()).getManager().setColor(color).complete();

                    event.replyEmbeds(EmbedFactory.embedSetClanRoleColorSuccess(clan, event.getUser())).queue();

                } catch (Exception e) {
                    event.replyEmbeds(EmbedFactory.embedNoHexcode()).queue();
                }
            } else {
                event.replyEmbeds(EmbedFactory.embedNoHexcode()).queue();
            }
        } else {
            event.replyEmbeds(EmbedFactory.embedNotOwnClan(event.getUser())).queue();
        }

        return true;
    }

    @Override
    public void reply() {

    }
}
