# Airline Management System

A Java Swing desktop project for following a reservation from the customer record to the seat map and payment history. I built the original forms in NetBeans for a semester project and later revisited the workflow, navigation and storage.

[Download the complete project (ZIP)](Airline-Management-System.zip) | [Watch the full walkthrough (MP4)](media/Airline-Management-System.mp4) · [View the reservation screen](media/seats.png)

![Select a passenger, flight and seat](media/seats.png)

## Try a booking

1. Choose a role and create a local profile. Use fictional details and a unique password of at least 12 characters.
2. Open **Customers**. Add a passenger or select a row, then continue to **Flights**.
3. Choose a future flight and a free seat. Confirm the reservation to see it in **Bookings**.
4. Record a simulated payment or cancel a pending booking and check that the seat becomes available again.

![Customer search and editing](media/customers.png)

### What the app checks

- A passenger cannot reserve the same flight twice. A seat cannot belong to two active bookings on that flight.
- Searching and sorting keep edits linked to the selected record. The tests cover updating and deleting a filtered row.
- Records with booking history cannot be deleted. Recording a payment disables repeat payment for that reservation.

![A recorded payment in the local simulator](media/payment.png)

## Run locally

Install a JDK 17 and open the project in NetBeans. On Windows you can also run **Build.bat** from the extracted project folder. Keep the images directory in the working directory. The included NetBeans AbsoluteLayout library carries its license and notice in the JAR.

To compile and run from the project root on Windows, use these commands.

```bat
javac -encoding UTF-8 -cp layout.jar -d classes src\airlinemanagementsystem\*.java
java -Dsun.java2d.uiScale=1 -cp "classes;layout.jar" airlinemanagementsystem.App
```

## Run the checks

The Swing tests use a graphical desktop and temporary profiles. They open windows and exercise the controls.

```bat
javac -encoding UTF-8 -cp "classes;layout.jar" -d classes test\Demo.java test\Walk.java
java -Dsun.java2d.uiScale=1 -cp "classes;layout.jar" airlinemanagementsystem.Demo quick
```

The optional recording mode runs without the quick argument and requires FFmpeg on PATH. It writes a silent recording and screenshots to the working directory.

## How it works

The original NetBeans forms provide the windows. App.java connects the screens and handles navigation. Style.java defines the shared controls and visual layout at runtime. Records.java checks booking rules, while LocalProfile.java handles encrypted local storage.

Each Windows user can create one local profile for each role. The roles have independent records and the same tools. This is an offline simulation with fictional sample data. It does not verify identities, process payments or connect to a live airline. There is no password recovery service. Use sample data only.

