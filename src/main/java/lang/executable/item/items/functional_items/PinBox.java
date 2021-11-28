package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;

@ItemProperties(
        name = "Pinbox",
        alias = { "pbox" },
        emote = "value_267",
        description = " ",
        sellValue = 100.0,
        shopPrice = 500.0
)
public class PinBox extends FunctionalItem {

    public PinBox() {}

    public PinBox(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new PinBox();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new PinBox(command);
    }

    @Override
    public boolean isEligible() {
        return userHasItemAmount(amount);
    }

    @Override
    public boolean use() {
        user.addItemToInventory(new Pin(), 10 * amount);
        user.removeItemFromInventory(new PinBox(), amount - 1);
        Messenger.respond(event, EmbedFactory.successResponse(command, Messages.PINBOX_SUCCESS, amount, 10 * amount), false);
        return true;
    }
}
