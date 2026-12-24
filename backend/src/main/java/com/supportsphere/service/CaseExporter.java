package com.supportsphere.service;

import com.supportsphere.exception.ExportException;
import com.supportsphere.model.SupportCase;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CaseExporter {
    public void exportCsv(List<SupportCase> cases, Path file) throws ExportException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write("id,title,priority,status");
            writer.newLine();
            for (SupportCase supportCase : cases) {
                writer.write(supportCase.getId() + "," + supportCase.getTitle() + ","
                        + supportCase.getPriority() + "," + supportCase.getStatus());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new ExportException("Could not export cases to " + file, e);
        }
    }
}