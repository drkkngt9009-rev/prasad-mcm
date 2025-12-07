package com.revdau.mcm.enums;

public enum RecordPermission {
    NONE("0"), 
    UPDATABLE("1"), 
    DELETABLE("2"), 
    UPDATABLE_DELETABLE("3");
    
	private String value;

    private RecordPermission(String stringVal) {
        value=stringVal;
    }
    public String toString(){
        return value;
    }

    public static String getEnumByString(String code){
        for(RecordPermission e : RecordPermission.values()){
            if(e.value.equals(code)) {
            	return e.name();
            }
        }
        return null;
    }
}
