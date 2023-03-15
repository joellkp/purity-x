package lang.executable.item.items.functional_items;

import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.event_items.EventBadge;
import lang.executable.item.items.self_items.ProfileBorder;
import util.EmbedUtil;

import java.util.ArrayList;
import java.util.List;

@ItemProperties(
        name = "Jubiläumsorb",
        alias = { "orb" },
        emote = "<:icon_400115:400115>",
        description = " ",
        usable = true,
        imageUrl = "https://example.invalid/resource/485"
)
public class AnniversaryOrb extends FunctionalItem {

    public AnniversaryOrb() {}

    public AnniversaryOrb(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new AnniversaryOrb();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new AnniversaryOrb(command);
    }

    @Override
    public boolean isEligible() {
        return userHasItemAmount(amount);
    }

    @Override
    public boolean use() {
        List<Item> itemList = new ArrayList<>(List.of(new EventBadge.EventBadge4Anniv1(1), new ProfileBorder(amount),
                new ImageLicenseBox(amount * 2), new XpBoost(amount * 7), new Steroids(amount)));
        String itemString = EmbedUtil.itemsToStringFormatted(EmbedUtil.sortItemList(itemList), false);

        Messenger.respond(event, EmbedFactory.violetEmbed(command, Constants.SPECIAL_EVENT_EMOTES, Messages.ORB_SUCCESS,
                this.getClass().getAnnotation(ItemProperties.class).imageUrl(), event.getUser().getAsMention(),
                AnniversaryOrb.class.getAnnotation(ItemProperties.class).emote(), itemString, Constants.CURRENCY_EMOTE, Constants.HEART_EMOTE), false);

        user.addItemsToInventory(itemList);
        user.setBalance(user.getBalance() + (3650.0 * amount));
        user.removeItemFromInventory(new AnniversaryOrb(), amount - 1);
        return true;
    }
}
