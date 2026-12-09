package lang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.stream.IntStream;
import lang.executable.item.items.functional_items.Lootbox;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import lang.time.Poll;
import org.junit.jupiter.api.Test;
import util.UserUtil;

class CommunityStateTest {
    @Test
    void marketTradesUseCurrentRatesAndFixedPriceItemsUseTheirCatalogValues() {
        var rates = new Server.RateManager();
        int quantity = 7;

        assertEquals(rates.getJunkRate() * quantity * 1.60, rates.quotePurchase(new Junk(), quantity));
        assertEquals(rates.getMetalRate() * quantity * 1.35, rates.quotePurchase(new Metal(), quantity));
        assertEquals(rates.getJewelryRate() * quantity * 1.20, rates.quotePurchase(new Jewelry(), quantity));
        assertEquals(rates.getJunkRate() * quantity, rates.quoteSale(new Junk(), quantity));
        assertEquals(rates.getMetalRate() * quantity, rates.quoteSale(new Metal(), quantity));
        assertEquals(rates.getJewelryRate() * quantity, rates.quoteSale(new Jewelry(), quantity));

        var lootbox = new Lootbox();
        assertEquals(lootbox.properties().shopPrice() * quantity, rates.quotePurchase(lootbox, quantity));
        assertEquals(lootbox.properties().sellValue() * quantity, rates.quoteSale(lootbox, quantity));
    }

    @Test
    void removingTheLastVoteRestoresAnEmptyBallot() {
        var choices = new LinkedHashMap<String, String>();
        choices.put("First", "1️⃣");
        choices.put("Second", "2️⃣");
        Poll poll = new Poll(42, 3, "Choose", 1, choices, null, null);
        User user = new User(7);
        poll.castVote(user, "answer 0");
        poll.castVote(user, "answer 1");
        assertEquals(0, poll.getVoteCount().get(0));
        assertEquals(1, poll.getVoteCount().get(1));
        poll.castVote(user, "answer 1");
        assertEquals(0, poll.getVoteCount().get(1));
        assertFalse(poll.getParticipantsMap().containsKey(7L));
    }

    @Test
    void concurrentUpdatesPreserveAllCommandCounters() {
        var stats = new PurityBot.Stats();
        IntStream.range(0, 1000).parallel().forEach(i -> stats.addAmountUsedCommands(1));
        assertEquals(1000L, stats.getAmountUsedCommands());
        assertTrue(stats.activityCounts().containsValue(1000L));
    }

    @Test
    void xpIncludesCompletedLevels() {
        User user = new User();
        user.setLevel(1);
        user.setXpAmount(10);
        assertEquals(60, UserUtil.getTotalXpAmount(user));
    }
}
