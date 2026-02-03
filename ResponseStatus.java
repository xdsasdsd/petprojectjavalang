package com.example.filetransfer.common;

public enum ResponseStatus {
    OK((byte) 1),
    ERROR_FILE_NOT_FOUND((byte) 2),
    ERROR_ACCESS_DENIED((byte) 3),
    ERROR_GENERIC((byte) 4);
    
    public final byte value;
    ResponseStatus(byte value) { this.value = value; }

    public static ResponseStatus fromByte(byte b) {
        for (ResponseStatus status : values()) {
            if (status.value == b) return status;
        }
        return ERROR_GENERIC;
    }
}