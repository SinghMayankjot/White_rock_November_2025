package com.gbe.mimir.controller;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.joda.time.LocalDate;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.tieflow.home.DayAheadTieFlowArea;
import com.gbe.mimir.tieflow.home.DayAheadTieFlowSchedule;
import com.gbe.mimir.tieflow.home.DayAheadTieFlowScheduleFiveMinute;
import com.gbe.mimir.tieflow.home.MisoNSIDTOEnvelope;
import com.gbe.mimir.tieflow.home.MisoNsiDTO;
import com.gbe.mimir.tieflow.home.NYISODATieFlowHome;
import com.gbe.mimir.tieflow.home.NercSystemFlowDto;
import com.gbe.mimir.tieflow.home.NercSystemFlowsEnvelope;
import com.gbe.mimir.tieflow.home.NercSystemFlowsHome;
import com.gbe.mimir.tieflow.home.NetTieScheduleEnvelope;
import com.gbe.mimir.tieflow.home.NetTieScheduleFiveMinuteEnvelope;
import com.gbe.mimir.tieflow.home.PjmReactiveTransferInterfaceDTO;
import com.gbe.mimir.tieflow.home.PjmReactiveTransferInterfaceDTOEnvelope;
import com.gbe.mimir.tieflow.home.PjmReactiveTransferInterfaceHome;
import com.gbe.mimir.tieflow.home.TidyFlow;
import com.gbe.mimir.tieflow.home.TieFlowArea;
import com.gbe.mimir.tieflow.home.TieFlowDTO;
import com.gbe.mimir.tieflow.home.TieFlowDTOEnvelope;
import com.gbe.mimir.tieflow.home.TieFlowHome;

@RestController
public class TieFlowController {
    private final DateTimeFormatter mimirDatePattern = DateTimeFormat.forPattern("MMddyyyy");
    private TieFlowHome tieFlowHome;
    private NYISODATieFlowHome nyisoDATieFlowHome;
    private PjmReactiveTransferInterfaceHome pjmReactiveTransferInterfaceHome;
    private NercSystemFlowsHome nercSystemFlowsHome;

    public TieFlowController() {

    }

