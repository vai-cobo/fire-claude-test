package com.weathergis.enterprise.api.rest;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.List;

/**
 * File Upload Controller
 *
 * CRITICAL VULNERABILITIES:
 * - Uses vulnerable Commons FileUpload 1.3.1 (CVE-2016-1000031)
 * - No file size limits
 * - No file type validation
 * - Path traversal in filename
 * - Arbitrary file upload
 * - Zip slip vulnerability
 */
@RestController
@RequestMapping(value = "/api/upload")
@SuppressWarnings("deprecation")
public class FileUploadController {

    private static final String UPLOAD_DIR = "/var/weathergis/uploads/";

    /**
     * CRITICAL: Vulnerable Commons FileUpload 1.3.1
     * CVE-2016-1000031: DoS via file upload
     */
    @RequestMapping(value = "/weather-data", method = RequestMethod.POST)
    public String uploadWeatherData(HttpServletRequest request) {
        try {
            // VULNERABLE: No size limits!
            DiskFileItemFactory factory = new DiskFileItemFactory();
            factory.setSizeThreshold(1024 * 1024 * 100); // 100MB - too large!

            ServletFileUpload upload = new ServletFileUpload(factory);
            // VULNERABLE: No file size limit set!
            // upload.setFileSizeMax(...) not called

            List<FileItem> items = upload.parseRequest(request);

            for (FileItem item : items) {
                if (!item.isFormField()) {
                    String fileName = item.getName();

                    // VULNERABLE: Path traversal - no sanitization of filename
                    // Example attack: "../../etc/passwd"
                    File uploadedFile = new File(UPLOAD_DIR + fileName);

                    // VULNERABLE: Can write to arbitrary location!
                    item.write(uploadedFile);

                    return "File uploaded: " + uploadedFile.getAbsolutePath();
                }
            }

            return "No file uploaded";

        } catch (Exception e) {
            return "Upload error: " + e.getMessage();
        }
    }

    /**
     * Upload with user-specified path - extremely dangerous
     */
    @RequestMapping(value = "/custom-path", method = RequestMethod.POST)
    public String uploadToCustomPath(
            HttpServletRequest request,
            @RequestParam String targetPath) {

        try {
            DiskFileItemFactory factory = new DiskFileItemFactory();
            ServletFileUpload upload = new ServletFileUpload(factory);

            List<FileItem> items = upload.parseRequest(request);

            for (FileItem item : items) {
                if (!item.isFormField()) {
                    // CRITICAL: User controls entire file path!
                    File uploadedFile = new File(targetPath + "/" + item.getName());

                    item.write(uploadedFile);

                    return "File uploaded: " + uploadedFile.getAbsolutePath();
                }
            }

            return "No file uploaded";

        } catch (Exception e) {
            return "Upload error: " + e.getMessage();
        }
    }

    /**
     * Bulk upload - no rate limiting, DoS vulnerability
     */
    @RequestMapping(value = "/bulk", method = RequestMethod.POST)
    public String bulkUpload(HttpServletRequest request) {
        try {
            DiskFileItemFactory factory = new DiskFileItemFactory();
            ServletFileUpload upload = new ServletFileUpload(factory);

            // VULNERABLE: No limit on number of files
            List<FileItem> items = upload.parseRequest(request);

            int count = 0;
            for (FileItem item : items) {
                if (!item.isFormField()) {
                    String fileName = item.getName();
                    File uploadedFile = new File(UPLOAD_DIR + fileName);

                    // No validation of file type or content
                    item.write(uploadedFile);
                    count++;
                }
            }

            return "Uploaded " + count + " files";

        } catch (Exception e) {
            return "Upload error: " + e.getMessage();
        }
    }

    /**
     * Upload and extract archive - ZIP SLIP VULNERABILITY
     */
    @RequestMapping(value = "/extract", method = RequestMethod.POST)
    public String uploadAndExtract(HttpServletRequest request) {
        try {
            DiskFileItemFactory factory = new DiskFileItemFactory();
            ServletFileUpload upload = new ServletFileUpload(factory);

            List<FileItem> items = upload.parseRequest(request);

            for (FileItem item : items) {
                if (!item.isFormField()) {
                    String fileName = item.getName();

                    if (fileName.endsWith(".zip")) {
                        // Save zip file
                        File zipFile = new File(UPLOAD_DIR + fileName);
                        item.write(zipFile);

                        // VULNERABLE: Extract without path validation (Zip Slip)
                        // Should validate entry names before extracting
                        return "ZIP uploaded (extraction not implemented but vulnerable)";
                    }
                }
            }

            return "No ZIP file uploaded";

        } catch (Exception e) {
            return "Upload error: " + e.getMessage();
        }
    }
}
