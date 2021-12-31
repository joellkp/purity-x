package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemFactory;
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

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

@ItemProperties(
        name = "Lootbox",
        alias = { "lb" },
        emote = "<:icon_400204:400204>", //":gift:",
        description = " ",
        sellValue = 0.0,
        shopPrice = 500.0,
        imageUrl = "https://example.invalid/resource/376"
)
public class Lootbox extends Item {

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
        return true;
    }

    private final transient static Map<ItemFactory, Double> itemChancesMap = new HashMap<>() {{
        put(new ColorChooser1(), 0.02);
        put(new ColorChooser2(), 0.005);
        put(new ImageLicenseBox(), 0.01);
        put(new ImagePermission(), 0.0005);
        put(new Pin(), 0.2);
        put(new PinBox(), 0.02);
        put(new GoldenPin(), 0.01);
        put(new ClanFounder(), 0.005);
        put(new Junk(), 0.5614);
        put(new Metal(), 0.1);
        put(new Jewelry(), 0.05);
        put(new QuarterLicense(), 0.0025);
        put(new QuarterExpansion(), 0.0001);
        put(new ProfileBorder(), 0.0005);
        put(new XpBoost(), 0.01);
        put(new Ring(), 0.005);
    }};
    private final transient static TreeMap<Double, ItemFactory> itemChancesTreeMap = new TreeMap<>();
    private final transient static Random random = new Random();

    public static void initializeItemTreeMap() {
        double total = 0.0d;
        for (var entry : itemChancesMap.entrySet()) {
            itemChancesTreeMap.put(total += entry.getValue(), entry.getKey());
        }
    }

    @Override
    public boolean use() {
        Item item = drawRandomItem();
        user.addItemToInventory(item, 1);
        String imageUrl = this.getClass().getAnnotation(ItemProperties.class).imageUrl();
        String imageUrl2 = "https://example.invalid/resource/377";

        MessageEmbed messageOne = EmbedFactory.violetEmbed(command, EmbedFactory.LOOTBOX_EMOTES, Messages.LOOTBOX_SUCCESS1, imageUrl, event.getUser().getAsMention(), Lootbox.class.getAnnotation(ItemProperties.class).emote());
        MessageEmbed messageTwo = EmbedFactory.violetEmbed(command, EmbedFactory.LOOTBOX_EMOTES, Messages.LOOTBOX_SUCCESS2, imageUrl2, event.getUser().getAsMention(), Lootbox.class.getAnnotation(ItemProperties.class).emote(), item.getClass().getAnnotation(ItemProperties.class).emote(), item.getClass().getAnnotation(ItemProperties.class).name());

        Messenger.respondWithoutQueue(event, messageOne).queue((reply) -> {
            reply.editOriginalEmbeds(messageTwo).queueAfter(2, TimeUnit.SECONDS);
                }
        );
        return true;
    }

    public static Item drawRandomItem() {
        return itemChancesTreeMap.ceilingEntry(random.nextDouble()).getValue().newInstance();
    }

}
