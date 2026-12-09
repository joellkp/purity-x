package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.User;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.message.react.MessageReactionAddEvent;

@ItemProperties(
        name = "Goldener Pin",
        alias = {"gpin", "golden pin", "ping", "goldpin", "goldenpin"},
        emote = "🌟",
        description = " ",
        sellValue = 2000.0,
        shopPrice = 2500.0)
public class GoldenPin extends Item {

    public GoldenPin() {}

    public GoldenPin(int amount) {
        super(amount);
    }

    public GoldenPin(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new GoldenPin();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new GoldenPin(command);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Messenger.respond(
                event,
                EmbedFactory.errorResponse(
                        command,
                        Messages.Errors.ITEM_NOT_USABLE,
                        Item.emoji(this.getClass()),
                        this.getClass().getAnnotation(ItemProperties.class).name()),
                true);
        return false;
    }

    public void handleAddReaction(MessageReactionAddEvent event, User user) {
        if (user.getItemAmount(new GoldenPin()) >= 1) {
            user.removeItemFromInventory(new GoldenPin(), 1);
            Pin.repostHighlightInChannel(event, true);
        } else {
            event.getReaction().removeReaction(event.getUser()).queue();
        }
    }
}
