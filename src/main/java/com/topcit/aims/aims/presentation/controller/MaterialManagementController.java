package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.application.CloudinaryService;
import com.topcit.aims.aims.domain.repository.MaterialRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.MaterialJpaEntity;
import com.topcit.aims.aims.security.CloudinaryConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/materials")
@RequiredArgsConstructor
public class MaterialManagementController {
    private final MaterialRepository materialRepository;
    private final CloudinaryService cloudinaryService;
    //1. Get material list
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'VIEW_DOC')")
    @GetMapping
    public ResponseEntity<List<MaterialJpaEntity>> getAllMaterials() {
        return ResponseEntity.ok(materialRepository.findAll());
    }
    //2. Update material (only update text, not change file)
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'DOC_UPLOAD')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateMaterialInfo(@PathVariable Long id, @RequestBody Map<String, String> request){
        MaterialJpaEntity material = materialRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài liệu!"));
        material.setTitle(request.get("title"));
        material.setDescription(request.get("description"));
        material.setAcademicLevel(request.get("academicLevel"));
        materialRepository.save(material);
        return ResponseEntity.ok(Map.of("message", "Cập nhật thông tin tài liệu thành công!"));
    }
    //3. Delete material
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'DOC_UPLOAD')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMaterial(@PathVariable Long id){
        materialRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Xóa tài liệu thành công!"));
    }
    //4. Upload new material (file + metadata)
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'DOC_UPLOAD')")
    @PostMapping
    public ResponseEntity<?> uploadMaterial(
            @RequestParam("file")MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("academicLevel") String academicLevel
            ){
        if (file.isEmpty()){
            return ResponseEntity.badRequest().body(Map.of("message", "Vui lòng chọn file!"));
        }
        try{
            //1. GỌI CLOUDINARY UPLOAD FILE VÀ LẤY URL VỀ
            String fileUrl = cloudinaryService.uploadFile(file);
            //2. LƯU THÔNG TIN TÀI LIỆU VÀ URL VÀO DATABASE
            MaterialJpaEntity material = new MaterialJpaEntity();
            material.setTitle(title);
            material.setDescription(description);
            material.setAcademicLevel(academicLevel);
            material.setFileType(file.getContentType());
            material.setFileSize(file.getSize());
            // Lưu URL chuẩn của Cloudinary
            material.setFileUrl(fileUrl);
            materialRepository.save(material);
            return ResponseEntity.ok(Map.of("message", "Tải lên tài liệu thành công!"));
        } catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Lỗi khi lưu file lên Cloudinary: " + e.getMessage()));
        }
    }
}
