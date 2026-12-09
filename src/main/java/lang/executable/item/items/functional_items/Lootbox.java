package lang.executable.item.items.functional_items;

import constants.BotConfig;
import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import lang.PurityBot;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemFactory;
import lang.executable.item.ItemHandler;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.clan_items.ClanFounder;
import lang.executable.item.items.clan_items.QuarterExpansion;
import lang.executable.item.items.clan_items.QuarterLicense;
import lang.executable.item.items.self_items.ColorChooser1;
import lang.executable.item.items.self_items.ColorChooser2;
import lang.executable.item.items.self_items.ProfileBorder;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import net.dv8tion.jda.api.entities.MessageEmbed;
import util.EmbedUtil;

@ItemProperties(
        name = "Lootbox",
        alias = {"lb"},
        emote = "🎁", // ":gift:",
        description = " ",
        usable = true,
        sellValue = 0.0,
        shopPrice = 500.0)
public class Lootbox extends FunctionalItem {

    public Lootbox() {}

    public Lootbox(int amount) {
        super(amount);
    }

    public Lootbox(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new Lootbox();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new Lootbox(command);
    }

    @Override
    public boolean isEligible() {
        return userHasItemAmount(amount);
    }

    public static final transient Map<ItemFactory, Double> itemChancesMap = new HashMap<>() {
        {
            put(new ColorChooser1(), 0.02);
            put(new ColorChooser2(), 0.005);
            put(new ImageLicenseBox(), 0.01);
            put(new ImagePermission(), 0.0005);
            put(new Pin(), 0.2);
            put(new PinBox(), 0.02);
            put(new GoldenPin(), 0.01);
            put(new ClanFounder(), 0.005);
            put(new Junk(), 0.5364);
            put(new Metal(), 0.1);
            put(new Jewelry(), 0.05);
            put(new QuarterLicense(), 0.0025);
            put(new QuarterExpansion(), 0.0001);
            put(new ProfileBorder(), 0.0005);
            put(new Steroids(), 0.025);
            put(new XpBoost(), 0.01);
            put(new Ring(), 0.005);
        }
    };
    public static final transient TreeMap<Double, ItemFactory> itemChancesTreeMap = new TreeMap<>();
    public static final transient Random random = new Random();

    public static void initializeItemTreeMap() {
        double total = 0.0d;
        for (var entry : itemChancesMap.entrySet()) {
            itemChancesTreeMap.put(total += entry.getValue(), entry.getKey());
        }
    }

    @Override
    public boolean use() {
        Map<Class, Integer> itemMap = new HashMap<>();
        List<Item> itemList = new ArrayList<>();

        PurityBot.stats.addAmountLootboxOpened(amount);

        for (int i = 0; i < amount; i++) {
            Item item = drawRandomItem();
            if (itemMap.containsKey(item.getClass())) {
                int am = itemMap.get(item.getClass());
                itemMap.remove(item.getClass());
                itemMap.put(item.getClass(), am + 1);
            } else {
                itemMap.put(item.getClass(), 1);
            }
        }

        for (Class cl : itemMap.keySet()) {
            Item item = ItemHandler.makeItem(cl.getSimpleName().toLowerCase());
            item.setAmount(itemMap.get(item.getClass()));
            itemList.add(item);
        }

        user.addItemsToInventory(itemList);
        user.removeItemFromInventory(new Lootbox(), amount - 1);

        String itemString = EmbedUtil.itemsToStringFormatted(EmbedUtil.sortItemList(itemList), false);
        String imageUrl = Item.imageUrl(Lootbox.class);
        MessageEmbed messageOne = EmbedFactory.violetEmbed(
                command,
                Constants.LOOTBOX_EMOTES,
                Messages.LOOTBOX_SUCCESS1,
                imageUrl,
                event.getUser().getAsMention(),
                amount,
                Item.emoji(Lootbox.class));
        String imageUrl2 = BotConfig.text("image.item.Lootbox.opened", null);
        MessageEmbed messageTwo = EmbedFactory.violetEmbed(
                command,
                Constants.LOOTBOX_EMOTES,
                Messages.LOOTBOX_SUCCESS2,
                imageUrl2,
                event.getUser().getAsMention(),
                amount,
                Item.emoji(Lootbox.class),
                itemString);

        Messenger.respondWithoutQueue(event, messageOne).queue((reply) -> {
            reply.editOriginalEmbeds(messageTwo).queueAfter(2, TimeUnit.SECONDS);
        });
        return true;
    }

    public static Item drawRandomItem() {
        return itemChancesTreeMap.ceilingEntry(random.nextDouble()).getValue().newInstance();
    }
}
