 GameHub

A Java Swing gaming zone management system built as an OOP Lab project. It manages seven gaming stations, supports open and timed bookings, live station transfers, snack orders, VIP discounts, checkout billing, and local file storage.

 Features

 Booking & Stations
- Manage 7 stations: Gaming PC (3), PlayStation (2), and Xbox (2)
- Start open-ended or timed sessions (30 min, 1 hour, 2 hours)
- Extend timed sessions by 30 minutes
- Prevent duplicate bookings on occupied stations
- Move a customer to another free station of the same type without losing their time or orders

 Billing & Add-ons
- Add snacks and drinks: Chips (PKR 80), Sandwich (PKR 250), Cola (PKR 100), Water (PKR 60)
- Add a second controller for console sessions (PKR 50)
- Apply a 15% VIP discount on the full bill
- Automatic checkout billing rounded up to the nearest minute (1-minute minimum)

 Dashboard & History
- Live Swing dashboard showing station availability, elapsed time, and amount due
- Track daily revenue and view completed session history
- Built-in Class Demo mode and an alternative console menu

 Station Rates

| Station | Units | Rate (PKR/hour) |
| :--- | :--- | :--- |
| Gaming PC | 3 | 200 |
| PlayStation | 2 | 300 |
| Xbox | 2 | 250 |

The Class Demo mode uses separate sample records so it does not affect your real sales history.

 Project Structure

| Path | Contents |
| :--- | :--- |
| `src/gamehub/Main.java` | Application entry point |
| `src/gamehub/Dashboard.java`, `Theme.java`, `ConsoleMenu.java` | Swing GUI and console menu |
| `src/gamehub/GameHub.java`, `BookingException.java` | Booking logic and custom exception |
| `src/gamehub/SessionFile.java` | Local file persistence (`data/gamehub.txt`) |
| `src/gamehub/GamingStation.java`, `GamingPC.java`, `PlayStation.java`, `Xbox.java` | Station classes and pricing |
| `src/gamehub/Customer.java`, `Session.java`, `Bill.java`, `Payable.java`, `Snack.java` | Domain and billing classes |
| `test/gamehub/GameHubTest.java` | 31 automated tests |

 Java Concepts Used
- Object-oriented programming: abstraction, inheritance, interfaces, polymorphism, method overloading
- Custom exception (`BookingException`)
- Java Swing GUI and console interface
- Local text file storage with `SessionFile`
- Java Collections (`ArrayList`)
- Date/time handling with `java.time`

 How to Run

Requires Java (JDK 8 or newer).

From the project root:
```bash
mkdir -p bin
javac -encoding UTF-8 -d bin src/gamehub/*.java test/gamehub/GameHubTest.java
java -cp bin gamehub.Main

Or run the packaged JAR:
java -jar GameHub.jar

Or open the project in an IDE such as VS Code or Eclipse and run src/gamehub/Main.java.

Compiled classes are placed in bin/. Runtime session data is saved in data/gamehub.txt.
