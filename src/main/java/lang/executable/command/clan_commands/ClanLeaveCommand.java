package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.components.Button;
import net.dv8tion.jda.api.requests.restaction.interactions.UpdateInteractionAction;

@CommandProperties(
        names = "clanleave",
        permissions = Permissions.USER,
        description = "Verlasse einen deiner Clans.",
        optionType = OptionType.STRING,
        optionName = "clan",
        optionDesc = "Clan"
)
public class ClanLeaveCommand extends ClanCommand {

    public ClanLeaveCommand() {}

    public ClanLeaveCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanLeaveCommand(event);
    }

    @Override
    public boolean isEligible() {
        return clanExists()
                && userInClan(user.getUserId())
                && userIsNotClanOwner();
    }

    @Override
    public boolean use() {
        event.replyEmbeds(EmbedFactory.dummy("Hinweis 200" + clan.getName()))
                .addActionRow(
                        Button.danger("y", "Verlassen"),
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
            clan.getClanMemberMap().remove(user.getUserId());
            user.getClans().remove(clan);

            if(clan.getRoleId() != 0) {
                Role role = event.getGuild().getRoleById(clan.getRoleId());
                event.getGuild().removeRoleFromMember(user.getUserId(), role).complete();
            }
            embed = event.editMessageEmbeds(EmbedFactory.dummy("Hinweis 201"));
        } else {
            embed = event.editMessageEmbeds(EmbedFactory.dummy("Hinweis 202"));
        }

        embed.setActionRow(
                        Button.danger("y", "Verlassen").asDisabled(),
                        Button.success("n", "Abbrechen").asDisabled())
                .queue();
        return true;
    }

    public boolean userIsNotClanOwner() {
        if(clan.getOwnerId() != user.getUserId()) {
            return true;
        }
        event.replyEmbeds(EmbedFactory.dummy("Hinweis 203")).queue();
        return false;
    }
}