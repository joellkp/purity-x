package lang.executable.command.info_commands;

import constants.Constants;
import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import java.util.List;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Session;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;

@CommandProperties(
        names = "shop",
        permissions = Executable.Permissions.USER,
        description = "Öffnet den Shop, welcher alle Items mitsamt Ver- und Ankaufspreis anzeigt.",
        embed = "Shop")
public class ShopCommand extends InfoCommand {

    private static int maxPage = (Constants.SHOP_ITEM_ORDER.size() + 5) / 6;

    public ShopCommand() {}

    public ShopCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new ShopCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsNotBot();
    }

    @Override
    public boolean use() {
        Messenger.respond(
                this,
                event,
                EmbedFactory.shopEmbed(this, 1, maxPage),
                List.of(ActionRowFactory.pageButtons(1, maxPage, true)),
                Session.ResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();
        int page = Integer.parseInt(newEvent.getButton().getId().split(" ")[1]);

        Messenger.edit(
                newEvent,
                EmbedFactory.shopEmbed(this, page, maxPage),
                List.of(ActionRowFactory.pageButtons(page, (Constants.SHOP_ITEM_ORDER.size() + 5) / 6, true)));
        return false;
    }
}
