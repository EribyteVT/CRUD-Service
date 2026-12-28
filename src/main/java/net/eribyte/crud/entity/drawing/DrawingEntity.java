package net.eribyte.crud.entity.drawing;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
//see sql/drawings.sql
@Table(schema="\"Stream\"", name="drawings")
public class DrawingEntity {

    public static final String PENDING = "pending";
    public static final String APPROVED = "approved";
    public static final String REJECTED = "rejected";

    @Id
    @Column(name="drawing_id")
    private String drawingId;

    @Column(name="status")
    private String status;

    @Column(name="created_at")
    private Instant createdAt;

    @Column(name="posted_at")
    private Instant postedAt;

    @Column(name="reviewed_at")
    private Instant reviewedAt;

    //who signed it, null when nobody did
    @Column(name="name")
    private String name;
}
