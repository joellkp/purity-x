package lang.executable.item;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface ItemProperties {

    String name();
    String[] alias() default "";
    String emote();
    String imageUrl() default "";
    String description() default "";
    boolean usable() default false;
    double sellValue() default 0.0;
    double shopPrice() default 0.0;


}
