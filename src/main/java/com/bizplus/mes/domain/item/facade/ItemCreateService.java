package com.bizplus.mes.domain.item.facade;

import com.bizplus.mes.domain.code.common.CommonCode;
import com.bizplus.mes.domain.code.common.CommonCodeReader;
import com.bizplus.mes.domain.file.FileService;
import com.bizplus.mes.domain.file.FileStorageType;
import com.bizplus.mes.domain.file.FileType;
import com.bizplus.mes.domain.item.Item;
import com.bizplus.mes.domain.item.ItemMapper;
import com.bizplus.mes.domain.item.ItemRepository;
import com.bizplus.mes.domain.item.dto.ItemCreateDto;
import com.bizplus.mes.domain.item.file.ItemFileService;
import com.bizplus.mes.domain.uom.Uom;
import com.bizplus.mes.domain.uom.UomReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ItemCreateService {

    private final ItemRepository itemRepository;

    private final CommonCodeReader commonCodeReader;
    private final UomReader uomReader;

    private final ItemFileService itemFileService;
    private final FileService fileService;

    @Transactional
    public void create(ItemCreateDto dto) {
        // 제품 정보 등록
        CommonCode itemCategory = commonCodeReader.getByIdOrNull(dto.getCategoryId());
        Uom uom = uomReader.getById(dto.getUomId());

        Item newItem = itemRepository.save(ItemMapper.toEntity(itemCategory, uom, dto));

        // 제품 이미지 등록
        if (dto.getItemFiles() == null || dto.getItemFiles().isEmpty()) {
            return;
        }

        dto.getItemFiles().forEach(itemFile -> {
            MultipartFile multipartFile = itemFile.getMultipartFile();

            if (multipartFile.isEmpty()) {
                return;
            }

            Long newFileId = fileService.storeFile(
                    multipartFile,
                    FileStorageType.ITEM_IMAGE
            );

            itemFileService.createItemFile(
                    newItem.getId(),
                    newFileId,
                    FileType.IMAGE,
                    itemFile.getSortOrder()
            );
        });
    }
}
