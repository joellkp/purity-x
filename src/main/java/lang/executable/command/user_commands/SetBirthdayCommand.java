package lang.executable.command.user_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "geburtstag",
        permissions = Executable.Permissions.USER,
        description = "Setze dein Geburtsdatum, um an deinem Geburtstag eine Überraschung zu erhalten!",
        optionType = {OptionType.NUMBER, OptionType.STRING},
        optionName = {"tag", "monat"},
        optionDesc = {"Der Tag deines Geburtsdatums", "Der Monat deines Geburtsdatums"},
        optionRequired = {true, true},
        optionRange = {"1,31", ""},
        optionChoices = {
            "",
            "Januar, Februar, März, April, Mai, Juni, Juli, August, September, Oktober, November, Dezember"
        },
        embed = "Geburtstag")
public class SetBirthdayCommand extends Command {

    private int day = 0;
    private int month = 0;

    public SetBirthdayCommand() {}

    public SetBirthdayCommand(SlashCommandInteractionEvent event) {
        super(event);
        day = (int) event.getOptionsByName("tag").get(0).getAsDouble();
        month = Months.value(event.getOption("monat").getAsString().toUpperCase(Locale.ROOT));
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new SetBirthdayCommand(event);
    }

    @Override
    public boolean isEligible() {
        return birthdayNotSet() && isCorrectDate();
    }

    @Override
    public boolean use() {
        user.setBirthday(OffsetDateTime.of(0, month, day, 0, 0, 0, 0, ZoneOffset.UTC));
        Messenger.respond(event, EmbedFactory.successResponse(this, Messages.BIRTHDAY_SET_SUCCESS, day, month), false);
        return true;
    }

    public boolean isCorrectDate() {
        if (month >= 1 && month <= 12 && day >= 1) {
            switch (month) {
                case 2 -> {
                    if (day <= 29) {
                        return true;
                    }
                }
                case 1, 3, 5, 7, 8, 10, 12 -> {
                    if (day <= 31) {
                        return true;
                    }
                }
                case 4, 6, 9, 11 -> {
                    if (day <= 30) {
                        return true;
                    }
                }
            }
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.WRONG_DATE);
        return false;
    }

    public boolean birthdayNotSet() {
        if (user.getBirthday() == null) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.BIRTHDAY_ALREADY_SET);
        return false;
    }

    public enum Months {
        JANUAR(1),
        FEBRUAR(2),
        MÄRZ(3),
        APRIL(4),
        MAI(5),
        JUNI(6),
        JULI(7),
        AUGUST(8),
        SEPTEMBER(9),
        OKTOBER(10),
        NOVEMBER(11),
        DEZEMBER(12);

        private final int number;

        Months(final int number) {
            this.number = number;
        }

        public int getNumber() {
            return number;
        }

        public static int value(String name) {
            for (Months month : Months.values()) {
                if (month.toString().equalsIgnoreCase(name)) return month.getNumber();
            }
            return 1;
        }
    }
}
