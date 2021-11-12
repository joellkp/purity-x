package lang.executable.command;

import lang.executable.Permissions;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface CommandProperties {

    String[] names();
    Permissions[] permissions() default Permissions.USER;
    String description() default "";
    OptionType[] optionType() default {};
    String[] optionName() default "";
    String[] optionDesc() default "";
    boolean[] optionRequired() default false;

}
