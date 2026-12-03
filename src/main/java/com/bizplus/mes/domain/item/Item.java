package com.bizplus.mes.domain.item;

import com.bizplus.mes.common.entity.SoftDeletableEntity;
import com.bizplus.mes.domain.bom.Bom;
import com.bizplus.mes.domain.code.common.CommonCode;
import com.bizplus.mes.domain.inspection.spec.InspectionSpec;
import com.bizplus.mes.domain.routing.Routing;
import com.bizplus.mes.domain.uom.Uom;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Item extends SoftDeletableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_code_id")
    private CommonCode category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uom_id", nullable = false)
    private Uom uom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "default_bom_id")
    private Bom defaultBom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "default_routing_id")
    private Routing defaultRouting;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "default_iqc_spec_id")
    private InspectionSpec defaultIqcSpec;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "default_oqc_spec_id")
    private InspectionSpec defaultOqcSpec;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ItemType type;

    private String specification;

    private BigDecimal unitPrice;

    private boolean lotManaged;

    private boolean incomingInspectionRequired;

    private Integer shelfLife;

    @Enumerated(EnumType.STRING)
    private ShelfLifeUnit shelfLifeUnit;

    private String remark;

    public Item(CommonCode category,
                Uom uom,
                String code,
                String name,
                ItemType type,
                String specification,
                BigDecimal unitPrice,
                boolean lotManaged,
                boolean incomingInspectionRequired,
                Integer shelfLife,
                ShelfLifeUnit shelfLifeUnit,
                String remark) {
        this.category = category;
        this.uom = uom;
        this.code = code;
        this.name = name;
        this.type = type;
        this.specification = specification;
        this.unitPrice = unitPrice;
        this.lotManaged = lotManaged;
        this.incomingInspectionRequired = incomingInspectionRequired;
        this.shelfLife = shelfLife;
        this.shelfLifeUnit = shelfLifeUnit;
        this.remark = remark;
    }

    public void update(CommonCode category,
                       Uom uom,
                       String code,
                       String name,
                       ItemType type,
                       String specification,
                       BigDecimal unitPrice,
                       boolean incomingInspectionRequired,
                       Integer shelfLife,
                       ShelfLifeUnit shelfLifeUnit,
                       String remark) {
        this.category = category;
        this.uom = uom;
        this.code = code;
        this.name = name;
        this.type = type;
        this.specification = specification;
        this.unitPrice = unitPrice;
        this.incomingInspectionRequired = incomingInspectionRequired;
        this.shelfLife = shelfLife;
        this.shelfLifeUnit = shelfLifeUnit;
        this.remark = remark;
    }

    public void updateLifeShelf(Integer shelfLife, ShelfLifeUnit shelfLifeUnit) {
        this.shelfLife = shelfLife;
        this.shelfLifeUnit = shelfLifeUnit;
    }

    public void updateDefaultBom(Bom bom) {
        this.defaultBom = bom;
    }

    public void updateDefaultRouting(Routing routing) {
        this.defaultRouting = routing;
    }

    public void updateDefaultIqcSpec(InspectionSpec inspectionSpec) {
        this.defaultIqcSpec = inspectionSpec;
    }

    public void updateDefaultOqcSpec(InspectionSpec inspectionSpec) {
        this.defaultOqcSpec = inspectionSpec;
    }
}

