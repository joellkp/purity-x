package lang.executable.command.info_commands;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import java.util.List;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Session;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.ComponentInteraction;

@CommandProperties(
        names = {"leaderboard", "lb"},
        permissions = Executable.Permissions.USER,
        description = "Lass dir die Ranglisten von Ansehen, Credits und Clane anzeigen.",
        embed = "Rangliste")
public class LeaderboardCommand extends InfoCommand {

    private Options selectedOption = Options.XP;
    private Options sortOption = Options.HIGHEST;
    private int page = 1;

    public LeaderboardCommand() {}

    public LeaderboardCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new LeaderboardCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        int maxPage = (int) Math.ceil((int) server.getUsers().values().stream()
                        .filter(x -> !x.isBanned())
                        .count()
                / 6.0);
        response = EmbedFactory.leaderboardEmbed(this);
        ActionRow menu = ActionRowFactory.leaderboardSelection(this);
        ActionRow buttons = ActionRowFactory.pageButtons(page, maxPage, false);
        Messenger.respond(
                this,
                event,
                List.of(response),
                List.of(menu, buttons),
                Session.ResponseType.SELECTION,
                Session.ResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        if (session.getReceivedResponseType().equals(Session.ResponseType.SELECTION)) {
            state_0Selection();
        } else {
            state_0Button();
        }
        int maxPage = (int) Math.ceil((selectedOption == Options.CLAN
                        ? server.getClans().size()
                        : server.getUsers().values().stream()
                                .filter(x -> !x.isBanned())
                                .count())
                / 6.0);
        ActionRow menu = ActionRowFactory.leaderboardSelection(this);
        ActionRow buttons = ActionRowFactory.pageButtons(page, maxPage, false);
        Messenger.edit(
                this,
                (ComponentInteraction) session.getNewEvent(),
                Session.State.DEFAULT,
                EmbedFactory.leaderboardEmbed(this),
                List.of(menu, buttons),
                Session.ResponseType.SELECTION,
                Session.ResponseType.BUTTON);
        return false;
    }

    public void state_0Selection() {
        StringSelectInteractionEvent event = (StringSelectInteractionEvent) session.getNewEvent();
        String label = event.getSelectedOptions().get(0).getLabel();
        selectedOption = Options.valueOf(label);
    }

    public void state_0Button() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();
        if (newEvent.getButton().getId().startsWith("SWAP")) {
            sortOption = sortOption == Options.HIGHEST ? Options.LOWEST : Options.HIGHEST;
        } else {
            page = Integer.parseInt(newEvent.getButton().getId().split(" ")[1]);
        }
    }

    public enum Options {
        XP("User Ansehen"),
        MONEY("User Credits"),
        CLAN("Clan Gesamtansehen"),
        LOWEST("in absteigender Folge"),
        HIGHEST("in aufsteigender Folge");

        private final String name;

        Options(final String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public Options getSelectedOption() {
        return selectedOption;
    }

    public Options getSortOption() {
        return sortOption;
    }

    public int getPage() {
        return page;
    }
}
