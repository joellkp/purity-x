package lang;

import lang.time.Poll;
import org.junit.jupiter.api.Test;
import util.UserUtil;
import java.util.LinkedHashMap;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class CommunityStateTest {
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
