package lang.executable.item.items.functional_items;

import constants.BotConfig;
import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.event_items.EventBadge;
import net.dv8tion.jda.api.entities.MessageEmbed;
import util.EmbedUtil;

@ItemProperties(
        name = "Glückskeks",
        alias = {"fortunecookie"},
        emote = "🥠",
        description = " ",
        usable = true)
public class FortuneCookie extends FunctionalItem {

    public FortuneCookie() {}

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

    private static final List<String> SAYINGS = List.of(
            BotConfig.text("fortune.1", "Heute lohnt sich ein neuer Versuch."),
            BotConfig.text("fortune.2", "Gemeinsam fällt der nächste Schritt leichter."),
            BotConfig.text("fortune.3", "Eine kleine Entdeckung wartet auf dich."));
    private static final Random random = new Random();

    @Override
    public boolean use() {
        String saying = pickRandomSaying();
        String imageUrl = Item.imageUrl(this.getClass());
        String imageUrl2 = BotConfig.text("image.item.FortuneCookie.opened", null);
        List<Item> itemList =
                new ArrayList<>(List.of(new EventBadge.EventBadge2NewYear2022(1), new Lootbox(amount * 3)));
        String itemString = EmbedUtil.itemsToStringFormatted(EmbedUtil.sortItemList(itemList), false);

        MessageEmbed messageOne = EmbedFactory.violetEmbed(
                command,
                Constants.SPECIAL_EVENT_EMOTES,
                Messages.FORTUNE_COOKIE_1,
                imageUrl,
                event.getUser().getAsMention(),
                Item.emoji(this.getClass()));
        MessageEmbed messageTwo = EmbedFactory.violetEmbed(
                command,
                Constants.SPECIAL_EVENT_EMOTES,
                Messages.FORTUNE_COOKIE_2,
                imageUrl2,
                event.getUser().getAsMention(),
                Item.emoji(this.getClass()),
                saying,
                itemString);

        Messenger.respondWithoutQueue(event, messageOne).queue((reply) -> {
            reply.editOriginalEmbeds(messageTwo).queueAfter(2, TimeUnit.SECONDS);
        });
        user.addItemsToInventory(itemList);
        return true;
    }

    public static String pickRandomSaying() {
        return SAYINGS.get(random.nextInt(SAYINGS.size()));
    }
}
