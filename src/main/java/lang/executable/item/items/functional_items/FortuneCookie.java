package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.event_items.EventBadge;
import net.dv8tion.jda.api.entities.MessageEmbed;
import util.EmbedUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@ItemProperties(
        name = "Glückskeks",
        alias = { "fortunecookie" },
        emote = "<:icon_400301:400301>",
        description = " ",
        imageUrl = "https://example.invalid/resource/415"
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

    private final transient static List<String> sayingList = new ArrayList<>();
    private final transient static Random random = new Random();
    static {
        sayingList.add("Hinweis 416");
        sayingList.add("Hinweis 417");
        sayingList.add("Hinweis 418");
        sayingList.add("Hinweis 419");
        sayingList.add("Hinweis 420");
        sayingList.add("Hinweis 421");
        sayingList.add("Hinweis 422");
        sayingList.add("Hinweis 423");
        sayingList.add("Hinweis 424");
        sayingList.add("Hinweis 425");
        sayingList.add("Hinweis 426");
        sayingList.add("Hinweis 427");
        sayingList.add("Hinweis 428");
        sayingList.add("Hinweis 429");
        sayingList.add("Hinweis 430");
        sayingList.add("Hinweis 431");
        sayingList.add("Hinweis 432");
        sayingList.add("Hinweis 433");
        sayingList.add("Hinweis 434" +
                "Hinweis 435" +
                "Hinweis 436" +
                "Hinweis 437");
        sayingList.add("Hinweis 438");
        sayingList.add("Hinweis 439");
        sayingList.add("Hinweis 440");
        sayingList.add("Hinweis 441");
        sayingList.add("Hinweis 442");
        sayingList.add("Hinweis 443");
        sayingList.add("Hinweis 444");
    }

    @Override
    public boolean use() {
        String saying = pickRandomSaying();
        String imageUrl = this.getClass().getAnnotation(ItemProperties.class).imageUrl();
        String imageUrl2 = "https://example.invalid/resource/445";
        List<Item> itemList = new ArrayList<>(List.of(new EventBadge.EventBadge2NewYear2022(1), new Lootbox(amount * 3)));
        String itemString = EmbedUtil.itemsToStringFormatted(EmbedUtil.sortItemList(itemList), false);

        if(user.getUserId() == 400116L) {
            saying = "option_446";
            imageUrl2 = "https://example.invalid/resource/447";
        }

        MessageEmbed messageOne = EmbedFactory.violetEmbed(command, EmbedFactory.SPECIAL_EVENT_EMOTES, Messages.FORTUNE_COOKIE_1, imageUrl, event.getUser().getAsMention(), this.getClass().getAnnotation(ItemProperties.class).emote());
        MessageEmbed messageTwo = EmbedFactory.violetEmbed(command, EmbedFactory.SPECIAL_EVENT_EMOTES, Messages.FORTUNE_COOKIE_2, imageUrl2, event.getUser().getAsMention(), this.getClass().getAnnotation(ItemProperties.class).emote(), saying, itemString);

        Messenger.respondWithoutQueue(event, messageOne).queue((reply) -> {
                    reply.editOriginalEmbeds(messageTwo).queueAfter(2, TimeUnit.SECONDS);
                }
        );
        user.addItemsToInventory(itemList);
        return true;
    }

    public static String pickRandomSaying() {
        return sayingList.get(random.nextInt(sayingList.size()));
    }
}
