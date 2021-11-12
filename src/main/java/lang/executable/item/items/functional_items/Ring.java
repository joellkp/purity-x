package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.components.Button;

import java.time.OffsetDateTime;

@ItemProperties(
        name = "Ring",
        emote = "value_278",
        description = " ",
        sellValue = 5000.0,
        shopPrice = 10000.0
)
public class Ring extends Item {

    public Ring() {}

    public Ring(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new Ring();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new Ring(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        if(event.getOptionsByName("message").isEmpty() && (event.getOptionsByName("user").isEmpty() || event.getOptionsByName("text").isEmpty())) {

            String description = "Hinweis 279";

            event.replyEmbeds(EmbedFactory.embedItemUsageError(description)).queue();

            return false;
        }

        User proposer = event.getUser();
        User proposedUser = event.getOptionsByName("user").get(0).getAsUser();
        String proposeMessage = event.getOptionsByName("message").isEmpty() ? event.getOptionsByName("text").get(0).getAsString() : event.getOptionsByName("message").get(0).getAsString();

        lang.User user1 = user;
        lang.User user2 = server.getUsers().get(proposedUser.getIdLong());

        if(user1.getMarriedUserId() != 0 || user2.getMarriedUserId() != 0) {
            event.replyEmbeds(EmbedFactory.embedProposeError()).queue();
            return false;
        }

        event.replyEmbeds(EmbedFactory.embedProposeMessage(proposer, proposedUser, proposeMessage))
                .setContent(proposedUser.getAsMention())
                .addActionRow(
                        Button.success("Hinweis 280" + proposer.getIdLong(), "Annehmen"),
                        Button.danger("Hinweis 281", "Ablehnen"))
                .queue((reply) -> {
                    long interactionId = reply.getInteraction().getIdLong();
                    session = new Session(proposedUser.getIdLong(), event, this, interactionId, null, false, SessionResponseType.BUTTON);
                });

        return true;
    }

    @Override
    public void reply() {}

    @Override
    public boolean state_0() {

        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();
        String buttonId = newEvent.getButton().getId();

        if(buttonId.startsWith("marry")) {

            OffsetDateTime marriageDate = OffsetDateTime.now();
            lang.User user1 = user;
            lang.User user2 = server.getUsers().get(Long.parseLong(buttonId.split(" ")[1]));

            user1.setMarriedUserId(user2.getUserId());
            user2.setMarriedUserId(user1.getUserId());
            user1.setMarriageDate(marriageDate);
            user2.setMarriageDate(marriageDate);

            User proposedUser = newEvent.getUser();
            User proposer = newEvent.getGuild().getJDA().getUserById(buttonId.split(" ")[1]);

            newEvent.editMessageEmbeds(EmbedFactory.embedProposeSuccess(proposer, proposedUser, marriageDate))
                    .setActionRow(
                            Button.success("y", "option_282").asDisabled(),
                            Button.danger("n", "Ablehnen").asDisabled())
                    .queue();

        } else {

            newEvent.editMessageEmbeds(EmbedFactory.embedProposeFail(newEvent.getUser()))
                    .setActionRow(
                            Button.success("y", "option_282").asDisabled(),
                            Button.danger("n", "Abgelehnt").asDisabled())
                    .queue();

        }

        return true;
    }
}
