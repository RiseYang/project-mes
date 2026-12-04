package site.projectmes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import site.projectmes.common.BizException;
import site.projectmes.common.Codes;
import site.projectmes.common.EmpHolder;
import site.projectmes.domain.Pattern;
import site.projectmes.domain.Product;
import site.projectmes.domain.Serial;
import site.projectmes.domain.SizeChart;
import site.projectmes.domain.SizeItem;
import site.projectmes.domain.SizePart;
import site.projectmes.domain.SizeValue;
import site.projectmes.dto.Forms;
import site.projectmes.mapper.PatternMapper;
import site.projectmes.mapper.ProductMapper;
import site.projectmes.mapper.SerialMapper;
import site.projectmes.mapper.SizeChartMapper;
import site.projectmes.mapper.SizeItemMapper;
import site.projectmes.mapper.SizePartMapper;
import site.projectmes.mapper.SizeValueMapper;
import site.projectmes.mapper.ViewMapper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SizeService {
    private static final TypeReference<List<Map<String, Object>>> LIST = new TypeReference<>() {
    };

    private final SizeChartMapper chartMapper;
    private final SizePartMapper partMapper;
    private final SizeItemMapper itemMapper;
    private final SizeValueMapper valueMapper;
    private final PatternMapper patternMapper;
    private final ProductMapper productMapper;
    private final SerialMapper serialMapper;
    private final ViewMapper viewMapper;
    private final JsonCache cache;

    public Map<String, Object> chart(Long patternId) {
        Pattern pattern = mustPattern(patternId);
        SizeChart chart = chartMapper.selectOne(new LambdaQueryWrapper<SizeChart>().eq(SizeChart::getPatternId, patternId));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("pattern", pattern);
        data.put("chart", chart);
        if (chart == null) {
            data.put("parts", List.of());
            data.put("items", List.of());
            return data;
        }
        List<SizePart> parts = partMapper.selectList(new LambdaQueryWrapper<SizePart>().eq(SizePart::getChartId, chart.getId()).orderByAsc(SizePart::getSortNo));
        List<SizeItem> items = itemMapper.selectList(new LambdaQueryWrapper<SizeItem>().eq(SizeItem::getChartId, chart.getId()).orderByAsc(SizeItem::getSizeCode).orderByAsc(SizeItem::getDropLabel));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (SizeItem item : items) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("item", item);
            Map<String, BigDecimal> measures = new LinkedHashMap<>();
            List<SizeValue> values = valueMapper.selectList(new LambdaQueryWrapper<SizeValue>().eq(SizeValue::getSizeItemId, item.getId()));
            for (SizeValue value : values) {
                SizePart part = parts.stream().filter(p -> p.getId().equals(value.getPartId())).findFirst().orElse(null);
                if (part != null) {
                    measures.put(part.getPartCode(), value.getMeasureCm());
                }
            }
            row.put("measures", measures);
            rows.add(row);
        }
        data.put("parts", parts);
        data.put("items", rows);
        return data;
    }

    @Transactional
    public Map<String, Object> save(Forms.SizeChartForm form) {
        if (form.parts() == null || form.items() == null) {
            throw new BizException("请填写部位和尺码");
        }
        replace(form.patternId(), form.chartName(), form.remark(), null, form.parts(), form.items());
        return chart(form.patternId());
    }

    @Transactional
    public Map<String, Object> importExcel(Long patternId, String chartName, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BizException("请上传尺码表");
        }
        DataFormatter formatter = new DataFormatter();
        Map<String, Forms.SizePartForm> parts = new LinkedHashMap<>();
        Map<String, Forms.SizeItemForm> items = new LinkedHashMap<>();
        try (XSSFWorkbook book = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = book.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                String sizeCode = text(formatter, row.getCell(0));
                if (sizeCode.isBlank()) {
                    continue;
                }
                String sizeName = blankTo(text(formatter, row.getCell(1)), sizeCode);
                String body = text(formatter, row.getCell(2)).toUpperCase();
                String drop = text(formatter, row.getCell(3));
                String dropCm = text(formatter, row.getCell(4));
                String partCode = text(formatter, row.getCell(5));
                String partName = text(formatter, row.getCell(6));
                String partEn = text(formatter, row.getCell(7));
                String tolerance = text(formatter, row.getCell(8));
                String measure = text(formatter, row.getCell(9));
                if (partCode.isBlank() || measure.isBlank() || drop.isBlank()) {
                    throw new BizException("第 " + (i + 1) + " 行缺少落差、部位或厘米数");
                }
                checkBody(body, drop);
                parts.putIfAbsent(partCode, new Forms.SizePartForm(partCode, partName.isBlank() ? partCode : partName, partEn, decimal(tolerance)));
                String key = sizeCode + "|" + drop;
                Forms.SizeItemForm existing = items.get(key);
                Map<String, BigDecimal> measures = existing == null ? new LinkedHashMap<>() : new LinkedHashMap<>(existing.measures());
                measures.put(partCode, decimal(measure));
                items.put(key, new Forms.SizeItemForm(sizeCode, sizeName, body, decimal(dropCm), drop, null, measures));
            }
        }
        if (items.isEmpty()) {
            throw new BizException("尺码表里没有数据行");
        }
        replace(patternId, chartName, null, file.getOriginalFilename(), new ArrayList<>(parts.values()), new ArrayList<>(items.values()));
        return chart(patternId);
    }

    public byte[] template() throws IOException {
        try (XSSFWorkbook book = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = book.createSheet("size");
            String[] headers = {"size_code", "size_name", "body_group", "drop_label", "drop_cm", "part_code", "part_name_cn", "part_name_en", "tolerance", "measure_cm"};
            Row head = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                head.createCell(i).setCellValue(headers[i]);
            }
            Row sample = sheet.createRow(1);
            String[] values = {"42", "42", "R", "6R", "6", "A", "半胸围", "1/2 Chest", "1", "52.5"};
            for (int i = 0; i < values.length; i++) {
                sample.createCell(i).setCellValue(values[i]);
            }
            book.write(out);
            return out.toByteArray();
        }
    }

    public List<Map<String, Object>> lookup(String patternCode, String sizeCode, String dropLabel, String serialCode) {
        String pattern = patternCode;
        String size = blank(sizeCode);
        String drop = blank(dropLabel);
        if (serialCode != null && !serialCode.isBlank()) {
            Serial serial = serialMapper.selectOne(new LambdaQueryWrapper<Serial>().eq(Serial::getSerialCode, Codes.normalizeSerial(serialCode)));
            if (serial == null) {
                throw new BizException("找不到这件衣服的流水号");
            }
            Product product = productMapper.selectById(serial.getProductId());
            Pattern linked = patternMapper.selectById(product.getPatternId());
            pattern = linked.getPatternCode();
            size = serial.getSizeCode();
            drop = serial.getDropLabel();
        }
        if (pattern == null || pattern.isBlank()) {
            throw new BizException("请输入版型，或输入尺码和落差所在的版型");
        }
        String key = "mes:size:" + pattern + ":" + size + ":" + drop;
        List<Map<String, Object>> cached = cache.get(key, LIST);
        if (cached != null) {
            return cached;
        }
        List<Map<String, Object>> rows = viewMapper.sizeLookup(pattern, size, drop);
        cache.set(key, rows, Duration.ofMinutes(10));
        return rows;
    }

    private void replace(Long patternId, String chartName, String remark, String sourceFile, List<Forms.SizePartForm> parts, List<Forms.SizeItemForm> items) {
        Pattern pattern = mustPattern(patternId);
        if (parts.isEmpty() || items.isEmpty()) {
            throw new BizException("部位和尺码都不能空");
        }
        SizeChart chart = chartMapper.selectOne(new LambdaQueryWrapper<SizeChart>().eq(SizeChart::getPatternId, patternId));
        if (chart == null) {
            chart = new SizeChart();
            chart.setPatternId(patternId);
            chart.setChartName(chartName == null || chartName.isBlank() ? pattern.getPatternCode() : chartName.trim());
            chart.setRemark(remark);
            chart.setSourceFile(sourceFile);
            chart.setMaintainedBy(EmpHolder.get());
            chartMapper.insert(chart);
        } else {
            if (chartName != null && !chartName.isBlank()) {
                chart.setChartName(chartName.trim());
            }
            if (remark != null) {
                chart.setRemark(remark);
            }
            if (sourceFile != null) {
                chart.setSourceFile(sourceFile);
            }
            chart.setMaintainedBy(EmpHolder.get());
            chartMapper.updateById(chart);
            List<SizeItem> oldItems = itemMapper.selectList(new LambdaQueryWrapper<SizeItem>().eq(SizeItem::getChartId, chart.getId()));
            for (SizeItem old : oldItems) {
                valueMapper.delete(new LambdaQueryWrapper<SizeValue>().eq(SizeValue::getSizeItemId, old.getId()));
            }
            itemMapper.delete(new LambdaQueryWrapper<SizeItem>().eq(SizeItem::getChartId, chart.getId()));
            partMapper.delete(new LambdaQueryWrapper<SizePart>().eq(SizePart::getChartId, chart.getId()));
        }
        Map<String, Long> partIds = new LinkedHashMap<>();
        int sort = 0;
        for (Forms.SizePartForm partForm : parts) {
            if (partForm.partCode() == null || partForm.partCode().isBlank()) {
                throw new BizException("部位代号不能空");
            }
            SizePart part = new SizePart();
            part.setChartId(chart.getId());
            part.setPartCode(partForm.partCode().trim());
            part.setPartNameCn(partForm.partNameCn() == null || partForm.partNameCn().isBlank() ? part.getPartCode() : partForm.partNameCn().trim());
            part.setPartNameEn(partForm.partNameEn());
            part.setTolerance(partForm.tolerance());
            part.setToleranceUnit("CM");
            part.setSortNo(sort++);
            partMapper.insert(part);
            partIds.put(part.getPartCode(), part.getId());
        }
        for (Forms.SizeItemForm itemForm : items) {
            checkBody(itemForm.bodyGroup(), itemForm.dropLabel());
            SizeItem item = new SizeItem();
            item.setChartId(chart.getId());
            item.setSizeCode(itemForm.sizeCode().trim());
            item.setSizeName(itemForm.sizeName() == null || itemForm.sizeName().isBlank() ? item.getSizeCode() : itemForm.sizeName().trim());
            item.setBodyGroup(itemForm.bodyGroup().trim().toUpperCase());
            item.setDropCm(itemForm.dropCm());
            item.setDropLabel(itemForm.dropLabel().trim());
            item.setRemark(itemForm.remark());
            itemMapper.insert(item);
            if (itemForm.measures() == null) {
                continue;
            }
            for (Map.Entry<String, BigDecimal> entry : itemForm.measures().entrySet()) {
                Long partId = partIds.get(entry.getKey());
                if (partId == null || entry.getValue() == null) {
                    throw new BizException("尺码 " + item.getSizeCode() + " " + item.getDropLabel() + " 的部位 " + entry.getKey() + " 没有厘米数");
                }
                SizeValue value = new SizeValue();
                value.setSizeItemId(item.getId());
                value.setPartId(partId);
                value.setMeasureCm(entry.getValue());
                valueMapper.insert(value);
            }
        }
        cache.evict("mes:size:*");
    }

    private Pattern mustPattern(Long patternId) {
        if (patternId == null) {
            throw new BizException("请选择版型");
        }
        Pattern pattern = patternMapper.selectById(patternId);
        if (pattern == null) {
            throw new BizException("版型不存在");
        }
        return pattern;
    }

    private static void checkBody(String body, String drop) {
        if (body == null || !body.matches("[LSR]")) {
            throw new BizException("体型组只能是 L 瘦长、S 矮胖、R 正常");
        }
        if (drop == null || drop.isBlank()) {
            throw new BizException("落差标签不能空，例如 6R");
        }
        char tail = drop.charAt(drop.length() - 1);
        if (tail != body.charAt(0)) {
            throw new BizException("落差 " + drop + " 的体型应与体型组 " + body + " 一致");
        }
    }

    private static String text(DataFormatter formatter, Cell cell) {
        return cell == null ? "" : formatter.formatCellValue(cell).trim();
    }

    private static String blankTo(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private static String blank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static BigDecimal decimal(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return new BigDecimal(value.trim());
    }
}
