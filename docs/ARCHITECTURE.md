# Architecture Technique

## 1) Entites principales

- `User` (classe de base)
  - champs communs: identite, email, mot de passe, role
  - inheritance JPA `JOINED`
- `Member` extends `User`
  - `memberNumber`, `penalties`, profil membre
- `Administrator` extends `User`
  - infos administrateur
- `Category`
  - classification des livres
- `Book`
  - infos bibliographiques + stock (`totalCopies`, `availableCopies`)
  - relation `ManyToOne` vers `Category`
- `Borrow`
  - relation `ManyToOne` vers `Member`
  - relation `ManyToOne` vers `Book`
  - statut (`ACTIVE`, `EXTENDED`, `RETURNED`, `LATE`)

## 2) Couche Service

- `BookService`: CRUD livres + recherche + coherence stock
- `CategoryService`: CRUD categories
- `MemberService`: inscription, update, contraintes unicite
- `BorrowService`: emprunt/retour/prolongation + penalites
- `DashboardService`: statistiques globales

## 3) Securite

- `CustomUserDetailsService`: charge l'utilisateur depuis la DB
- `SecurityConfig`: regles d'autorisation par endpoint
- mots de passe hasheses via `BCryptPasswordEncoder`

## 4) Gestion d'erreurs

`ApiExceptionHandler` centralise la conversion des exceptions metier en reponses HTTP.

## 5) Initialisation

`DataInitializer` cree un administrateur par defaut au demarrage si absent.

