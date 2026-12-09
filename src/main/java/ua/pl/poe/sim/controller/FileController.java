package ua.pl.poe.sim.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;

@CrossOrigin
@RestController
public class FileController {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Operation(summary = "Завантаження файлу")
    @PostMapping(path = "/upload", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public String uploadFile(@RequestPart("file") MultipartFile file) {

        String filePath = uploadDir + File.separator + file.getOriginalFilename();
        String fileUploadStatus;

        try {

            FileOutputStream fout = new FileOutputStream(filePath);
            fout.write(file.getBytes());

            fout.close();
            fileUploadStatus = "File Uploaded Successfully";

        } catch (Exception e) {
            e.printStackTrace();
            fileUploadStatus = "Error in uploading file: " + e;
        }
        return fileUploadStatus;
    }
}
