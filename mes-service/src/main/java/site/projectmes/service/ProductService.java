package site.projectmes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import site.projectmes.common.BizException;
import site.projectmes.domain.Pattern;
import site.projectmes.domain.Product;
import site.projectmes.domain.TechPack;
import site.projectmes.domain.WashLabel;
import site.projectmes.dto.Forms;
import site.projectmes.mapper.PatternMapper;
import site.projectmes.mapper.ProductMapper;
import site.projectmes.mapper.TechPackMapper;
import site.projectmes.mapper.ViewMapper;
import site.projectmes.mapper.WashLabelMapper;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductMapper productMapper;
    private final PatternMapper patternMapper;
    private final TechPackMapper techPackMapper;
    private final WashLabelMapper washLabelMapper;
    private final ViewMapper viewMapper;

    public Map<String, Object> page(String keyword, long page, long size) {
        String like = like(keyword);
        long current = Math.max(page, 1);
        long limit = Math.min(Math.max(size, 1), 200);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", viewMapper.countProducts(like));
        data.put("page", current);
        data.put("size", limit);
        data.put("records", viewMapper.products(like, (current - 1) * limit, limit));
        return data;
    }

    public Map<String, Object> detail(Long id) {
        Product product = must(id);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("product", product);
        data.put("pattern", patternMapper.selectById(product.getPatternId()));
        data.put("techPack", techPackMapper.selectOne(new LambdaQueryWrapper<TechPack>().eq(TechPack::getProductId, id)));
        data.put("washLabel", washLabelMapper.selectOne(new LambdaQueryWrapper<WashLabel>().eq(WashLabel::getProductId, id)));
        return data;
    }

    @Transactional
    public Product create(Forms.ProductForm form) {
        if (form.productCode() == null || form.productCode().isBlank() || form.productName() == null || form.productName().isBlank()) {
            throw new BizException("请填写产品编号和产品名称");
        }
        if (form.patternId() == null || patternMapper.selectById(form.patternId()) == null) {
            throw new BizException("一个产品必须挂一个主版型");
        }
        Product row = new Product();
        row.setProductCode(form.productCode().trim());
        row.setProductName(form.productName().trim());
        row.setPatternId(form.patternId());
        row.setSizeRangeNote(form.sizeRangeNote());
        row.setRemark(form.remark());
        row.setIsActive(1);
        productMapper.insert(row);
        TechPack pack = new TechPack();
        pack.setProductId(row.getId());
        pack.setPackCode("TP-" + row.getProductCode());
        techPackMapper.insert(pack);
        WashLabel label = new WashLabel();
        label.setProductId(row.getId());
        label.setLabelCode("WL-" + row.getProductCode());
        label.setRemark("MES 只记录水洗唛，打印走第三方固定版式 Excel");
        washLabelMapper.insert(label);
        return productMapper.selectById(row.getId());
    }

    @Transactional
    public Product update(Long id, Forms.ProductForm form) {
        Product row = must(id);
        if (form.patternId() != null) {
            Pattern pattern = patternMapper.selectById(form.patternId());
            if (pattern == null) {
                throw new BizException("版型不存在");
            }
            row.setPatternId(form.patternId());
        }
        if (form.productName() != null) {
            row.setProductName(form.productName().trim());
        }
        row.setSizeRangeNote(form.sizeRangeNote());
        row.setRemark(form.remark());
        productMapper.updateById(row);
        return productMapper.selectById(id);
    }

    @Transactional
    public WashLabel saveWashLabel(Long productId, Forms.WashLabelForm form) {
        must(productId);
        WashLabel label = washLabelMapper.selectOne(new LambdaQueryWrapper<WashLabel>().eq(WashLabel::getProductId, productId));
        if (label == null) {
            throw new BizException("水洗唛记录不存在");
        }
        label.setExcelUrl(form.excelUrl());
        label.setContentNote(form.contentNote());
        label.setRemark(form.remark());
        washLabelMapper.updateById(label);
        return label;
    }

    private Product must(Long id) {
        Product row = productMapper.selectById(id);
        if (row == null) {
            throw new BizException("产品不存在");
        }
        return row;
    }

    static String like(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return "%" + keyword.trim() + "%";
    }
}
