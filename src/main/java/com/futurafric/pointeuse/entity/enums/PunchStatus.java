package com.futurafric.pointeuse.entity.enums;

public enum PunchStatus {
    CHECK_IN(0),
    CHECK_OUT(1),
    BREAK_OUT(2),
    BREAK_IN(3),
    OT_IN(4),
    OT_OUT(5),
    OTHER(-1);

    private final int zktecoCode;

    PunchStatus(int zktecoCode) {
        this.zktecoCode = zktecoCode;
    }

    public int getZktecoCode() {
        return zktecoCode;
    }

    public static PunchStatus fromZktecoCode(int code) {
        for (PunchStatus value : values()) {
            if (value.zktecoCode == code) {
                return value;
            }
        }
        return OTHER;
    }
}

