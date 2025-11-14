package com.gbe.mimir.controller;

import com.gbe.mimir.ace.home.Ace;
import com.gbe.mimir.ace.home.AceEnvelope;
import com.gbe.mimir.ace.home.AceHome;
import com.gbe.mimir.gasnomination.home.GasNominationDto;
import com.gbe.mimir.gasnomination.home.GasNominationHome;
import org.joda.time.LocalDate;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
public class GasNominationController {
    private final DateTimeFormatter mimirDatePattern = DateTimeFormat.forPattern("MMddyyyy");
    private GasNominationHome gasNominationHome;

    @RequestMapping(value ={ "/gas/nomination/{oprdate}/{location_id}"}, method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<GasNominationDto> getAceForOprDateAndLocation(
            @PathVariable Optional<String> oprdate,
            @PathVariable Optional<String> location_id,
            @RequestParam(value = "cycle", required = false) String cycle
    ) {
        try{
            Date oprDate = mimirDatePattern.parseLocalDate(oprdate.get()).toDate();
            Long yesLocationId = Long.valueOf(location_id.get());
            GasNominationDto dto = gasNominationHome.getGasNominationForDate(oprDate, yesLocationId, cycle);
            return ResponseEntity.ok(dto);
        }catch(Exception e){
            e.printStackTrace();
            // return HTTP 500 with no body
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @RequestMapping(value ={ "/gas/nomination/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity< List<GasNominationDto>> getAceForOprDate(
            @PathVariable Optional<String> oprdate,
            @RequestParam(value = "cycle", required = false) String cycle
    ) {
        try{
            Date oprDate = mimirDatePattern.parseLocalDate(oprdate.get()).toDate();
            List<GasNominationDto> dtos = gasNominationHome.getGasNominationsForDate(oprDate, cycle); // If the second pa the getGasNominationForDate
            return ResponseEntity.ok(dtos);
        }catch(Exception e){
            e.printStackTrace();
            // return HTTP 500 with no body
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    public void setGasNominationHome(GasNominationHome gasNominationHome) {
        this.gasNominationHome = gasNominationHome;
    }
}