package net.eribyte.crud.drawing;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.UUID;

//starting with the time keeps the bucket sorted
public class DrawingId {

    private static final DateTimeFormatter ID_TIME =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);

    public static String create(Instant createdAt){
        return ID_TIME.format(createdAt) + "-" + UUID.randomUUID();
    }

    //null when it isn't a drawing id
    public static Instant getCreatedAt(String drawingId){
        try {
            return ID_TIME.parse(drawingId.split("-", 2)[0], Instant::from);
        }
        catch (DateTimeParseException e){
            return null;
        }
    }
}
