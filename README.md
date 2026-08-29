# Real-Time Blood Donor Availability Prediction Using Donor Behavior Analytics

Java (Spring Boot) + HTML/CSS website + MySQL (MySQL Workbench) database.

Website la irukkura pages:
- `/` Home page (project explanation + prediction weights)
- `/register` Donor registration (name, email, password, phone, blood group, city, age, donation history)
- `/login` Login
- `/dashboard` Login panna donor oda details + real-time availability score
- `/search` Blood group vachi search -> matching donors list, availability prediction order la sort aagum

---

## PART 1 - Local la epdi run panradhu (VS Code)

### Step 0 - Install pannunga (oru thadava mattum)
1. **Java JDK 17** - https://adoptium.net (Temurin 17 LTS) download + install.
2. **Maven** - https://maven.apache.org/download.cgi (bin zip) -> extract -> `bin` folder ah Windows PATH la add pannunga.
   (Illa na Step 3 la kuduthurukkura VS Code Spring Boot extension method use pannunga - maven venaam.)
3. **MySQL Server + MySQL Workbench** - unga kitta already iruku nu sonninga, so nalladhu.
4. **VS Code** + intha 2 extensions:
   - `Extension Pack for Java` (Microsoft)
   - `Spring Boot Extension Pack` (VMware)

Check panna terminal la:
```
java -version
mvn -version
```

### Step 1 - Database create pannunga (MySQL Workbench)
1. Workbench open pannunga -> unga local connection (root) click pannunga.
2. Puthu query tab la `database.sql` file la irukkura content ah paste pannunga.
3. Lightning bolt (Execute) click pannunga.
4. Left side `blooddb` -> `donors` table varum. Demo la 5 donors already irukum.

> Table ah neenga create panna vidalaina kooda ok - app start aagumbodhu Hibernate automatic aa table create pannidum. Aana demo data venum na `database.sql` run pannunga.

### Step 2 - Password ah maathunga (ROMBA IMPORTANT)
`src/main/resources/application.properties` file open pannunga:
```
spring.datasource.username=root
spring.datasource.password=CHANGE_ME_YOUR_MYSQL_PASSWORD
```
`CHANGE_ME_YOUR_MYSQL_PASSWORD` idhula unga MySQL root password ah type pannunga. Save (Ctrl+S).

### Step 3 - Run pannunga
VS Code la intha folder ah open pannunga (File > Open Folder > `blood-donor-app`).

**Method A (terminal):**
```
mvn spring-boot:run
```

**Method B (maven illama):**
`src/main/java/com/blooddonor/BloodDonorApplication.java` open pannunga ->
`main` method mela `Run` button click pannunga.

Terminal la `Started BloodDonorApplication` nu vandha success.

### Step 4 - Website ah paarunga
Browser la open pannunga:
```
http://localhost:8080
```
- Register pannunga -> Login pannunga -> Dashboard la score paarunga.
- Search page la blood group select panni search pannunga.
- Demo login: email `arun@test.com`, password `1234`.

### Common errors
| Error | Fix |
|---|---|
| `Access denied for user 'root'` | application.properties la password thappu |
| `Communications link failure` | MySQL service start aagala (Windows Services > MySQL80 > Start) |
| `Port 8080 was already in use` | `server.port=8081` nu maathunga |
| `Unable to find a @SpringBootConfiguration` | folder ah wrong level la open panneenga; `pom.xml` irukkura folder ah open pannunga |

---

## PART 2 - Free domain / online link (ellarum use panna)

Local la `localhost:8080` unga computer la mattum work aagum. Ellarum use panna
online la host panna vendum. Free option (card venaam):

### A. Database ah cloud la vainga - **Aiven for MySQL (free plan)**
1. https://aiven.io -> Sign up (free) -> Create service -> **MySQL** -> Free plan -> Create.
2. Service page la **Service URI / Host, Port, User, Password, Database name** iruku - copy pannunga.
3. Workbench la athe details vachi puthu connection create panni `database.sql` run pannunga
   (idhaan unga online database).

*(Alternative fully-free: https://www.freesqldatabase.com - 5MB, testing ku podhum.)*

### B. Website ah host pannunga - **Render.com (free web service)**
1. Project ah GitHub la podunga:
   - github.com la new repository create pannunga (public), name: `blood-donor-app`.
   - VS Code terminal la:
     ```
     git init
     git add .
     git commit -m "blood donor project"
     git branch -M main
     git remote add origin https://github.com/UNGA-USERNAME/blood-donor-app.git
     git push -u origin main
     ```
2. https://render.com -> Sign up with GitHub -> **New + > Web Service** -> unga repo select pannunga.
3. Runtime: **Docker** (Dockerfile already project la iruku). Instance type: **Free**. Create.
4. **Environment > Add Environment Variable** - intha 3 add pannunga (Aiven details vachi):
   ```
   SPRING_DATASOURCE_URL      = jdbc:mysql://HOST:PORT/DBNAME?useSSL=true&serverTimezone=UTC
   SPRING_DATASOURCE_USERNAME = avnadmin
   SPRING_DATASOURCE_PASSWORD = unga-aiven-password
   ```
   (Intha env variables application.properties value ah automatic aa override pannum - code la ondrum maatha thevai illa.)
5. Deploy mudinja odane Render oru free link kudukum:
   ```
   https://blood-donor-app.onrender.com
   ```
   Intha link ah WhatsApp la ellarukum share pannunga - anga irunthu register + search panna mudiyum. Free plan la
   site 15 min idle irundha thoongum, first click konjam slow (30 sec) - appuram normal.

### C. Nice-looking free domain (optional)
- https://www.freedns.afraid.org illa https://dot.tk style free subdomain edunga.
- Render > Settings > **Custom Domain** > add pannunga -> Render kudukkura CNAME value ah
  domain provider DNS la paste pannunga. 10-30 min la live.

---

## Project files
```
blood-donor-app/
├── pom.xml                      Maven dependencies
├── Dockerfile                   Render free hosting ku
├── database.sql                 MySQL Workbench la run panna
└── src/main/
    ├── java/com/blooddonor/
    │   ├── BloodDonorApplication.java   main() - inga irunthu run
    │   ├── model/Donor.java             donors table
    │   ├── repository/DonorRepository.java  DB queries
    │   ├── service/PredictionService.java   BEHAVIOUR ANALYTICS LOGIC
    │   └── controller/DonorController.java  pages + form handling
    └── resources/
        ├── application.properties   DB settings (password inga)
        ├── templates/               index, register, login, dashboard, search (HTML)
        └── static/css/style.css     design
```

## Prediction logic (viva la ketpanga - idhu answer)
Score = 0 to 100:
- **45%** Days since last donation (90 days gap thaan medically eligible)
- **30%** Response rate (munnadi requests ku epdi respond pannaru)
- **15%** Total donations (loyalty)
- **10%** Donor's own available toggle

Label: `Highly Available` (75+), `Likely Available` (50+), `May Be Available` (30+),
`Unlikely` (<30), `Not Eligible Yet` (90 days aagala).
Search results score order la sort aagum - adhaan "real-time prediction".
