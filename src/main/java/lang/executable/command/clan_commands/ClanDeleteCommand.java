package lang.executable.command.clan_commands;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.List;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Session;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "clandelete",
        permissions = Executable.Permissions.USER,
        description = "Lösche deinen Clan mitsamt der Clanrolle, Tag und Channel.",
        optionType = {OptionType.STRING},
        optionName = {"clan"},
        optionDesc = {"[ADMIN] Clan"},
        optionRequired = {false},
        embed = "Clanlöschung")
public class ClanDeleteCommand extends ClanCommand {

    public ClanDeleteCommand() {}

    public ClanDeleteCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new ClanDeleteCommand(event);
    }

    @Override
    public boolean isEligible() {
        if (user.getPermissions().contains(Permissions.ADMIN)) {
            return true;
        }

        return userOwnsClan(user.getUserId());
    }

    @Override
    public boolean use() {
        MessageEmbed embed = EmbedFactory.askResponse(this, Messages.CLAN_DELETE_QUESTION, clan.getName());
        Messenger.respond(
                this,
                event,
                embed,
                List.of(ActionRowFactory.acceptButtons("Abbrechen", "Löschen")),
                Session.ResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();
        if (newEvent.getButton().getId().startsWith("n")) {
            clan.delete(server);
            Messenger.edit(
                    newEvent,
                    EmbedFactory.successResponse(this, Messages.CLAN_DELETE_SUCCESS, clan.getName()),
                    List.of(newEvent.getMessage().getActionRows().get(0).asDisabled()));
        } else {
            Messenger.edit(
                    newEvent,
                    EmbedFactory.cancelResponse(this),
                    List.of(newEvent.getMessage().getActionRows().get(0).asDisabled()));
        }
        return true;
    }
}
