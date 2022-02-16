package lang.executable.command.clan_commands;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.clans.ClanJobs;
import lang.clans.ClanRoles;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import lang.executable.sessions.SessionResponseType;
import lang.executable.sessions.SessionState;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SelectionMenuEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.Button;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;

@CommandProperties(
        names = "clanjob",
        permissions = Permissions.USER,
        description = "Clanjob Übersicht",
        optionType = OptionType.STRING,
        optionName = "clan",
        optionDesc = "Clan",
        embed = "Clanjob Menü"
)
public class ClanJobCommand extends ClanCommand{

    public ClanJobCommand() {}

    public ClanJobCommand(SlashCommandEvent event) {
        super(event);
    }

    private ClanJobs selectedOption = null;

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanJobCommand(event);
    }

    @Override
    public boolean isEligible() {
        return clanExists()
                && userInClan(user.getUserId());
    }

    @Override
    public boolean use() {
        selectedOption = clan.getCurrentClanJob() != ClanJobs.DEFAULT ? clan.getCurrentClanJob() : null;
        response = EmbedFactory.clanJobEmbed(this, selectedOption);
        ActionRow selectionMenu = ActionRowFactory.clanJobSelection(clan, selectedOption);

        if(selectedOption != null && !clan.getClanMemberMap().get(user.getUserId()).equals(ClanRoles.USER)) {
            ActionRow cancelButton = ActionRowFactory.cancelButton("Aktuellen Job abbrechen");
            Messenger.respond(this, event, List.of(response), List.of(selectionMenu, cancelButton), SessionResponseType.SELECTION, SessionResponseType.BUTTON);
        } else {
            Messenger.respond(this, event, response, selectionMenu, SessionResponseType.SELECTION);
        }
        return true;
    }

    @Override
    public boolean state_0() {
        if(session.getReceivedResponseType().equals(SessionResponseType.SELECTION)) {
            return state_0Selection();
        } else {
            return state_0Button();
        }
    }

    public boolean state_0Selection() {
        SelectionMenuEvent event = (SelectionMenuEvent) session.getNewEvent();
        String label = event.getInteraction().getSelectedOptions().get(0).getValue();
        selectedOption = ClanJobs.valueOf(label);
        response = EmbedFactory.clanJobEmbed(this, selectedOption);
        ActionRow selectionMenu = ActionRowFactory.clanJobSelection(clan, selectedOption);

        if(!selectedOption.equals(ClanJobs.DEFAULT) && !selectedOption.equals(clan.getCurrentClanJob()) && (!clan.getClanMemberMap().get(user.getUserId()).equals(ClanRoles.USER) || (!clan.getClanMemberMap().get(user.getUserId()).equals(ClanRoles.SUPP)))) {
            ActionRow button;
            if(clan.getClanJobSelectCooldown() != null && clan.getCurrentClanJob() != ClanJobs.DEFAULT) {
                if(clan.getClanJobSelectCooldown().expired()) {
                    button = ActionRow.of(Button.primary("yes", "Job wechseln"));
                } else {
                    Duration duration = Duration.between(OffsetDateTime.now(), clan.getClanJobSelectCooldown().getExpireTime());
                    button = ActionRow.of(Button.primary("q", "Job wechselbar in %d Stunden und %d Minuten".formatted(duration.toHoursPart(), duration.toMinutesPart())).asDisabled());
                }
            } else if((clan.getClanJobSelectCooldown() == null || clan.getClanJobSelectCooldown().expired()) && clan.getCurrentClanJob() == ClanJobs.DEFAULT) {
                button = ActionRow.of(Button.success("yes", "Job arbeiten"));
            } else {
                Duration duration = Duration.between(OffsetDateTime.now(), clan.getClanJobSelectCooldown().getExpireTime());
                button = ActionRow.of(Button.success("q", "Job annehmbar in %d Stunden und %d Minuten".formatted(duration.toHoursPart(), duration.toMinutesPart())).asDisabled());
            }
            Messenger.edit(this, event, SessionState.DEFAULT, response, List.of(selectionMenu, button), SessionResponseType.SELECTION, SessionResponseType.BUTTON);
        } else if(!selectedOption.equals(ClanJobs.DEFAULT) && clan.getCurrentClanJob().equals(selectedOption) && (!clan.getClanMemberMap().get(user.getUserId()).equals(ClanRoles.USER)) || (!clan.getClanMemberMap().get(user.getUserId()).equals(ClanRoles.SUPP))) {
            ActionRow cancelButton = ActionRowFactory.cancelButton("Aktuellen Job abbrechen");
            Messenger.edit(this, event, SessionState.DEFAULT, response, List.of(selectionMenu, cancelButton), SessionResponseType.SELECTION, SessionResponseType.BUTTON);
        } else {
            Messenger.edit(event, response, selectionMenu);
        }
        return false;
    }

    public boolean state_0Button() {
        ButtonClickEvent event = (ButtonClickEvent) session.getNewEvent();
        ActionRow selectionMenu = ActionRowFactory.clanJobSelection(clan, selectedOption);

        if(event.getButton().getId().equals("x"))  {
            response = EmbedFactory.canceledResponse(this, Messages.CLAN_JOB_CANCEL, clan.getName(), clan.getCurrentClanJob().getName());

            clan.setCurrentClanJob(ClanJobs.DEFAULT);
            clan.setCurrentClanJobEnd(null);

        } else {
            clan.setCurrentClanJob(selectedOption);
            clan.setCurrentClanJobEnd(new Cooldown(CooldownType.CLAN_JOB, Duration.ofMinutes(selectedOption.getDuration())));
            clan.setClanJobSelectCooldown(new Cooldown(CooldownType.CLAN_JOB_SELECT));

            response = EmbedFactory.successResponse(this, Messages.CLAN_JOB_SUCCESS, clan.getName(), clan.getCurrentClanJob().getName(), clan.getCurrentClanJobEnd().getExpireTime().toEpochSecond());
        }
        Messenger.edit(this, event, SessionState.DEFAULT, response, List.of(selectionMenu), SessionResponseType.SELECTION, SessionResponseType.BUTTON);
        return false;
    }
}
