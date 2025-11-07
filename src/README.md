# Catalog digital

Proiectul realizat reprezinta un catalog digital în care se poate vizualiza, edita/updata și administra o bază de date (relativ simplificată) pentru o facultate, cel puțin partea care are legătură în principal cu interesele unui student. (note, cursuri/materii, profesori).

În aplicație există și un sistem/serviciu de useri, care pot avea 3 roluri; `STUDENT`, `TEACHER`, `ADMIN`; reprezentând cei 3 tipi de utilizatori pentru care este intentionată aplicația.

Există și anunțuri care pot fi create de admini și văzute de toți utilizatorii.

### Servicii
Seviciile oferite de aplicație sunt;

- Prentru **Studenți**:
  - Verificarea notelor primite la materii (și îni ani anteriori)
- Pentru **Profesori**:
  - Verificarea la ce cursuri predai, ce studenți sunt la ei și ce note au
  - Updatarea informației cursului la care predai pentru o anumită grupă
  - Notarea unui student
- Pentru **Admini**:
  - Resetarea parolei oricărui utilizator
  - Crearea de alțti utilizatori
  - Asignierea sau deasignierea ca un profesor să predea prentu o grupă un curs
  - Asignierea sau deasignierea ce cursrui are o grup
  - Permanentizarea unei note (de exemplu pentru când se termină un an universitar)
  - Crearea de anunțuri
## Operații
Operațiile oferite de aplicație sunt aproape 1 al 1 cu serviciile listate anterior. Vom lista numele opțiunii din lista de comenzi din interiorul aplicației, cu ce serviciu de mai sus corespunde dacă există, cu ce metodă din clasa `Service` corespunde, și poate niște detalli adiționale;
- Pentru **Toți Utilizatorii**:
  - `Profile details`, corespunde cu metoda `ViewAccount`; afișează detalli despre utilizatorul logat, precum numele, usename-ul, email-ul, dar și grupa și anul în care ai intrat pentru studenți
  - `Change username`, corespunde cu metoda `changeUsername`; poți să-ți schimbi username-ul
  - `Change password`, corespunde cu metoda `changePassword`; poți să-ți schimbi parola
  - `Exit`, corespunde cu metoda `logout`; ieși din aplicație
- Pentru **Studenți**:
  - `Check grades`, corespunde cu primul subpunct de la Studenți de la servicii, corespunde cu metoda `studentInfo`
- Pentru **Profesori**:
  - `Update course info`, corespunde cu primul subpunct de la Profesori de la servicii, corespunde cu metoda `teacherUpdateCourseInfo`
  - `Grade student`, corespunde cu al doilea subpunct de la Profesori de la servicii, corespunde cu metoda `teacherGradeStudent`; menționeaza și nu te lasă dacă nota studentului este deja permanentizată
  - `List your courses and students`, corespunde cu al treila subpunct de la Profesori de la servicii, corespunde cu metoda `teacherInfo`
- Pentru **Admini**:
  - `Change someone else's password`, corespunde cu primul subpunct de la Admini de la servicii, corespunde cu metoda `adminChangePassword`
  - `Create new user`, corespunde cu al doilea subpunct de la Admini de la servicii, corespunde cu metoda `adminCreateAccount`
  - `(Un)assign course to teacher`, corespunde cu al treila subpunct de la Admini de la servicii, corespunde cu metoda `adminTeacherCourse`
  - `(Un)enroll group to course`, corespunde cu al patrulea subpunct de la Admini de la servicii, corespunde cu metoda `adminGroupCourse`
  - `adminPermanentGrade`, corespunde cu al cincilea subpunct de la Admini de la servicii, corespunde cu metoda `adminGroupCourse`
  - `Add new announcement`, corespunde cu al șaselea subpunct de la Admini de la servicii, corespunde cu metoda `adminCreateAnnouncement`
## Îndeplinirea cerințelor
### Definirea sistemului
Vezi `SystemDefinition.txt`
### Implementare
(Lista nu mai conține și cerințele, fiecare element din lista corespunde cu co cerință din lista cu cerințe, luate în aceeași ordine)
- majoritatea claselor din proiect, exemplu concret `Grade`
- `Vector`i pentru colecționarea cursurilol/grupurilor/studenților/etc pentru afișare și selectare pentru editare, în `Service`. (Folosite și în `Database` pentru stocarea/simularea bazei de date). `Map` pentru a stoca ce studenți au ce note, în `GroupCourse`
- `Student`, `Teacher` și `Admin` sunt moștenite din clasa abstractă `User`, și apare `Vector<User>` prin proiect
- `Service`, `UserService` și `AnnouncementService`
- în `Main` se apelează direct metode din `Service`, și indirect prin `Service` restul operațiilor din el și a celorlaltor servicii
### JDBC
- Servicille care expun operațille pe cel puțin 4 clase se află în pachetul `DAO`.
### Audit
- `Audit`
- Apelări a `audit.log` pe parcursul clasei `Service`

# Informații baza de date
- Oracle Databse 19c
- Scripturile SQL se află în pachetul `SQL`
- `Creation.sql` include comenzile de creare a tabelelor, secvențelor, trigger-urilor (în ordinea corectă)
- `SeedData.sql` include comenzile de inserare a datelor inițiale (în ordinea correctă)