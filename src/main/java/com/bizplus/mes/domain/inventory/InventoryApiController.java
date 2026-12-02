package com.bizplus.mes.domain.inventory;

import com.bizplus.mes.domain.inventory.dto.InventorySearchDto;
import com.bizplus.mes.domain.inventory.facade.InventoryExcelService;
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

@RestController
@RequestMapping("/api/inventories")
@RequiredArgsConstructor
public class InventoryApiController {

    private final InventoryExcelService inventoryExcelService;

    @GetMapping("/excel/download")
    @PreAuthorize("hasAuthority('ITEM_INVENTORY_READ')")
    public ResponseEntity<byte[]> downloadExcel(InventorySearchDto dto) {
        byte[] data = inventoryExcelService.download(dto);

        String fileName = "재고현황_" + LocalDate.now() + ".xlsx";

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(fileName, StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                ))
                .contentLength(data.length)
                .body(data);
    }
}
