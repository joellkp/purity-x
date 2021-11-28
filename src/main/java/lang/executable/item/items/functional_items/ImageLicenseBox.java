package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;

@ItemProperties(
        name = "value_264",
        alias = { "value_265", "option_266", "imagelicensebox" },
        emote = "value_267",
        description = " ",
        sellValue = 500.0,
        shopPrice = 2000.0
)
public class ImageLicenseBox extends FunctionalItem {

    private int amount = 1;

    public ImageLicenseBox() {}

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
        Messenger.respond(event, EmbedFactory.successResponse(command, Messages.IMAGELICENSEBOX_SUCCESS, amount, 5 * amount), false);
        return true;
    }
}
