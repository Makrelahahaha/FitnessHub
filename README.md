# FitnessHub

**FitnessHub** to aplikacja mobilna wspierająca codzienną aktywność, planowanie treningów i budowanie zdrowych nawyków. W jednym miejscu łączy przegląd planów i ćwiczeń, monitorowanie kalorii oraz nawodnienia, statystyki postępów i elementy grywalizacji.

Poniżej opisano wszystkie funkcje dostępne w aplikacji, pogrupowane według głównych obszarów.

Prototyp aplikacji w Figma: https://www.figma.com/community/file/1695394639922316740

Opis funkcjonalności (dokument do pobrania): [FitnessHub-funtionality_doc.docx](https://github.com/Makrelahahaha/FitnessHub/raw/screen_implementation/docs/FitnessHub-funtionality_doc.docx)

Model danych (dokument do pobrania): [FitnessHub-data_model.docx](https://github.com/Makrelahahaha/FitnessHub/raw/screen_implementation/docs/FitnessHub-data_model.docx)

Opis ViewModeli (dokument do pobrania): [FitnessHub_view_models.docx](https://github.com/Makrelahahaha/FitnessHub/raw/screen_implementation/docs/FitnessHub_view_models.docx)

## Obszary aplikacji

| Obszar | Ekrany |
| --- | --- |
| Codzienny przegląd | Hello! (ekran główny) |
| Trening i planowanie | Training, Training Calendar, Exercise Library, Workout Details, Plans |
| Odżywianie i nawodnienie | Calories, Water Tracker |
| Postępy i motywacja | Progress, Challenges & Achievements |
| Profil i ustawienia | Personal data, Settings |

---

## 1. Ekran główny (Hello!)

Codzienny pulpit z najważniejszymi informacjami i skrótami do kluczowych funkcji.

- **Powitanie i seria aktywności** — ekran wita użytkownika po imieniu i pokazuje liczbę dni z rzędu z aktywnością.
- **Statystyki dnia** — karty z liczbą kroków i kaloriami.
- **Nawodnienie** — karta z postępem dziennego celu, pozostałą ilością wody i przyciskiem `Log Water`.
- **Kalendarz treningów** — skrót do harmonogramu oraz przycisk `View Schedule`.
- **Trening dnia** — sekcja `Today's Focus` z nazwą, czasem i kaloriami treningu oraz przyciskiem `Start Workout`.
- **Ostatnia aktywność** — lista ćwiczeń i wpisów z czasem oraz zdobytymi punktami XP.
- **Wyzwania i osiągnięcia** — karta z podsumowaniem oraz skrótem `View` do pełnego widoku.
- **Skróty w nagłówku** — bezpośredni dostęp do danych osobowych i ustawień.

---

## 2. Trening

Obszar treningowy obejmuje wybór planu, kalendarz, bibliotekę ćwiczeń oraz szczegóły treningu.

### 2.1 Trening (Training)

- **Rekomendowane plany** — propozycje treningów z czasem trwania i liczbą ćwiczeń; `View Details` otwiera szczegóły, a `Start Plan` rozpoczyna plan.
- **Skróty** — karty `Exercise Library` i `Training Calendar` prowadzą do biblioteki ćwiczeń i kalendarza.
- **Własna rutyna** — sekcja `Build Your Routine` umożliwia dodanie gotowej sesji (np. Quick HIIT) do planu.
- **Podgląd ćwiczeń** — lista wybranych ćwiczeń z liczbą serii, powtórzeń i partią ciała.

### 2.2 Kalendarz treningów (Training Calendar)

- **Widok miesięczny** — kalendarz z nawigacją między miesiącami i wyborem konkretnego dnia.
- **Oznaczenia dni** — dni treningowe i dni odpoczynku są oznaczone odrębnymi symbolami.
- **Plan dnia** — godzina, nazwa, czas trwania i sprzęt zaplanowanej sesji.
- **Nadchodzące sesje** — lista kolejnych treningów z datą i godziną.
- **Planowanie treningu** — przycisk `Schedule Workout` pozwala zaplanować kolejną sesję.

### 2.3 Biblioteka ćwiczeń (Exercise Library)

- **Wyszukiwanie** — pole tekstowe do szybkiego znajdowania ćwiczeń.
- **Filtry partii ciała** — wszystkie partie, core, nogi i górna partia ciała.
- **Filtry sprzętu** — masa ciała oraz hantle.
- **Lista ćwiczeń** — nazwa, liczba serii i powtórzeń, kategoria oraz wymagany sprzęt.
- **Szczegóły** — wybór ćwiczenia prowadzi do treningu, w którym jest ono wykorzystywane.

### 2.4 Szczegóły treningu (Workout Details)

- **Podsumowanie** — czas trwania, liczba ćwiczeń, typ treningu i potrzebny sprzęt.
- **Przygotowanie** — wskazówki dotyczące sprzętu i przestrzeni oraz opis rozgrzewki.
- **Plan treningu** — uporządkowana lista ćwiczeń z seriami, powtórzeniami i czasem odpoczynku.
- **Zakończenie** — informacja o schłodzeniu po treningu.
- **Rozpoczęcie** — przycisk `Start Workout` uruchamia sesję treningową.

### 2.5 Plany treningowe (Plans)

- **Przegląd planów** — karty z nazwą, czasem trwania i częstotliwością treningów.
- **Wyszukiwanie** — pole do filtrowania listy planów.
- **Filtry typu** — wszystkie, siła, cardio i joga.
- **Szczegóły planu** — przycisk `View Plan` otwiera wybrany plan.

---

## 3. Odżywianie i nawodnienie

### 3.1 Kalorie (Calories)

- **Dzienny cel** — procent realizacji celu kalorycznego oraz liczba pozostałych kalorii.
- **Makroskładniki** — podział na węglowodany, białko i tłuszcze wraz z wartością kaloryczną.
- **Ostatnie posiłki** — lista posiłków z godziną i liczbą kalorii.

### 3.2 Nawodnienie (Water Tracker)

- **Postęp dnia** — dzienny cel, procent realizacji, wypita woda i pozostała ilość.
- **Szybkie dodawanie** — przyciski `+250 ml`, `+500 ml` i `+750 ml`.
- **Historia wpisów** — dzisiejsze porcje wody z godziną i objętością.
- **Przypomnienia** — włączanie i wyłączanie powiadomień o piciu wody (co 2 godziny, 8:00–20:00).

---

## 4. Postępy i motywacja

### 4.1 Postępy (Progress)

- **Podsumowanie** — seria aktywnych dni, liczba kroków i zdobyte punkty XP.
- **Tygodniowy wykres** — dzienne kroki w zestawieniu z celem 10 000 kroków.
- **Historia treningów** — lista ukończonych sesji z czasem, kaloriami i XP.

### 4.2 Wyzwania i osiągnięcia (Challenges & Achievements)

- **Aktywne wyzwania** — postęp, nagroda XP oraz czas trwania lub codzienny reset.
- **Rodzaje wyzwań** — wyzwania dzienne i wielodniowe, m.in. liczba kroków i seria aktywności.
- **Odznaki** — zdobyte i zablokowane osiągnięcia wraz z warunkami odblokowania.
- **Powrót** — przycisk `Back to Home` prowadzi do ekranu głównego.

---

## 5. Profil i ustawienia

### 5.1 Dane osobowe (Personal data)

- **Profil** — powitanie oraz podsumowanie kroków i kalorii.
- **Edycja danych** — waga, wzrost, dzienny cel kaloryczny i dzienny cel nawodnienia.
- **Reset danych** — przycisk `Clear all statistics` usuwa statystyki.

### 5.2 Ustawienia (Settings)

- **Język** — wybór języka interfejsu.
- **Rozmiar czcionki** — dopasowanie wielkości tekstu.
- **Czas wygaszania ekranu** — ustawienie automatycznego wyłączania ekranu.
- **Przypomnienia treningowe** — włączanie i wyłączanie powiadomień.
- **Jednostki** — waga (kg), wzrost (cm) i woda (ml).

---

## 6. Nawigacja i elementy wspólne

- **Dolna nawigacja** — pięć zakładek: `Hello!`, `Training`, `Calories`, `Plans` i `Progress`.
- **Nagłówek** — skróty do profilu i ustawień na ekranach głównych.
- **Spójny interfejs** — powtarzalne karty, listy, przyciski akcji i wskaźniki postępu.
- **Grywalizacja** — punkty XP i serie aktywnych dni widoczne w kluczowych ekranach.
- **Personalizacja** — język, rozmiar czcionki, jednostki i przypomnienia konfigurowane w ustawieniach.

---

## 7. Podsumowanie

FitnessHub łączy planowanie treningów, monitorowanie nawodnienia i kalorii oraz śledzenie postępów w jednym, spójnym interfejsie. Grywalizacja w postaci punktów XP, serii aktywności i odznak wspiera regularność, a ustawienia pozwalają dopasować aplikację do preferencji użytkownika.
