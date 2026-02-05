package ecommerce.ecommerce_ass1.service.s3;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.CannedAccessControlList;
import com.amazonaws.services.s3.model.DeleteObjectRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class S3Service {
    private final AmazonS3 amazonS3;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    @Value("${aws.s3.folder}")
    private  String folder;



    public String uploadFile(MultipartFile file) {
        try {
            String fileName = generateFileName(file.getOriginalFilename());
            String fileUrl = uploadToS3(file, fileName);
            log.info("File uploaded successfully: {}", fileUrl);
            return fileUrl;
        } catch (IOException e) {
            log.error("Error uploading file to S3: {}", file.getOriginalFilename(), e);
            throw new RuntimeException("Failed to upload file to S3: " + e.getMessage(), e);
        }
    }


    public List<String> uploadMultipleFiles(List<MultipartFile> files) {
        List<String> uploadedUrls = new ArrayList<>();
        List<String> failedFiles = new ArrayList<>();

        for (MultipartFile file : files) {
            try {
                String url = uploadFile(file);
                uploadedUrls.add(url);
            } catch (Exception e) {
                log.error("Failed to upload file: {}", file.getOriginalFilename(), e);
                failedFiles.add(file.getOriginalFilename());
            }
        }

        // Nếu có file nào fail, throw exception
        if (!failedFiles.isEmpty()) {
            log.error("Some files failed to upload: {}", failedFiles);
            throw new RuntimeException("Failed to upload files: " + String.join(", ", failedFiles));
        }

        log.info("Successfully uploaded {} files to S3", uploadedUrls.size());
        return uploadedUrls;
    }


    public void deleteFile(String fileUrl) {
        try {
            String fileName = extractFileNameFromUrl(fileUrl);
            amazonS3.deleteObject(new DeleteObjectRequest(bucketName, fileName));
            log.info("File deleted successfully from S3: {}", fileUrl);
        } catch (Exception e) {
            log.error("Error deleting file from S3: {}", fileUrl, e);
            throw new RuntimeException("Failed to delete file from S3: " + e.getMessage(), e);
        }
    }


    public void deleteMultipleFiles(List<String> fileUrls) {
        int successCount = 0;
        int failCount = 0;

        for (String fileUrl : fileUrls) {
            try {
                deleteFile(fileUrl);
                successCount++;
            } catch (Exception e) {
                log.error("Failed to delete file: {}", fileUrl, e);
                failCount++;
                // Continue với files khác (không throw exception)
            }
        }

        log.info("Delete summary: {} succeeded, {} failed", successCount, failCount);
    }




    private String uploadToS3(MultipartFile file, String fileName) throws IOException {
        try {
            log.info("════════════════════════════════════════════════════");
            log.info("UPLOADING TO S3:");
            log.info("   Bucket: {}", bucketName);
            log.info("   File name: {}", fileName);
            log.info("   Original name: {}", file.getOriginalFilename());
            log.info("   Content type: {}", file.getContentType());
            log.info("   Size: {} bytes", file.getSize());
            log.info("════════════════════════════════════════════════════");

            // Set metadata
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(file.getContentType());
            metadata.setContentLength(file.getSize());

            // Create put request với public read permission
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    bucketName,
                    fileName,
                    file.getInputStream(),
                    metadata
            );

            // Upload
            amazonS3.putObject(putObjectRequest);
            log.info("Upload successful!");

            // Return public URL
            String url = amazonS3.getUrl(bucketName, fileName).toString();
            log.info("📎 URL: {}", url);

            return url;

        } catch (Exception e) {
            log.error("════════════════════════════════════════════════════");
            log.error("S3 UPLOAD ERROR:");
            log.error("   Error type: {}", e.getClass().getSimpleName());
            log.error("   Error message: {}", e.getMessage());
            log.error("   Bucket: {}", bucketName);
            log.error("   File name: {}", fileName);
            log.error("════════════════════════════════════════════════════");
            e.printStackTrace();
            throw new RuntimeException("Failed to upload to S3: " + e.getMessage(), e);
        }
    }


    private String generateFileName(String originalFilename) {
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return folder + "/" + UUID.randomUUID().toString() + extension;
    }


    private String extractFileNameFromUrl(String fileUrl) {
        // Tìm vị trí của folder trong URL
        int folderIndex = fileUrl.indexOf(folder);
        if (folderIndex == -1) {
            throw new IllegalArgumentException("Invalid S3 URL: " + fileUrl);
        }
        return fileUrl.substring(folderIndex);
    }
}
