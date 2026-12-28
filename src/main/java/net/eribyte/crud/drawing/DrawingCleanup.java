package net.eribyte.crud.drawing;

import lombok.extern.log4j.Log4j2;
import net.eribyte.crud.entity.drawing.DrawingEntity;
import net.eribyte.crud.repository.drawing.DrawingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Log4j2
@Component
@EnableScheduling
public class DrawingCleanup {

    private static final Duration KEEP_REJECTED = Duration.ofDays(30);

    @Autowired
    DrawingStorage storage;

    @Autowired
    DrawingRepository repository;

    @Scheduled(initialDelayString = "PT15S", fixedDelayString = "PT1H")
    public void run(){
        if(!storage.isConfigured()){
            return;
        }

        try {
            addMissing();
            deleteOldRejected();
        }
        catch (Exception e){
            log.error("Failed to clean up drawings", e);
        }
    }

    //drawings from before there was a table, or that couldn't be added to it
    private void addMissing(){
        //listed first, so a drawing sent in the meantime is already known
        List<String> stored = storage.listIds();
        Set<String> known = repository.findAllIds();

        for(String drawingId : stored){
            Instant createdAt = DrawingId.getCreatedAt(drawingId);

            if(createdAt != null && !known.contains(drawingId)){
                repository.save(new DrawingEntity(drawingId, DrawingEntity.PENDING, createdAt, null, null, null));
                log.info("Added missing drawing {}", drawingId);
            }
        }
    }

    private void deleteOldRejected(){
        Instant cutoff = Instant.now().minus(KEEP_REJECTED);

        for(DrawingEntity drawing : repository.findByStatusAndReviewedAtBefore(DrawingEntity.REJECTED, cutoff)){
            //image first, otherwise addMissing would bring it back
            storage.delete(drawing.getDrawingId());
            repository.delete(drawing);
            log.info("Deleted rejected drawing {}", drawing.getDrawingId());
        }
    }
}
