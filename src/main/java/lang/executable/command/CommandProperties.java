package lang.executable.command;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import lang.executable.Executable;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@Retention(RetentionPolicy.RUNTIME)
public @interface CommandProperties {

    String[] names();

    Executable.Permissions[] permissions() default Executable.Permissions.USER;

    String description() default "Keine Beschreibung gesetzt";

    String help() default "Keine Hilfenachricht gesetzt";

    String embed() default "Benutzung";

    OptionType[] optionType() default {};

    String[] optionName() default "";

    String[] optionDesc() default "";

    boolean[] optionRequired() default false;

    String[] optionRange() default "";

    String[] optionChoices() default "";

    boolean[] optionAutocomplete() default false;
}
