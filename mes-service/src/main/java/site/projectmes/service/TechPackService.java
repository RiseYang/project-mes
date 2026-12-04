package site.projectmes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import site.projectmes.common.BizException;
import site.projectmes.domain.Product;
import site.projectmes.domain.TechPack;
import site.projectmes.domain.TechPackImage;
import site.projectmes.domain.TechPackItem;
import site.projectmes.domain.TechPackNote;
import site.projectmes.dto.Forms;
import site.projectmes.mapper.ProductMapper;
import site.projectmes.mapper.TechPackImageMapper;
import site.projectmes.mapper.TechPackItemMapper;
import site.projectmes.mapper.TechPackMapper;
import site.projectmes.mapper.TechPackNoteMapper;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TechPackService {
    private final ProductMapper productMapper;
    private final TechPackMapper techPackMapper;
    private final TechPackItemMapper itemMapper;
    private final TechPackNoteMapper noteMapper;
    private final TechPackImageMapper imageMapper;

    public Map<String, Object> byProduct(Long productId) {
        TechPack pack = must(productId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("pack", pack);
        data.put("items", itemMapper.selectList(new LambdaQueryWrapper<TechPackItem>().eq(TechPackItem::getPackId, pack.getId()).orderByAsc(TechPackItem::getSortNo)));
        data.put("notes", noteMapper.selectList(new LambdaQueryWrapper<TechPackNote>().eq(TechPackNote::getPackId, pack.getId()).orderByAsc(TechPackNote::getSortNo)));
        data.put("images", imageMapper.selectList(new LambdaQueryWrapper<TechPackImage>().eq(TechPackImage::getPackId, pack.getId()).orderByAsc(TechPackImage::getSortNo)));
        return data;
    }

    @Transactional
    public Map<String, Object> save(Long productId, Forms.TechPackForm form) {
        TechPack pack = must(productId);
        pack.setStyleText(form.styleText());
        pack.setModelText(form.modelText());
        pack.setJacketPatternId(form.jacketPatternId());
        pack.setTrouserPatternId(form.trouserPatternId());
        pack.setVestPatternId(form.vestPatternId());
        pack.setComposition(form.composition());
        pack.setMainLabel(form.mainLabel());
        pack.setFabricLabel(form.fabricLabel());
        pack.setCompositionLabel(form.compositionLabel());
        pack.setCollarLabel(form.collarLabel());
        pack.setButtonSpec(form.buttonSpec());
        pack.setZipperSpec(form.zipperSpec());
        pack.setLiningSpec(form.liningSpec());
        pack.setSleeveLiningSpec(form.sleeveLiningSpec());
        pack.setTrouserLiningSpec(form.trouserLiningSpec());
        pack.setCareText(form.careText());
        pack.setRemark(form.remark());
        techPackMapper.updateById(pack);
        if (form.items() != null) {
            itemMapper.delete(new LambdaQueryWrapper<TechPackItem>().eq(TechPackItem::getPackId, pack.getId()));
            int sort = 0;
            for (Forms.TechItemForm itemForm : form.items()) {
                TechPackItem item = new TechPackItem();
                item.setPackId(pack.getId());
                item.setSection(itemForm.section() == null ? "COMMON" : itemForm.section());
                item.setItemCode(itemForm.itemCode());
                item.setItemName(itemForm.itemName());
                item.setItemValue(itemForm.itemValue());
                item.setSortNo(itemForm.sortNo() == null ? sort : itemForm.sortNo());
                itemMapper.insert(item);
                sort++;
            }
        }
        if (form.notes() != null) {
            noteMapper.delete(new LambdaQueryWrapper<TechPackNote>().eq(TechPackNote::getPackId, pack.getId()));
            int sort = 0;
            for (Forms.TechNoteForm noteForm : form.notes()) {
                TechPackNote note = new TechPackNote();
                note.setPackId(pack.getId());
                note.setTeamName(noteForm.teamName());
                note.setNoteText(noteForm.noteText());
                note.setSortNo(noteForm.sortNo() == null ? sort : noteForm.sortNo());
                noteMapper.insert(note);
                sort++;
            }
        }
        if (form.images() != null) {
            imageMapper.delete(new LambdaQueryWrapper<TechPackImage>().eq(TechPackImage::getPackId, pack.getId()));
            int sort = 0;
            for (Forms.TechImageForm imageForm : form.images()) {
                TechPackImage image = new TechPackImage();
                image.setPackId(pack.getId());
                image.setImageType(imageForm.imageType());
                image.setTitle(imageForm.title());
                image.setFileUrl(imageForm.fileUrl());
                image.setSortNo(imageForm.sortNo() == null ? sort : imageForm.sortNo());
                imageMapper.insert(image);
                sort++;
            }
        }
        return byProduct(productId);
    }

    private TechPack must(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BizException("产品不存在");
        }
        TechPack pack = techPackMapper.selectOne(new LambdaQueryWrapper<TechPack>().eq(TechPack::getProductId, productId));
        if (pack == null) {
            throw new BizException("技术资料包不存在");
        }
        return pack;
    }
}
