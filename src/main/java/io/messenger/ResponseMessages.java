package io.messenger;

public enum ResponseMessages implements ResponseMessage {

    ;

    private String message;

    @Override
    public String getMessage() {
        return message;
    }
}
