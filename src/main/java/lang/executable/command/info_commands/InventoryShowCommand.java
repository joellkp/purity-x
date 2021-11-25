package lang.executable.command.info_commands;

import io.messenger.EmbedFactoryOld;
import lang.Server;
import lang.User;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import lang.executable.command.user_commands.UserCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "inventar",
        permissions = Permissions.USER,
        description = "Lasse dein Inventar oder das eines anderen Users anzeigen.",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "User"
)
public class InventoryShowCommand extends InfoCommand {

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

        String itemList = "Hinweis 227";

        for(Item i : mentionedUser.getInventory()) {
            itemList = itemList + "**" + i.getAmount() + "** `" + i.getClass().getAnnotation(ItemProperties.class).name() + "`" + i.getClass().getAnnotation(ItemProperties.class).emote() + ", ";
        }
        itemList = itemList.substring(0, itemList.length() - 2);

        event.replyEmbeds(EmbedFactoryOld.embedDisplayUserInventory(mentionedUserD.getName(), itemList)).queue();

        return true;

    }
}
