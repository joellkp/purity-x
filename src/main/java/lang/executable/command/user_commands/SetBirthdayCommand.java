package lang.executable.command.user_commands;

import io.messenger.*;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@CommandProperties(
        names = "geburtstag",
        permissions = Permissions.USER,
        description = "Setze dein Geburtsdatum, um an deinem Geburtstag eine Überraschung zu erhalten!",
        optionType = { OptionType.NUMBER, OptionType.NUMBER },
        optionName = { "tag", "monat" },
        optionDesc = { "Der Tag deines Geburtsdatums", "Der Monat deines Geburtsdatums" },
        optionRequired = { true, true },
        embed = "Geburtstag"
)
public class SetBirthdayCommand extends Command {

    private int day = 0;
    private int month = 0;

    public SetBirthdayCommand() {}

    public SetBirthdayCommand(SlashCommandEvent event) {
        super(event);
        day = (int) event.getOptionsByName("tag").get(0).getAsDouble();
        month = (int) event.getOptionsByName("monat").get(0).getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new SetBirthdayCommand(event);
    }

    @Override
    public boolean isEligible() {
        return birthdayNotSet()
                && isCorrectDate();
    }

    @Override
    public boolean use() {
        user.setBirthday(OffsetDateTime.of(0, month, day, 0, 0, 0, 0, ZoneOffset.UTC));
        Messenger.respond(event, EmbedFactory.successResponse(this, Messages.BIRTHDAY_SET_SUCCESS, day, month), false);
        return true;
    }

    public boolean isCorrectDate() {
        if(month >= 1 && month <= 12 && day >= 1) {
            switch (month) {
                case 2 -> {
                    if(day <= 28) {
                        return true;
                    }
                }
                case 1,3,5,7,8,10,12 -> {
                    if(day <= 31) {
                        return true;
                    }
                }
                case 4,6,9,11 -> {
                    if(day <= 30) {
                        return true;
                    }
                }
             }
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.WRONG_DATE);
        return false;
    }

    public boolean birthdayNotSet() {
        if(user.getBirthday() == null) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.BIRTHDAY_ALREADY_SET);
        return false;
    }
}
