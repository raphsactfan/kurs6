package app.dto;

public class TopDeliveredDrugDto {

    private String drugName;
    private Long totalQuantity;

    public TopDeliveredDrugDto() {
    }

    public TopDeliveredDrugDto(String drugName, Long totalQuantity) {
        this.drugName = drugName;
        this.totalQuantity = totalQuantity;
    }

    public String getDrugName() {
        return drugName;
    }

    public void setDrugName(String drugName) {
        this.drugName = drugName;
    }

    public Long getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Long totalQuantity) {
        this.totalQuantity = totalQuantity;
    }
}
