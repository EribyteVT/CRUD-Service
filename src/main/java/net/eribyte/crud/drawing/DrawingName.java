package net.eribyte.crud.drawing;

public class DrawingName {

    //has to match the name field in the website's index.html and the column in the drawings table
    private static final int MAX_LENGTH = 30;

    //null when there is no name
    public static String clean(String name){
        if(name == null){
            return null;
        }

        String cleaned = name.replaceAll("\\s+", " ").strip();
        if(cleaned.length() > MAX_LENGTH){
            cleaned = cleaned.substring(0, MAX_LENGTH);
        }

        //invisible characters, and half an emoji if one got cut
        cleaned = cleaned.replaceAll("\\p{C}", "").strip();
        return cleaned.isEmpty() ? null : cleaned;
    }
}
