package lang.executable.command.user_commands;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.List;
import lang.User;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Session;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;

@CommandProperties(
        names = "divorce",
        permissions = Executable.Permissions.USER,
        description = "Beende deine aktuelle Ehe.",
        embed = "Scheidungsantrag")
public class DivorceCommand extends UserCommand {

    private User marriedUser = null;
    private net.dv8tion.jda.api.entities.User marriedUserD = null;

    public DivorceCommand() {}

    public DivorceCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new DivorceCommand(event);
    }

    @Override
    public boolean isEligible() {
        if (!userIsMarried()) {
            return false;
        }
        marriedUser = server.getUsers().get(user.getMarriedUserId());
        marriedUserD = event.getGuild()
                .retrieveMemberById(user.getMarriedUserId())
                .complete()
                .getUser();
        return true;
    }

    @Override
    public boolean use() {
        MessageEmbed embed = EmbedFactory.askResponse(
                this,
                Messages.DIVORCE_QUESTION,
                marriedUserD.getAsMention(),
                user.getMarriageDate().toEpochSecond());
        Messenger.respond(
                this,
                event,
                embed,
                List.of(ActionRowFactory.acceptButtons("Bestätigen", null)),
                Session.ResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();

        if (newEvent.getButton().getId().startsWith("y")) {
            user.setMarriedUserId(0);
            user.setMarriageDate(null);
            marriedUser.setMarriedUserId(0);
            marriedUser.setMarriageDate(null);

            Messenger.edit(
                    (ButtonInteractionEvent) session.getNewEvent(),
                    EmbedFactory.successResponse(this, Messages.DIVORCE_SUCCESS),
                    List.of(((ButtonInteractionEvent) session.getNewEvent())
                            .getMessage()
                            .getActionRows()
                            .get(0)
                            .asDisabled()));

        } else {
            Messenger.edit(
                    (ButtonInteractionEvent) session.getNewEvent(),
                    EmbedFactory.cancelResponse(this),
                    List.of(((ButtonInteractionEvent) session.getNewEvent())
                            .getMessage()
                            .getActionRows()
                            .get(0)
                            .asDisabled()));
        }
        return true;
    }
}
