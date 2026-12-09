package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;

@ItemProperties(
        name = "Medienlizenz-Box",
        alias = {"medienlizenzbox", "medialicensebox", "mrbox"},
        emote = "🖼️",
        description = " ",
        usable = true,
        sellValue = 500.0,
        shopPrice = 1000.0)
public class ImageLicenseBox extends FunctionalItem {

    public ImageLicenseBox() {}

    public ImageLicenseBox(int amount) {
        super(amount);
    }

    public ImageLicenseBox(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new ImageLicenseBox();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new ImageLicenseBox(command);
    }

    @Override
    public boolean isEligible() {
        return userHasItemAmount(amount);
    }

    @Override
    public boolean use() {
        user.addItemToInventory(new ImageLicense(), 5 * amount);
        user.removeItemFromInventory(new ImageLicenseBox(), amount - 1);
        Messenger.respond(
                event,
                EmbedFactory.successResponse(
                        command,
                        Messages.IMAGELICENSEBOX_SUCCESS,
                        amount,
                        Item.emoji(ImageLicenseBox.class),
                        5 * amount,
                        Item.emoji(ImageLicense.class)),
                false);
        return true;
    }
}
