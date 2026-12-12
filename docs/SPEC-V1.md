# Spécification V1 – Order Management System

## 1. Objectif
API REST permettant de gérer des produits stockés dans des emplacements et de suivre des commandes jusqu'à leur livraison, avec un contrôle des droits d'accès.

Hors périmètre V1 : paiement, facturation, front-end, multi-devise, transporteurs.

## 2. Droits et accès
- Authentification par login / mot de passe, jeton JWT (durée limitée).
- Rôles :

| Rôle | Utilisateurs | Emplacements | Produits & stock | Commandes |
|---|---|---|---|---|
| ADMIN | CRUD | CRUD | CRUD | Tout |
| MANAGER | Lecture | CRUD | CRUD | Tout |
| OPERATOR | – | Lecture | Lecture + mouvements de stock | Créer, expédier, livrer |
| VIEWER | – | Lecture | Lecture | Lecture |

- Un utilisateur peut être restreint à une liste d'emplacements (sinon : tous).
- Toute action d'écriture est tracée (qui, quoi, quand).

## 3. Emplacements
- Champs : code unique, libellé, type (`WAREHOUSE`, `ZONE`, `BIN`), parent optionnel (hiérarchie entrepôt → zone → casier), actif/inactif.
- Un emplacement contenant du stock ne peut pas être supprimé (seulement désactivé).

## 4. Produits et stock
- Produit : SKU unique, nom, description, unité, actif/inactif.
- Stock : quantité par couple (produit, emplacement), jamais négative.
- Mouvements : entrée, sortie, transfert entre emplacements ; chaque mouvement est historisé.

## 5. Commandes
- Champs : numéro unique, destinataire (nom, adresse de livraison), emplacement d'expédition, lignes (produit, quantité), dates par statut.
- Cycle de vie :

```
CRÉÉE ──► EXPÉDIÉE ──► LIVRÉE
  │
  └──► ANNULÉE
```

| Transition | Règle |
|---|---|
| Création | Lignes non vides, quantités > 0, produits actifs. Le stock est réservé. |
| CRÉÉE → EXPÉDIÉE | Le stock réservé est décrémenté de l'emplacement d'expédition. |
| EXPÉDIÉE → LIVRÉE | Date de livraison enregistrée. Statut final. |
| CRÉÉE → ANNULÉE | Réservation libérée. Statut final. |

- Une commande n'est modifiable qu'au statut CRÉÉE.
- Toute transition invalide renvoie une erreur 409.

## 6. Exigences techniques
- API REST JSON, documentée en OpenAPI.
- PostgreSQL, migrations versionnées.
- Pagination et filtres (statut, dates, emplacement) sur les listes.
- Tests unitaires (règles métier) et d'intégration (API + base).
- CI GitHub Actions : build, lint, tests sur chaque PR.

## 7. Questions ouvertes
- Faut-il une entité Client (réutilisable entre commandes) ou un simple destinataire par commande ?
- Statut ANNULÉE : à garder en V1 ?
