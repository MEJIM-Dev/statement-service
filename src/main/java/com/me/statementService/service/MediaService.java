package com.me.statementService.service;

import java.io.File;

public interface MediaService {
    String uploadFileRemotely(File file, String directory, String fileName, boolean downloadAccess);
}
