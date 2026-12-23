package com.dlut.emall.controller;

import com.dlut.emall.common.pojo.result.Result;
import com.dlut.emall.utils.AliOSSUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@CrossOrigin
public class UploadController {
    private final AliOSSUtils aliOSSUtils;

    @PostMapping("/upload")
    public Result upload(MultipartFile image) throws IOException {
        System.out.println("[UploadService] Upload : " + image.getOriginalFilename());
        String url = aliOSSUtils.upload(image);
        System.out.println("[UploadService] Upload Succeed : " + url);
        return Result.success().addData("url", url);
    }

    @DeleteMapping("/delete")
    public Result delete(String fileName) {
        System.out.println("[UploadService] Delete : " + fileName);
        if(aliOSSUtils.delete(fileName)) {
            System.out.println("[UploadService] Delete Succeed.");
            return Result.success().addMsg("Oss File Deleted.");
        }
        return Result.fail().addMsg("Oss File Not Deleted.");
    }
}
