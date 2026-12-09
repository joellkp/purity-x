package lang.executable.command.clan_commands;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import lang.Clan;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Cooldown;
import lang.time.Session;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.buttons.Button;

@CommandProperties(
        names = "clanjob",
        permissions = Executable.Permissions.USER,
        description = "Clanjob Übersicht",
        optionType = OptionType.STRING,
        optionName = "clan",
        optionDesc = "Clan",
        optionAutocomplete = {true},
        embed = "Clanjob Menü")
public class ClanJobCommand extends ClanCommand {

    public ClanJobCommand() {}

    public ClanJobCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    private Clan.ClanJobs selectedOption = null;

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new ClanJobCommand(event);
    }

    @Override
    public boolean isEligible() {
        return clanExists() && userInClan(user.getUserId());
    }

    @Override
    public boolean use() {
        selectedOption = clan.getCurrentClanJob() != Clan.ClanJobs.DEFAULT ? clan.getCurrentClanJob() : null;
        response = EmbedFactory.clanJobEmbed(this, selectedOption);
        ActionRow selectMenu = ActionRowFactory.clanJobSelection(clan, selectedOption);

        if (selectedOption != null
                && !clan.getClanMemberMap().get(user.getUserId()).equals(Clan.ClanRoles.USER)) {
            ActionRow cancelButton = ActionRowFactory.cancelButton("Aktuellen Job abbrechen");
            Messenger.respond(
                    this,
                    event,
                    List.of(response),
                    List.of(selectMenu, cancelButton),
                    Session.ResponseType.SELECTION,
                    Session.ResponseType.BUTTON);
        } else {
            Messenger.respond(this, event, response, List.of(selectMenu), Session.ResponseType.SELECTION);
        }
        return true;
    }

    @Override
    public boolean state_0() {
        if (session.getReceivedResponseType().equals(Session.ResponseType.SELECTION)) {
            return state_0Selection();
        } else {
            return state_0Button();
        }
    }

    public boolean state_0Selection() {
        StringSelectInteractionEvent event = (StringSelectInteractionEvent) session.getNewEvent();
        String label = event.getInteraction().getSelectedOptions().get(0).getValue();
        selectedOption = Clan.ClanJobs.valueOf(label);
        response = EmbedFactory.clanJobEmbed(this, selectedOption);
        ActionRow selectMenu = ActionRowFactory.clanJobSelection(clan, selectedOption);

        if (!selectedOption.equals(Clan.ClanJobs.DEFAULT)
                && !selectedOption.equals(clan.getCurrentClanJob())
                && !clan.getClanMemberMap().get(user.getUserId()).equals(Clan.ClanRoles.USER)
                && !clan.getClanMemberMap().get(user.getUserId()).equals(Clan.ClanRoles.SUPP)) {
            Button button;
            if (clan.getClanJobSelectCooldown() != null && clan.getCurrentClanJob() != Clan.ClanJobs.DEFAULT) {
                if (clan.getClanJobSelectCooldown().isExpired()) {
                    button = Button.primary("yes", "Job wechseln");
                } else {
                    Duration duration = Duration.between(
                            OffsetDateTime.now(),
                            clan.getClanJobSelectCooldown().getExpireTime());
                    button = Button.primary(
                                    "q",
                                    "Job wechselbar in %d Stunden und %d Minuten"
                                            .formatted(duration.toHoursPart(), duration.toMinutesPart()))
                            .asDisabled();
                }
            } else if ((clan.getClanJobSelectCooldown() == null
                            || clan.getClanJobSelectCooldown().isExpired())
                    && clan.getCurrentClanJob() == Clan.ClanJobs.DEFAULT) {
                button = Button.success("yes", "Job arbeiten");
            } else {
                Duration duration = Duration.between(
                        OffsetDateTime.now(), clan.getClanJobSelectCooldown().getExpireTime());
                button = Button.success(
                                "q",
                                "Job annehmbar in %d Stunden und %d Minuten"
                                        .formatted(duration.toHoursPart(), duration.toMinutesPart()))
                        .asDisabled();
            }
            Messenger.edit(
                    this,
                    event,
                    Session.State.DEFAULT,
                    response,
                    List.of(selectMenu, ActionRow.of(button)),
                    Session.ResponseType.SELECTION,
                    Session.ResponseType.BUTTON);
        } else if (!selectedOption.equals(Clan.ClanJobs.DEFAULT)
                && clan.getCurrentClanJob().equals(selectedOption)
                && !clan.getClanMemberMap().get(user.getUserId()).equals(Clan.ClanRoles.USER)
                && !clan.getClanMemberMap().get(user.getUserId()).equals(Clan.ClanRoles.SUPP)) {
            ActionRow cancelButton = ActionRowFactory.cancelButton("Aktuellen Job abbrechen");
            Messenger.edit(
                    this,
                    event,
                    Session.State.DEFAULT,
                    response,
                    List.of(selectMenu, cancelButton),
                    Session.ResponseType.SELECTION,
                    Session.ResponseType.BUTTON);
        } else {
            Messenger.edit(event, response, List.of(selectMenu));
        }
        return false;
    }

    public boolean state_0Button() {
        ButtonInteractionEvent event = (ButtonInteractionEvent) session.getNewEvent();
        ActionRow selectMenu = ActionRowFactory.clanJobSelection(clan, selectedOption);

        if (event.getButton().getId().equals("x")) {
            response = EmbedFactory.canceledResponse(
                    this,
                    Messages.CLAN_JOB_CANCEL,
                    clan.getName(),
                    clan.getCurrentClanJob().getName());

            clan.setCurrentClanJob(Clan.ClanJobs.DEFAULT);
            clan.setCurrentClanJobEnd(null);

        } else {
            clan.setCurrentClanJob(selectedOption);
            clan.setCurrentClanJobEnd(
                    new Cooldown(Cooldown.Type.CLAN_JOB, Duration.ofMinutes(selectedOption.getDuration())));
            clan.setClanJobSelectCooldown(new Cooldown(Cooldown.Type.CLAN_JOB_SELECT));

            response = EmbedFactory.successResponse(
                    this,
                    Messages.CLAN_JOB_SUCCESS,
                    clan.getName(),
                    clan.getCurrentClanJob().getName(),
                    clan.getCurrentClanJobEnd().getExpireTime().toEpochSecond());
        }
        Messenger.edit(
                this,
                event,
                Session.State.DEFAULT,
                response,
                List.of(selectMenu),
                Session.ResponseType.SELECTION,
                Session.ResponseType.BUTTON);
        return false;
    }
}
