package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import lang.executable.item.Item;
import lang.executable.item.ItemFactory;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.clan_items.ClanFounder;
import lang.executable.item.items.clan_items.QuarterExpansion;
import lang.executable.item.items.clan_items.QuarterLicense;
import lang.executable.item.items.self_items.ColorChooser1;
import lang.executable.item.items.self_items.ColorChooser2;
import lang.executable.item.items.self_items.ColorChooser3;
import lang.executable.item.items.self_items.ProfileBorder;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

import java.util.*;

@ItemProperties(
        name = "Lootbox",
        alias = { "lb" },
        emote = "value_276",
        description = " ",
        sellValue = 0.0,
        shopPrice = 500.0
)
public class Lootbox extends Item {

    public Lootbox() {}

    public Lootbox(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new Lootbox();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new Lootbox(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    public static Map<ItemFactory, Double> itemChancesMap = new HashMap<>() {{
        put(new ColorChooser1(), 0.02);
        put(new ColorChooser2(), 0.005);
        put(new ColorChooser3(), 0.05);
        put(new ImageLicenseBox(), 0.01);
        put(new ImagePermission(), 0.0005);
        put(new Pin(), 0.1);
        put(new PinBox(), 0.02);
        put(new GoldenPin(), 0.01);
        put(new ClanFounder(), 0.01);
        put(new Junk(), 0.5014);
        put(new Metal(), 0.2);
        put(new Jewelry(), 0.05);
        put(new QuarterLicense(), 0.0025);
        put(new QuarterExpansion(), 0.0001);
        put(new ProfileBorder(), 0.0005);
        put(new XpBoost(), 0.01);
        put(new Ring(), 0.01);
    }};

    public static TreeMap<Double, ItemFactory> itemChancesTreeMap = new TreeMap<>();
    private static Random random = new Random();

    public static void initializeItemTreeMap() {
        double total = 0.0d;
        for (var entry : itemChancesMap.entrySet()) {
            itemChancesTreeMap.put(total += entry.getValue(), entry.getKey());
        }
    }

    @Override
    public boolean use() {
        String mention = event.getUser().getName();
        Item item = drawRandomItem();
        user.addItemToInventory(item, 1);

        event.replyEmbeds(EmbedFactory.embedLootboxItem(mention, item)).queue();

        return true;
    }

    @Override
    public void reply() {

    }

    public static Item drawRandomItem() {
        return itemChancesTreeMap.ceilingEntry(random.nextDouble()).getValue().newInstance();
    }


}
