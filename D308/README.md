# Vacation Tracking Application

## Purpose
My Vacation Tracking Application is an Android app that allows users to:
- Create, view, edit, and delete vacations.
- Add excursions to each vacation with specific dates and details.
- Set alerts for excursions so you never miss a trip.

This app is built using:
- Java
- Android Room for local data storage
- LiveData/ViewModel architecture for data management
- Signed APK ready for deployment on devices with Android 8.0 (API level 26) and up.


## Operating the Application
### Getting Started
1. **Launch the app** — You will be greeted by a home page with a button to view the Vacation List or a button to Add a Vacation.
2. **Vacation List** — Click this button and you will be taken to a list of all vacations. From here you can select a vacation to view the details and excursions attached or add a new vacation.
2. **Add a vacation** — Tap the Add Vacation button to be directed to the Vacation Details page. Fill in the vacation's name, hotel, start date, and end date, then hit Save and you will be directed to the Vacation List.
3. **Edit or delete a vacation** — From the Vacation List page, Tap on any vacation in the list to view its details. Edit the information directly in the vacation the select Save Vacation from the menu. Delete vacation option also present in the menu, however you will be unable to delete if excursions are assigned to the vacation. You will see a **Toast** confirming its removal.
4. **Add excursions** — From the vacation list, select a vacation to view  Within a vacation’s detail screen, add excursions with their own name, notes and dates. Save excursion from the menu in top right.
5. **Delete excursions** — From the vacation list, select a vacation to view. Within the vacation detail screen, select the excursion to view the excursion details. Open the menu and select the Delete Excursion. You will see a **Toast** confirming its removal.
6. **Set excursion and vacation alerts** — From the vacation lise, select a vacation to view the details. From the menu bar, select set start or end alert. This will send an alert to the phone with the vacation is starting or ending.  From the vacation details screen, open an excursion to view the details.  From the menu button and select set alert to be notified at the time of an excursion. 
7. **Share Excursions or Vacations**  — From the vacation lise, select a vacation to view the details. From the menu bar, select share vacation. This will pre-fill text to be shared which includes details of the vacation.  From the vacation details screen, open an excursion to view the details.  From the menu button and select notify to share the details of an excursion with someone, details of the excursion pre-fill.
8. **Navigate back to the list** — After saving or deleting, the app will navigate back to the vacation list screen.


## Android Version
This application’s signed APK is built for **Android 8.0 (API level 26)** and higher.


## GitHub Repository
[**Click here to view the source code on GitHub**](https://gitlab.com/wgu-gitlab-environment/student-repos/Kaylin_Lorona_10/d308-mobile-application-development-android/-/tree/working_branch2?ref_type=heads)