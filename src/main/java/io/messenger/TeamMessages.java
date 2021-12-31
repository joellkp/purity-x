package io.messenger;

public enum TeamMessages implements ResponseMessage {

    ADDITEM("**%d** %s `%s` %s gegeben."),
    ADDITEM_ALL("**%d** %s `%s` jedem gegeben."),
    REMOVEITEM("**%d** %s `%s` von %s entfernt."),
    REMOVEITEM_ALL("**%d** %s `%s` jedem entfernt."),
    ADDMONEY("**%1$,.2f** Credits an %2$s gegeben."),
    XPMULTI("Server XP Multiplier auf **%1$,.2f** gesetzt."),
    PERM("%s Recht `%s` %s."),
    PERMS("%s's Rechte sind: `%s`"),
    BAN("%s wurde %s von %s gebannt."),
    UNBAN("%s wurde von %s entbannt"),
    BADREPREMOVE("%s's Berüchtigkeitsgrad wurde entfernt."),
    BADREP("%s's Berüchtigkeitsgrad wurde auf **%d** gesetzt.\nVerfalldatum: <t:%d:F>"),
    CLEAR("%d Nachrichten %s im Channel %s gelöscht."),
    JAIL("%s wurde von %s %s.\nGrund: `%s`"),
    KICK("%s wurde von %s gekickt.\n Grund: `%s`"),
    MUTE("%s wurde von %s bis <t:%d:F> gemutet."),
    UNMUTE("%s wurde von %s entmutet."),
    VC_MUTE("%s wurde von %s bis <t:%d:F> gemutet."),
    VC_UNMUTE("%s wurde von %s entmutet."),
    RELOAD("Server wurde von %s erfolgreich reloadet.")
    ;

    private String message;

    TeamMessages(final String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
