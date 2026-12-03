package com.bizplus.mes.domain.item.facade;

import com.bizplus.mes.common.excel.ExcelDataValidationUtils;
import com.bizplus.mes.common.excel.ExcelStyles;
import com.bizplus.mes.common.excel.ExcelUtils;
import com.bizplus.mes.common.excel.ExcelValidator;
import com.bizplus.mes.common.exception.BusinessException;
import com.bizplus.mes.domain.code.common.CommonCode;
import com.bizplus.mes.domain.code.common.CommonCodeReader;
import com.bizplus.mes.domain.code.common.CommonCodeService;
import com.bizplus.mes.domain.code.common.dto.CommonCodeDto;
import com.bizplus.mes.domain.code.group.CodeGroupKey;
import com.bizplus.mes.domain.item.Item;
import com.bizplus.mes.domain.item.ItemRepository;
import com.bizplus.mes.domain.item.ItemType;
import com.bizplus.mes.domain.item.ShelfLifeUnit;
import com.bizplus.mes.domain.item.dto.ItemCreateDto;
import com.bizplus.mes.domain.item.dto.ItemExcelDto;
import com.bizplus.mes.domain.item.dto.ItemSearchDto;
import com.bizplus.mes.domain.sequence.CodeGenerator;
import com.bizplus.mes.domain.uom.Uom;
import com.bizplus.mes.domain.uom.UomReader;
import com.bizplus.mes.domain.uom.UomService;
import com.bizplus.mes.domain.uom.dto.UomDto;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ItemExcelService {

    private static final int HEADER_ROW = 1;
    private static final int DATA_START_ROW = 2;

    private static final int CODE_COL = 0;
    private static final int NAME_COL = 1;
    private static final int TYPE_COL = 2;
    private static final int CATEGORY_COL = 3;
    private static final int SPECIFICATION_COL = 4;
    private static final int UOM_CODE_COL = 5;
    private static final int UNIT_PRICE_COL = 6;
    private static final int LOT_MANAGED_COL = 7;
    private static final int SHELF_LIFE_COL = 8;
    private static final int SHELF_LIFE_UNIT_COL = 9;
    private static final int INCOMING_INSPECTION_REQUIRED_COL = 10;
    private static final int REMARK_COL = 11;

    private static final List<String> HEADER_COLUMNS = List.of(
            "코드 *",
            "품목명 *",
            "유형 *",
            "카테고리",
            "규격",
            "단위 *",
            "단가",
            "로트 관리 여부",
            "유효기간",
            "유효기간 단위",
            "입고검사 대상",
            "비고"
    );

    private final ItemRepository itemRepository;

    private final CommonCodeReader commonCodeReader;
    private final UomReader uomReader;

    private final ItemCreateService itemCreateService;
    private final UomService uomService;
    private final CommonCodeService commonCodeService;

    private final CodeGenerator codeGenerator;

    public byte[] download(ItemSearchDto dto) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XSSFSheet sheet = workbook.createSheet();
            ExcelStyles styles = new ExcelStyles(workbook);

            // 타이틀
            ExcelUtils.setTitle(
                    workbook,
                    sheet,
                    "품목 목록",
                    ExcelUtils.titleRange(HEADER_COLUMNS.size())
            );

            // 헤더 항목
            ExcelUtils.setHeader(
                    sheet,
                    HEADER_ROW,
                    HEADER_COLUMNS,
                    styles.header()
            );

            // 품목 유형 드롭다운 적용
            List<String> itemTypes = Arrays.stream(ItemType.values())
                    .map(ItemType::getDescription)
                    .toList();

            ExcelDataValidationUtils.addDropdownList(
                    sheet,
                    DATA_START_ROW,
                    TYPE_COL,
                    itemTypes
            );

            // 카테고리 드롭다운 적용
            List<String> categories = commonCodeService.getCommonCodes(CodeGroupKey.ITEM_CATEGORY).stream()
                    .map(CommonCodeDto::getName)
                    .toList();

            if (!categories.isEmpty()) {
                ExcelDataValidationUtils.addDropdownList(
                        sheet,
                        DATA_START_ROW,
                        CATEGORY_COL,
                        categories
                );
            }

            // 단위 드롭다운 적용
            List<String> uoms = uomService.getUoms().stream()
                    .map(UomDto::getCode)
                    .toList();

            if (!uoms.isEmpty()) {
                ExcelDataValidationUtils.addDropdownList(
                        sheet,
                        DATA_START_ROW,
                        UOM_CODE_COL,
                        uoms
                );
            }

            // 로트 관리 여부 드롭다운 적용
            ExcelDataValidationUtils.addDropdownList(
                    sheet,
                    DATA_START_ROW,
                    LOT_MANAGED_COL,
                    List.of("예", "아니오")
            );

            // 요효기간 단위 드롭다운 적용
            List<String> shelfLifeUnits = Arrays.stream(ShelfLifeUnit.values())
                    .map(ShelfLifeUnit::getDescription)
                    .toList();

            ExcelDataValidationUtils.addDropdownList(
                    sheet,
                    DATA_START_ROW,
                    SHELF_LIFE_UNIT_COL,
                    shelfLifeUnits
            );

            // 입고검사 대상 드롭다운 적용
            ExcelDataValidationUtils.addDropdownList(
                    sheet,
                    DATA_START_ROW,
                    INCOMING_INSPECTION_REQUIRED_COL,
                    List.of("예", "아니오")
            );

            // 바디 데이터
            List<ItemExcelDto> items = itemRepository.fetchForExcel(dto);

            int rowIndex = DATA_START_ROW;

            for (ItemExcelDto item : items) {
                Row row = sheet.createRow(rowIndex++);
                int col = 0;

                String shelfLifeUnit = item.getShelfLifeUnit() != null
                        ? item.getShelfLifeUnit().getDescription()
                        : "";

                ExcelUtils.setCell(row, col++, item.getCode(), styles.body());
                ExcelUtils.setCell(row, col++, item.getName(), styles.body());
                ExcelUtils.setCell(row, col++, item.getType().getDescription(), styles.body());
                ExcelUtils.setCell(row, col++, item.getCategory(), styles.body());
                ExcelUtils.setCell(row, col++, item.getSpecification(), styles.body());
                ExcelUtils.setCell(row, col++, item.getUomCode(), styles.body());
                ExcelUtils.setCell(row, col++, item.getUnitPrice(), styles.number());
                ExcelUtils.setCell(row, col++, item.isLotManaged() ? "예" : "아니오", styles.body());
                ExcelUtils.setCell(row, col++, item.getShelfLife(), styles.body());
                ExcelUtils.setCell(row, col++, shelfLifeUnit, styles.body());
                ExcelUtils.setCell(row, col++, item.isIncomingInspectionRequired() ? "예" : "아니오", styles.body());
                ExcelUtils.setCell(row, col, item.getRemark(), styles.body());
            }

            ExcelUtils.autoSizeColumns(sheet, HEADER_COLUMNS.size());

            workbook.write(out);

            return out.toByteArray();

        } catch (Exception e) {
            throw new IllegalStateException("품목 목록 엑셀 생성 실패", e);
        }
    }

    /**
     * 다운받은 품목 목록 엑셀 파일 기준으로 업로드
     * 업로드 정책: 신규 등록 / 기존 업데이트
     *
     * @param file - 품목 목록 엑셀 파일
     */
    @Transactional
    public void upload(MultipartFile file) {
        ExcelValidator.validateFile(file);

        try (InputStream is = file.getInputStream();
             XSSFWorkbook workbook = new XSSFWorkbook(is);) {

            Sheet sheet = workbook.getSheetAt(0);
            Set<String> codeSet = new HashSet<>();

            // 3행부터 데이터
            for (int rowIndex = DATA_START_ROW; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);

                if (row == null) {
                    continue;
                }

                String[] values = ExcelUtils.getRowValues(row, HEADER_COLUMNS.size());

                // 빈 행인 경우 건너뛰기
                if (ExcelUtils.isEmptyRow(values)) {
                    continue;
                }

                // 품목코드, 품목명
                String code = values[CODE_COL];
                String name = values[NAME_COL];

                ExcelValidator.validateRequired(code, "품목 코드", rowIndex);
                ExcelValidator.validateRequired(name, "품목명", rowIndex);

                if (!codeSet.add(code)) {
                    throw new BusinessException(
                            "%d행: 중복된 코드입니다. (%s)".formatted(rowIndex + 1, code));
                }

                // 품목 유형
                ItemType type = null;

                for (ItemType itemType : ItemType.values()) {
                    if (itemType.getDescription().equals(values[TYPE_COL])) {
                        type = itemType;
                        break;
                    }
                }

                if (type == null) {
                    throw new BusinessException(
                            "%d행: 올바르지 않은 품목 유형입니다. (%s)".formatted(rowIndex + 1, values[TYPE_COL]));
                }

                // 품목 카테고리
                String category = values[CATEGORY_COL];
                CommonCode categoryCode = null;
                Long categoryId = null;

                if (!category.isBlank()) {
                    categoryCode = commonCodeReader.getOrNull(CodeGroupKey.ITEM_CATEGORY, category);

                    if (categoryCode == null) {
                        throw new BusinessException(
                                "%d행: 등록되지 않은 카테고리입니다. (%s)".formatted(rowIndex + 1, category));
                    }

                    categoryId = categoryCode.getId();
                }

                // 규격
                String specification = values[SPECIFICATION_COL];

                // 품목 단위
                String uomCode = values[UOM_CODE_COL];

                ExcelValidator.validateRequired(uomCode, "단위", rowIndex);

                Uom uom = uomReader.getOrNull(uomCode);

                if (uom == null) {
                    throw new BusinessException(
                            "%d행: 등록되지 않은 단위입니다. (%s)".formatted(rowIndex + 1, uomCode));
                }

                Long uomId = uom.getId();

                // 단가
                String unitPriceValue = values[UNIT_PRICE_COL];
                BigDecimal unitPrice = null;

                if (!unitPriceValue.isBlank()) {
                    try {
                        unitPrice = new BigDecimal(unitPriceValue.replace(",", ""));

                    } catch (Exception e) {
                        throw new BusinessException(
                                "%d행: 올바르지 않는 단가입니다. (%s)"
                                        .formatted(rowIndex + 1, unitPriceValue));
                    }
                }

                // 로트 관리 여부
                boolean lotManaged = values[LOT_MANAGED_COL].equals("예");

                // 유효기간
                String shelfLifeValue = values[SHELF_LIFE_COL];
                Integer shelfLife = null;

                if (lotManaged && !shelfLifeValue.isBlank()) {
                    try {
                        shelfLife = Integer.parseInt(shelfLifeValue);

                    } catch (NumberFormatException e) {
                        throw new BusinessException(
                                "%d행: 올바르지 않은 유효기간입니다. (%s)"
                                        .formatted(rowIndex + 1, shelfLifeValue));
                    }
                }

                // 유효기간 단위
                String shelfLifeUnitValue = values[SHELF_LIFE_UNIT_COL];
                ShelfLifeUnit shelfLifeUnit = null;

                if (lotManaged && !shelfLifeUnitValue.isBlank()) {
                    shelfLifeUnit = switch (shelfLifeUnitValue) {
                        case "일" -> ShelfLifeUnit.DAY;
                        case "개월" -> ShelfLifeUnit.MONTH;
                        case "년" -> ShelfLifeUnit.YEAR;
                        default -> throw new BusinessException(
                                "%d행: 올바르지 않은 유효기간 단위입니다. (%s)"
                                        .formatted(rowIndex + 1, values[SHELF_LIFE_UNIT_COL]));
                    };
                }

                if ((shelfLife == null) != (shelfLifeUnit == null)) {
                    throw new BusinessException(
                            "%d행: 유효기간과 유효기간 단위를 함께 입력해 주세요."
                                    .formatted(rowIndex + 1));
                }

                // 입고검사 대상
                boolean incomingInspectionRequired = values[INCOMING_INSPECTION_REQUIRED_COL].equals("예");

                // 비고
                String remark = values[REMARK_COL];

                Item item = itemRepository.findByCodeAndDeletedAtIsNull(code).orElse(null);

                if (item == null) {
                    itemCreateService.create(new ItemCreateDto(
                            uomId,
                            categoryId,
                            code,
                            name,
                            type,
                            specification,
                            unitPrice,
                            lotManaged,
                            incomingInspectionRequired,
                            shelfLife,
                            shelfLifeUnit,
                            remark,
                            null
                    ));

                } else {
                    item.update(
                            categoryCode,
                            uom,
                            code,
                            name,
                            type,
                            specification,
                            unitPrice,
                            incomingInspectionRequired,
                            shelfLife,
                            shelfLifeUnit,
                            remark
                    );
                }
            }

        } catch (BusinessException e) {
            throw e;

        } catch (Exception e) {
            throw new IllegalStateException("품목 엑셀 업로드 중 오류가 발생했습니다.", e);
        }
    }
}

