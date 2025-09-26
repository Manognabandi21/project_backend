package com.yourorg.expensetracker.service;

import com.yourorg.expensetracker.model.Expense;
import com.yourorg.expensetracker.repository.ExpenseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.List;

@Service
public class RecurrenceService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseService expenseService;
    private final Logger log = LoggerFactory.getLogger(RecurrenceService.class);

    public RecurrenceService(ExpenseRepository expenseRepository, ExpenseService expenseService) {
        this.expenseRepository = expenseRepository;
        this.expenseService = expenseService;
    }

    /**
     * Runs once per day at 01:00 server time to process recurring expense templates.
     * Adjust cron if you want different timing.
     */
    @Scheduled(cron = "0 0 1 * * *")
    public void processRecurring() {
        LocalDate today = LocalDate.now();
        List<Expense> due = expenseRepository.findByRecurringTrueAndNextRunDateLessThanEqual(today);
        if (due.isEmpty()) {
            log.debug("No recurring expenses due on {}", today);
            return;
        }
        log.info("Processing {} recurring templates due on or before {}", due.size(), today);

        for (Expense template : due) {
            try {
                // Create one or more occurrences to "catch up" until nextRunDate > today
                // We'll loop so templates that missed multiple runs still create entries
                LocalDate nextDate = template.getNextRunDate();
                LocalTime timeOfDay = template.getDateTime() != null ? template.getDateTime().toLocalTime() : LocalTime.MIDNIGHT;

                while (!nextDate.isAfter(today)) {
                    // Build an occurrence expense
                    Expense occ = new Expense();
                    occ.setUser(template.getUser());
                    occ.setAccount(template.getAccount());
                    occ.setCategory(template.getCategory());
                    occ.setType(template.getType());
                    occ.setAmount(template.getAmount());
                    occ.setDateTime(LocalDateTime.of(nextDate, timeOfDay));
                    occ.setDescription((template.getDescription() != null ? template.getDescription() : "") + " (recurring)");
                    occ.setRecurring(false); // occurrence is normal expense

                    expenseService.save(occ);
                    log.info("Created recurring occurrence for template id={} date={}", template.getId(), nextDate);

                    // advance nextDate according to recurrenceType/interval
                    nextDate = advanceDate(nextDate, template.getRecurrenceType(), template.getRecurrenceInterval());
                }

                // update template.nextRunDate to the computed nextDate (> today)
                template.setNextRunDate(nextDate);
                expenseRepository.save(template);
                log.info("Updated template id={} nextRunDate={}", template.getId(), nextDate);

            } catch (Exception ex) {
                log.error("Failed processing recurring template id={}", template.getId(), ex);
            }
        }
    }

    private LocalDate advanceDate(LocalDate date, String type, Integer interval) {
        int i = (interval == null || interval <= 0) ? 1 : interval;
        if ("WEEKLY".equalsIgnoreCase(type)) {
            return date.plusWeeks(i);
        } else if ("MONTHLY".equalsIgnoreCase(type)) {
            return date.plusMonths(i);
        } else { // default DAILY
            return date.plusDays(i);
        }
    }
}
