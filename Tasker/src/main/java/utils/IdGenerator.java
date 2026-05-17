package utils;

import java.util.UUID;

public class IdGenerator {
    public static String execute(){
        return UUID.randomUUID().toString();
    }
}
