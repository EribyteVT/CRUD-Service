package net.eribyte.crud.repository.checkin;

import net.eribyte.crud.entity.checkin.CheckinUserEntity;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CheckinUserRepository extends JpaRepository<CheckinUserEntity, String> {

    //ties go to whoever reached the count first
    List<CheckinUserEntity> findAllByOrderByCheckinCountDescLastCheckinAsc(Limit limit);

    //sum is null when there are no users
    @Query("SELECT COALESCE(SUM(u.checkinCount), 0) FROM CheckinUserEntity u")
    long sumCheckinCounts();

    /**
     * Requires the pg_trgm extension. Expects a lowercase, non-blank search.
     * Trigrams handle typos, strpos handles partial logins. strpos is used over LIKE
     * because "_" is common in logins and is a LIKE wildcard.
     */
    @Query(value = """
            SELECT *
            FROM "Stream".checkin_users
            WHERE strpos(lower(login), :search) > 0
               OR word_similarity(:search, login) >= 0.4
            ORDER BY (lower(login) = :search) DESC,
                     (strpos(lower(login), :search) > 0) DESC,
                     similarity(login, :search) DESC,
                     checkin_count DESC,
                     user_id
            LIMIT 10
            """, nativeQuery = true)
    List<CheckinUserEntity> fuzzySearchByLogin(@Param("search") String search);
}
