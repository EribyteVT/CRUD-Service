package net.eribyte.crud.entity.checkin;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
//schema is case-sensitive, the escaped quotes are required (see QuotedSchemaNamingStrategy)
@Table(schema="\"Stream\"", name="checkin_users")
public class CheckinUserEntity {

    @Id
    @Column(name="user_id")
    private String userId;

    @Column(name="login")
    private String login;

    @Column(name="display_name")
    private String displayName;

    @Column(name="checkin_count")
    private int checkinCount;

    @Column(name="first_checkin")
    private Timestamp firstCheckin;

    @Column(name="last_checkin")
    private Timestamp lastCheckin;
}
