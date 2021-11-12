package lang.executable.command.user_commands;

import io.messenger.EmbedFactory;
import lang.Server;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.components.Button;

@CommandProperties(
        names = "divorce",
        permissions = Permissions.USER,
        description = "Beende deine aktuelle Ehe."
)
public class DivorceCommand extends UserCommand {

    public DivorceCommand() {}

    public DivorceCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new DivorceCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        Server server = Server.servers.get(event.getGuild().getIdLong());
        lang.User user = server.getUsers().get(event.getUser().getIdLong());

        if(user.getMarriedUserId() == 0) {

            event.replyEmbeds(EmbedFactory.embedDivorceError()).queue();

            return true;
        }

        User userD = event.getUser();
        User marriedUser = event.getJDA().retrieveUserById(user.getMarriedUserId()).complete();

        event.replyEmbeds(EmbedFactory.embedDivorceMessage(userD, marriedUser))
                .addActionRow(
                        Button.success("yes", "Bestätigen"),
                        Button.danger("no", "Abbrechen"))
                .queue((reply) -> {
                    long interactionId = reply.getInteraction().getIdLong();
                    session = new Session(user.getUserId(), event, this, interactionId, null, SessionResponseType.BUTTON);
                });

        return true;
    }

    @Override
    public void reply() {

    }

    @Override
    public boolean state_0() {

        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();

        if(newEvent.getButton().getId().equals("yes")) {

            Server server = Server.servers.get(newEvent.getGuild().getIdLong());
            lang.User user = server.getUsers().get(newEvent.getUser().getIdLong());
            lang.User divorce = server.getUsers().get(user.getMarriedUserId());

            user.setMarriedUserId(0);
            user.setMarriageDate(null);
            divorce.setMarriedUserId(0);
            divorce.setMarriageDate(null);

            newEvent.editMessageEmbeds(EmbedFactory.embedDivorceSuccess(newEvent.getUser().getName()))
                    .setActionRow(
                            Button.success("yes", "Bestätigen").asDisabled(),
                            Button.danger("no", "Abbrechen").asDisabled())
                    .queue();

        } else {

            String title = "Hinweis 66" + newEvent.getUser().getName();

            newEvent.editMessageEmbeds(EmbedFactory.embedMessageCancel(title))
                    .setActionRow(
                            Button.success("yes", "Bestätigen").asDisabled(),
                            Button.danger("no", "Abbrechen").asDisabled())
                    .queue();

        }

        return true;

    }
}
