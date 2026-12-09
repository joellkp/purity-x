package lang.executable.item.items.functional_items;

import constants.Constants;
import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.time.OffsetDateTime;
import java.util.List;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.time.Session;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;

@ItemProperties(name = "Ring", emote = "💍", description = " ", usable = true, sellValue = 5000.0, shopPrice = 10000.0)
public class Ring extends Item {

    private transient lang.User proposedUser;
    private transient User proposedUserD;
    private transient String proposeMessage;

    public Ring() {}

    public Ring(int amount) {
        super(amount);
    }

    public Ring(UseItemCommand command) {
        super(command);
        proposedUserD = event.getOptionsByName("user").isEmpty()
                ? null
                : event.getOption("user").getAsUser();
        proposedUser = server.getUsers().get(proposedUserD.getIdLong());
        proposeMessage = event.getOptionsByName("nachricht").isEmpty()
                ? null
                : event.getOption("nachricht").getAsString();
    }

    @Override
    public Item newInstance() {
        return new Ring();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new Ring(command);
    }

    @Override
    public boolean isEligible() {
        if (argsGiven()
                && command.userIsNotBot()
                && command.userIsNotSelf(proposedUser.getUserId())
                && isNotMarried(user, event.getUser())
                && isNotMarried(proposedUser, proposedUserD)
                && messageNotTooLong()) {
            return true;
        } else {
            if (command.getResponse() != null) {
                response = command.getResponse();
            }
            return false;
        }
    }

    @Override
    public boolean use() {
        response = EmbedFactory.propose(this, false);
        Messenger.respond(
                this,
                event,
                response,
                proposedUserD,
                false,
                List.of(ActionRowFactory.acceptButtons("Annehmen", "Ablehnen")),
                Session.ResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();
        if (newEvent.getButton().getId().startsWith("yes")) {
            if (isEligible()) {
                OffsetDateTime marriageDate = OffsetDateTime.now();
                user.setMarriedUserId(proposedUser.getUserId());
                proposedUser.setMarriedUserId(user.getUserId());
                user.setMarriageDate(marriageDate);
                proposedUser.setMarriageDate(marriageDate);
                response = EmbedFactory.marriage(this, marriageDate);

                Messenger.postEvent(
                        false,
                        null,
                        server,
                        EmbedFactory.event(
                                "Hochzeit",
                                Constants.MARRIAGE_EMOTES,
                                null,
                                Messages.Events.MARRIAGE,
                                event.getUser().getAsMention(),
                                proposedUserD.getAsMention(),
                                newEvent.getMessage().getJumpUrl()));
            }
        } else {
            response = EmbedFactory.propose(this, true);
        }

        Messenger.edit(
                newEvent,
                response,
                List.of(((ButtonInteractionEvent) session.getNewEvent())
                        .getMessage()
                        .getActionRows()
                        .get(0)
                        .asDisabled()));
        return true;
    }

    public boolean argsGiven() {
        if (proposedUserD != null && proposeMessage != null) {
            return true;
        }
        response = EmbedFactory.errorResponse(command, Messages.Errors.RING_WRONG_USAGE);
        return false;
    }

    public boolean isNotMarried(lang.User user, User userD) {
        if (user.getMarriedUserId() == 0) {
            return true;
        }
        response = EmbedFactory.errorResponse(command, Messages.Errors.ALREADY_MARRIED, userD.getAsMention());
        return false;
    }

    public boolean messageNotTooLong() {
        if (proposeMessage.length() <= 1000) {
            return true;
        }
        response = EmbedFactory.errorResponse(command, Messages.Errors.MESSAGE_TOO_LONG, 1000);
        return false;
    }

    public User getProposedUserD() {
        return proposedUserD;
    }

    public String getProposeMessage() {
        return proposeMessage;
    }
}
