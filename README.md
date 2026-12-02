# LinkedIn Job Bot 🤖

A Java and Selenium application that signs in to LinkedIn, searches using one or more locally configured filters, and saves extracted job descriptions to CSV.

## Prerequisites

- Java 21
- Maven
- Google Chrome Canary installed (the default executable path below is for macOS)

## Use Chrome Canary

The Selenium driver launches Chrome Canary by default at:

~~~text
/Applications/Google Chrome Canary.app/Contents/MacOS/Google Chrome Canary
~~~

If Canary is installed elsewhere, set the Java system property `linkedin.chrome.binary` to its executable path. In IntelliJ IDEA, open **Run | Edit Configurations**, select the application configuration, add this under **VM options**, and replace the path if needed:

~~~text
-Dlinkedin.chrome.binary="/Applications/Google Chrome Canary.app/Contents/MacOS/Google Chrome Canary"
~~~

Selenium Manager continues to resolve a compatible ChromeDriver for the selected Canary version.

## Configure credentials and filters

From the repository root, copy the example configuration:

~~~bash
cp config/linkedin.properties.example config/linkedin.properties
~~~

Edit config/linkedin.properties. Set your LinkedIn email and password, then add one numbered filter block for each search. Keyword and location are required; experienceLevel, jobType, companyName, and remoteType are optional.

~~~properties
linkedin.email=your-email@example.com
linkedin.password=your-password

filter.1.keyword=Java Developer
filter.1.location=Ontario, Canada
filter.1.experienceLevel=
filter.1.jobType=
filter.1.companyName=
filter.1.remoteType=

filter.2.keyword=Software Architect
filter.2.location=Ontario, Canada
filter.2.experienceLevel=
filter.2.jobType=
filter.2.companyName=
filter.2.remoteType=
~~~

Add more searches as filter.3, filter.4, and so on. The app loads every numbered filter from the config file in numeric order; it no longer reads the search filters from Google Sheets.

The local config/linkedin.properties file is listed in .gitignore. Keep it private and never commit or share it. The example file contains placeholders only.

## Build and run

From the repository root:

~~~bash
mvn clean install
mvn exec:java -Dexec.mainClass="com.linkedinjobbot.App"
~~~

The application saves extracted job descriptions to job_descriptions.csv.
