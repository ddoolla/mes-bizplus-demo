package com.bizplus.mes.domain.inventory.facade;

import com.bizplus.mes.common.excel.ExcelStyles;
import com.bizplus.mes.common.excel.ExcelUtils;
import com.bizplus.mes.domain.inventory.InventoryRepository;
import com.bizplus.mes.domain.inventory.dto.InventoryExcelDto;
import com.bizplus.mes.domain.inventory.dto.InventorySearchDto;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryExcelService {

    private static final int HEADER_ROW = 1;
    private static final int DATA_START_ROW = 2;

    private static final List<String> HEADER_COLUMNS = List.of(
            "코드",
            "품목명",
            "유형",
            "카테고리",
            "규격",
            "LOT",
            "재고 수량",
            "단위"
    );

    private final InventoryRepository inventoryRepository;

    public byte[] download(InventorySearchDto dto) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XSSFSheet sheet = workbook.createSheet();
            ExcelStyles styles = new ExcelStyles(workbook);

            // 타이틀
            ExcelUtils.setTitle(
                    workbook,
                    sheet,
                    "재고 현황",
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
            List<InventoryExcelDto> inventories = inventoryRepository.fetchForExcel(dto);

            int rowIndex = DATA_START_ROW;

            for (InventoryExcelDto inventory : inventories) {
                Row row = sheet.createRow(rowIndex++);
                int col = 0;

                ExcelUtils.setCell(row, col++, inventory.getItemCode(), styles.body());
                ExcelUtils.setCell(row, col++, inventory.getItemName(), styles.body());
                ExcelUtils.setCell(row, col++, inventory.getItemType(), styles.body());
                ExcelUtils.setCell(row, col++, inventory.getCategory(), styles.body());
                ExcelUtils.setCell(row, col++, inventory.getItemSpec(), styles.body());
                ExcelUtils.setCell(row, col++, inventory.getLotNo(), styles.body());
                ExcelUtils.setCell(row, col++, inventory.getQuantity(), styles.decimal(inventory.getUomScale()));
                ExcelUtils.setCell(row, col, inventory.getUomCode(), styles.body());
            }

            ExcelUtils.autoSizeColumns(sheet, HEADER_COLUMNS.size());

            workbook.write(out);

            return out.toByteArray();

        } catch (Exception e) {
            throw new IllegalStateException("재고 현황 엑셀 생성 실패", e);
        }
    }
}
