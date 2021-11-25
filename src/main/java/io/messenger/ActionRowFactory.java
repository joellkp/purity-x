package io.messenger;

import lang.PurityBot;
import lang.clans.Clan;
import lang.clans.ClanJobs;
import net.dv8tion.jda.api.entities.Emoji;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.Button;
import net.dv8tion.jda.api.interactions.components.Component;
import net.dv8tion.jda.api.interactions.components.selections.SelectionMenu;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ActionRowFactory {

    public static final String DEFAULT_ACCEPT_BUTTON_LABEL = "Bestätigen";
    public static final String DEFAULT_DECLINE_BUTTON_LABEL = "Abbrechen";

    public static ActionRow acceptButtons(@Nullable String successButtonName, @Nullable String dangerButtonName) {
        return ActionRow.of(
                Button.success("yes", successButtonName == null ? DEFAULT_ACCEPT_BUTTON_LABEL : successButtonName),
                Button.danger("no", dangerButtonName == null ? DEFAULT_DECLINE_BUTTON_LABEL : dangerButtonName));
    }

    public static ActionRow disableButtons(ActionRow buttonRow) {
        List<Component> buttons = new ArrayList<>();
        for (Button button : buttonRow.getButtons()) {
            buttons.add(button.asDisabled());
        }
        return ActionRow.of(buttons);
    }

    public static ActionRow successButton(@Nullable String buttonName) {
        return ActionRow.of(
                Button.success("yes", buttonName == null ? DEFAULT_ACCEPT_BUTTON_LABEL : buttonName)
        );
    }

    public static ActionRow cancelButton(@Nullable String buttonName) {
        return ActionRow.of(
                Button.danger("x", buttonName == null ? DEFAULT_DECLINE_BUTTON_LABEL : buttonName)
        );
    }

    public static ActionRow clanJobSelection(Clan clan, @Nullable ClanJobs selectedOption) {
        SelectionMenu.Builder builder = SelectionMenu.create(String.valueOf(clan.getName()));
        for(var job : ClanJobs.values()) {
            if(job.getRequiredXp() <= clan.getClanXpAmount()) {
                if(clan.getCurrentClanJob().equals(job)) {
                    builder.addOption("[Aktueller Job] " + job.getName(), job.name(), job.getDescription(), Emoji.fromEmote(PurityBot.jda.getEmoteById(job.getEmoteId())));
                } else {
                    builder.addOption(job.getName(), job.name(), job.getDescription(), Emoji.fromEmote(PurityBot.jda.getEmoteById(job.getEmoteId())));
                }
            }
        }
        builder.setPlaceholder(selectedOption == null ? "Job auswählen..." : selectedOption.getName());
        return ActionRow.of(builder.build());
    }
}
