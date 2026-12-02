package com.bizplus.mes.domain.inventory.transaction.dto;

import com.bizplus.mes.domain.inventory.transaction.TransactionType;
import com.bizplus.mes.domain.item.ItemType;
import com.querydsl.core.annotations.QueryProjection;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
public class InventoryTransactionExcelDto {

    private final String itemCode;
    private final String itemName;
    private final ItemType itemType;
    private final String itemSpec;
    private final String lotNo;
    private final TransactionType transactionType;
    private final BigDecimal quantity;
    private final LocalDateTime transactionAt;
    private final String uomCode;
    private final Integer uomScale;

    @QueryProjection
    public InventoryTransactionExcelDto(String itemCode,
                                        String itemName,
                                        ItemType itemType,
                                        String itemSpec,
                                        String lotNo,
                                        TransactionType transactionType,
                                        BigDecimal quantity,
                                        LocalDateTime transactionAt,
                                        String uomCode,
                                        Integer uomScale) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.itemType = itemType;
        this.itemSpec = itemSpec;
        this.lotNo = lotNo;
        this.transactionType = transactionType;
        this.quantity = quantity;
        this.transactionAt = transactionAt;
        this.uomCode = uomCode;
        this.uomScale = uomScale;
    }
}
