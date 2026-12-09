package io.listeners;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import lang.Server;
import lang.User;
import lang.executable.Executable;
import org.junit.jupiter.api.Test;

class InteractionListenerTest {
    @Test
    void temporaryVoiceChannelsRequireCreationEvidenceAndConfiguration() {
        var guild = new Server(42);
        guild.registerTemporaryVoiceChannel(9);
        assertFalse(guild.canRemoveTemporaryVoiceChannel(9, true));
        guild.addId(Server.IdKeys.VOICE_CREATE_CHANNEL, 3);
        assertFalse(guild.canRemoveTemporaryVoiceChannel(8, true));
        assertFalse(guild.canRemoveTemporaryVoiceChannel(9, false));
        assertTrue(guild.canRemoveTemporaryVoiceChannel(9, true));
        guild.forgetTemporaryVoiceChannel(9);
        assertFalse(guild.canRemoveTemporaryVoiceChannel(9, true));
    }

    @Test
    void mediaChargesRequireExplicitScopeAndCountOnlyAddedOccurrences() {
        var guild = new Server(42);
        assertFalse(MessageListener.filtersMedia(guild, 5));
        guild.addId(Server.IdKeys.FILTER_CHANNEL, 5);
        assertTrue(MessageListener.filtersMedia(guild, 5));
        guild.addId(Server.IdKeys.MEDIA_CHANNEL, 5);
        assertFalse(MessageListener.filtersMedia(guild, 5));
        assertEquals(2, MessageListener.MessageFilter.countNewMedia(List.of("a", "b", "b"), List.of("a", "c")));
    }

    @Test
    void onlyStaffCanManageEventReactions() {
        User member = new User(7);
        assertFalse(InteractionListener.canManageEvents(null, 9));
        assertFalse(InteractionListener.canManageEvents(member, 9));
        member.getPermissions().add(Executable.Permissions.MODERATOR);
        assertTrue(InteractionListener.canManageEvents(member, 9));
    }
}
