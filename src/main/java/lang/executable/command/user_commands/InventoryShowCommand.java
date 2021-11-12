package lang.executable.command.user_commands;

import io.messenger.EmbedFactory;
import lang.Server;
import lang.User;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "inventar",
        permissions = Permissions.USER,
        description = "Hinweis 226",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "User"
)
public class InventoryShowCommand extends UserCommand {

    public InventoryShowCommand() {}

    public InventoryShowCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new InventoryShowCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(event.getOptionsByName("user").isEmpty() ? event.getUser().getIdLong() : event.getOptionsByName("user").get(0).getAsUser().getIdLong());
        String itemList = "Hinweis 227";

        for(Item i : user.getInventory()) {
            itemList = itemList + "**" + i.getAmount() + "** `" + i.getClass().getAnnotation(ItemProperties.class).name() + "`" + i.getClass().getAnnotation(ItemProperties.class).emote() + ", ";
        }
        itemList = itemList.substring(0, itemList.length() - 2);
        String mention = event.getJDA().retrieveUserById(user.getUserId()).complete().getName();

        event.replyEmbeds(EmbedFactory.embedDisplayUserInventory(mention, itemList)).queue();

        return true;

    }

    @Override
    public void reply() {

    }
}
