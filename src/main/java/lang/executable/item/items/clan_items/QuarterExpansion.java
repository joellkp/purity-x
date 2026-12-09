package lang.executable.item.items.clan_items;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.List;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.time.Session;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;

@ItemProperties(
        name = "Quartierausbau",
        alias = {"quarterexpansion", "quex"},
        emote = "🏠",
        description = " ",
        usable = true,
        sellValue = 10000.0,
        shopPrice = 100000.0)
public class QuarterExpansion extends ClanItem {

    public QuarterExpansion() {}

    public QuarterExpansion(int amount) {
        super(amount);
    }

    public QuarterExpansion(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new QuarterExpansion();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new QuarterExpansion(command);
    }

    @Override
    public boolean isEligible() {
        if (clanCommand.clanExists()
                && clanCommand.userOwnsClan(user.getUserId())
                && clanCommand.usedQuarterLicense()
                && notAlreadyUsed()) {
            return true;
        } else {
            if (clanCommand.getResponse() != null) {
                response = clanCommand.getResponse();
            }
            return false;
        }
    }

    @Override
    public boolean use() {
        Messenger.respond(
                this,
                event,
                EmbedFactory.askResponse(
                        command,
                        Messages.QUARTEREXPANSION_QUESTION,
                        Item.emoji(QuarterExpansion.class),
                        clanCommand.getClan().getName()),
                List.of(ActionRowFactory.acceptButtons("Benutzen", null)),
                Session.ResponseType.BUTTON);
        return false;
    }

    @Override
    public boolean state_0() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();

        if (newEvent.getButton().getId().startsWith("y") && isEligible()) {
            clanCommand.getClan().setUserLimit(25);

            response = EmbedFactory.successResponse(
                    command,
                    Messages.QUARTEREXPANSION_SUCCESS,
                    Item.emoji(QuarterExpansion.class),
                    clanCommand.getClan().getName());
            user.removeItemFromInventory(new QuarterExpansion(), 1);
            Messenger.postEvent(
                    false,
                    null,
                    server,
                    EmbedFactory.event(
                            "Clanquartier Erweiterung",
                            null,
                            Item.imageUrl(QuarterExpansion.class),
                            Messages.Events.CLANQUARTEREXPANSION,
                            clanCommand.getClan().getName(),
                            Item.emoji(QuarterExpansion.class),
                            newEvent.getMessage().getJumpUrl()));

        } else {
            response = EmbedFactory.cancelResponse(command);
        }

        Messenger.edit(
                newEvent,
                response,
                List.of(newEvent.getMessage().getActionRows().get(0)));
        return true;
    }

    public boolean notAlreadyUsed() {
        if (clanCommand.getClan().getUserLimit() != 25) {
            return true;
        }
        response = EmbedFactory.errorResponse(
                command,
                Messages.Errors.QUARTEREXPANSION_ALREADY_USED,
                clanCommand.getClan().getName());
        return false;
    }
}
