package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;

@ItemProperties(
        name = "Pinbox",
        alias = { "pbox", "pin-box" },
        emote = "<:icon_400193:400193>",
        description = " ",
        usable = true,
        sellValue = 100.0,
        shopPrice = 500.0,
        imageUrl = "https://example.invalid/resource/373"
)
public class PinBox extends FunctionalItem {

    public PinBox() {}

    public PinBox(int amount) {
        super(amount);
    }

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
        Messenger.respond(event, EmbedFactory.successResponse(command, Messages.PINBOX_SUCCESS, amount, PinBox.class.getAnnotation(ItemProperties.class).emote(), 10 * amount, Pin.class.getAnnotation(ItemProperties.class).emote()), false);
        return true;
    }
}
