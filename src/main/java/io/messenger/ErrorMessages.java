package io.messenger;

public enum ErrorMessages implements ResponseMessage {

    CLAN_NOT_EXIST("Der angegebene Clan oder Clantag existiert nicht.")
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
