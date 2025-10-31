package com.example.springintegration.service;

import com.example.springintegration.model.UserRecord;
import com.example.springintegration.repository.UserRecordRepository;
import com.opencsv.CSVReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CsvImportService {
    private final UserRecordRepository repository;

    public void importCsv(Path csvPath) {
        try (CSVReader reader = new CSVReader(new FileReader(csvPath.toFile()))) {
            String[] line;
            List<UserRecord> userRecords = new ArrayList<>();

            // Skip the header
            reader.readNext();

            while ((line = reader.readNext()) != null) {
                String name = line[0].trim();
                String department = line[1].trim();
                Double salary = Double.parseDouble(line[2].trim());

                userRecords.add(new UserRecord(null, name, department, salary));
            }

            repository.saveAll(userRecords);
            System.out.println("✅ Imported " + userRecords.size() + " employees into database");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
