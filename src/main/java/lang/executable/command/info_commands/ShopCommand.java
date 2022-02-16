package lang.executable.command.info_commands;

import constants.Constants;
import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@CommandProperties(
        names = "shop",
        permissions = Permissions.USER,
        description = "Öffnet den Shop, welcher alle Items mitsamt Ver- und Ankaufspreis anzeigt.",
        embed = "Shop"
)
public class ShopCommand extends InfoCommand {

    private static int maxPage = (Constants.SHOP_ITEM_ORDER.size() + 5) / 6;

    public ShopCommand() {}

    public ShopCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ShopCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsNotBot();
    }

    @Override
    public boolean use() {
        Messenger.respond(this, event, EmbedFactory.shopEmbed(this, 1, maxPage), ActionRowFactory.pageButtons(1, maxPage), SessionResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();
        int page = Integer.parseInt(newEvent.getButton().getId().split(" ")[1]);

        Messenger.edit(newEvent, EmbedFactory.shopEmbed(this, page, maxPage), ActionRowFactory.pageButtons(page, (Constants.SHOP_ITEM_ORDER.size() + 5) / 6));
        return false;
    }
}