    @RequestMapping(value ={ "/tieflows/pjm"}, method = RequestMethod.GET, produces = "application/json")
    public TieFlowDTOEnvelope getTieFlows(@PathVariable Optional<String> id){
        TieFlowDTOEnvelope re = new TieFlowDTOEnvelope();
        try{

            List<TieFlowDTO> flowsFor = tieFlowHome.getFlowsFor();
            re.setPayload(flowsFor);

        }catch(Exception e){
            e.printStackTrace();
        }
        return re;

    }
    @RequestMapping(value ={ "/tieflows/pjm/forOprDate/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
    public TieFlowDTOEnvelope getTieFlowsForOprDate(@PathVariable Optional<String> oprdate){
        TieFlowDTOEnvelope re = new TieFlowDTOEnvelope();
        try{
            LocalDate oprDate = mimirDatePattern.parseLocalDate(oprdate.get());
            List<TieFlowDTO> flowsFor = tieFlowHome.getFlowsForOprDate(oprDate);
            re.setPayload(flowsFor);

        }catch(Exception e){
            e.printStackTrace();
        }
        return re;

    }
    @RequestMapping(value ={ "/tieflows/pjm/current"}, method = RequestMethod.GET, produces = "application/json")
    public TieFlowDTOEnvelope getCurrentPJMTieFlows(){
        TieFlowDTOEnvelope re = new TieFlowDTOEnvelope();
        try{

            List<TieFlowDTO> flowsFor = tieFlowHome.getCurrentFlowsFor();
            re.setPayload(flowsFor);

        }catch(Exception e){
            e.printStackTrace();
        }
        return re;

    }
    @RequestMapping(value ={ "/tieflows/hourly/pjm/{oprdate}/csv"}, method = RequestMethod.GET, produces = "application/json")
    public void getHourlyPJMTieFlows(HttpServletResponse response,@PathVariable Optional<String> oprdate){
        try{
            response.setContentType("text/plain; charset=utf-8");
            Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
            List<Integer> flows = tieFlowHome.getHourlyPJMFlowsFor(date);
            for (Integer flow : flows) {
                String flowAsString = String.format("%s\n", flow);
                response.getWriter().print(flowAsString);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
    @RequestMapping(value ={ "/tieflows/scheduled/pjm/{oprdate}/csv"}, method = RequestMethod.GET, produces = "application/json")
    public void getScheduledTieFlows(HttpServletResponse response,@PathVariable Optional<String> oprdate){
        try{
            Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
            response.setContentType("text/plain; charset=utf-8");
            List<String> hours = tieFlowHome.getScheduledTieFlows(date);
            for (String hour : hours) {
                response.getWriter().print(String.format("%s\n",hour));
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @RequestMapping(value ={ "/tieflows/actual/pjm/{oprdate}/csv"}, method = RequestMethod.GET, produces = "application/json")
    public void getActualTieFlows(HttpServletResponse response,@PathVariable Optional<String> oprdate){
        try{
            Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
            response.setContentType("text/plain; charset=utf-8");
            List<String> hours = tieFlowHome.getActualTieFlows(date);
            for (String hour : hours) {
                response.getWriter().print(String.format("%s\n",hour));
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @RequestMapping(value ={ "/tieflows/rt/{region}/{oprdate}/csv"}, method = RequestMethod.GET, produces = "application/json")
    public void getSummaryOfRealTimeTieFlows(HttpServletResponse response, @PathVariable Optional<String> oprdate, @PathVariable Optional<String> region){
        Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
        List<Integer> hourlySummaryForDate = tieFlowHome.getRealTimeHourlyTieFlowForDateAndTime(date, region.get());
        try {
            response.setContentType("text/plain; charset=utf-8");
            for (Integer tieFlowValue : hourlySummaryForDate) {
                String loadAsString = String.format("%s\n", tieFlowValue);
                response.getWriter().print(loadAsString);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @RequestMapping(value ={ "/tieflows/da/all/{oprdate}/csv"}, method = RequestMethod.GET, produces = "application/json")
    public void getSummaryOfDayTieFlows(HttpServletResponse response, @PathVariable Optional<String> oprdate){
        Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
        List<Integer> hourlySummaryForDate = tieFlowHome.getHourlySummaryForDate(date);
        try {
            response.setContentType("text/plain; charset=utf-8");
            for (Integer tieFlowValue : hourlySummaryForDate) {
                String loadAsString = String.format("%s\n", tieFlowValue);
                response.getWriter().print(loadAsString);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    @RequestMapping(value ={ "/tieflows/da/{region}/{oprdate}/csv"}, method = RequestMethod.GET, produces = "application/json")
    public void getSummaryOfDayTieFlows(HttpServletResponse response, @PathVariable Optional<String> oprdate, @PathVariable Optional<String> region){
        Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
        List<Integer> hourlySummaryForDate = tieFlowHome.getHourlyTieFlowForDateAndTie(date, region.get());
        try {
            response.setContentType("text/plain; charset=utf-8");
            for (Integer tieFlowValue : hourlySummaryForDate) {
                String loadAsString = String.format("%s\n", tieFlowValue);
                response.getWriter().print(loadAsString);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @RequestMapping(value ={ "/tieflows/getFlowsFor/{oprdate}"}, method = RequestMethod.POST, produces = "application/json")
    public TidyFlowEnvelope getFlowsFor(@RequestBody TieFlowArea tidyArea,@PathVariable String oprdate){
        Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
        List<TidyFlow> flowsFor = tieFlowHome.getFlowsFor(tidyArea, date);
        TidyFlowEnvelope env = new TidyFlowEnvelope();
        env.setPayload(flowsFor);
        return env;
    }
    @RequestMapping(value ={ "/tieflows/rti/getFlowsFor/{oprdate}"}, method = RequestMethod.POST, produces = "application/json")
    public TidyFlowEnvelope getRTIFlowsFor(@RequestBody TieFlowArea tidyArea,@PathVariable String oprdate){
        Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
        List<TidyFlow> flowsFor = tieFlowHome.getRTIFlowsFor(tidyArea, date);
        TidyFlowEnvelope env = new TidyFlowEnvelope();
        env.setPayload(flowsFor);
        return env;
    }
    @RequestMapping(value ={ "/tieflows/da/getFlowsFor/{oprdate}"}, method = RequestMethod.POST, produces = "application/json")
    public TidyFlowEnvelope getDayAheadFlowsFor(@RequestBody TieFlowArea tidyArea,@PathVariable String oprdate){
        Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
        List<TidyFlow> flowsFor = tieFlowHome.getDAFlowsFor(tidyArea, date);
        TidyFlowEnvelope env = new TidyFlowEnvelope();
        env.setPayload(flowsFor);
        return env;
    }
    @RequestMapping(value ={ "/tieflows/da/nyiso/getFlowsFor/{oprdate}"}, method = RequestMethod.POST, produces = "application/json")
    public TidyFlowEnvelope getNYISODayAheadFlowsFor(@RequestBody DayAheadTieFlowArea tidyArea,@PathVariable String oprdate){
        Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
        List<TidyFlow> flowsFor = nyisoDATieFlowHome.getFlowsFor(tidyArea, date);
        TidyFlowEnvelope env = new TidyFlowEnvelope();
        env.setPayload(flowsFor);
        return env;
    }
    @RequestMapping(value ={ "/tieflows/miso/nsi/getFlowsFor/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
    public MisoNSIDTOEnvelope getMisoNSIFor(@PathVariable String oprdate){
        MisoNSIDTOEnvelope env = new MisoNSIDTOEnvelope();
        Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
        List<MisoNsiDTO> flowsFor = tieFlowHome.getMisoNSIDtos(date);
        env.setPayload(flowsFor);
        return env;
    }
    @RequestMapping(value ={ "/tieflows/pjm/rti/current/interval"}, method = RequestMethod.GET, produces = "application/json")
    public PjmReactiveTransferInterfaceDTOEnvelope getPjmRtiAllCurrentValues(){
        List<PjmReactiveTransferInterfaceDTO> list = pjmReactiveTransferInterfaceHome.getAllMaxOprDatelList();
        return new PjmReactiveTransferInterfaceDTOEnvelope(list);
    }
    @RequestMapping(value ={ "/tieflows/pjm/rti/current/interval/limit/{limit}"}, method = RequestMethod.GET, produces = "application/json")
    public PjmReactiveTransferInterfaceDTOEnvelope getPjmRtiAllCurrentLimitOf(@PathVariable Integer limit){
        List<PjmReactiveTransferInterfaceDTO> list = pjmReactiveTransferInterfaceHome.getMostRecentIntervalList(limit);
        return new PjmReactiveTransferInterfaceDTOEnvelope(list);
    }
    @RequestMapping(value ={ "/tieflows/pjm/rti/forday/{rtinterface}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
    public PjmReactiveTransferInterfaceDTOEnvelope getPjmRtiChartDataForInterface(@PathVariable String rtinterface,@PathVariable String oprdate){
        Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
        List<PjmReactiveTransferInterfaceDTO> list = pjmReactiveTransferInterfaceHome.getChartDataForInterface(rtinterface,oprDate);
        return new PjmReactiveTransferInterfaceDTOEnvelope(list);
    }
    @RequestMapping(value ={ "/tieflows/pjm/rti/forday/{rtinterfaceP1}/{rtinterfaceP2}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
    public PjmReactiveTransferInterfaceDTOEnvelope getPjmRtiChartDataForInterfaceForwarding(@PathVariable String rtinterfaceP1,@PathVariable String rtinterfaceP2,@PathVariable String oprdate){
        return getPjmRtiChartDataForInterface(String.format("%s/%s", rtinterfaceP1,rtinterfaceP2),oprdate);
    }//handles the 'AEP/DOM' interface name.

    @RequestMapping(value ={ "/tieflows/nerc/forday/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
    public NercSystemFlowsEnvelope getNercSystemFlows(@PathVariable String oprdate){
        NercSystemFlowsEnvelope envelope = new NercSystemFlowsEnvelope();
        Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
        List<NercSystemFlowDto> list = nercSystemFlowsHome.getAllFlowsForDate(date);
        envelope.setPayload(list);
        return envelope;
    }
    @RequestMapping(value ={ "/tieflows/nerc/forday/{id}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
    public NercSystemFlowsEnvelope getNercSystemFlowsForIdDay(@PathVariable Integer id,@PathVariable String oprdate){
        NercSystemFlowsEnvelope envelope = new NercSystemFlowsEnvelope();
        Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
        List<NercSystemFlowDto> list = nercSystemFlowsHome.getFlowsForIdAndOprDate(id, date);
        envelope.setPayload(list);
        return envelope;
    }

    @RequestMapping(value ={ "/tieflows/pjm/da/totals/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
    public NetTieScheduleEnvelope getNetTieScheduleFor(@PathVariable String oprdate){
        Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
        List<DayAheadTieFlowSchedule> allDayAheadNetTieSchedules = tieFlowHome.getAllDayAheadNetTieSchedules(oprDate);
        return new NetTieScheduleEnvelope(allDayAheadNetTieSchedules);
    }
    @RequestMapping(value ={ "/tieflows/pjm/da/totals/fiveminutes/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
    public NetTieScheduleFiveMinuteEnvelope getNetTieScheduleFiveMinuteFor(@PathVariable String oprdate){
        Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
        List<DayAheadTieFlowScheduleFiveMinute> allDayAheadNetTieSchedules = tieFlowHome.getAllDayAheadNetTieSchedulesFiveMinutes(oprDate);
        return new NetTieScheduleFiveMinuteEnvelope(allDayAheadNetTieSchedules);
    }

    public TieFlowHome getTieFlowHome() {
        return tieFlowHome;
    }
    public void setTieFlowHome(TieFlowHome tieFlowHome) {
        this.tieFlowHome = tieFlowHome;
    }

    public NYISODATieFlowHome getNyisoDATieFlowHome() {
        return nyisoDATieFlowHome;
    }

    public void setNyisoDATieFlowHome(NYISODATieFlowHome nyisoDATieFlowHome) {
        this.nyisoDATieFlowHome = nyisoDATieFlowHome;
    }

    public PjmReactiveTransferInterfaceHome getPjmReactiveTransferInterfaceHome() {
        return pjmReactiveTransferInterfaceHome;
    }

    public void setPjmReactiveTransferInterfaceHome(PjmReactiveTransferInterfaceHome pjmReactiveTransferInterfaceHome) {
        this.pjmReactiveTransferInterfaceHome = pjmReactiveTransferInterfaceHome;
    }

    public NercSystemFlowsHome getNercSystemFlowsHome() {
        return nercSystemFlowsHome;
    }

    public void setNercSystemFlowsHome(NercSystemFlowsHome nercSystemFlowsHome) {
        this.nercSystemFlowsHome = nercSystemFlowsHome;
    }

}
