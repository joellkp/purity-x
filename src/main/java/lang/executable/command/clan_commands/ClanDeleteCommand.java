package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import lang.User;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.components.Button;
import net.dv8tion.jda.api.requests.restaction.interactions.UpdateInteractionAction;

@CommandProperties(
        names = "clandelete",
        permissions = Permissions.USER,
        description = "Lösche deinen Clan mitsamt der Clanrolle, Tag und Channel."
)
public class ClanDeleteCommand extends ClanCommand{

    public ClanDeleteCommand() {}

    public ClanDeleteCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanDeleteCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userOwnsClan(user.getUserId());
    }

    @Override
    public boolean use() {
        event.replyEmbeds(EmbedFactory.dummy("Hinweis 173"))
                .addActionRow(
                        Button.danger("y", "Löschen"),
                        Button.success("n", "Abbrechen"))
                .queue((reply) -> {
                    Long interactionId = reply.getInteraction().getIdLong();
                    session = new Session(user.getUserId(), event, this, interactionId, null, SessionResponseType.BUTTON);
                });
        return true;

    }

    @Override
    public void reply() {

    }

    @Override
    public boolean state_0() {
        ButtonClickEvent event = (ButtonClickEvent) session.getNewEvent();
        UpdateInteractionAction embed;

        if(event.getButton().getId().equals("y")) {
            for(Long userId : clan.getClanMemberMap().keySet()) {
                User user = server.getUsers().get(userId);
                user.getClans().remove(clan);
            }
            if(clan.getRoleId() != 0) {
                event.getGuild().getRoleById(clan.getRoleId()).delete().complete();
            }
            if(clan.getTextMessageChannelId() != 0) {
                event.getGuild().getTextChannelById(clan.getTextMessageChannelId()).delete().complete();
            }
            server.getClanMap().remove(clan.getName());
            server.getClanIdMap().remove(user.getUserId());
            if(clan.getTag() != null) {
                server.getClanTagMap().remove(clan.getTag());
            }
            embed = event.editMessageEmbeds(EmbedFactory.dummy("Hinweis 174"));
        } else {
            embed = event.editMessageEmbeds(EmbedFactory.dummy("Hinweis 175"));
        }

        embed.setActionRow(
                Button.danger("y", "Löschen").asDisabled(),
                Button.success("n", "Abbrechen").asDisabled())
                .queue();
        return true;
    }
}
