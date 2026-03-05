# Documentation API REST

Base URL par defaut: `http://localhost:8080`

Authentification: HTTP Basic (`Authorization: Basic ...`)

## 1) Auth

### POST `/api/auth/register-member`
Acces: public  
Description: inscription d'un membre.

Exemple body:
```json
{
  "firstName": "Lina",
  "lastName": "Test",
  "email": "member1@biblio.local",
  "password": "member123",
  "memberNumber": "M-0001",
  "phoneNumber": "+21600000000",
  "address": "Tunis",
  "birthdate": "2000-01-01"
}
```

### GET `/api/auth/me`
Acces: `ADMIN`, `MEMBER`  
Description: retourne le profil de l'utilisateur connecte.

## 2) Categories (ADMIN)

### POST `/api/categories`
Creer une categorie.

### GET `/api/categories`
Lister les categories.

### GET `/api/categories/{id}`
Detail d'une categorie.

### PUT `/api/categories/{id}`
Modifier une categorie.

### DELETE `/api/categories/{id}`
Supprimer une categorie.

## 3) Livres

### GET `/api/books`
Acces: `ADMIN`, `MEMBER`  
Lister les livres.

### GET `/api/books/{id}`
Acces: `ADMIN`, `MEMBER`  
Detail d'un livre.

### GET `/api/books/search?title=&author=&category=`
Acces: `ADMIN`, `MEMBER`  
Recherche multicritere.

### POST `/api/books`
Acces: `ADMIN`  
Creer un livre.

Exemple body:
```json
{
  "isbn": "9780000000001",
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "publisher": "Prentice Hall",
  "publicationDate": "2008-08-01",
  "description": "Software craftsmanship",
  "totalCopies": 3,
  "categoryId": 1
}
```

### PUT `/api/books/{id}`
Acces: `ADMIN`  
Modifier un livre.

### DELETE `/api/books/{id}`
Acces: `ADMIN`  
Supprimer un livre.

## 4) Membres (ADMIN)

### GET `/api/members`
Lister les membres.

### GET `/api/members/{id}`
Detail membre.

### PUT `/api/members/{id}`
Mettre a jour un membre.

### DELETE `/api/members/{id}`
Supprimer un membre.

## 5) Emprunts

### Flux membre

#### POST `/api/borrows/me/book/{bookId}`
Acces: `MEMBER`  
Emprunter un livre.

#### GET `/api/borrows/me`
Acces: `MEMBER`  
Lister ses emprunts.

#### PUT `/api/borrows/me/{borrowId}/extend`
Acces: `MEMBER`  
Prolonger son emprunt.

#### PUT `/api/borrows/me/{borrowId}/return`
Acces: `MEMBER`  
Retourner son livre.

### Flux admin

#### GET `/api/borrows`
Acces: `ADMIN`  
Lister tous les emprunts.

#### POST `/api/borrows/member/{memberId}/book/{bookId}`
Acces: `ADMIN`  
Creer un emprunt pour un membre.

#### GET `/api/borrows/member/{memberId}`
Acces: `ADMIN`  
Lister les emprunts d'un membre.

#### PUT `/api/borrows/{borrowId}/extend`
Acces: `ADMIN`  
Prolonger un emprunt.

#### PUT `/api/borrows/{borrowId}/return`
Acces: `ADMIN`  
Retourner un emprunt.

## 6) Dashboard (ADMIN)

### GET `/api/dashboard/stats`
Retourne:
- nombre d'emprunts actifs
- nombre d'emprunts en retard
- top livres les plus empruntes
- top membres avec penalites

## 7) Codes HTTP courants

- `200 OK`: succes
- `201 Created`: creation reussie
- `204 No Content`: suppression reussie
- `400 Bad Request`: regle metier/validation
- `401 Unauthorized`: auth absente/invalide
- `403 Forbidden`: role insuffisant
- `404 Not Found`: ressource inexistante
- `500 Internal Server Error`: erreur serveur

## 8) Format d'erreur

Exemple:
```json
{
  "timestamp": "2026-03-05T08:00:00",
  "status": 400,
  "error": "Book is not available"
}
```

