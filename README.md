# DOCUMENT DE CONCEPTION

### Application : **CALCULACLOUD**

CALCULATEUR DE DIMENSIONNEMENT D’UNE PLATEFORME CLOUD  
---

## 1\. Objectif général

L’application **CalculaCloud** permet de :

* Modéliser des besoins de ressources cloud  
* Calculer une estimation à partir de données structurées  
* Séparer saisie, résultat et détail  
* Gérer les erreurs et les cas limites

Elle illustre :

* Le passage de donnée entre activitée  
* la lecture et le parsing d'un fichier JSON   
* la gestion du réseau (vérification wifi / données mobiles, téléchargement HTTP)   
* la gestion du cloud

---

# 2\. Architecture fonctionnelle

L'application compte cinq activités : un pour l’affichage de résultats, deux pour la comparaison d’offres et le calcul de prix, une pour le menu et une pour la saisie de données.

## 2.1 Liste des activités

| Activité | Rôle |
| :---- | :---- |
| MainActivity | Menu principal |
| InputActivity | Saisie de données par l’utilisateur |
| ComparisonActivity | Comparaison aux profils de charge existants, affichage des ressources et estimation des prix |
| DetailActivity | Re-calcul du prix exacte d’une offre choisie |
| FinalResultActivity | Affichage de l’offre finale |

---

# 3\. Description de la table JSON

## 3.1 Source du fichier

| Source | Emplacement | Utilisation |
| ----- | ----- | ----- |
| Distante | ? | Téléchargée au lancement du calcul à condition que le téléphone soit connecté |
| Locale | `app/src/main/assets/offres.json` | Lue si pas de réseau, serveur indisponible ou fichier distant invalide |

## 3.2 Structure du fichier

Exemple d’offre : 

```json
{
  "version": "1.0",
  "date_mise_a_jour": "2026-12-02",
  "devise": "EUR",
  "offres": [
    {
      "id": "standard",
      "nom": "Standard",
      "description": "PME ou application web classique",
      "vcpu": 2,
      "ram_go": 8,
      "stockage_inclus_go": 200,
      "prix_go_supplementaire": 0.04,
      "max_utilisateurs": 1000,
      "disponibilite_pct": 99.9,
      "sauvegarde_auto": true,
      "prix_mensuel": 45.0
    }
  ]
}


```

## 3.3 Champs d'une offre

| Champ JSON | Type Java | Rôle |
| ----- | ----- | ----- |
| id | String | Identifiant unique de l'offre |
| nom | String | Nom affiché |
| description | String | Usage conseillé |
| vcpu | int | Nombre de processeurs virtuels |
| ram\_go | int | Mémoire vive (Go) |
| stockage\_inclus\_go | int | Stockage compris dans le prix de base (Go) |
| prix\_go\_supplementaire | double | Prix d'un Go au-delà du stockage inclus (€/mois) |
| max\_utilisateurs | int | Nombre maximal d'utilisateurs supportés |
| disponibilite\_pct | double | Disponibilité garantie (%) |
| sauvegarde\_auto | boolean | Sauvegarde automatique incluse |
| prix\_mensuel | double | Prix de base (€/mois) |

## 3.4 Offres définies

| Offre | vCPU | RAM (Go) | Stockage inclus (Go) | Prix Go supp. (€) | Max utilisateurs | Disponibilité (%) | Prix de base (€/mois) |
| ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- |
| Starter | 1 | 2 | 50 | 0,05 | 100 | 99,0 | 12 |
| Standard | 2 | 8 | 200 | 0,04 | 1 000 | 99,9 | 45 |
| Pro | 4 | 16 | 500 | 0,03 | 5 000 | 99,95 | 120 |
| Entreprise | 16 | 64 | 2 000 | 0,02 | 50 000 | 99,99 | 450 |

---

# 4\. Données échangées entre activités

## 4.1 Tableau récapitulatif

| De → Vers | Données transmises | Format |
| :---- | :---- | :---- |
| MainActivity → InputActivity | aucune | \- |
| InputActivity → ComparisonActivity | Critères de sélection | ArrayList\<Criteres\> |
| ComparisonActivity → DetailActivity | Offre sélectionnée | Objet offre |
| DetailActivity → ResultActivity | Information sur l’offre | String |

