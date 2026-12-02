package com.bizplus.mes.domain.inventory.transaction;

import com.bizplus.mes.domain.inventory.transaction.dto.InventoryTransactionSearchDto;
import com.bizplus.mes.domain.inventory.transaction.facade.InventoryTransactionExcelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@RestController()
@RequestMapping("/api/inventory-transactions")
@RequiredArgsConstructor
public class InventoryTransactionApiController {

    private final InventoryTransactionExcelService inventoryTransactionExcelService;

    @GetMapping("/excel/download")
    @PreAuthorize("hasAuthority('INVENTORY_TRANSACTION_READ')")
    public ResponseEntity<byte[]> downloadExcel(InventoryTransactionSearchDto dto) {
        byte[] data = inventoryTransactionExcelService.download(dto);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(
                                        "재고변동내역_%s.xlsx".formatted(LocalDate.now()),
                                        StandardCharsets.UTF_8
                                )
                                .build()
                                .toString()
                )
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                ))
                .contentLength(data.length)
                .body(data);
    }
}
