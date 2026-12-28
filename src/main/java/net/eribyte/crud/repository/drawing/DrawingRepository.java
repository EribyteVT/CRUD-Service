package net.eribyte.crud.repository.drawing;

import net.eribyte.crud.entity.drawing.DrawingEntity;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Set;

//ids start with the time, so sorting by id is sorting by age
public interface DrawingRepository extends JpaRepository<DrawingEntity, String> {

    List<DrawingEntity> findByStatusOrderByDrawingIdDesc(String status, Limit limit);

    List<DrawingEntity> findByStatusAndDrawingIdLessThanOrderByDrawingIdDesc(String status, String drawingId, Limit limit);

    List<DrawingEntity> findByStatusAndPostedAtIsNullOrderByDrawingId(String status, Limit limit);

    List<DrawingEntity> findByStatusAndReviewedAtBefore(String status, Instant time);

    @Query("SELECT d.drawingId FROM DrawingEntity d")
    Set<String> findAllIds();
}
