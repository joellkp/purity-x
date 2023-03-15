package lang.executable.item.items.functional_items;

import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import util.EmbedUtil;

import java.util.ArrayList;
import java.util.List;

@ItemProperties(
        name = "Weihnachts-Geschenk",
        alias = { "gift", "weihnachts geschenk", "christmas gift", "christmasgift" },
        emote = "<a:icon_400295:400295>",
        description = " ",
        usable = true,
        imageUrl = "https://example.invalid/resource/412"
)
public class ChristmasGift extends FunctionalItem {

    public ChristmasGift() {}

    public ChristmasGift(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new ChristmasGift();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new ChristmasGift(command);
    }

    @Override
    public boolean isEligible() {
        return userHasItemAmount(amount);
    }

    @Override
    public boolean use() {
        List<Item> itemList = new ArrayList<>(List.of(new Lootbox(amount * 25)));
        String itemString = EmbedUtil.itemsToStringFormatted(EmbedUtil.sortItemList(itemList), false);

        user.addItemsToInventory(itemList);
        user.removeItemFromInventory(new ChristmasGift(), amount - 1);

        Messenger.respond(event, EmbedFactory.violetEmbed(command, Constants.SPECIAL_EVENT_EMOTES, Messages.CHRISTMASGIFT_SUCCESS, null, event.getUser().getAsMention(), ChristmasGift.class.getAnnotation(ItemProperties.class).emote(), itemString), false);
        return true;
    }
}
