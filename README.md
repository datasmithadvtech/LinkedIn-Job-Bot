# LinkedIn Job Bot 🤖

A Java and Selenium application that reads job search filters from Google Sheets, signs in to LinkedIn, and exports job descriptions to CSV.

## Prerequisites

- Java 21
- Maven
- A Google Service Account with read access to the configured Google Sheet
- The Google Service Account JSON file at src/main/resources/careerpilot-sheets-c4624e233bec.json (this file is git-ignored)
- Chrome installed

## Configure LinkedIn credentials

1. From the repository root, copy the example file:

~~~bash
cp config/linkedin.properties.example config/linkedin.properties
~~~

2. Edit config/linkedin.properties and set your LinkedIn email and password:

~~~properties
linkedin.email=your-email@example.com
linkedin.password=your-password
~~~

The application loads these settings at startup. The local config/linkedin.properties file is listed in .gitignore and must never be committed or shared. Do not put LinkedIn credentials in the Google Sheet. The example file contains placeholders only.

## Build and run

From the repository root:

~~~bash
mvn clean install
mvn exec:java -Dexec.mainClass="com.linkedinjobbot.App"
~~~

The application uses the search filters from Google Sheets and saves extracted job descriptions to job_descriptions.csv.

## Security

Keep both the Google Service Account JSON and config/linkedin.properties private. The repository ignores these local credential files; verify they are ignored before committing changes.
