package lang.executable.item.items.valuable_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;

@ItemProperties(
        name = "Schmuck",
        alias = {"s", "jewelry"},
        emote = "💎",
        description = " ",
        sellValue = 1.0,
        shopPrice = 1.0)
public class Jewelry extends Item {

    public Jewelry() {}

    public Jewelry(int amount) {
        super(amount);
    }

    public Jewelry(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new Jewelry();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new Jewelry(command);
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
}
