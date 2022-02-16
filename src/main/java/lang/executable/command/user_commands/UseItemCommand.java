package lang.executable.command.user_commands;

import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "use",
        permissions = { Permissions.USER },
        description = "Verwende ein Item",
        optionType = { OptionType.STRING, OptionType.NUMBER, OptionType.USER, OptionType.STRING },
        optionName = { "item", "menge", "user", "nachricht", "farbe", "url" },
        optionDesc = { "Der Name des Items, welches du verwenden willst", "(Optional) Menge", "(Optional) User", "(Optional) Nachricht", "(Optional) Farbe", "Hinweis 452" },
        optionRequired = { true, false, false, false, false, false },
        embed = "Item Verwendung"
)
public class UseItemCommand extends UserCommand {

    protected String itemName = null;
    private Item item = null;

    public UseItemCommand() {}

    public UseItemCommand(SlashCommandEvent event) {
        super(event);
        itemName = event.getOptionsByName("item").isEmpty() ? null : event.getOptionsByName("item").get(0).getAsString().toLowerCase();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new UseItemCommand(event);
    }

    @Override
    public boolean isEligible() {
        return itemExists(itemName)
                && ownsItem(itemName);
    }

    @Override
    public boolean use() {
        item = ItemHandler.makeItem(itemName);
        ItemHandler.useItem(this, itemName, user);
        return true;
    }

    public Item getItem() {
        return item;
    }
}
