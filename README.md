# Officina - gestione dei veicoli

---

## Cosa si può fare

- **Vedere tutti i veicoli in officina** nella pagina principale, con il proprietario, il problema e lo stato del lavoro
- **Filtrare i veicoli per stato** (per esempio vedere solo quelli pronti)
- **Registrare un nuovo ingresso**: se la macchina o il proprietario non sono ancora nel database vengono creati in automatico
- **Modificare** i dati di un ingresso, del veicolo e del proprietario
- **Vedere il dettaglio di un veicolo** con tutto il suo storico (tutte le volte che è entrato in officina e le date in cui è cambiato lo stato della macchina)
- **Cercare i veicoli presenti in un giorno preciso**
- **Scaricare un file Excel** con i veicoli presenti oggi

---

## Gli stati di lavorazione

Ogni ingresso in officina passa da questi stati:

| Stato | Significato |
|---|---|
| ARRIVATO | la macchina è appena arrivata in officina |
| ACCETTATO | l'officina ha accettato il lavoro |
| IN_LAVORAZIONE | i meccanici ci stanno lavorando |
| PRONTO | il lavoro è finito, la macchina aspetta il proprietario |
| RITIRATO | il proprietario è venuto a prendere la macchina |

Quando cambio lo stato, il programma salva da solo la data di quel passaggio
(per esempio quando metto PRONTO salva la data di fine lavorazione).

---

## Tecnologie usate

- **Java 21**
- **Quarkus**
- **Hibernate ORM con Panache**: per leggere e scrivere nel database usando le classi Java
- **PostgreSQL**: il database
- **Qute**: per creare le pagine HTML
- **Lombok**: per non dover scrivere a mano getter e setter
- **Apache POI**: per creare il file Excel

---

## Come è organizzato il progetto


Il funzionamento è sempre questo:
**la pagina (resource)** riceve la richiesta → chiama **il service**, che fa i controlli →
il service usa **il repository** per leggere o salvare nel database.

---

## Come avviare il progetto

### 1. Cosa serve

- Java 21 (o più recente)
- PostgreSQL installato e avviato

### 2. Creare il database

In PostgreSQL creo un database chiamato `officina_valutazione`
e ci eseguo dentro lo script `database/database.sql`, che crea le tabelle.

### 3. Impostare la password del database

Copio il file `.env.example` e lo rinomino in `.env`, poi scrivo la mia password:

```
DB_USERNAME=postgres
DB_PASSWORD=la_mia_password
DB_URL=jdbc:postgresql://localhost:5432/officina_valutazione
```

Il file `.env` non viene caricato su git, così la password resta solo sul mio computer.

### 4. Avviare l'applicazione

Dalla cartella del progetto lancio:

```
./mvnw quarkus:dev
```

(su Windows: `mvnw.cmd quarkus:dev`)

### 5. Aprire il sito

Vado su **http://localhost:8080** nel browser.

---

## Le pagine del sito

| Indirizzo | Cosa fa |
|---|---|
| `/` | pagina principale con tutti i veicoli e il filtro per stato |
| `/?stato=PRONTO` | la pagina principale filtrata per uno stato |
| `/ingressi/nuovo` | form per registrare un nuovo ingresso |
| `/ingressi/{id}/modifica` | form per modificare un ingresso |
| `/veicoli/{targa}` | dettaglio di un veicolo con il suo storico |
| `/presenti` | veicoli presenti oggi (si può scegliere un altro giorno) |
| `/presenti/excel` | scarica il file Excel dei veicoli presenti oggi |

---

## Alcune regole

- Una macchina non può avere due ingressi aperti insieme: per farla rientrare
  il vecchio ingresso deve essere prima messo a RITIRATO
- Se registro un ingresso per una macchina già conosciuta, non viene creata
  una macchina nuova: basta scrivere la targa e il codice fiscale del proprietario
- Il chilometraggio non può diminuire
- Targa, numero di telaio e codice fiscale non possono essere ripetuti
- Un veicolo è "presente" in un giorno se è entrato prima della fine di quel giorno
  e non era ancora stato ritirato all'inizio di quel giorno