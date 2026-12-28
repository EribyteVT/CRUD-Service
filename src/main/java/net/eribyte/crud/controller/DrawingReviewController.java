package net.eribyte.crud.controller;

import lombok.extern.log4j.Log4j2;
import net.eribyte.crud.Constants.ResponseConstants;
import net.eribyte.crud.drawing.DrawingStorage;
import net.eribyte.crud.entity.drawing.DrawingEntity;
import net.eribyte.crud.model.CrudResponseEntity;
import net.eribyte.crud.model.drawing.DrawingInfo;
import net.eribyte.crud.model.drawing.DrawingReviewRequest;
import net.eribyte.crud.repository.drawing.DrawingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Limit;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

//used by Eribot, everything needs the password
@Log4j2
@RestController
@RequestMapping(value = "/drawing/review",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
public class DrawingReviewController {

    private static final int MAX_PENDING = 10;
    private static final Set<String> STATUSES =
            Set.of(DrawingEntity.PENDING, DrawingEntity.APPROVED, DrawingEntity.REJECTED);

    @Autowired
    DrawingStorage storage;

    @Autowired
    DrawingRepository repository;

    @Value("${security.delete.code}")
    private String password;

    //oldest first, only the ones that haven't been posted for review yet
    @PostMapping("/pending")
    public CrudResponseEntity getPending(@RequestBody DrawingReviewRequest request){
        if(!password.equals(request.getPassword())){
            return new CrudResponseEntity(ResponseConstants.FORBIDDEN_RESPONSE, null);
        }

        try {
            List<DrawingInfo> drawings = repository
                    .findByStatusAndPostedAtIsNullOrderByDrawingId(DrawingEntity.PENDING, Limit.of(MAX_PENDING))
                    .stream().map(DrawingInfo::new).toList();

            return new CrudResponseEntity(ResponseConstants.OKAY_RESPONSE, drawings);
        }
        catch (Exception e){
            log.error("Failed to get pending drawings", e);
            return new CrudResponseEntity(ResponseConstants.ERROR_RESPONSE, null);
        }
    }

    //the image as base64, whatever its status is
    @PostMapping("/image")
    public CrudResponseEntity getImage(@RequestBody DrawingReviewRequest request){
        return withDrawing(request, drawing ->
                Base64.getEncoder().encodeToString(storage.load(drawing.getDrawingId())));
    }

    @PostMapping("/posted")
    public CrudResponseEntity setPosted(@RequestBody DrawingReviewRequest request){
        return withDrawing(request, drawing -> {
            drawing.setPostedAt(Instant.now());
            repository.save(drawing);
            return null;
        });
    }

    @PostMapping("/status")
    public CrudResponseEntity setStatus(@RequestBody DrawingReviewRequest request){
        return withDrawing(request, drawing -> {
            if(request.getStatus() == null || !STATUSES.contains(request.getStatus())){
                throw new IllegalArgumentException("Unknown drawing status");
            }

            drawing.setStatus(request.getStatus());
            drawing.setReviewedAt(DrawingEntity.PENDING.equals(request.getStatus()) ? null : Instant.now());
            repository.save(drawing);
            return null;
        });
    }

    private CrudResponseEntity withDrawing(DrawingReviewRequest request, Function<DrawingEntity, Object> action){
        if(!password.equals(request.getPassword())){
            return new CrudResponseEntity(ResponseConstants.FORBIDDEN_RESPONSE, null);
        }

        try {
            Optional<DrawingEntity> drawing = request.getDrawingId() == null
                    ? Optional.empty()
                    : repository.findById(request.getDrawingId());

            if(drawing.isEmpty()){
                return new CrudResponseEntity(ResponseConstants.NOT_FOUND_RESPONSE, null);
            }

            return new CrudResponseEntity(ResponseConstants.OKAY_RESPONSE, action.apply(drawing.get()));
        }
        catch (Exception e){
            log.error("Failed to review drawing", e);
            return new CrudResponseEntity(ResponseConstants.ERROR_RESPONSE, null);
        }
    }
}
