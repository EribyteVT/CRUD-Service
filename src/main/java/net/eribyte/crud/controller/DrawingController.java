package net.eribyte.crud.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.log4j.Log4j2;
import net.eribyte.crud.Constants.ResponseConstants;
import net.eribyte.crud.drawing.DrawingId;
import net.eribyte.crud.drawing.DrawingImage;
import net.eribyte.crud.drawing.DrawingName;
import net.eribyte.crud.drawing.DrawingRateLimiter;
import net.eribyte.crud.drawing.DrawingStorage;
import net.eribyte.crud.entity.drawing.DrawingEntity;
import net.eribyte.crud.model.CrudResponseEntity;
import net.eribyte.crud.model.drawing.DrawingInfo;
import net.eribyte.crud.repository.drawing.DrawingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Limit;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Log4j2
@RestController
public class DrawingController {

    private static final int MAX_LIST = 50;

    @Autowired
    DrawingStorage storage;

    @Autowired
    DrawingRateLimiter rateLimiter;

    @Autowired
    DrawingRepository repository;

    @PostMapping(value = "/drawing/add",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public CrudResponseEntity addDrawing(@RequestParam("image") MultipartFile upload,
                                         @RequestParam(value = "name", required = false) String signature,
                                         HttpServletRequest request){
        try {
            if(!rateLimiter.allow(getClientIp(request))){
                return new CrudResponseEntity(ResponseConstants.RATE_LIMITED_RESPONSE, null);
            }

            byte[] png;
            try {
                png = DrawingImage.clean(upload.getBytes());
            }
            catch (IOException e){
                log.warn("Rejected a drawing: {}", e.getMessage());
                return new CrudResponseEntity(ResponseConstants.ERROR_RESPONSE, null);
            }

            Instant createdAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
            String drawingId = DrawingId.create(createdAt);
            String name = DrawingName.clean(signature);

            storage.save(drawingId, png);
            addForReview(drawingId, createdAt, name);

            return new CrudResponseEntity(ResponseConstants.OKAY_RESPONSE,
                    new DrawingInfo(drawingId, createdAt.toString(), name));
        }
        catch (Exception e){
            log.error("Failed to save drawing", e);
            return new CrudResponseEntity(ResponseConstants.ERROR_RESPONSE, null);
        }
    }

    //the gallery, newest first. "before" is the last id of the previous page
    @GetMapping("/drawing/list")
    public CrudResponseEntity listDrawings(@RequestParam(value = "before", required = false) String before,
                                           @RequestParam(value = "limit", defaultValue = "24") int limit){
        try {
            Limit rows = Limit.of(Math.max(1, Math.min(limit, MAX_LIST)));

            List<DrawingEntity> drawings = before == null
                    ? repository.findByStatusOrderByDrawingIdDesc(DrawingEntity.APPROVED, rows)
                    : repository.findByStatusAndDrawingIdLessThanOrderByDrawingIdDesc(DrawingEntity.APPROVED, before, rows);

            return new CrudResponseEntity(ResponseConstants.OKAY_RESPONSE,
                    drawings.stream().map(DrawingInfo::new).toList());
        }
        catch (Exception e){
            log.error("Failed to list drawings", e);
            return new CrudResponseEntity(ResponseConstants.ERROR_RESPONSE, null);
        }
    }

    //only approved drawings are public
    @GetMapping("/drawing/image/{drawingId}")
    public ResponseEntity<byte[]> getDrawingImage(@PathVariable("drawingId") String drawingId){
        try {
            Optional<DrawingEntity> drawing = repository.findById(drawingId);

            if(drawing.isEmpty() || !DrawingEntity.APPROVED.equals(drawing.get().getStatus())){
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS).cachePublic())
                    .body(storage.load(drawingId));
        }
        catch (Exception e){
            log.error("Failed to get drawing image", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    //the drawing is already saved, so if this fails DrawingCleanup adds it later
    private void addForReview(String drawingId, Instant createdAt, String name){
        try {
            repository.save(new DrawingEntity(drawingId, DrawingEntity.PENDING, createdAt, null, null, name));
        }
        catch (Exception e){
            log.error("Failed to add drawing {} for review", drawingId, e);
        }
    }

    private String getClientIp(HttpServletRequest request){
        String cloudflareIp = request.getHeader("CF-Connecting-IP");
        return cloudflareIp != null ? cloudflareIp : request.getRemoteAddr();
    }
}
