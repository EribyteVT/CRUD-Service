package net.eribyte.crud.model.drawing;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.eribyte.crud.entity.drawing.DrawingEntity;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DrawingInfo {
    private String drawingId;
    private String createdAt;
    private String name;

    public DrawingInfo(DrawingEntity drawing){
        this(drawing.getDrawingId(), drawing.getCreatedAt().toString(), drawing.getName());
    }
}
