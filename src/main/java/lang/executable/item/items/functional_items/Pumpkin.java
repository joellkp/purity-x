package lang.executable.item.items.functional_items;

import constants.BotConfig;
import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.event_items.EventBadge;
import net.dv8tion.jda.api.entities.MessageEmbed;
import util.EmbedUtil;

@ItemProperties(
        name = "Kürbis",
        alias = {"pumpkin", "kuerbis"},
        emote = "🎃",
        description = " ",
        usable = true)
public class Pumpkin extends FunctionalItem {

    public Pumpkin() {}

    public Pumpkin(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new Pumpkin();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new Pumpkin(command);
    }

    @Override
    public boolean isEligible() {
        return userHasItemAmount(amount);
    }

    @Override
    public boolean use() {
        String imageUrl = Item.imageUrl(this.getClass());
        String imageUrl2 = BotConfig.text("image.item.Pumpkin.opened", null);
        List<Item> itemList = new ArrayList<>(List.of(
                new EventBadge.EventBadge2Halloween2022(1),
                new ImageLicenseBox(amount * 2),
                new Lootbox(amount * 5),
                new XpBoost(amount * 3),
                new Steroids(amount)));
        String itemString = EmbedUtil.itemsToStringFormatted(EmbedUtil.sortItemList(itemList), false);

        MessageEmbed messageOne = EmbedFactory.violetEmbed(
                command,
                Constants.SPECIAL_EVENT_EMOTES,
                Messages.PUMPKIN_1,
                imageUrl,
                event.getUser().getAsMention(),
                Item.emoji(this.getClass()));
        MessageEmbed messageTwo = EmbedFactory.violetEmbed(
                command,
                Constants.SPECIAL_EVENT_EMOTES,
                Messages.PUMPKIN_2,
                imageUrl2,
                event.getUser().getAsMention(),
                Item.emoji(this.getClass()),
                itemString,
                Constants.CURRENCY_EMOTE);

        Messenger.respondWithoutQueue(event, messageOne).queue((reply) -> {
            reply.editOriginalEmbeds(messageTwo).queueAfter(2, TimeUnit.SECONDS);
        });
        user.addItemsToInventory(itemList);
        user.setBalance(user.getBalance() + (2500.0 * amount));
        user.removeItemFromInventory(new Pumpkin(), amount - 1);
        return true;
    }
}
