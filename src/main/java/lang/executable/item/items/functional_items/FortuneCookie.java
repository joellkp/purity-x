package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.event_items.EventBadge;

@ItemProperties(
        name = "Glückskeks",
        alias = { "fortunecookie" },
        emote = "<:icon_400196:400196>",
        description = " ",
        imageUrl = "https://example.invalid/resource/371"
)
public class FortuneCookie extends FunctionalItem {

    public FortuneCookie() {}

    public FortuneCookie(int amount) {
        super(amount);
    }

    public FortuneCookie(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new FortuneCookie();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new FortuneCookie(command);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if(user.getItemAmount(new EventBadge.EventBadge2NewYear2022()) == 0) {
            user.addItemToInventory(new EventBadge.EventBadge2NewYear2022(), 1);
        }

        Messenger.respond(event, EmbedFactory.successResponse(command, Messages.IMAGELICENSEBOX_SUCCESS, amount, ImageLicenseBox.class.getAnnotation(ItemProperties.class).emote(), 5 * amount, ImageLicense.class.getAnnotation(ItemProperties.class).emote()), false);
        return true;
    }
}
