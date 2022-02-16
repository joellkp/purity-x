package io.messenger;

import constants.ConstantsBorderRoles;
import constants.ConstantsColorRoles;
import lang.PurityBot;
import lang.clans.Clan;
import lang.clans.ClanJobs;
import lang.executable.item.Item;
import net.dv8tion.jda.api.entities.Emoji;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.Button;
import net.dv8tion.jda.api.interactions.components.ButtonStyle;
import net.dv8tion.jda.api.interactions.components.Component;
import net.dv8tion.jda.api.interactions.components.selections.SelectionMenu;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    public static ActionRow emoteButton(String buttonName, String id, Emoji emoji) {
        return ActionRow.of(
                Button.of(ButtonStyle.PRIMARY, id, buttonName, emoji)
        );
    }

    public static ActionRow pageButtons(int page, int maxPage) {
        Button farLeft = Button.primary("START " + 1, Emoji.fromMarkdown("⏪"));
        Button left = Button.primary("PAGE " + (page - 1), Emoji.fromMarkdown("◀"));
        Button right = Button.primary("PAGE " + (page + 1), Emoji.fromMarkdown("▶"));
        Button farRight = Button.primary("END " + maxPage, Emoji.fromMarkdown("⏩"));
        if(page == 1) {
            left = left.asDisabled();
            farLeft = farLeft.asDisabled();
        } else if(page == maxPage) {
            right = right.asDisabled();
            farRight = farRight.asDisabled();
        }
        return ActionRow.of(farLeft, left, right, farRight);
    }



    public static ActionRow clanJobSelection(Clan clan, @Nullable ClanJobs selectedOption) {
        SelectionMenu.Builder builder = SelectionMenu.create(String.valueOf(clan.getName()));

        for(var job : ClanJobs.values()) {
            if(job.getRequiredXp() <= clan.getClanXpAmount()) {
                if(clan.getCurrentClanJob().equals(job)) {
                    builder.addOption("[Aktueller Job] " + job.getName(), job.name(), job.getDescription(), Emoji.fromEmote(PurityBot.jda.getEmoteById(400202L)));
                } else {
                    builder.addOption(job.getName(), job.name(), job.getDescription(), Emoji.fromEmote(PurityBot.jda.getEmoteById(job.getEmoteId())));
                }
            }
        }

        builder.setPlaceholder(selectedOption == null ? "Job auswählen..." : selectedOption.getName());
        return ActionRow.of(builder.build());
    }

    public static ActionRow colorChooserSelection(int grade, Item item, @Nullable ConstantsColorRoles selectedOption) {
        SelectionMenu.Builder builder = SelectionMenu.create("cc");
        List<Long> roleList = item.getEvent().getMember().getRoles().stream().map(Role::getIdLong).collect(Collectors.toList());
        Map<String, Long> roleMap = item.getServer().getRoleColorMap();

        for(ConstantsColorRoles color : ConstantsColorRoles.getRoleList(grade)) {
            if(!roleList.contains(roleMap.get(color.toString()))) {
                builder.addOption(color.getGerman(), color.toString(), Emoji.fromMarkdown(color.getEmote()));
            }
        }
        builder.setPlaceholder(selectedOption == null ? "Farbe auswählen..." : selectedOption.getGerman());
        return ActionRow.of(builder.build());
    }

    public static ActionRow profileBorderSelection(Item item, ConstantsBorderRoles selectedOption) {
        SelectionMenu.Builder builder = SelectionMenu.create("pb");
        List<Long> roleList = item.getEvent().getMember().getRoles().stream().map(Role::getIdLong).collect(Collectors.toList());
        Map<String, Long> roleMap = item.getServer().getRoleBorderMap();

        for(ConstantsBorderRoles border : ConstantsBorderRoles.values()) {
            if(!roleList.contains(roleMap.get(border.toString() + "1"))) {
                Role role = item.getEvent().getGuild().getRoleById(roleMap.get(border.toString() + "2"));
                builder.addOption(border.getGerman(), border.toString(), role.getName(), Emoji.fromMarkdown(border.getEmote()));
            }
        }
        builder.setPlaceholder(selectedOption == null ? "Rahmen auswählen..." : selectedOption.getGerman());
        return ActionRow.of(builder.build());
    }
}
