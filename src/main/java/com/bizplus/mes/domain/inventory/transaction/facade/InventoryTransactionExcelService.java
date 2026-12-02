package com.bizplus.mes.domain.inventory.transaction.facade;

import com.bizplus.mes.common.excel.ExcelStyles;
import com.bizplus.mes.common.excel.ExcelUtils;
import com.bizplus.mes.domain.inventory.transaction.InventoryTransactionRepository;
import com.bizplus.mes.domain.inventory.transaction.dto.InventoryTransactionExcelDto;
import com.bizplus.mes.domain.inventory.transaction.dto.InventoryTransactionSearchDto;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryTransactionExcelService {

    private static final int HEADER_ROW = 1;
    private static final int DATA_START_ROW = 2;

    private static final List<String> HEADER_COLUMNS = List.of(
            "처리일시",
            "변동 유형",
            "품목 코드",
            "품목명",
            "유형",
            "규격",
            "LOT",
            "구분",
            "변동 수량",
            "단위"
    );

    private final InventoryTransactionRepository inventoryTransactionRepository;

    public byte[] download(InventoryTransactionSearchDto dto) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XSSFSheet sheet = workbook.createSheet();
            ExcelStyles styles = new ExcelStyles(workbook);

            // 타이틀
            ExcelUtils.setTitle(
                    workbook,
                    sheet,
                    "재고 변동 내역",
                    ExcelUtils.titleRange(HEADER_COLUMNS.size())
            );

            // 헤더 항목
            ExcelUtils.setHeader(
                    sheet,
                    HEADER_ROW,
                    HEADER_COLUMNS,
                    styles.header()
            );

            // 바디 데이터
            List<InventoryTransactionExcelDto> inventoryTransactions = inventoryTransactionRepository.fetchForExcel(dto);

            int rowIndex = DATA_START_ROW;

            for (InventoryTransactionExcelDto transaction : inventoryTransactions) {
                Row row = sheet.createRow(rowIndex++);
                int col = 0;

                ExcelUtils.setCell(row, col++, transaction.getTransactionAt().format(formatter), styles.body());
                ExcelUtils.setCell(row, col++, transaction.getTransactionType().getDescription(), styles.body());
                ExcelUtils.setCell(row, col++, transaction.getItemCode(), styles.body());
                ExcelUtils.setCell(row, col++, transaction.getItemName(), styles.body());
                ExcelUtils.setCell(row, col++, transaction.getItemType().getDescription(), styles.body());
                ExcelUtils.setCell(row, col++, transaction.getItemSpec(), styles.body());
                ExcelUtils.setCell(row, col++, transaction.getLotNo(), styles.body());
                ExcelUtils.setCell(row, col++, transaction.getTransactionType().getDirection().getDescription(), styles.body());
                ExcelUtils.setCell(row, col++, transaction.getQuantity(), styles.decimal(transaction.getUomScale()));
                ExcelUtils.setCell(row, col, transaction.getUomCode(), styles.body());
            }

            ExcelUtils.autoSizeColumns(sheet, HEADER_COLUMNS.size());

            workbook.write(out);

            return out.toByteArray();

        } catch (Exception e) {
            throw new IllegalStateException("재고 현황 엑셀 생성 실패", e);
        }
    }
}
