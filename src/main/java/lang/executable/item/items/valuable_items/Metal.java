package lang.executable.item.items.valuable_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;

@ItemProperties(
        name = "Metall",
        alias = {"m", "metal"},
        emote = "⚙️", // ":nut_and_bolt:",
        description = " ",
        sellValue = 1.0,
        shopPrice = 1.0)
public class Metal extends Item {

    public Metal() {}

    public Metal(int amount) {
        super(amount);
    }

    public Metal(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new Metal();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new Metal(command);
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
