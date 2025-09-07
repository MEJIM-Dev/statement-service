package com.me.statementService.service.impl;

import com.me.statementService.service.MediaService;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class MediaServiceImpl implements MediaService {

    @Override
    public String uploadFileRemotely(File file, String directory, String fileName, boolean downloadAccess) {
        // Dummy implementation for demonstration
        System.out.println("Uploading file: " + fileName + " to directory: " + directory);
        return "https://example.com/uploaded/" + directory + "/" + fileName;
    }

}
