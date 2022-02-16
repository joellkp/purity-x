package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import io.messenger.ErrorMessages;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.awt.*;

@CommandProperties(
        names = "clanfarbe",
        permissions = Permissions.USER,
        description = "Setze oder ändere die Farbe deiner Clanrolle.",
        optionType = OptionType.STRING,
        optionName = "hex",
        optionDesc = "Der 6-stellige Hexcode, dessen Farbe die Clanrolle haben soll. MUSS mit einem '#' beginnen!",
        optionRequired = true,
        embed = "Clantag-Farbe Änderung"
)
public class ClanSetRoleColorCommand extends ClanCommand {

    private String hex = null;
    private Color color = null;

    public ClanSetRoleColorCommand() {}

    public ClanSetRoleColorCommand(SlashCommandEvent event) {
        super(event);
        hex = event.getOptionsByName("hex").get(0).getAsString();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanSetRoleColorCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userOwnsClan(user.getUserId())
                && clanTagSet()
                && usedQuarterLicense()
                && isHexCode();
    }

    @Override
    public boolean use() {
        Role clanRole = event.getGuild().getRoleById(clan.getRoleId());
        clanRole.getManager().setColor(color).complete();
        Messenger.respond(event, EmbedFactory.successResponse(this, Messages.CLAN_TAG_COLOR_SUCCESS, clanRole.getAsMention(), clan.getName()), false);

        return true;
    }

    public boolean clanTagSet() {
        if(clan.getTag() != null) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.CLAN_TAG_NOT_SET, clan.getName());
        return false;
    }

    public boolean isHexCode() {
        try {
            if (hex.startsWith("#") && hex.length() == 7) {
                color = Color.decode(hex);
                return true;
            }
        } catch (Exception ignored) {
            response = EmbedFactory.errorResponse(this, ErrorMessages.INVALID_HEX);
            return false;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.INVALID_HEX);
        return false;
    }
}
