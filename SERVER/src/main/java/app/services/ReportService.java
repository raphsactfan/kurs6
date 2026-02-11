package app.services;

import app.dao.SaleRepository;
import app.dao.DeliveryRepository;
import app.entities.Sale;
import app.entities.Delivery;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import app.dto.SalesReportRowDto;
import app.dto.DeliveryReportRowDto;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportService {

    private final SaleRepository saleRepository;
    private final DeliveryRepository deliveryRepository;

    public ReportService(SaleRepository saleRepository,
                         DeliveryRepository deliveryRepository) {
        this.saleRepository = saleRepository;
        this.deliveryRepository = deliveryRepository;
    }

    // ================= ОТЧЁТ ПО ПРОДАЖАМ =================

    public byte[] generateSalesReport(LocalDate start, LocalDate end) throws IOException {
        List<Sale> sales = saleRepository.findBySaleDateBetween(start, end);

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Продажи");

            int rowIdx = 0;

            Row header = sheet.createRow(rowIdx++);
            header.createCell(0).setCellValue("ID продажи");
            header.createCell(1).setCellValue("Дата");
            header.createCell(2).setCellValue("Клиент");
            header.createCell(3).setCellValue("Склад");
            header.createCell(4).setCellValue("Препарат");
            header.createCell(5).setCellValue("Кол-во");
            header.createCell(6).setCellValue("Цена, BYN");
            header.createCell(7).setCellValue("Сумма, BYN");

            for (Sale sale : sales) {
                String clientName = sale.getClient() != null ? sale.getClient().getName() : "";
                String warehouseName = sale.getWarehouse() != null ? sale.getWarehouse().getName() : "";

                for (var item : sale.getDrugSales()) {
                    Row row = sheet.createRow(rowIdx++);

                    row.createCell(0).setCellValue(sale.getId());
                    row.createCell(1).setCellValue(sale.getSaleDate().toString());
                    row.createCell(2).setCellValue(clientName);
                    row.createCell(3).setCellValue(warehouseName);
                    row.createCell(4).setCellValue(item.getDrug().getName());
                    row.createCell(5).setCellValue(item.getQuantity());
                    row.createCell(6).setCellValue(item.getPrice().doubleValue());

                    BigDecimal total = item.getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()));
                    row.createCell(7).setCellValue(total.doubleValue());
                }
            }

            autosizeColumns(sheet, 8);

            workbook.write(bos);
            return bos.toByteArray();
        }
    }

    // ================= ОТЧЁТ ПО ПОСТАВКАМ =================

    public byte[] generateDeliveryReport(LocalDate start, LocalDate end) throws IOException {
        List<Delivery> deliveries = deliveryRepository.findByDeliveryDateBetween(start, end);

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Поставки");

            int rowIdx = 0;

            Row header = sheet.createRow(rowIdx++);
            header.createCell(0).setCellValue("ID поставки");
            header.createCell(1).setCellValue("Дата");
            header.createCell(2).setCellValue("Поставщик");
            header.createCell(3).setCellValue("Склад");
            header.createCell(4).setCellValue("Препарат");
            header.createCell(5).setCellValue("Кол-во");
            header.createCell(6).setCellValue("Цена, BYN");
            header.createCell(7).setCellValue("Сумма, BYN");

            for (Delivery delivery : deliveries) {
                String supplierName = delivery.getSupplier() != null ? delivery.getSupplier().getName() : "";
                String warehouseName = delivery.getWarehouse() != null ? delivery.getWarehouse().getName() : "";

                for (var item : delivery.getDrugDeliveries()) {
                    Row row = sheet.createRow(rowIdx++);

                    row.createCell(0).setCellValue(delivery.getId());
                    row.createCell(1).setCellValue(delivery.getDeliveryDate().toString());
                    row.createCell(2).setCellValue(supplierName);
                    row.createCell(3).setCellValue(warehouseName);
                    row.createCell(4).setCellValue(item.getDrug().getName());
                    row.createCell(5).setCellValue(item.getQuantity());
                    row.createCell(6).setCellValue(item.getPrice().doubleValue());

                    BigDecimal total = item.getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()));
                    row.createCell(7).setCellValue(total.doubleValue());
                }
            }

            autosizeColumns(sheet, 8);

            workbook.write(bos);
            return bos.toByteArray();
        }
    }


    private void autosizeColumns(Sheet sheet, int columnsCount) {
        for (int i = 0; i < columnsCount; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    public List<SalesReportRowDto> getSalesReportRows(LocalDate start, LocalDate end) {
        List<Sale> sales = saleRepository.findBySaleDateBetween(start, end);
        List<SalesReportRowDto> result = new java.util.ArrayList<>();

        for (Sale sale : sales) {
            String clientName = sale.getClient() != null ? sale.getClient().getName() : "";
            String warehouseName = sale.getWarehouse() != null ? sale.getWarehouse().getName() : "";

            for (var item : sale.getDrugSales()) {
                BigDecimal price = item.getPrice();
                BigDecimal total = price.multiply(BigDecimal.valueOf(item.getQuantity()));

                SalesReportRowDto row = new SalesReportRowDto(
                        sale.getId(),
                        sale.getSaleDate(),
                        clientName,
                        warehouseName,
                        item.getDrug().getName(),
                        item.getQuantity(),
                        price,
                        total
                );
                result.add(row);
            }
        }

        return result;
    }

    public List<DeliveryReportRowDto> getDeliveryReportRows(LocalDate start, LocalDate end) {
        List<Delivery> deliveries = deliveryRepository.findByDeliveryDateBetween(start, end);
        List<DeliveryReportRowDto> result = new java.util.ArrayList<>();

        for (Delivery delivery : deliveries) {
            String supplierName = delivery.getSupplier() != null ? delivery.getSupplier().getName() : "";
            String warehouseName = delivery.getWarehouse() != null ? delivery.getWarehouse().getName() : "";

            for (var item : delivery.getDrugDeliveries()) {
                BigDecimal price = item.getPrice();
                BigDecimal total = price.multiply(BigDecimal.valueOf(item.getQuantity()));

                DeliveryReportRowDto row = new DeliveryReportRowDto(
                        delivery.getId(),
                        delivery.getDeliveryDate(),
                        supplierName,
                        warehouseName,
                        item.getDrug().getName(),
                        item.getQuantity(),
                        price,
                        total
                );
                result.add(row);
            }
        }

        return result;
    }
}
