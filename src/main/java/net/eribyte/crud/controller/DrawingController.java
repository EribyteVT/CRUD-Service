package net.eribyte.crud.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.log4j.Log4j2;
import net.eribyte.crud.Constants.ResponseConstants;
import net.eribyte.crud.drawing.DrawingImage;
import net.eribyte.crud.drawing.DrawingRateLimiter;
import net.eribyte.crud.drawing.DrawingStorage;
import net.eribyte.crud.model.CrudResponseEntity;
import net.eribyte.crud.model.drawing.DrawingInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Log4j2
@RestController
public class DrawingController {

    private static final DateTimeFormatter ID_TIME =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);

    @Autowired
    DrawingStorage storage;

    @Autowired
    DrawingRateLimiter rateLimiter;

    @PostMapping(value = "/drawing/add",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public CrudResponseEntity addDrawing(@RequestParam("image") MultipartFile upload, HttpServletRequest request){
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

            //starting with the time keeps the bucket sorted
            Instant createdAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
            String drawingId = ID_TIME.format(createdAt) + "-" + UUID.randomUUID();

            storage.save(drawingId, png);

            return new CrudResponseEntity(ResponseConstants.OKAY_RESPONSE,
                    new DrawingInfo(drawingId, createdAt.toString()));
        }
        catch (Exception e){
            log.error("Failed to save drawing", e);
            return new CrudResponseEntity(ResponseConstants.ERROR_RESPONSE, null);
        }
    }

    private String getClientIp(HttpServletRequest request){
        String cloudflareIp = request.getHeader("CF-Connecting-IP");
        return cloudflareIp != null ? cloudflareIp : request.getRemoteAddr();
    }
}
