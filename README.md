# Gestion de Bibliotheque - Backend Spring Boot

Application web backend pour gerer les livres, membres et emprunts d'une bibliotheque.

## 1) Objectif

Ce projet met en oeuvre:
- Operations CRUD
- Relations JPA entre entites
- Regles metier (disponibilite, retour, prolongation, penalites)
- Securite par roles (`ADMIN`, `MEMBER`)
- API REST consommee par un frontend (ex: Angular)

## 2) Stack technique

- Java 17
- Spring Boot (Web MVC, Data JPA, Security, Validation)
- PostgreSQL (config active)
- Lombok
- Maven

## 3) Architecture

Le backend suit une architecture en couches:

- `models`: entites JPA (`User`, `Member`, `Administrator`, `Book`, `Category`, `Borrow`)
- `repositories`: acces base de donnees (Spring Data JPA)
- `services`: logique metier
- `controllers`: endpoints REST
- `dto`: objets de requete/reponse API
- `security`: auth + autorisations
- `exceptions`: gestion centralisee des erreurs HTTP
- `config`: initialisation des donnees (admin par defaut)

## 4) Regles metier implementees

- Un emprunt n'est possible que si `availableCopies > 0`.
- Lors d'un emprunt:
  - statut initial: `ACTIVE`
  - date de retour prevue: `+14 jours`
  - `availableCopies` du livre est decremente.
- Prolongation:
  - ajoute `+7 jours`
  - passe le statut a `EXTENDED`.
- Retour:
  - si en retard: statut `LATE` + penalite (1.0 par jour de retard)
  - sinon: statut `RETURNED`
  - `availableCopies` du livre est incremente.

## 5) Securite et roles

Authentification via HTTP Basic.

- `MEMBER`:
  - consulter le catalogue
  - emprunter / prolonger / retourner ses propres emprunts
  - consulter son profil (`/api/auth/me`)
- `ADMIN`:
  - CRUD complet livres, categories, membres
  - gestion complete des emprunts
  - acces dashboard (`/api/dashboard/stats`)

Compte admin cree automatiquement au demarrage si absent:
- email: `admin@biblio.local`
- password: `admin123`

## 6) Lancer le projet

1. Configurer PostgreSQL et creer la base:
   - `Bibliotheque_db`
2. Verifier `src/main/resources/application.properties`
3. Lancer:

```bash
./mvnw spring-boot:run
```

Sous Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

## 7) Tester l'API (Postman)

Collection disponible:
- `postman/Bibliotheque.postman_collection.json`

Ordre conseille:
1. `Register Member`
2. `Create Category`
3. `Create Book`
4. `Borrow Book`
5. `Extend` / `Return`
6. `Dashboard Stats`

## 8) Endpoints principaux

Voir la documentation detaillee:
- `docs/API.md`

## 9) Tests

Compilation sans tests:

```bash
./mvnw -DskipTests compile
```

Le test d'integration `contextLoads` depend de la connexion DB configuree dans `application.properties`.

