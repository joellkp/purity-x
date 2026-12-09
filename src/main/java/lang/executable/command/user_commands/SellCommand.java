package lang.executable.command.user_commands;

import constants.Constants;
import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.List;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import lang.time.Session;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "sell",
        permissions = Executable.Permissions.USER,
        description = "Verkaufe Items für Geld.",
        optionType = {OptionType.STRING, OptionType.NUMBER},
        optionName = {"item", "menge"},
        optionDesc = {
            "Das Item, welches verkauft werden soll",
            "(Optional) Die Menge, wie oft das Item verkauft werden soll"
        },
        optionRequired = {true, false},
        optionRange = {"", "0,"},
        optionAutocomplete = {true, true},
        embed = "DropStation - Verkauf")
public class SellCommand extends UserCommand {

    private String itemName;
    private Item item;
    private int amount;
    private double proceeds;

    public SellCommand() {}

    public SellCommand(SlashCommandInteractionEvent event) {
        super(event);
        itemName = event.getOptionsByName("item").get(0).getAsString().toLowerCase();
        var quantity = event.getOption("menge");
        amount = quantity == null ? 1 : (int) quantity.getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new SellCommand(event);
    }

    @Override
    public boolean isEligible() {
        if (!itemExists(itemName)) {
            return false;
        }
        item = ItemHandler.makeItem(itemName);
        return ownsItem(itemName) && itemIsSellable();
    }

    @Override
    public boolean use() {
        int owned = user.getItemAmount(item);
        if (owned < amount || amount <= 0) {
            amount = owned;
        }

        proceeds = server.getRateManager().quoteSale(item, amount);
        MessageEmbed embed = EmbedFactory.askResponse(
                this,
                Messages.SELL_ITEM_QUESTION,
                Item.emoji(item.getClass()),
                item.properties().name(),
                amount,
                proceeds,
                Constants.CURRENCY_EMOTE);
        Messenger.respond(
                this,
                event,
                embed,
                List.of(ActionRowFactory.acceptButtons("Verkaufen", null)),
                Session.ResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        ButtonInteractionEvent button = (ButtonInteractionEvent) session.getNewEvent();
        MessageEmbed result =
                button.getButton().getId().startsWith("y") ? confirmSale() : EmbedFactory.cancelResponse(this);
        Messenger.edit(
                button,
                result,
                List.of(button.getMessage().getActionRows().get(0).asDisabled()));
        return true;
    }

    private MessageEmbed confirmSale() {
        if (!isEligible()) {
            return response;
        }
        if (!server.sellItem(user, item, amount, proceeds)) {
            return EmbedFactory.errorResponse(
                    this,
                    Messages.Errors.ITEM_NOT_OWNED,
                    Item.emoji(item.getClass()),
                    item.properties().name());
        }
        if (item.hasMarketRate()) {
            server.getRateManager().changeRate(item, amount, true);
        }
        return EmbedFactory.successResponse(
                this,
                Messages.SELL_ITEM_SUCCESS,
                Item.emoji(item.getClass()),
                item.properties().name(),
                amount,
                proceeds,
                Constants.CURRENCY_EMOTE,
                user.getBalance(),
                Constants.CURRENCY_EMOTE);
    }

    private boolean itemIsSellable() {
        if (item.properties().sellValue() > 0.0) {
            return true;
        }
        response = EmbedFactory.errorResponse(
                this,
                Messages.Errors.ITEM_NOT_SELLABLE,
                Item.emoji(item.getClass()),
                item.properties().name());
        return false;
    }
}
