# FluxBank (Java Swing)

A multi-currency banking desktop application. Java version of my earlier FluxBank project.

## Run
Windows: double-click `Start_Bank_App.bat`. The first run also puts a "Start Bank App" button on the Desktop.
These use the ready-built `FluxBank.jar`; after changing code, use `run.bat` or IntelliJ instead.
The first start needs internet to download all currencies. Rates By Exchange Rate API: https://www.exchangerate-api.com

Needs JDK 11 or newer (`javac -version`).

- Windows: double-click `run.bat`
- Linux/macOS: `./run.sh`

## Demo accounts (password: Password123!)
- Manager: manager@bank.com
- Customer: jordan.lee@email.com
- Customer: sam.patel@email.com

Records are saved in the `data` folder: `users.dat`, `currencies.dat`, `conversions.dat`
(object serialization) plus a plain-text `audit.log`. Delete the folder to reset the demo data.

## Layout
- `model`   - User, Currency, Conversion, Date, Role, Branch, Entity
- `data`    - FileStore (serialization)
- `service` - BankService (rules), Passwords
- `ui`      - forms, login, menu, date picker

Report with description, ERD and class diagram: `docs/FluxBank_Report.pdf`
