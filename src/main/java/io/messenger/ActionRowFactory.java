package io.messenger;

import constants.Constants;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import lang.Clan;
import lang.Server;
import lang.executable.command.info_commands.LeaderboardCommand;
import lang.executable.item.Item;
import lang.time.Poll;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.ItemComponent;
import net.dv8tion.jda.api.interactions.components.buttons.Button;
import net.dv8tion.jda.api.interactions.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.interactions.components.selections.StringSelectMenu;

public class ActionRowFactory {

    public static final String DEFAULT_ACCEPT_BUTTON_LABEL = "Bestätigen";
    public static final String DEFAULT_DECLINE_BUTTON_LABEL = "Abbrechen";

    public static ActionRow acceptButtons(@Nullable String successButtonName, @Nullable String dangerButtonName) {
        return ActionRow.of(List.of(
                Button.success("yes", successButtonName == null ? DEFAULT_ACCEPT_BUTTON_LABEL : successButtonName),
                Button.danger("no", dangerButtonName == null ? DEFAULT_DECLINE_BUTTON_LABEL : dangerButtonName)));
    }

    public static ActionRow giveawayEnterButton() {
        return ActionRow.of(Button.secondary("giveaway", Emoji.fromFormatted(Constants.VIOLETCHECK_EMOTE)));
    }

    public static ActionRow pollButtons(Poll poll, boolean disabled) {
        List<ItemComponent> buttons = new ArrayList<>();
        int i = 0;
        for (String emoji : poll.getChoices().values()) {
            Button button = Button.secondary("answer " + i, Emoji.fromFormatted(emoji));
            if (disabled) {
                button = button.asDisabled();
            }
            buttons.add(button);
            i++;
        }
        return ActionRow.of(buttons);
    }

    public static ActionRow successButton(@Nullable String buttonName) {
        return ActionRow.of(Button.success("yes", buttonName == null ? DEFAULT_ACCEPT_BUTTON_LABEL : buttonName));
    }

    public static ActionRow cancelButton(@Nullable String buttonName) {
        return ActionRow.of(Button.danger("x", buttonName == null ? DEFAULT_DECLINE_BUTTON_LABEL : buttonName));
    }

    public static ActionRow emoteButton(String buttonName, String id, Emoji emoji) {
        return ActionRow.of(Button.of(ButtonStyle.PRIMARY, id, buttonName, emoji));
    }

    public static ActionRow pageButtons(int page, int maxPage, boolean centerDisabled) {
        Button farLeft = Button.primary("START " + 1, Emoji.fromFormatted(Constants.FARLEFT_EMOTE));
        Button left = Button.primary("PAGE " + (page - 1), Emoji.fromFormatted(Constants.LEFT_EMOTE));
        Button center = Button.primary("SWAP ", Emoji.fromFormatted(Constants.CENTER_EMOTE));
        Button right = Button.primary("PAGE " + (page + 1), Emoji.fromFormatted(Constants.RIGHT_EMOTE));
        Button farRight = Button.primary("END " + maxPage, Emoji.fromFormatted(Constants.FARRIGHT_EMOTE));
        if (page == 1) {
            left = left.asDisabled();
            farLeft = farLeft.asDisabled();
        }
        if (page == maxPage) {
            right = right.asDisabled();
            farRight = farRight.asDisabled();
        }
        if (centerDisabled) {
            center = center.asDisabled();
        }
        return ActionRow.of(farLeft, left, center, right, farRight);
    }

    public static ActionRow clanJobSelection(Clan clan, @Nullable Clan.ClanJobs selectedOption) {
        StringSelectMenu.Builder builder = StringSelectMenu.create(String.valueOf(clan.getName()));

        for (var job : Clan.ClanJobs.values()) {
            if (job.getRequiredXp() <= clan.getClanXpAmount()) {
                if (clan.getCurrentClanJob().equals(job)) {
                    builder.addOption(
                            "[Aktueller Job] " + job.getName(),
                            job.name(),
                            job.getDescription(),
                            Emoji.fromFormatted(Constants.LOCK_EMOTE_NAME));
                } else {
                    builder.addOption(
                            job.getName(), job.name(), job.getDescription(), Emoji.fromFormatted(job.getEmoji()));
                }
            }
        }

        builder.setPlaceholder(selectedOption == null ? "Job auswählen..." : selectedOption.getName());
        return ActionRow.of(builder.build());
    }

    public static ActionRow leaderboardSelection(LeaderboardCommand command) {
        StringSelectMenu.Builder builder = StringSelectMenu.create("lb");

        builder.addOption(
                        "User Ansehen",
                        LeaderboardCommand.Options.XP.name(),
                        "Rangliste vom Ansehen (XP) der User des Servers",
                        Emoji.fromFormatted(Constants.XP_EMOTE))
                .addOption(
                        "User Credits",
                        LeaderboardCommand.Options.MONEY.name(),
                        "Rangliste vom Credits-Stand der User des Servers",
                        Emoji.fromFormatted(Constants.CURRENCY_EMOTE))
                .addOption(
                        "Clan Gesamtansehen",
                        LeaderboardCommand.Options.CLAN.name(),
                        "Rangliste vom Gesamtansehen der Cläne des Servers",
                        Emoji.fromFormatted(Constants.XP_EMOTE));

        builder.setPlaceholder(command.getSelectedOption().toString());
        return ActionRow.of(builder.build());
    }

    public static ActionRow colorChooserSelection(int grade, Item item, @Nullable Constants.ColorRoles selectedOption) {
        StringSelectMenu.Builder builder = StringSelectMenu.create("cc");
        List<Long> roleList = item.getEvent().getMember().getRoles().stream()
                .map(Role::getIdLong)
                .collect(Collectors.toList());
        Map<String, Long> roleMap = item.getServer().getRoleMap().get(Server.IdKeys.ROLE_COLOR_MAP);

        for (Constants.ColorRoles color : Constants.ColorRoles.getRoleList(grade)) {
            if (!roleList.contains(roleMap.get(color.toString()))) {
                builder.addOption(color.getGerman(), color.toString(), Emoji.fromFormatted(color.getEmote()));
            }
        }
        builder.setPlaceholder(selectedOption == null ? "Farbe auswählen..." : selectedOption.getGerman());
        return ActionRow.of(builder.build());
    }

    public static ActionRow profileBorderSelection(Item item, Constants.BorderRoles selectedOption) {
        StringSelectMenu.Builder builder = StringSelectMenu.create("pb");
        List<Long> roleList = item.getEvent().getMember().getRoles().stream()
                .map(Role::getIdLong)
                .collect(Collectors.toList());
        Map<String, Long> roleMap = item.getServer().getRoleMap().get(Server.IdKeys.ROLE_BORDER_MAP);

        for (Constants.BorderRoles border : Constants.BorderRoles.values()) {
            if (!roleList.contains(roleMap.get(border.toString() + "1"))) {
                Role role = item.getEvent().getGuild().getRoleById(roleMap.get(border.toString() + "2"));
                builder.addOption(
                        border.getGerman(), border.toString(), role.getName(), Emoji.fromFormatted(border.getEmote()));
            }
        }
        builder.setPlaceholder(selectedOption == null ? "Rahmen auswählen..." : selectedOption.getGerman());
        return ActionRow.of(builder.build());
    }
}
