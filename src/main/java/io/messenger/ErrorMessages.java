package io.messenger;

public enum ErrorMessages implements ResponseMessage {

    INSUFFICIENT_PERMISSIONS("Unzureichende Rechte, um den Befehl ausführen zu können."),
    USER_IS_BOT("Der angegebene User darf kein Bot sein."),
    SELF_TAG("Du darfst dich nicht selber taggen."),
    AMOUNT_INCORRECT("Ungültige Anzahl.\nDie Zahl muss zwischen **%d** und **%d** liegen!"),
    NO_VOICECHANNEL("Du besitzt keinen eigenen Voicechannel!\nErstell einen, indem du auf %s klickst."),
    USER_NOT_IN_CHANNEL("%s befindet sich nicht in deinem Voicechannel."),
    ITEM_NOT_EXIST("Der Itemname oder die Abkürzung `%s` existiert nicht!"),
    ITEM_NOT_OWNED("Du besitzt das Item %s `%s` nicht.\nSchau doch im **Shop** (`/shop`) nach, ob du es dort erwerben kannst!"),
    ITEM_AMOUNT_NOT_OWNED("Du besitzt das Item %s `%s` nicht **%d** mal.\nBitte gib eine gültige Anzahl an oder erwirb es im **Shop** (`/shop`)."),
    ITEM_NOT_SELLABLE("Das Item %s `%s` kann nicht verkauft werden!"),
    ITEM_NOT_BUYABLE("Das Item %s `%s` ist nicht im Shop erwerblich!"),
    NOT_ENOUGH_MONEY("Du verfügst nicht über genug Credits, um dies durchführen zu können!"),
    AMOUNT_NOT_POSITIVE("Ungültige Menge.\nDie Anzahl darf nicht kleiner oder gleich 0 sein!"),
    NOT_MARRIED("Du musst verheiratet sein, um den Befehl ausführen zu können."),
    IS_TEAM_MEMBER("%s ist Teammitglied.\nDer Befehl lässt sich nicht auf Teammitglieder anwenden."),
    BIRTHDAY_ALREADY_SET("Du hast deinen Geburtstag bereits gesetzt!\nEröffne ein Support Ticket, falls du einen Fehler dabei gemacht hast."),
    WRONG_DATE("Ungültiges Geburtsdatum.\nBitte gib ein gültiges Datum an."),
    COOLDOWN_NOT_UP("Hinweis: %s %d"),
    CLAN_NOT_EXIST("Der angegebene Clan oder Clantag existiert nicht."),
    CLAN_NOT_OWNED("Du bist nicht der Gründer eines Clans oder der angegebene Clan gehört dir nicht!"),
    USER_NOT_IN_CLAN("%s ist nicht Mitglied vom Clan **%s**!"),
    USER_NOT_CLAN_RANK("%s den Clanrang **%s** haben, um den Befehl ausführen zu können."),
    CLAN_NOT_WORKING("Der Clan **%s** hat derzeit keinen Job, den du arbeiten kannst!"),
    USER_ALREADY_IN_CLAN("%s ist bereits ein Mitglied vom Clan **%s**."),
    CLAN_LIMIT_REACHED("%s ist bereits Mitglied von **3** Clans."),
    CLAN_FULL("Hinweis: %s"),
    CLAN_OWNER_NOT_LEAVE("Du kannst deinen eigenen Clan nicht verlassen!"),
    CLAN_TAG_NOT_SET("Dein Clan **%s** hat noch keinen Tag gesetzt.\nBitte setze zuerst einen mit `/clantag`."),
    INVALID_HEX("Hinweis 326"),
    CLAN_TAG_NOT_AVAILABLE("Der Clantag `%s` ist bereits vergeben!\nBitte wähle einen anderen aus und probiere es erneut."),
    CLAN_TAG_WRONG_FORMAT("Hinweis 327")


    ;

    private String message;

    ErrorMessages(final String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
