package net.eribyte.crud.controller;

import lombok.extern.log4j.Log4j2;
import net.eribyte.crud.Constants.ResponseConstants;
import net.eribyte.crud.model.CrudResponseEntity;
import net.eribyte.crud.repository.checkin.CheckinUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Limit;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@Log4j2
@RestController
@PreAuthorize("hasIpAddress('10.0.0.6') or hasIpAddress('127.0.0.1') or hasIpAddress('10.0.0.158')")
public class CheckinController {

    private static final int MAX_TOP_ROWS = 50;

    @Autowired
    CheckinUserRepository repository;

    @GetMapping("/checkin/top")
    public CrudResponseEntity getTopCheckins(@RequestParam(value = "limit", defaultValue = "10") int limit){
        try {
            int rows = Math.max(1, Math.min(limit, MAX_TOP_ROWS));

            return new CrudResponseEntity(ResponseConstants.OKAY_RESPONSE,
                    repository.findAllByOrderByCheckinCountDescLastCheckinAsc(Limit.of(rows)));
        }
        catch (Exception e){
            log.error("Failed to get top checkins", e);
            return new CrudResponseEntity(ResponseConstants.ERROR_RESPONSE, null);
        }
    }

    @GetMapping("/checkin/total")
    public CrudResponseEntity getTotalCheckins(){
        try {
            return new CrudResponseEntity(ResponseConstants.OKAY_RESPONSE, repository.sumCheckinCounts());
        }
        catch (Exception e){
            log.error("Failed to get total checkins", e);
            return new CrudResponseEntity(ResponseConstants.ERROR_RESPONSE, null);
        }
    }

    @GetMapping("/checkin/search/{login}")
    public CrudResponseEntity searchByLogin(@PathVariable("login") String login){
        try {
            String search = login.trim().toLowerCase(Locale.ROOT);

            //a blank search would match everyone
            if(search.isEmpty()){
                return new CrudResponseEntity(ResponseConstants.OKAY_RESPONSE, List.of());
            }

            return new CrudResponseEntity(ResponseConstants.OKAY_RESPONSE,
                    repository.fuzzySearchByLogin(search));
        }
        catch (Exception e){
            log.error("Failed to search checkin users by login", e);
            return new CrudResponseEntity(ResponseConstants.ERROR_RESPONSE, null);
        }
    }
}
