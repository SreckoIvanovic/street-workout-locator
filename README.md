# Street Workout Locator

Street Workout Locator je Android aplikacija namenjena iskanju in prikazu street workout parkov na zemljevidu.
Uporabnik lahko pregleda bližnje parke, doda nove lokacije in prejema opomnike za trening.

Projekt je nastal pri predmetu na UM FERI med oktobrom 2025 in februarjem 2026. Na GitHub je bil naložen pozneje,
datoteko po datoteko, zato so datumi commitov okvirni.

## Namen aplikacije
- prikaz street workout parkov na zemljevidu
- dodajanje novih parkov (ime, opis, GPS koordinate, oprema)
- urejanje in brisanje podatkov
- shranjevanje podatkov v JSON
- potisna sporočila (push notifications) za opomnik treninga ali nove bližnje parke

## Struktura aplikacije
- MainActivity - glavni meni
- MapActivity - prikaz parkov na zemljevidu
- ParksListActivity - seznam parkov (RecyclerView)
- AddEditParkActivity - dodajanje / urejanje parkov
- SettingsActivity - nastavitve aplikacije
- ParkRepository - shranjevanje/bralanje parkov v SharedPreferences (JSON/Gson)
- StreetWorkoutApp - Application razred, inicializacija SharedPreferences in repozitorija

## Podatkovni model
WorkoutPark vsebuje:
- ime
- opis
- GPS koordinate
- opremo
- oceno

## Tehnologije
- Kotlin
- ViewBinding
- RecyclerView
- osmdroid map view
- SharedPreferences + JSON (Gson)
- Local Notifications (NotificationManager)

## Screenshots

### Glavni zaslon
![Main screen](screenshots/01_main.png)

### Seznam parkov
![Parks list](screenshots/02_list.png)

### Dodajanje parka
![Add park](screenshots/03_add.png)

### Urejanje parka
![Edit park](screenshots/04_edit.png)

### Zemljevid
![Map](screenshots/05_map.png)

### Nastavitve
![Settings](screenshots/06_settings.png)

### Brisanje parka
![Delete dialog](screenshots/07_delete.png)

## Avtor
**Srećko Ivanović**  
UM FERI - Računalništvo in informacijske tehnologije
