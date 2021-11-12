package lang.executable.item.items.valuable_items;

import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@ItemProperties(
        name = "Junk",
        alias = { "j", "müll" },
        emote = "value_293",
        description = " ",
        sellValue = 0.0,
        shopPrice = 0.0
)
public class Junk extends Item {

    public Junk() {}

    public Junk(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new Junk();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new Junk(event);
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
