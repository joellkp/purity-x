package lang.executable.command.admin_commands;

import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import lang.executable.item.ItemHandler;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "additem",
        permissions = { Permissions.ADMIN, Permissions.TESTER },
        description = "[ADMIN-Befehl]",
        optionType = { OptionType.USER, OptionType.STRING, OptionType.INTEGER },
        optionName = { "user", "item", "amount" },
        optionDesc = { "User", "Item", "Amount" },
        optionRequired = { true, true, true }
)
public class AddItemCommand extends AdminCommand {

    private String itemName;
    private int amount;

    public AddItemCommand() {}

    public AddItemCommand(SlashCommandEvent event) {
        super(event);
        itemName = event.getOptionsByName("item").get(0).getAsString().toLowerCase();
        amount = (int) event.getOptionsByName("amount").get(0).getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new AddItemCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if(ItemHandler.itemExists(itemName)) {
            user.addItemToInventory(ItemHandler.makeItem(itemName), amount);
            event.reply("Hinweis 150" + amount + "Hinweis 151"
                    + ItemHandler.itemMap.get(itemName).newInstance().getClass().getAnnotation(ItemProperties.class).name()
                    + "Hinweis 152" + event.getOptionsByName("user").get(0).getAsUser().getAsMention() + ".").queue();
        }
        return true;
    }

    @Override
    public void reply() {

    }
}
