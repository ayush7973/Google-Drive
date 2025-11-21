package com.spring.Drive.controller;


import com.spring.Drive.entity.FileEntity;
import com.spring.Drive.services.FileServiceStorage;

import org.apache.coyote.Response;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.ResourceBundle;

@RestController
@RequestMapping("/api/files")
@CrossOrigin("http://localhost:3000")
public class FileController {

    private final FileServiceStorage fileServiceStorage;


    public FileController(FileServiceStorage fileServiceStorage) {
        this.fileServiceStorage = fileServiceStorage;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFiles(@RequestParam("file") MultipartFile file,
                                              @RequestParam(value="parentFolderId", required = false) Long parentFolderID ){
        try{
            String response= fileServiceStorage.saveFile(file,parentFolderID);
            return ResponseEntity.ok(response);

        }
        catch(Exception e){
            return ResponseEntity.status(500).body("File upload failed!");
        }
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id){
        try{
            FileEntity fileEntity= fileServiceStorage.getFileById(id);
            Path path= Paths.get(fileEntity.getPath());
            Resource resource= new UrlResource(path.toUri());

            return ResponseEntity.ok()
                    .header("content-Disposition","attachment; filename=\""+ fileEntity.getName() + "\"")
                    .body(resource);
        }
        catch(Exception e){

            return ResponseEntity.status(404).build();
        }
    }

    @GetMapping("/list")
    public ResponseEntity<List<FileEntity>> listFiles(
            @RequestParam(value="parentFolderId", required = false) Long parentFolderId)
    {
        List<FileEntity> files;
        if(parentFolderId==null){
            files= fileServiceStorage.getFilesInFolder(null);
        }
        else{
            files= fileServiceStorage.getFilesInFolder(parentFolderId);
        }
        return ResponseEntity.ok(files);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteFile(@PathVariable Long id){

        try{
            FileEntity fileEntity= fileServiceStorage.getFileById(id);

            Path path= Paths.get(fileEntity.getPath());
            Files.deleteIfExists(path);
            fileServiceStorage.deleteById(id);

             return ResponseEntity.ok("Files deleted Successfully");
        }

        catch(Exception e ){

            return ResponseEntity.status(500).body("Failed to delete file ");
        }
    }

}
