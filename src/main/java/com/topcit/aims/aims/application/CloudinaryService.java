package com.topcit.aims.aims.application;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryService {
    private final Cloudinary cloudinary;
    public String uploadFile(MultipartFile file) throws IOException{
        Map uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                "resource_type", "auto"
        ));
        return uploadResult.get("secure_url").toString();
    }
    //Ham xoa file tren Cloudinary tu duong dan URL
    public void deleteFile(String fileUrl){
        if (fileUrl == null || !fileUrl.contains("cloudinary.com")){
            return; // Nếu không phải link Cloudinary thì bỏ qua
        }
        try {
            String[] parts = fileUrl.split("/");
            String resourceType = parts[4]; // Vị trí thứ 4 luôn là resource_type
            // 2. Lấy public_id (Phần sau chữ "upload/" và bỏ qua version "v12345")
            String publicId = fileUrl.substring(fileUrl.indexOf("upload/") + 7);
            if (publicId.startsWith("/")){
                publicId = publicId.substring(1);
            }
            if (publicId.matches("v\\d+/.*")){
                publicId = publicId.substring(publicId.indexOf("/") + 1);
            }
            // 3. Xử lý đuôi mở rộng (.pdf, .mp4, .jpg)
            // Cloudinary quy định: file 'raw' (pdf, doc, zip) thì CẦN giữ đuôi.
            // Nhưng 'image' và 'video' thì PHẢI BỎ đuôi mới xoá được.
            if (!"raw".equals(resourceType)){
                int dotIndex = publicId.lastIndexOf(".");
                if (dotIndex != -1){
                    publicId = publicId.substring(0, dotIndex);
                }
            }
            cloudinary.uploader().destroy(publicId, ObjectUtils.asMap("resource_type", resourceType));
            System.out.println("Đã xoá file trên Cloudinary: " + publicId);

        } catch (Exception e) {
            System.err.println("Lỗi khi xoá file Cloudinary: " + e.getMessage());
        }
        }
}


