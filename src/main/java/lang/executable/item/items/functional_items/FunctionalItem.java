package lang.executable.item.items.functional_items;

import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;

public abstract class FunctionalItem extends Item {

    protected transient int amount = 1;

    public FunctionalItem() {}

    public FunctionalItem(int amount) {
        super(amount);
    }

    public FunctionalItem(UseItemCommand command) {
        super(command);
        amount = event.getOptionsByName("menge").isEmpty()
                ? 1
                : (int) event.getOption("menge").getAsDouble();
    }
}
