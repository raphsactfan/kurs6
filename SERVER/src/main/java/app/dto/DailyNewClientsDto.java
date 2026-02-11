package app.dto;

import java.time.LocalDate;

public class DailyNewClientsDto {

    private LocalDate date;
    private Long newClients;

    public DailyNewClientsDto() {
    }

    public DailyNewClientsDto(LocalDate date, Long newClients) {
        this.date = date;
        this.newClients = newClients;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Long getNewClients() {
        return newClients;
    }

    public void setNewClients(Long newClients) {
        this.newClients = newClients;
    }
}