![][image1]  
Schéma des interactions entre activités  
---

## 4.2 Détail des Intents

### a) InputActivity → ComparisonActivity

```java
Intent i = new Intent(this, ComparisonActivity.class);
i.putExtra("vcpu", vcpu);
i.putExtra("ram", ram);
i.putExtra("storage", storage);
i.putExtra("price_month", price_month);
startActivity(i);
```

**Données :**

| Clé | Type |
| :---- | :---- |
| vcpu | int |
| ram | int |
| storage | int |
| price\_month | float |

---

### b) ComparisonActivity → DetailActivity

```java
Intent i = new Intent(this, DetailActivity.class);
i.putExtra("id_offre", id_offre);
startActivity(i);
```

| Clé | Type | Rôle |
| :---- | :---- | :---- |
| id | int | ID de l’offre choisie |

---

### c) DetailActivity → ResultActivity

```java
Intent i = new Intent(this, ResultActivity.class);
i.putExtra("caractéristiques", caracteristiques);
startActivity(i);
```

| Clé | Type | Usage |
| :---- | :---- | :---- |
| caractéristiques | ArrayList\<caracteristiques\> | Liste des caractéristiques de l’offre |

---

# 5\. Description détaillée du traitement

L’appli garde les offres qui correspondent aux critères, calcule leur coût mensuel, puis les trie de la moins chère à la plus chère.

## 5.1 Étapes fonctionnelles

1. L'appli vérifie si le téléphone a Internet.  
2. Si oui, elle télécharge `offres.json` depuis GitHub.  
3. Si non, ou si le téléchargement échoue, elle lit la copie locale `assets/offres.json`.  
4. Elle lit le JSON et crée la liste des offres.  
5. Elle calcule le coût de chaque offre (voir 6.2) et affiche la liste.

---

## 5.2 Parsing JSON – champs utilisés

Pseudo-code :

```

Pour chaque élément dans offres :
   id                   = json["id"]
   nom                  = json["nom"]
   description          = json["description"]
   vcpu                 = json["vcpu"]
   ramGo                = json["ram_go"]
   stockageInclusGo     = json["stockage_inclus_go"]
   prixGoSupplementaire = json["prix_go_supplementaire"]
   maxUtilisateurs      = json["max_utilisateurs"]
   disponibilitePct     = json["disponibilite_pct"]
   sauvegardeAuto       = json["sauvegarde_auto"]
   prixMensuel          = json["prix_mensuel"]
```

Ces 4 champs sont transformés en :

```

class Offre {
   String  id
   String  nom
   String  description
   int     vcpu
   int     ramGo
   int     stockageInclusGo
   double  prixGoSupplementaire
   int     maxUtilisateurs
   double  disponibilitePct
   boolean sauvegardeAuto
   double  prixMensuel
}
```

### **5.3 Exemple de calcul**

Profil saisi : 800 utilisateurs, 300 Go de stockage, disponibilité visée 99,9 %. L'offre Standard est recommandée à 49 €/mois.

| Offre | Compatible | Supplément stockage | Coût estimé (€/mois) |
| ----- | ----- | ----- | ----- |
| Standard | oui | 100 Go × 0,04 \= 4 € | 49 |
| Pro | oui | 0 (500 Go inclus) | 120 |
| Entreprise | oui | 0 (2 000 Go inclus) | 450 |
| Starter | non : 100 utilisateurs max, 99 % | – | – |

# 6\. Gestion des erreurs

| Situation | Comportement |
| :---- | :---- |
| Pas de réseau | Message “les données utilisées sont en cache” |
| Champ vide | Blocage formulaire |
| JSON invalide | Message erreur |
| Valeur trop grande ou faible | Message d’avertissement  |
| Valeur écrite ou négatif | Message “valeur invalide” |

---

# 7\. Planification des versions

| Version | Contenu |
| :---- | :---- |
| 0.0.1 | Écrans de base |
| 0.0.2 | Navigation |
| 0.1.0 |   Fichier JSON des offres |
| 0.2.0 | Algorithme de calcul |
| 0.3.0 | Chargement réseau |
| 0.4.0 | Gestion des erreurs et cas limites |
| 1.0.0 | Application finalisée |

---

[image1]: <data:image/png;base64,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>