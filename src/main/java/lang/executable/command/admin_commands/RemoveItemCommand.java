package lang.executable.command.admin_commands;

import lang.Server;
import lang.User;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import lang.executable.item.ItemHandler;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "removeitem",
        permissions = { Permissions.ADMIN, Permissions.TESTER },
        description = "[ADMIN-Befehl]",
        optionType = { OptionType.USER, OptionType.STRING, OptionType.INTEGER },
        optionName = { "user", "item", "amount" },
        optionDesc = { "User", "Item", "Amount" },
        optionRequired = { true, true, true }
)
public class RemoveItemCommand extends AdminCommand {

    public RemoveItemCommand() {}

    public RemoveItemCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new RemoveItemCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        String itemName = event.getOptionsByName("item").get(0).getAsString().toLowerCase();

        if(ItemHandler.itemExists(itemName)) {
            User user = Server.servers.get(event.getGuild().getIdLong()).getUsers().get(event.getOptionsByName("user").get(0).getAsLong());
            user.removeItemFromInventory(ItemHandler.makeItem(itemName), (int) event.getOptionsByName("amount").get(0).getAsDouble());
            event.reply("Hinweis 164" + (int) event.getOptionsByName("amount").get(0).getAsDouble() + "Hinweis 151"
                    + ItemHandler.itemMap.get(itemName).newInstance().getClass().getAnnotation(ItemProperties.class).name()
                    + "Hinweis 165" + event.getOptionsByName("user").get(0).getAsUser().getAsMention() + ".").queue();
        }

        return true;
    }

    @Override
    public void reply() {

    }
}
