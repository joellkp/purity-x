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
import lang.time.Cooldown;
import lang.time.Session;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "buy",
        permissions = Executable.Permissions.USER,
        description = "Kaufe Items aus dem Shop mit Credits.",
        optionType = {OptionType.STRING, OptionType.NUMBER},
        optionName = {"item", "menge"},
        optionDesc = {"Das Item, welches du kaufen willst", "(Optional) Die Menge, wie oft das Item gekauft werden soll"
        },
        optionRequired = {true, false},
        optionChoices = {
            "Junk, Metall, Schmuck, Lootbox, Ring, Medienlizenz, Medienlizenz-Box, Medienrecht, Pin, Pin-Box, Goldener Pin, "
                    + "Ansehens-Boost, Steroide, Farbwähler I, Farbwähler II, Profilwähler, Gründungslizenz, Quartierlizenz, Quartierausbau, Clantag, Clanbanner",
            ""
        },
        optionRange = {"", "1,250"},
        optionAutocomplete = {false, true},
        embed = "Shopping Mall - Kauf")
public class BuyCommand extends UserCommand {

    private String itemName;
    private Item item;
    private int amount;
    private double price;

    public BuyCommand() {}

    public BuyCommand(SlashCommandInteractionEvent event) {
        super(event);
        itemName = event.getOptionsByName("item").get(0).getAsString().toLowerCase();
        var quantity = event.getOption("menge");
        amount = quantity == null ? 1 : (int) quantity.getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new BuyCommand(event);
    }

    @Override
    public boolean isEligible() {
        if (!itemExists(itemName)) {
            return false;
        }
        item = ItemHandler.makeItem(itemName);
        return itemIsBuyable()
                && hasNoBuyCooldown()
                && amountIsPositive(amount)
                && amountIsCorrect()
                && hasEnoughMoney(price);
    }

    @Override
    public boolean use() {
        price = server.getRateManager().quotePurchase(item, amount);
        MessageEmbed embed = EmbedFactory.askResponse(
                this,
                Messages.BUY_ITEM_QUESTION,
                Item.emoji(item.getClass()),
                item.properties().name(),
                amount,
                price,
                Constants.CURRENCY_EMOTE);
        Messenger.respond(
                this,
                event,
                embed,
                List.of(ActionRowFactory.acceptButtons("Kaufen", null)),
                Session.ResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        ButtonInteractionEvent button = (ButtonInteractionEvent) session.getNewEvent();
        MessageEmbed result =
                button.getButton().getId().startsWith("y") ? confirmPurchase() : EmbedFactory.cancelResponse(this);
        Messenger.edit(
                button,
                result,
                List.of(button.getMessage().getActionRows().get(0).asDisabled()));
        return true;
    }

    private MessageEmbed confirmPurchase() {
        if (!isEligible()) {
            return response;
        }
        if (!server.buyItem(user, item, amount, price)) {
            return EmbedFactory.errorResponse(this, Messages.Errors.NOT_ENOUGH_MONEY);
        }
        if (item.hasMarketRate()) {
            server.getRateManager().changeRate(item, amount, false);
            user.getCooldowns().put(Cooldown.Type.BUY_VALUABLES, new Cooldown(Cooldown.Type.BUY_VALUABLES));
        }
        return EmbedFactory.successResponse(
                this,
                Messages.BUY_ITEM_SUCCESS,
                Item.emoji(item.getClass()),
                item.properties().name(),
                amount,
                price,
                Constants.CURRENCY_EMOTE,
                user.getBalance(),
                Constants.CURRENCY_EMOTE);
    }

    private boolean itemIsBuyable() {
        if (item.properties().shopPrice() > 0.0) {
            return true;
        }
        response = EmbedFactory.errorResponse(
                this,
                Messages.Errors.ITEM_NOT_BUYABLE,
                Item.emoji(item.getClass()),
                item.properties().name());
        return false;
    }

    private boolean hasNoBuyCooldown() {
        if (!item.hasMarketRate()) {
            return true;
        }
        Cooldown.Type type = Cooldown.Type.BUY_VALUABLES;
        Cooldown cooldown = user.getCooldown(type);
        if (cooldown == null || cooldown.isExpired()) {
            user.getCooldowns().remove(type);
            return true;
        }
        response = EmbedFactory.errorResponse(
                this,
                Messages.Errors.COOLDOWN_NOT_UP,
                type.getName(),
                cooldown.getExpireTime().toEpochSecond());
        return false;
    }

    private boolean amountIsCorrect() {
        if (!item.hasMarketRate() || amount <= MAX_PURCHASE_QUANTITY) {
            return true;
        }
        response = EmbedFactory.errorResponse(
                this,
                Messages.Errors.VALUABLES_MAX_AMOUNT,
                Item.emoji(item.getClass()),
                item.properties().name());
        return false;
    }
}
