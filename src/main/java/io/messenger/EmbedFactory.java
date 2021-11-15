package io.messenger;

import constants.ConstantsEmbed;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.clan_items.ClanFounder;
import lang.executable.item.items.clan_items.QuarterExpansion;
import lang.executable.item.items.clan_items.QuarterLicense;
import lang.executable.item.items.functional_items.*;
import lang.executable.item.items.self_items.ColorChooser1;
import lang.executable.item.items.self_items.ColorChooser2;
import lang.executable.item.items.self_items.ProfileBorder;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;

import javax.annotation.Nullable;
import java.awt.*;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

public class EmbedFactory {

    private static EmbedBuilder eb;
    public static final String WELCOME_MESSAGE_IMAGE = " ";
    public static final String FOOTER_MESSAGE = "Hinweis 16";
    public static final String BOT_ICON = "https://example.invalid/resource/8";
    public static final String EMBED_FIXED_WIDTH_IMAGE_URL = "https://example.invalid/resource/9";
    public static final String EMBED_FIXED_WIDTH_IMAGE_LIGHT_BLUE = "https://example.invalid/resource/10";
    public static final String ERROR_IMAGE_URL = "https://example.invalid/resource/297";
    public static final String PROPOSE_THUMBNAIL_URL = "https://example.invalid/resource/11";
    public static final String CURRENCY_NAME = "option_12";
    public static final Color COLOR_CYAN = new Color(0,255,159);
    public static final Color COLOR_YELLOW = new Color(252, 236, 12);
    public static final Color COLOR_VIOLET = new Color(189, 0, 255);
    public static final Color COLOR_PINK = new Color(254, 0, 127);
    public static final Color COLOR_LIGHT_BLUE = new Color(0, 184, 255);
    public static final Color COLOR_INVISIBLE = new Color(47, 49, 54);
    public static final Map<Integer, Item> SHOP_ITEM_ORDER = new HashMap<>();
    static {
        SHOP_ITEM_ORDER.put(1, new Junk());
        SHOP_ITEM_ORDER.put(2, new Metal());
        SHOP_ITEM_ORDER.put(3, new Jewelry());
        SHOP_ITEM_ORDER.put(4, new Pin());
        SHOP_ITEM_ORDER.put(5, new ImageLicense());
        SHOP_ITEM_ORDER.put(6, new XpBoost());
        SHOP_ITEM_ORDER.put(7, new ProfileBorder());
        SHOP_ITEM_ORDER.put(8, new Ring());
        SHOP_ITEM_ORDER.put(9, new Lootbox());
        SHOP_ITEM_ORDER.put(10, new PinBox());
        SHOP_ITEM_ORDER.put(11, new ImageLicenseBox());
        SHOP_ITEM_ORDER.put(12, new ColorChooser1());
        SHOP_ITEM_ORDER.put(13, new GoldenPin());
        SHOP_ITEM_ORDER.put(14, new ImagePermission());
        SHOP_ITEM_ORDER.put(15, new ColorChooser2());
        SHOP_ITEM_ORDER.put(16, new ClanFounder());
        SHOP_ITEM_ORDER.put(17, new QuarterLicense());
        SHOP_ITEM_ORDER.put(18, new QuarterExpansion());
    }

    public static MessageEmbed errorResponse(Command command, ErrorMessages errorMessage, @Nullable Object... objects) {

        eb = new EmbedBuilder();
        String title = command.getClass().getAnnotation(CommandProperties.class).embed().formatted(command.getEvent().getUser().getName());
        String description = objects == null ? errorMessage.getMessage() : errorMessage.getMessage().formatted(objects);
        description = "%s".formatted(description);

        return eb
                .setAuthor(title, null, command.getEvent().getUser().getEffectiveAvatarUrl())
                .setThumbnail(ERROR_IMAGE_URL)
                .addField("", description, true)
                .setImage(EMBED_FIXED_WIDTH_IMAGE_URL)
                .setColor(COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();
    }


}
