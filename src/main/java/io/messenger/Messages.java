package io.messenger;

public enum Messages implements ResponseMessage {

    CANCEL("Der Vorgang wurde abgebrochen."),
    VOICE_USER_LIMIT_SUCCESS("Das Userlimit deines Voicechannels %s wurde erfolgreich auf **%d** gesetzt."),
    VOICE_PERMIT_SUCCESS("Erfolgreich %s zu deinem Voicechannel %s hinzugefügt."),
    VOICE_DENY_SUCCESS("Erfolgreich deinen Voicechannel %s bearbeitet."),
    VOICE_LOCK_SUCCESS("Erfolgreich deinen Voicechannel %s **%s**."),
    VOICE_KICK_SUCCESS("Erfolgreich %s aus deinem Voicechannel entfernt.\nBei Problemen solltest du ein Staff-Mitglied kontaktieren oder ein Support Ticket eröffnen."),
    BIRTHDAY_SET_SUCCESS("Erfolgreich dein Geburtsdatum auf den **%d.%d** gesetzt!"),
    SELL_ITEM_QUESTION("Hinweis: %s %s %d %4$,.2f"),
    SELL_ITEM_SUCCESS("Hinweis: %s %s %d %4$,.2f %5$,.2f"),
    BUY_ITEM_QUESTION("Hinweis: %s %s %d %4$,.2f"),
    BUY_ITEM_SUCCESS("Hinweis: %s %s %d %4$,.2f %5$,.2f"),
    PAY_SUCCESS("Hinweis: %1$,.2f %2$s %3$,.2f"),
    DIVORCE_QUESTION("Möchtest du dich wirklich von %s scheiden?\n\nHochzeitsdatum: <t:%d:F>"),
    DIVORCE_SUCCESS("Erfolgreich die aktuelle Ehe beendet."),
    CHECKIN_SUCCESS("Hinweis: %1$,.2f %2$s %3$,.2f"),
    CLAN_DELETE_QUESTION("Bist du dir sicher, dass du deinen Clan **%s** mitsamt seiner Mitglieder und Komponenten löschen willst?\n\n*Dieser Vorgang kann nicht rückgängig gemacht werden.*"),
    CLAN_DELETE_SUCCESS("Clan **%s** erfolgreich gelöscht."),
    CLAN_DEMOTE_SUCCESS("Hinweis: %s %s"),
    CLAN_PROMOTE_SUCCESS("Hinweis: %s %s"),
    CLAN_INVITE_QUESTION("Du wurdest von %s eingeladen, dem Clan **%s** beizutreten.\n\n> Einladung annehmen?"),
    CLAN_INVITE_SUCCESS("Herzlichen Glückwunsch, %s!\nDu bist erfolgreich dem Clan **%s** beigetreten."),
    CLAN_KICK_SUCCESS("%s wurde aus dem Clan **%s** gekickt."),
    CLAN_LEAVE_QUESTION("Willst du wirklich den Clan **%s** verlassen?"),
    CLAN_LEAVE_SUCCESS("Du hast den Clan **%s** erfolgreich verlassen."),
    CLAN_TAG_COLOR_SUCCESS("%s\nErfolgreich die Farbe der Clanrolle des Clans **%s** geändert."),
    CLAN_TAG_SUCCESS("Erfolgreich den Clantag vom Clan **%s** zu `%s` geändert."),
    CLAN_WORK_SUCCESS("Hinweis: %s %s %d"),
    CLAN_JOB_CANCEL("**%s** hat den Job *%s* abgebrochen."),
    CLAN_JOB_SUCCESS("**%s** hat den Job *%s* angefangen zu arbeiten.\n\n> Vorraussichtlich beendet:\n<t:%d:F>"),
    BALANCE_SHOW("Hinweis: %1$s %2$,.2f"),
    CLANFOUNDER_QUESTION("Du bist dabei, den Clan **%s** zu gründen.\nHier ist eine Vorschau des Clans. Willst du ihn gründen?"),
    CLANFOUNDER_NAME_QUESTION("Du bist dabei, einen Clan zu gründen. Bitte schicke den gewünschten Namen als Nachricht ab. Unten befindet sich eine Vorschau.\nBitte beachte die Kriterien beim Setzen eines Clannamen:\n\n🔹 Muss 3-15 Zeichen beinhalten\n🔹 Darf nur die Buchstaben a-z (inkl. äöü) enthalten\n🔹 Darf nur die Sonderzeichen '.', '-' und Leerzeichen enthalten."),
    CLANFOUNDER_SUCCESS("Hinweis: %s"),
    QUARTERLICENSE_QUESTION("Hinweis: %s"),
    QUARTERLICENSE_SUCCESS("Hinweis: %s %s"),
    QUARTEREXPANSION_QUESTION("Hinweis: %s"),
    QUARTEREXPANSION_SUCCESS("Hinweis: %s"),
    XPBOOST_SUCCESS("Hinweis: %d %d"),
    IMAGEPERMISSION_SUCCESS("Hinweis: %d %d"),
    IMAGELICENSEBOX_SUCCESS("Hinweis: %d %d"),
    PINBOX_SUCCESS("Hinweis: %d %d"),
    COLORCHOOSER_QUESTION("Wähle unten im Auswahlmenü eine Farbe aus, die dein Name haben soll. Dies wird erst nach erneuter Bestätigung durchgeführt."),
    COLORCHOOSER_SUCCESS("Du hast erfolgreich deine Namensfarbe geändert!"),
    COLORCHOOSER3_QUESTION_HEX("Gib den Hexcode der Farbe ein, welche dein Name haben soll.\n\n> Beispiel: `#ffffff`"),
    COLORCHOOSER3_QUESTION("Namen in ausgewählter Farbe (`%s`) färben?"),
    PROFILEBORDER_QUESTION("Wähle unten im Auswahlmenü einen Rahmen aus, den dein Profil haben soll. Dies wird erst nach erneuter Bestätigung durchgeführt."),
    PROFILEBORDER_SUCCESS("Du hast erfolgreich deinen Profilrahmen geändert!"),
    LOOTBOX_SUCCESS1("Hinweis: %s"),
    LOOTBOX_SUCCESS2("Hinweis: %s %s %s"),
    BAN_DM("Du wurdest auf **%s** %s gebannt.\n\nGrund: `%s`"),
    JAIL_DM("Du wurdest auf %s %s.\n\nGrund: `%s`"),
    KICK_DM("Du wurdest von %s gekickt.\nGrund: `%s`"),
    MUTE_DM("Du wurdest auf %s bis <t:%d:F> gemutet."),
    UNMUTE_DM("Du wurdest auf %s entmutet."),
    VC_MUTE_DM("Du wurdest auf %s bis <t:%d:F> gestummt."),
    VC_UNMUTE_DM("Du wurdest auf %s entstummt."),
    ;

    private final String message;

    Messages(final String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }

}
