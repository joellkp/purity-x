package lang.executable.item.items.valuable_items;

import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;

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

    public Key(int amount) {
        super(amount);
    }

    public Key(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new Key();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new Key(command);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        return false;
    }
}
