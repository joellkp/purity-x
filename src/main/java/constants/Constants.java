package constants;

import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static constants.ConstantsColorRoles.*;

public class Constants {

    public static final String PATH = "value_298";
    public static final String BACKUP_PATH = "value_299";
    public static final String TEMP = "value_300";
    public static final double XP_GAIN_AMOUNT = 5.0;
    public static final double XP_MULTIPLIER = 1.0;
    public static final Map<Integer, Double> XP_REQUIRED_LEVEL_UP = new HashMap<>();
    public static final int REQUIRED_LEVEL_FOR_CLAN = 5;
    public static final String DEFAULT_PIN_EMOTE_NAME = "pinD";
    public static final String GOLD_PIN_EMOTE_NAME = "pinG";
    public static final String LOCK_EMOTE_NAME = "value_3";
    public static final String YES_EMOTE_NAME = "value_4";
    public static final String NO_EMOTE_NAME = "value_5";
    public static final String CUSTOM_ROLE_NAME = "🧨";
    public static final String LOCK_EMOTE_ID = "400127";
    public static final Color DISCORD_TRANSPARENT_COLOR = Color.decode("value_6");
    public static final String CURRENCY_NAME = "Credits";
    public static final String CURRENCY_WITH_EMOTE = "Credits";
    public static final int BORDER_ROLES_AMOUNT = 4;
    public static final int BACKUP_TIME = 1800;
    public static final int UPDATE_TIME = 5;
    public static final int RATE_CHANGE_TIME = 900;
    public static final double DEFAULT_JUNK_RATE = 25.0;
    public static final double MAXIMUM_JUNK_RATE = 35.0;
    public static final double MINIMUM_JUNK_RATE = 10.0;
    public static final double DEFAULT_METAL_RATE = 100.0;
    public static final double MAXIMUM_METAL_RATE = 125.0;
    public static final double MINIMUM_METAL_RATE = 75.0;
    public static final double DEFAULT_JEWELRY_RATE = 250.0;
    public static final double MAXIMUM_JEWELRY_RATE = 350.0;
    public static final double MINIMUM_JEWELRY_RATE = 200.0;
    public static final double RATE_CHANGE_PERCENTILE = 0.2;
    static {

        XP_REQUIRED_LEVEL_UP.put(1, 50.0);
        XP_REQUIRED_LEVEL_UP.put(2, 65.0);
        XP_REQUIRED_LEVEL_UP.put(3, 80.0);
        XP_REQUIRED_LEVEL_UP.put(4, 100.0);
        XP_REQUIRED_LEVEL_UP.put(5, 120.0);
        XP_REQUIRED_LEVEL_UP.put(6, 150.0);
        XP_REQUIRED_LEVEL_UP.put(7, 190.0);
        XP_REQUIRED_LEVEL_UP.put(8, 240.0);
        XP_REQUIRED_LEVEL_UP.put(9, 300.0);
        XP_REQUIRED_LEVEL_UP.put(10, 375.0);

        XP_REQUIRED_LEVEL_UP.put(11, 465.0);
        XP_REQUIRED_LEVEL_UP.put(12, 580.0);
        XP_REQUIRED_LEVEL_UP.put(13, 730.0);
        XP_REQUIRED_LEVEL_UP.put(14, 910.0);
        XP_REQUIRED_LEVEL_UP.put(15, 1140.0);
        XP_REQUIRED_LEVEL_UP.put(16, 1420.0);
        XP_REQUIRED_LEVEL_UP.put(17, 1775.0);
        XP_REQUIRED_LEVEL_UP.put(18, 2220.0);
        XP_REQUIRED_LEVEL_UP.put(19, 2775.0);
        XP_REQUIRED_LEVEL_UP.put(20, 3470.0);

        XP_REQUIRED_LEVEL_UP.put(21, 4340.0);
        XP_REQUIRED_LEVEL_UP.put(22, 5420.0);
        XP_REQUIRED_LEVEL_UP.put(23, 6775.0);
        XP_REQUIRED_LEVEL_UP.put(24, 8470.0);
        XP_REQUIRED_LEVEL_UP.put(25, 10590.0);
        XP_REQUIRED_LEVEL_UP.put(26, 13235.0);
        XP_REQUIRED_LEVEL_UP.put(27, 16545.0);
        XP_REQUIRED_LEVEL_UP.put(28, 20680.0);
        XP_REQUIRED_LEVEL_UP.put(29, 25850.0);
        XP_REQUIRED_LEVEL_UP.put(30, 32310.0);

        XP_REQUIRED_LEVEL_UP.put(31, 40390.0);
        XP_REQUIRED_LEVEL_UP.put(32, 50490.0);
        XP_REQUIRED_LEVEL_UP.put(33, 63110.0);
        XP_REQUIRED_LEVEL_UP.put(34, 78885.0);
        XP_REQUIRED_LEVEL_UP.put(35, 98610.0);
        XP_REQUIRED_LEVEL_UP.put(36, 123260.0);
        XP_REQUIRED_LEVEL_UP.put(37, 154075.0);
        XP_REQUIRED_LEVEL_UP.put(38, 192590.0);
        XP_REQUIRED_LEVEL_UP.put(39, 240740.0);
        XP_REQUIRED_LEVEL_UP.put(40, 300925.0);

        XP_REQUIRED_LEVEL_UP.put(41, 376160.0);
        XP_REQUIRED_LEVEL_UP.put(42, 470200.0);
        XP_REQUIRED_LEVEL_UP.put(43, 587750.0);
        XP_REQUIRED_LEVEL_UP.put(44, 734685.0);
        XP_REQUIRED_LEVEL_UP.put(45, 918355.0);
        XP_REQUIRED_LEVEL_UP.put(46, 1147945.0);
        XP_REQUIRED_LEVEL_UP.put(47, 1434930.0);
        XP_REQUIRED_LEVEL_UP.put(48, 1793660.0);
        XP_REQUIRED_LEVEL_UP.put(49, 2242080.0);
        XP_REQUIRED_LEVEL_UP.put(50, 2802600.0);

    }
}
