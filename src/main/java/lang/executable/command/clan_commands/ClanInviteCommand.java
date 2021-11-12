package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import lang.Server;
import lang.clans.Clan;
import lang.clans.ClanRoles;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.components.Button;

@CommandProperties(
        names = "claninvite",
        permissions = { Permissions.USER },
        description = "Lade jemanden in deinen Clan ein.",
        optionType = { OptionType.USER, OptionType.STRING },
        optionName = { "user", "clan" },
        optionDesc = { "User", "Clan" },
        optionRequired = { true, false }
)
public class ClanInviteCommand extends ClanCommand {

    public ClanInviteCommand() {}

    public ClanInviteCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanInviteCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        long invitedUserId = event.getOptionsByName("user").get(0).getAsLong();
        lang.User invitedUser = server.getUsers().get(invitedUserId);
        User userD = event.getJDA().retrieveUserById(invitedUserId).complete();

        MessageEmbed embed = checkConditions(event.getUser().getIdLong(), clan, invitedUser);

        if(embed == null) {

            event.replyEmbeds(EmbedFactory.embedClanInviteMessage(clan, event.getUser()))
                    .setContent(userD.getAsMention())
                    .addActionRow(
                            Button.success("Hinweis 185" + clan.getName(), "Beitreten"),
                            Button.danger("Hinweis 186" + clan.getName(), "Ablehnen"))
                    .queue((reply) -> {
                        long interactionId = reply.getInteraction().getIdLong();
                        session = new Session(invitedUserId, event, this, interactionId, null, false, SessionResponseType.BUTTON);
                    });

        } else {

            event.replyEmbeds(embed).queue();

        }
        return true;
    }

    @Override
    public void reply() {

    }

    @Override
    public synchronized boolean state_0() {

        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();
        SlashCommandEvent oldEvent = (SlashCommandEvent) session.getOriginalEvent();
        String buttonId = newEvent.getButton().getId();
        Server server = Server.servers.get(newEvent.getGuild().getIdLong());

        if(buttonId.startsWith("y")) {

            Clan clan = server.getClanMap().get(buttonId.split(" ")[1]);
            lang.User invitedUser = server.getUsers().get(newEvent.getUser().getIdLong());
            MessageEmbed embed = checkConditions(oldEvent.getUser().getIdLong(), clan, invitedUser);

            if(embed == null) {

                invitedUser.getClans().add(clan);
                clan.getClanMemberMap().put(invitedUser.getUserId(), ClanRoles.USER);
                if(clan.getRoleId() != 0) {
                    Role role = newEvent.getGuild().getRoleById(clan.getRoleId());
                    newEvent.getGuild().addRoleToMember(invitedUser.getUserId(), role).complete();
                }

                newEvent.editMessageEmbeds(EmbedFactory.embedClanInviteSuccess(clan, oldEvent.getUser()))
                        .setActionRow(
                                Button.success("y", "Beitreten").asDisabled(),
                                Button.danger("n", "Ablehnen").asDisabled())
                        .queue();

            } else {

                newEvent.editMessageEmbeds(embed)
                        .setActionRow(
                                Button.success("y", "Beitreten").asDisabled(),
                                Button.danger("n", "Ablehnen").asDisabled())
                        .queue();

            }

        } else {

            newEvent.editMessageEmbeds(EmbedFactory.embedClanInviteDecline(oldEvent.getUser()))
                    .setActionRow(
                            Button.success("y", "Beitreten").asDisabled(),
                            Button.danger("n", "Ablehnen").asDisabled())
                    .queue();

        }


        return true;
    }

    public MessageEmbed checkConditions(Long userId, Clan clan, lang.User invitedUser) {

        if(clan == null) {

            return EmbedFactory.embedClanNotFoundError();

        } else if(!clan.getClanMemberMap().containsKey(userId)) {

            return EmbedFactory.embedNotInClanError();

        } else if(clan.getOwnerId() != userId && !clan.getClanMemberMap().get(userId).equals(ClanRoles.MOD)) {

            return EmbedFactory.embedNoClanPermissionsError();

        } else if(invitedUser.getClans().contains(clan) || invitedUser.getClans().size() >= 3) {

            return EmbedFactory.embedClanInvitedUserError();

        } else if(clan.getClanMemberMap().entrySet().size() >= clan.getUserLimit()) {

            return EmbedFactory.embedClanUserlimitReachedError();

        } else {

            return null;

        }

    }
}
