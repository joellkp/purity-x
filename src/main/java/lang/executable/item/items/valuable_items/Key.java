package lang.executable.item.items.valuable_items;

import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@ItemProperties(
        name = "Schlüssel",
        alias = { "k", "key" },
        emote = "value_294",
        description = " ",
        sellValue = 0.0,
        shopPrice = 0.0
)
public class Key extends Item {

    public Key() {}

    public Key(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new Key();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new Key(event);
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
