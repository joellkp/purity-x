package lang.executable.item.items.clan_items;

import io.messenger.*;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;

@ItemProperties(
        name = "Quartierausbau",
        alias = { "quarterexpansion", "quex" },
        emote = "<:icon_400200:400200>",
        description = " ",
        sellValue = 10000.0,
        shopPrice = 50000.0,
        imageUrl = "https://example.invalid/resource/369"
)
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
        if(clanCommand.clanExists()
                && clanCommand.userOwnsClan(user.getUserId())
                && usedQuarterLicense()
                && notAlreadyUsed()) {
            return true;
        } else {
            if(clanCommand.getResponse() != null) {
                response = clanCommand.getResponse();
            }
            return false;
        }
    }

    @Override
    public boolean use() {
        Messenger.respond(this, event, EmbedFactory.askResponse(command, Messages.QUARTEREXPANSION_QUESTION, QuarterExpansion.class.getAnnotation(ItemProperties.class).emote(), clanCommand.getClan().getName()), ActionRowFactory.acceptButtons("Benutzen", null), SessionResponseType.BUTTON);
        return false;
    }

    @Override
    public boolean state_0() {
        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();

        if(newEvent.getButton().getId().startsWith("y") && isEligible()) {
            clanCommand.getClan().setUserLimit(25);

            response = EmbedFactory.successResponse(command, Messages.QUARTEREXPANSION_SUCCESS, QuarterExpansion.class.getAnnotation(ItemProperties.class).emote(), clanCommand.getClan().getName());
            user.removeItemFromInventory(new QuarterExpansion(), 1);
            Messenger.postEvent(false, null, server, EmbedFactory.event("Clanquartier Erweiterung", null, QuarterExpansion.class.getAnnotation(ItemProperties.class).imageUrl(), EventMessages.CLANQUARTEREXPANSION, clanCommand.getClan().getName(), QuarterExpansion.class.getAnnotation(ItemProperties.class).emote(), newEvent.getMessage().getJumpUrl()));

        } else {
            response = EmbedFactory.cancelResponse(command);
        }

        ActionRow buttons = ActionRowFactory.disableButtons(ActionRowFactory.acceptButtons("Benutzen", "Abbrechen"));
        Messenger.edit(newEvent, response, buttons);
        return true;
    }

    public boolean usedQuarterLicense() {
        if(clanCommand.getClan().getUserLimit() != 5) {
            return true;
        }
        response = EmbedFactory.errorResponse(command, ErrorMessages.QUARTERLICENSE_NOT_USED, clanCommand.getClan().getName());
        return false;
    }

    public boolean notAlreadyUsed() {
        if(clanCommand.getClan().getUserLimit() != 25) {
            return true;
        }
        response = EmbedFactory.errorResponse(command, ErrorMessages.QUARTEREXPANSION_ALREADY_USED, clanCommand.getClan().getName());
        return false;
    }
}
