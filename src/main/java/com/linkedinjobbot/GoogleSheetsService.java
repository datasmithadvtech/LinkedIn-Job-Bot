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
    private static final String SPREADSHEET_ID = "1TY4G608_6zvKdXx2-cP5j_Kd8spnZ77L5Ki9RUAl60Y"; // Your Spreadsheet ID
    private static final String RANGE = "Sheet1!A2:H"; // Range in your sheet
    // This path is relative to your project's root for Maven's src/main/resources
    private static final String CREDENTIALS_PATH = "src/main/resources/careerpilot-sheets-c4624e233bec.json"; // Your Service Account Key file name

    /**
     * Builds and returns a Google Sheets service client.
     * This method is specifically configured for Service Account authentication.
     * @return Google Sheets service client.
     * @throws IOException If the credentials file cannot be found or read.
     * @throws GeneralSecurityException If there's an issue with HTTP transport.
     */
    private static Sheets getSheetsService() throws IOException, GeneralSecurityException {
        // Load credentials from the service account key file
        GoogleCredentials credentials = GoogleCredentials
                .fromStream(new FileInputStream(CREDENTIALS_PATH))
                .createScoped(Collections.singletonList("https://www.googleapis.com/auth/spreadsheets.readonly"));

        // Build the Sheets service
        return new Sheets.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JSON_FACTORY,
                new HttpCredentialsAdapter(credentials))
                .setApplicationName(APPLICATION_NAME)
                .build();
    }

    /**
     * Reads filter data from the Google Sheet.
     * @return A list of FilterData objects.
     * @throws IOException If there's an issue reading from the sheet.
     * @throws GeneralSecurityException If there's an issue with authentication.
     */
    public static List<FilterData> readFiltersFromSheet() throws IOException, GeneralSecurityException {
        Sheets service = getSheetsService(); // Use the service account enabled getSheetsService method

        ValueRange response = service.spreadsheets().values().get(SPREADSHEET_ID, RANGE).execute();
        List<List<Object>> values = response.getValues();
        List<FilterData> filters = new ArrayList<>();

        if (values != null && !values.isEmpty()) {
            for (List<Object> row : values) {
                // Ensure row has at least 2 elements for email and password
                if (row.size() < 2) {
                    System.err.println("Skipping row due to insufficient data: " + row);
                    continue;
                }

                FilterData data = new FilterData();
                data.setEmail(row.get(0).toString());
                data.setPassword(row.get(1).toString());
                data.setKeyword(row.size() > 2 ? row.get(2).toString() : "");
                data.setLocation(row.size() > 3 ? row.get(3).toString() : "");
                data.setExperienceLevel(row.size() > 4 ? row.get(4).toString() : "");
                data.setJobType(row.size() > 5 ? row.get(5).toString() : "");
                data.setCompanyName(row.size() > 6 ? row.get(6).toString() : "");
                data.setRemoteType(row.size() > 7 ? row.get(7).toString() : "");
                filters.add(data);
            }
        } else {
            System.out.println("No data found in the Google Sheet for the specified range.");
        }
        return filters;
    }
    /**
     * Writes job descriptions to a Google Sheet.
     * @param jobDescriptions The list of JobDescription objects to write.
     * @param sheetId The ID of the Google Sheet.
     * @param range The A1 notation of the range to write to (e.g., "JobDescriptions!A1").
     * @throws IOException If there's an issue writing to the sheet.
     * @throws GeneralSecurityException If there's an issue with authentication.
     */
    public static void writeJobDescriptionsToSheet(List<JobDescription> jobDescriptions, String sheetId, String range)
            throws IOException, GeneralSecurityException {
        Sheets service = getSheetsService(); // Get the authenticated Sheets service

        List<List<Object>> values = new ArrayList<>();
        // Add header row
        values.add(Arrays.asList("Title", "Company", "Location", "Description"));

        // Add job description data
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
                .setValueInputOption("RAW") // RAW means data is written as-is
                .execute();

        System.out.println("✔ Job descriptions written to Google Sheet: " + sheetId + " in range " + range);
    }
}
