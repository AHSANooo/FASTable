package com.example.fastable.data.remote

object GoogleSheetsConfig {
    // Google Sheets URL
    const val SHEET_URL = "https://docs.google.com/spreadsheets/d/1ZQJqdArlwCS965uw4sbJrB6j8rEPfZerMT7X8qkXSzY/edit?gid=1882612924#gid=1882612924"

    // Extract spreadsheet ID from URL
    val SPREADSHEET_ID: String
        get() = SHEET_URL.split("/d/")[1].split("/")[0]

    // Service account used to read the sheet. The key itself is not stored in this repo.
    const val CLIENT_EMAIL = "timetable-bot-876@time-table-project-450013.iam.gserviceaccount.com"

    // Sheet names
    val TIMETABLE_SHEETS = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
}

