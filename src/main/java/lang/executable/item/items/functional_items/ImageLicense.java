package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;

@ItemProperties(
        name = "Medienlizenz",
        alias = {"ml", "medialicense", "medienlizenz"},
        emote = "🖼️",
        description = " ",
        sellValue = 100.0,
        shopPrice = 250.0)
public class ImageLicense extends Item {

    public ImageLicense() {}

    public ImageLicense(int amount) {
        super(amount);
    }

    public ImageLicense(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new ImageLicense();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new ImageLicense(command);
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
