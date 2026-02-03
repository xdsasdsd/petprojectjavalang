package com.example.filetransfer.common;

public enum OperationType {
    GET((byte) 1),
    PUT((byte) 2);

    public final byte value;
    OperationType(byte value) {
        this.value = value;
    }
}