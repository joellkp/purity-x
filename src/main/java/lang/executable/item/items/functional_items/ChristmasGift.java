package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.event_items.EventBadge;
import lang.executable.item.items.self_items.ColorChooser1;
import util.EmbedUtil;

import java.util.ArrayList;
import java.util.List;

@ItemProperties(
        name = "Weihnachts-Geschenk",
        alias = { "gift", "weihnachts geschenk", "christmas gift", "christmasgift" },
        emote = "<a:icon_400295:400295>",
        description = " ",
        imageUrl = "https://example.invalid/resource/412"
)
public class ChristmasGift extends FunctionalItem {

    public ChristmasGift() {}

    public ChristmasGift(int amount) {
        super(amount);
    }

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
        List<Item> itemList = new ArrayList<>(List.of(new EventBadge.EventBadge1Christmas2021(1), new PinBox(amount), new Lootbox(amount * 5), new ColorChooser1(amount), new XpBoost(amount)));
        String itemString = EmbedUtil.itemsToStringFormatted(EmbedUtil.sortItemList(itemList), false);

        user.addItemsToInventory(itemList);
        user.removeItemFromInventory(new ChristmasGift(), amount - 1);

        Messenger.respond(event, EmbedFactory.violetEmbed(command, EmbedFactory.SPECIAL_EVENT_EMOTES, Messages.CHRISTMASGIFT_SUCCESS, null, event.getUser().getAsMention(), ChristmasGift.class.getAnnotation(ItemProperties.class).emote(), itemString), false);
        return true;
    }
}
