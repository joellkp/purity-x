package lang.executable.item.items.functional_items;

import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@ItemProperties(
        name = "Pinbox",
        alias = { "pbox" },
        emote = "value_267",
        description = " ",
        sellValue = 100.0,
        shopPrice = 500.0
)
public class PinBox extends Item {

    public PinBox() {}

    public PinBox(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new PinBox();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new PinBox(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        int amount = (int) event.getOptionsByName("amount").get(0).getAsDouble() == 0 ? 1 : (int) event.getOptionsByName("amount").get(0).getAsDouble();

        if(user.getItemAmount(new PinBox()) >= amount) {

            user.addItemToInventory(new Pin(), 10 * amount);
            user.removeItemFromInventory(new PinBox(), amount - 1);

            event.reply("Hinweis 269" + 10 * amount + "Hinweis 277").queue();
        } else {
            event.reply("Hinweis 271").queue();
        }

        return true;
    }

    @Override
    public void reply() {

    }
}
