package net.eribyte.crud.model.drawing;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DrawingReviewRequest {
    private String password;
    private String drawingId;
    private String status;
}
