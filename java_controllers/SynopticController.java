package com.gbe.mimir.controller;


import com.gbe.mimir.synoptic.home.SynopticActual;
import com.gbe.mimir.synoptic.home.SynopticActualByHourFunction;
import com.gbe.mimir.synoptic.home.SynopticActualsEnvelope;
import com.gbe.mimir.synoptic.home.SynopticHome;
import com.gbe.mimir.wx.home.WXActualsEnvelope;
import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.Multimaps;
import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
public class SynopticController {

    private SynopticHome synopticHome;

    @RequestMapping(value="/synoptic/actual/five-min/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
    public Map<String,Object> getHourlyActual(@PathVariable String city, @PathVariable String oprdate){
        Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
        List<SynopticActual> synopticActual = synopticHome.getSynopticActual(date, city);

        // Group list of observations by hour and then by minute
        Map<Integer, List<SynopticActual>> payload = synopticActual.stream().collect(
                Collectors.groupingBy(
                        SynopticActual::getOprHour,
                        Collectors.toList()
                )
        );

        return Collections.singletonMap("payload", payload);
    }

    public SynopticHome getSynopticHome() {
        return synopticHome;
    }

    public void setSynopticHome(SynopticHome synopticHome) {
        this.synopticHome = synopticHome;
    }
}
