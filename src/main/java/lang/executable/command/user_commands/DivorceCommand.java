package lang.executable.command.user_commands;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.User;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import util.UserUtil;

@CommandProperties(
        names = "divorce",
        permissions = Permissions.USER,
        description = "Beende deine aktuelle Ehe.",
        embed = "Scheidungsantrag"
)
public class DivorceCommand extends UserCommand {

    private User marriedUser = null;
    private net.dv8tion.jda.api.entities.User marriedUserD = null;

    public DivorceCommand() {}

    public DivorceCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new DivorceCommand(event);
    }

    @Override
    public boolean isEligible() {
        if(!userIsMarried()) {
            return false;
        }
        marriedUser = server.getUsers().get(user.getMarriedUserId());
        marriedUserD = event.getGuild().retrieveMemberById(user.getMarriedUserId()).complete().getUser();
        return true;
    }

    @Override
    public boolean use() {
        MessageEmbed embed = EmbedFactory.askResponse(this, Messages.DIVORCE_QUESTION, marriedUserD.getAsMention(), UserUtil.getEuropeanDate(user.getMarriageDate()));
        Messenger.respond(this, event, embed, ActionRowFactory.acceptButtons("Bestätigen", null), SessionResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();

        if(newEvent.getButton().getId().startsWith("y")) {
            user.setMarriedUserId(0);
            user.setMarriageDate(null);
            marriedUser.setMarriedUserId(0);
            marriedUser.setMarriageDate(null);

            Messenger.edit((ButtonClickEvent) session.getNewEvent(),
                    EmbedFactory.successResponse(this, Messages.DIVORCE_SUCCESS),
                    ActionRowFactory.disableButtons(((ButtonClickEvent) session.getNewEvent()).getMessage().getActionRows().get(0)));

        } else {
            Messenger.edit((ButtonClickEvent) session.getNewEvent(),
                    EmbedFactory.cancelResponse(this),
                    ActionRowFactory.disableButtons(((ButtonClickEvent) session.getNewEvent()).getMessage().getActionRows().get(0)));
        }
        return true;
    }
}
