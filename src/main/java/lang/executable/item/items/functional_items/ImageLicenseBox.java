package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;

@ItemProperties(
        name = "value_391",
        alias = { "option_393", "imagelicensebox" },
        emote = "<:icon_400193:400193>",
        description = " ",
        sellValue = 500.0,
        shopPrice = 2000.0,
        imageUrl = "https://example.invalid/resource/373"
)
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
        Messenger.respond(event, EmbedFactory.successResponse(command, Messages.IMAGELICENSEBOX_SUCCESS, amount, ImageLicenseBox.class.getAnnotation(ItemProperties.class).emote(), 5 * amount, ImageLicense.class.getAnnotation(ItemProperties.class).emote()), false);
        return true;
    }
}
