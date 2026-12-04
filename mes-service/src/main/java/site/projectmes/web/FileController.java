package site.projectmes.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import site.projectmes.common.BizException;
import site.projectmes.common.R;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
public class FileController {
    private final Path root;

    public FileController(@Value("${mes.storage}") String storage) throws Exception {
        this.root = Path.of(storage);
        Files.createDirectories(this.root);
    }

    @PostMapping
    public R<Map<String, String>> upload(@RequestPart MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择图片");
        }
        String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";
        if (!ext.matches("(?i)\\.(png|jpg|jpeg|webp|gif|pdf|xlsx)")) {
            throw new BizException("只接收图片、PDF 或 Excel");
        }
        String name = UUID.randomUUID().toString().replace("-", "") + ext.toLowerCase();
        file.transferTo(root.resolve(name));
        return R.ok(Map.of("url", "/api/files/" + name));
    }

    @GetMapping("/{name}")
    public ResponseEntity<Resource> download(@PathVariable String name) {
        if (!name.matches("[a-zA-Z0-9._-]+")) {
            throw new BizException("文件名不合法");
        }
        Path path = root.resolve(name);
        if (!Files.exists(path)) {
            throw new BizException("文件不存在");
        }
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(new FileSystemResource(path));
    }
}
