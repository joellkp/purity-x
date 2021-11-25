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
    DIVORCE_QUESTION("Hinweis: %s %s"),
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
    BALANCE_SHOW("Hinweis 328"),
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
