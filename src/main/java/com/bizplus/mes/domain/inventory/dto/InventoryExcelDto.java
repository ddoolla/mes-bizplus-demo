package com.bizplus.mes.domain.inventory.dto;

import com.bizplus.mes.domain.item.ItemType;
import com.querydsl.core.annotations.QueryProjection;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class InventoryExcelDto {

    private final String itemCode;
    private final String itemName;
    private final String itemType;
    private final String category;
    private final String itemSpec;
    private final String lotNo;
    private final BigDecimal quantity;
    private final String uomCode;
    private final Integer uomScale;

    @QueryProjection
    public InventoryExcelDto(String itemCode,
                             String itemName,
                             ItemType itemType,
                             String category,
                             String itemSpec,
                             String lotNo,
                             BigDecimal quantity,
                             String uomCode,
                             Integer uomScale) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.itemType = itemType.getDescription();
        this.category = category;
        this.itemSpec = itemSpec;
        this.lotNo = lotNo;
        this.quantity = quantity;
        this.uomCode = uomCode;
        this.uomScale = uomScale;
    }
}
