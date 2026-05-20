package com.wallet.scheduler;

import com.wallet.service.AccountService;
import com.wallet.service.ReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class SchedulerService {
    private static final Logger log = LoggerFactory.getLogger(SchedulerService.class);

    private final AccountService accountService;
    private final ReportService reportService;

    public SchedulerService(AccountService accountService, ReportService reportService) {
        this.accountService = accountService;
        this.reportService = reportService;
    }

    @Scheduled(cron = "0 5 0 * * *")
    public void dailyInterest() {
        log.info("[Scheduler] Running daily interest job");
        accountService.applyDailyInterest();
    }

    @Scheduled(cron = "0 0 1 1 * *")
    public void monthlyFee() {
        log.info("[Scheduler] Running monthly fee job");
        accountService.applyMonthlyFee();
    }

    @Scheduled(cron = "0 0 2 1 * *")
    public void monthlyReport() {
        LocalDate last = LocalDate.now().minusMonths(1);
        log.info("[Scheduler] Generating monthly report for {}/{}", last.getMonthValue(), last.getYear());
        try {
            reportService.generateMonthlyReport(last.getYear(), last.getMonthValue());
        } catch (Exception e) {
            log.error("Monthly report generation failed", e);
        }
    }
}
