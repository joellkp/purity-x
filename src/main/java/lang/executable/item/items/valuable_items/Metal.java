package lang.executable.item.items.valuable_items;

import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@ItemProperties(
        name = "Metall",
        alias = { "m", "metal" },
        emote = "value_295",
        description = " ",
        sellValue = 0.0,
        shopPrice = 0.0
)
public class Metal extends Item {

    public Metal() {}

    public Metal(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new Metal();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new Metal(event);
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
