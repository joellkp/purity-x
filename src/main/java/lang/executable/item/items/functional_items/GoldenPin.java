package lang.executable.item.items.functional_items;

import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.events.message.react.MessageReactionAddEvent;

@ItemProperties(
        name = "Goldener Pin",
        alias = { "gpin", "golden pin", "pinG", "goldpin", "goldenpin" },
        emote = "value_261",
        description = " ",
        sellValue = 2000.0,
        shopPrice = 2500.0
)
public class GoldenPin extends Item {

    public GoldenPin() {}

    public GoldenPin(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new GoldenPin();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new GoldenPin(event);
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
    public void reply() {

    }

    public void handleAddReaction(MessageReactionAddEvent event) {
        if(user.getItemAmount(new GoldenPin()) >= 1) {

            user.removeItemFromInventory(new GoldenPin(), 1);
            Pin.repostHighlightInChannel(event, true);

        } else {
            event.getReaction().removeReaction(event.getUser()).queue();
        }

    }
}
