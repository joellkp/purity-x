package lang.executable.item.items.valuable_items;

import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@ItemProperties(
        name = "Schmuck",
        alias = { "s", "jewelry" },
        emote = "value_292",
        description = " ",
        sellValue = 0.0,
        shopPrice = 0.0
)
public class Jewelry extends Item {

    public Jewelry() {}

    public Jewelry(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new Jewelry();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new Jewelry(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        return false;
    }

    @Override
    public void reply() {}
}
