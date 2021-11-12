package lang.executable.item.items.clan_items;

import io.messenger.EmbedFactory;
import lang.Server;
import lang.User;
import lang.clans.Clan;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.Button;

@ItemProperties(
        name = "Quartierausbau",
        alias = { "quarterexpansion", "quex" },
        emote = "value_257",
        description = " ",
        sellValue = 10000.0,
        shopPrice = 50000.0
)
public class QuarterExpansion extends Item {

    public QuarterExpansion() {}

    public QuarterExpansion(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new QuarterExpansion();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new QuarterExpansion(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if(server.getClanIdMap().containsKey(event.getUser().getIdLong())) {
            Clan clan = server.getClanIdMap().get(event.getUser().getIdLong());
            if(clan.getUserLimit() == 10) {

                event.replyEmbeds(EmbedFactory.embedQuarterExpansionConfirm(clan, event.getUser()))
                        .addActionRow(
                                Button.success("y", "Bestätigen"),
                                Button.danger("n", "Abbrechen"))
                        .queue((reply) -> {
                            long interactionId = reply.getInteraction().getIdLong();
                            session = new Session(user.getUserId(), event, this, interactionId, null, SessionResponseType.BUTTON);
                        });
            } else {
                event.replyEmbeds(EmbedFactory.embedQuarterExpansionAlreadyUsed(clan, event.getUser())).queue();
            }
        } else {
            event.replyEmbeds(EmbedFactory.embedNotOwnClan(event.getUser())).queue();
        }
        return false;
    }

    @Override
    public void reply() {

    }

    @Override
    public boolean state_0() {

        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();

        if(newEvent.getButton().getId().startsWith("y")) {
            Clan clan = server.getClanIdMap().get(newEvent.getUser().getIdLong());

            clan.setUserLimit(25);

            newEvent.editMessageEmbeds(EmbedFactory.embedQuarterExpansionSuccess(clan, newEvent.getUser()))
                    .setActionRow(
                            Button.success("y", "Bestätigen").asDisabled(),
                            Button.danger("n", "Abbrechen").asDisabled())
                    .queue();

            user.removeItemFromInventory(new QuarterExpansion(), 1);

        } else {

            String title = "Hinweis 130" + newEvent.getUser().getName();
            newEvent.editMessageEmbeds(EmbedFactory.embedMessageCancel(newEvent.getUser().getAvatarUrl(), title))
                    .setActionRows(
                            ActionRow.of(
                                    Button.success("y", "Bestätigen").asDisabled(),
                                    Button.danger("n", "Abbrechen").asDisabled()))
                    .queue();

        }

        return true;
    }
}
