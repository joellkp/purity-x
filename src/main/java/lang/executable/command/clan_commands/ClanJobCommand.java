package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import lang.clans.ClanJobs;
import lang.clans.ClanRoles;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import lang.executable.sessions.SessionState;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SelectionMenuEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.Button;
import net.dv8tion.jda.api.interactions.components.selections.SelectionMenu;
import net.dv8tion.jda.api.requests.restaction.interactions.ReplyAction;

import java.time.Duration;
import java.time.format.DateTimeFormatter;

@CommandProperties(
        names = "clanjob",
        permissions = Permissions.USER,
        description = "Clanjob Übersicht",
        optionType = OptionType.STRING,
        optionName = "clan",
        optionDesc = "Clan"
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
        if(selectedOption != null) {
            ReplyAction replyAction = event.replyEmbeds(EmbedFactory.dummy("Hinweis 187" + clan.getName() + "Hinweis 188" + clan.getCurrentClanJob().getName() + "Hinweis 189" + clan.getCurrentClanJobEnd().getExpireTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))))
                    .addActionRow(selectionMenuBuilder());
            if(clan.getClanMemberMap().get(user.getUserId()).equals(ClanRoles.USER)) {
                replyAction.queue((reply) -> {
                    long interactionId = reply.getInteraction().getIdLong();
                    session = new Session(event.getUser().getIdLong(), event, this, interactionId, null, SessionResponseType.SELECTION);
                });
            } else {
                replyAction.addActionRows(
                                ActionRow.of(Button.danger("x", "Aktuellen Job abbrechen")))
                .queue((reply) -> {
                    long interactionId = reply.getInteraction().getIdLong();
                    session = new Session(event.getUser().getIdLong(), event, this, interactionId, null, SessionResponseType.SELECTION, SessionResponseType.BUTTON);
                });
            }
        } else {
            event.replyEmbeds(EmbedFactory.dummy("Hinweis 187" + clan.getName())).addActionRow(selectionMenuBuilder())
                    .queue((reply) -> {
                        long interactionId = reply.getInteraction().getIdLong();
                        session = new Session(event.getUser().getIdLong(), event, this, interactionId, null, SessionResponseType.SELECTION);
                    });
        }
        return true;
    }

    @Override
    public void reply() {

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

        if(!selectedOption.equals(ClanJobs.DEFAULT) && !selectedOption.equals(clan.getCurrentClanJob()) && clan.getClanJobSelectCooldown() == null && !clan.getClanMemberMap().get(user.getUserId()).equals(ClanRoles.USER)) {
            event.editMessageEmbeds(EmbedFactory.dummy("Hinweis 190" + selectedOption.getName() + "Hinweis 191" + selectedOption.getDescription()))
                    .setActionRows(
                            ActionRow.of(selectionMenuBuilder()),
                            ActionRow.of(
                                    Button.success("y", clan.getCurrentClanJob().equals(ClanJobs.DEFAULT) ? "Arbeiten" : "Wechseln").asEnabled()))
                    .queue((reply) -> {
                        session.update(SessionState.DEFAULT, null, null, SessionResponseType.BUTTON, SessionResponseType.SELECTION);
                    });
        } else if(!selectedOption.equals(ClanJobs.DEFAULT) && clan.getCurrentClanJob().equals(selectedOption) && !clan.getClanMemberMap().get(user.getUserId()).equals(ClanRoles.USER)) {
            event.editMessageEmbeds(EmbedFactory.dummy("Hinweis 192" + selectedOption.getName() + "Hinweis 193" + clan.getCurrentClanJobEnd().getExpireTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))))
                    .setActionRows(
                            ActionRow.of(selectionMenuBuilder()),
                            ActionRow.of(
                                    Button.danger("x", "Aktuellen Job abbrechen")))
                    .queue();
        } else if(!selectedOption.equals(ClanJobs.DEFAULT)) {
            event.editMessageEmbeds(EmbedFactory.dummy("Hinweis 190" + selectedOption.getName() + "Hinweis 191" + selectedOption.getDescription()))
                    .setActionRows(
                            ActionRow.of(selectionMenuBuilder()))
                    .queue();
        } else {
            event.editMessageEmbeds(EmbedFactory.dummy("Hinweis 194"))
                    .setActionRows(
                            ActionRow.of(selectionMenuBuilder())
                    ).queue();
        }
        return false;
    }

    public boolean state_0Button() {
        ButtonClickEvent event = (ButtonClickEvent) session.getNewEvent();
        MessageEmbed response;
        if(event.getButton().getId().equals("x"))  {

            clan.setCurrentClanJob(ClanJobs.DEFAULT);
            clan.setCurrentClanJobEnd(null);
            event.editMessageEmbeds(EmbedFactory.dummy("Hinweis 195"))
                    .setActionRows(
                            ActionRow.of(selectionMenuBuilder()),
                            ActionRow.of(
                                    Button.danger("x", "Aktuellen Job abbrechen").asDisabled()))
                    .queue();
            return false;

        } else {
            clan.setCurrentClanJob(selectedOption);
            clan.setCurrentClanJobEnd(new Cooldown(CooldownType.CLAN_JOB, Duration.ofMinutes(selectedOption.getDuration())));
            clan.setClanJobSelectCooldown(new Cooldown(CooldownType.CLAN_JOB_SELECT));

            response = EmbedFactory.dummy("Hinweis 196" + selectedOption.getName() + "Hinweis 197"
                    + clan.getCurrentClanJobEnd().getExpireTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")));
        }
        event.editMessageEmbeds(response)
                .setActionRows(
                        ActionRow.of(selectionMenuBuilder()),
                        ActionRow.of(
                                Button.success("y", "Arbeiten").asDisabled()))
                .queue();
        return false;
    }

    public SelectionMenu selectionMenuBuilder() {
        SelectionMenu.Builder builder = SelectionMenu.create(String.valueOf(user.getUserId()));
        for(var job : ClanJobs.values()) {
            if(job.getRequiredXp() <= clan.getClanXpAmount()) {
                if(clan.getCurrentClanJob().equals(job)) {
                    builder.addOption("Hinweis 198" + job.getName(), job.name(), job.getDescription());
                } else {
                    builder.addOption(job.getName(), job.name(), job.getDescription());
                }
            }
        }
        builder.setPlaceholder(selectedOption == null ? "Job auswählen..." : selectedOption.getName());
        return builder.build();
    }
}
