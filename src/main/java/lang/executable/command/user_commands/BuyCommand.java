package lang.executable.command.user_commands;

import io.messenger.*;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "buy",
        permissions = Permissions.USER,
        description = "Hinweis 330",
        optionType = { OptionType.STRING, OptionType.NUMBER },
        optionName = { "item", "menge" },
        optionDesc = { "Das Item, welches du kaufen willst", "(Optional) Die Menge, wie oft das Item gekauft werden soll" },
        optionRequired = { true, false },
        embed = "Shopping Mall - Kauf"
)
public class BuyCommand extends UserCommand {

    private String itemName;
    private Item item;
    private int amount;
    private double price = 0.0;

    public BuyCommand() {
    }

    public BuyCommand(SlashCommandEvent event) {
        super(event);
        itemName = event.getOptionsByName("item").get(0).getAsString().toLowerCase();
        amount = event.getOptionsByName("menge").isEmpty() ? 1 : (int) event.getOptionsByName("menge").get(0).getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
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
                && hasEnoughMoney();
    }

    @Override
    public boolean use() {
        switch (item.getClass().getSimpleName()) {
            case "Junk" -> price = server.getRateManager().getJunkRate() * amount * 1.6;
            case "Metal" -> price = server.getRateManager().getMetalRate() * amount * 1.35;
            case "Jewelry" -> price = server.getRateManager().getJewelryRate() * amount * 1.20;
            default -> price = item.getClass().getAnnotation(ItemProperties.class).shopPrice() * amount;
        }
        MessageEmbed embed = EmbedFactory.askResponse(this, Messages.BUY_ITEM_QUESTION, item.getClass().getAnnotation(ItemProperties.class).emote(), item.getClass().getAnnotation(ItemProperties.class).name(), amount, price, EmbedFactory.CURRENCY_EMOTE);
        Messenger.respond(this, event, embed, ActionRowFactory.acceptButtons("Kaufen", null), SessionResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();
        String buttonId = newEvent.getButton().getId();

        if(buttonId.startsWith("y")) {
            if(!isEligible()) {
                Messenger.edit(newEvent, response, ActionRowFactory.disableButtons(((ButtonClickEvent) session.getNewEvent()).getMessage().getActionRows().get(0)));
                return true;
            }
            item.buy(user, amount, price);
            if(item.getClass() == Junk.class || item.getClass() == Metal.class || item.getClass() == Jewelry.class) {
                server.getRateManager().changeRate(item, amount, false);
                user.getCooldowns().put(CooldownType.BUY_VALUABLES, new Cooldown(CooldownType.BUY_VALUABLES));
            }
            Messenger.edit((ButtonClickEvent) session.getNewEvent(),
                    EmbedFactory.successResponse(this, Messages.BUY_ITEM_SUCCESS, item.getClass().getAnnotation(ItemProperties.class).emote(), item.getClass().getAnnotation(ItemProperties.class).name(), amount, price, EmbedFactory.CURRENCY_EMOTE, user.getBalance(), EmbedFactory.CURRENCY_EMOTE),
                    ActionRowFactory.disableButtons(((ButtonClickEvent) session.getNewEvent()).getMessage().getActionRows().get(0)));
        } else {
            Messenger.edit((ButtonClickEvent) session.getNewEvent(),
                    EmbedFactory.cancelResponse(this),
                    ActionRowFactory.disableButtons(((ButtonClickEvent) session.getNewEvent()).getMessage().getActionRows().get(0)));
        }
        return true;
    }

    public boolean itemIsBuyable() {
        if(item.getClass().getAnnotation(ItemProperties.class).shopPrice() > 0.0) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.ITEM_NOT_BUYABLE, item.getClass().getAnnotation(ItemProperties.class).emote(), item.getClass().getAnnotation(ItemProperties.class).name());
        return false;
    }

    public boolean hasEnoughMoney() {
        if(user.getBalance() >= price) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.NOT_ENOUGH_MONEY);
        return false;
    }

    public boolean hasNoBuyCooldown() {
        if(item.getClass().getSimpleName().equals("Junk") || item.getClass().getSimpleName().equals("Metal") || item.getClass().getSimpleName().equals("Jewelry")) {
            if(!user.getCooldowns().containsKey(CooldownType.BUY_VALUABLES) || user.getCooldown(CooldownType.BUY_VALUABLES).expired()) {
                user.getCooldowns().remove(CooldownType.BUY_VALUABLES);
                return true;
            }
        } else {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.COOLDOWN_NOT_UP, CooldownType.BUY_VALUABLES.getName(), user.getCooldown(CooldownType.BUY_VALUABLES).getExpireTime().toEpochSecond());
        return false;
    }

    public boolean amountIsCorrect() {
        if(item.getClass().getSimpleName().equals("Junk") || item.getClass().getSimpleName().equals("Metal") || item.getClass().getSimpleName().equals("Jewelry")) {
            if(amount <= 250) {
                return true;
            }
            response = EmbedFactory.errorResponse(this, ErrorMessages.VALUABLES_MAX_AMOUNT, item.getClass().getAnnotation(ItemProperties.class).emote(), item.getClass().getAnnotation(ItemProperties.class).name());
            return false;
        } else {
            return true;
        }
    }
}
