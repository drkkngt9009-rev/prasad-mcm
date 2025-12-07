package com.revdau.mcm.enums;

public enum CSP {
    AWS(CspType.PUBLIC), Azure(CspType.PUBLIC), GCP(CspType.PUBLIC), OCI(CspType.PUBLIC);

    private final CspType cspType;

    CSP(CspType cspType) {
        this.cspType= cspType;
    }

    public CspType getCspType() {
        return cspType;
    }
}
