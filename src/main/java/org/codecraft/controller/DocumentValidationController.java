package org.codecraft.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.codecraft.service.TesseractOCRService;
import org.codecraft.model.OcrResult;

import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

@Path("/validate-document")
@Produces(MediaType.APPLICATION_JSON)
public class DocumentValidationController {

    @Inject
    private TesseractOCRService tesseractOCRService;

    @POST
    @Path("/ocr")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public OcrResult recognizeText(@RestForm FileUpload file, @RestForm("debug") Boolean debug) throws IOException {
        if (file == null) {
            throw new BadRequestException("file is required");
        }

        boolean includeDebug = debug != null && debug.booleanValue();

        // FileUpload: get the temporary uploaded file path and open an InputStream
        try (InputStream in = Files.newInputStream(file.uploadedFile())) {
            return tesseractOCRService.recognizeTextWithDebug(in, includeDebug);
        }
    }

}
