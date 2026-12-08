package lang.executable.command.user_commands;

import lang.Server;
import lang.User;
import lang.executable.item.Item;
import lang.executable.item.items.functional_items.Lootbox;
import lang.executable.item.items.valuable_items.Junk;
import net.dv8tion.jda.api.interactions.commands.Command.Choice;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PurchaseQuantityChoicesTest {
    private final Server.RateManager rates = new Server.RateManager();

    private List<Long> choices(Item item, double balance) {
        return UserCommand.purchaseQuantityChoices(rates, item, balance).stream()
                .map(Choice::getAsLong)
                .toList();
    }

    @Test
    void fixedPriceOffersOnlyAffordablePositiveQuantitiesUpToTheCommandLimit() {
        Item lootbox = new Lootbox();
        double unitPrice = rates.quotePurchase(lootbox, 1);
        assertEquals(List.of(), choices(lootbox, Double.POSITIVE_INFINITY));
        assertEquals(List.of(), choices(lootbox, Math.nextDown(unitPrice)));
        assertEquals(List.of(1L), choices(lootbox, unitPrice));
        assertEquals(List.of(1L, 3L), choices(lootbox, unitPrice * 3));
        assertEquals(List.of(1L, 250L), choices(lootbox, unitPrice * 300));
    }

    @Test
    void marketPriceUsesTheSameRoundedBoundaryAsTheOrderQuote() {
        Item junk = new Junk();
        User holder = new User();
        holder.addItemToInventory(junk, 26);
        rates.update(holder);
        rates.changeRate(junk, 3, false);

        assertEquals(23.45, rates.getJunkRate());
        double exactBalance = rates.quotePurchase(junk, 13);
        assertEquals(487.76, exactBalance);
        assertEquals(List.of(1L, 13L), choices(junk, exactBalance));
        assertEquals(List.of(1L, 12L), choices(junk, Math.nextDown(exactBalance)));
        assertEquals(List.of(), choices(junk, 1.0));
    }
}
