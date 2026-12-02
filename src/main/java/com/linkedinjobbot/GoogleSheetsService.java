package com.linkedinjobbot;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class GoogleSheetsService {
    private static final String APPLICATION_NAME = "LinkedInJobBot";
    private static final JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();
    private static final String SPREADSHEET_ID = "1TY4G608_6zvKdXx2-cP5j_Kd8spnZ77L5Ki9RUAl60Y";
    // Existing sheet columns C-H contain the search filters; LinkedIn login credentials are loaded locally.
    private static final String RANGE = "Sheet1!C2:H";
    private static final String CREDENTIALS_PATH = "src/main/resources/careerpilot-sheets-c4624e233bec.json";

    private static Sheets getSheetsService() throws IOException, GeneralSecurityException {
        GoogleCredentials credentials = GoogleCredentials
                .fromStream(new FileInputStream(CREDENTIALS_PATH))
                .createScoped(Collections.singletonList("https://www.googleapis.com/auth/spreadsheets.readonly"));

        return new Sheets.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JSON_FACTORY,
                new HttpCredentialsAdapter(credentials))
                .setApplicationName(APPLICATION_NAME)
                .build();
    }

    public static List<FilterData> readFiltersFromSheet() throws IOException, GeneralSecurityException {
        Sheets service = getSheetsService();
        ValueRange response = service.spreadsheets().values().get(SPREADSHEET_ID, RANGE).execute();
        List<List<Object>> values = response.getValues();
        List<FilterData> filters = new ArrayList<>();

        if (values != null && !values.isEmpty()) {
            for (List<Object> row : values) {
                if (row.size() < 2) {
                    System.err.println("Skipping row with no keyword or location: " + row);
                    continue;
                }

                FilterData data = new FilterData();
                data.setKeyword(row.get(0).toString());
                data.setLocation(row.get(1).toString());
                data.setExperienceLevel(row.size() > 2 ? row.get(2).toString() : "");
                data.setJobType(row.size() > 3 ? row.get(3).toString() : "");
                data.setCompanyName(row.size() > 4 ? row.get(4).toString() : "");
                data.setRemoteType(row.size() > 5 ? row.get(5).toString() : "");
                filters.add(data);
            }
        } else {
            System.out.println("No data found in the Google Sheet for the specified range.");
        }
        return filters;
    }

    public static void writeJobDescriptionsToSheet(List<JobDescription> jobDescriptions, String sheetId, String range)
            throws IOException, GeneralSecurityException {
        Sheets service = getSheetsService();
        List<List<Object>> values = new ArrayList<>();
        values.add(Arrays.asList("Title", "Company", "Location", "Description"));

        for (JobDescription job : jobDescriptions) {
            values.add(Arrays.asList(
                    job.getTitle(),
                    job.getCompany(),
                    job.getLocation(),
                    job.getDescription()
            ));
        }

        ValueRange body = new ValueRange().setValues(values);
        service.spreadsheets().values()
                .update(sheetId, range, body)
                .setValueInputOption("RAW")
                .execute();

        System.out.println("✔ Job descriptions written to Google Sheet: " + sheetId + " in range " + range);
    }
}
