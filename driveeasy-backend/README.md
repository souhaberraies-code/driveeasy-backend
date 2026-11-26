# DriveEasy Backend — Architecture Microservices

Plateforme de gestion de location de véhicules reposant sur une architecture microservices **Spring Boot 3.5.x / Spring Cloud 2025.0.x**, sans base de données (stockage 100 % en mémoire via `ConcurrentHashMap` et initialisation au démarrage avec `CommandLineRunner`).

---

## 1. Architecture & Ports

| Module | Rôle | Port | URL de vérification |
|---|---|---|---|
| `service-registry` | Annuaire Eureka Server (`@EnableEurekaServer`) | `8761` | `http://localhost:8761` |
| `config-server` | Configuration centralisée (`@EnableConfigServer`) lisant `config-repo` | `8888` | `http://localhost:8888/vehicule-service/default` |
| `vehicule-service` | Gestion du parc automobile, disponibilités et statuts | `8081` | via Gateway : `http://localhost:8080/api/vehicules` |
| `client-service` | Gestion des clients, éligibilité (≥ 21 ans, permis valide) et fidélité | `8082` | via Gateway : `http://localhost:8080/api/clients` |
| `location-service` | Cycle de vie des réservations, tarification, pénalités, statistiques, compensation | `8083` | via Gateway : `http://localhost:8080/api/locations` |
| `api-gateway` | Point d'entrée unique (`lb://`, `StripPrefix=1`, CORS `http://localhost:4200`, filtre log) | `8080` | `http://localhost:8080/actuator/health` |
| `zipkin` (Docker) | Traçage distribué (`openzipkin/zipkin`, échantillonnage `1.0`) | `9411` | `http://localhost:9411` |

---

## 2. Prérequis

- **Java 17** (`JDK 17`)
- **Apache Maven 3.9.16** (ou 3.9+)
- **Git** (pour initialiser le dépôt local `config-repo` lu par `config-server`)
- **Docker** (pour lancer Zipkin via `docker-compose.yml`)

---

## 3. Préparation initiale (une seule fois)

### 3.1 Initialiser le dépôt Git local `config-repo`

`config-server` lit les fichiers YAML depuis le dépôt Git local `config-repo/` (`file:///${CONFIG_REPO_PATH:${user.dir}/../config-repo}` sur la branche `main`). Avant le premier démarrage de `config-server`, exécutez :

```powershell
cd config-repo
git init -b main
git config user.name "DriveEasy"
git config user.email "driveeasy@local"
git add .
git commit -m "Configuration initiale DriveEasy"
cd ..
```

### 3.2 Compiler tous les modules

Une fois connecté à Internet (pour le premier téléchargement des dépendances Maven) :

```powershell
mvn -f service-registry/pom.xml clean package -DskipTests
mvn -f config-server/pom.xml clean package -DskipTests
mvn -f vehicule-service/pom.xml clean package -DskipTests
mvn -f client-service/pom.xml clean package -DskipTests
mvn -f location-service/pom.xml clean package -DskipTests
mvn -f api-gateway/pom.xml clean package -DskipTests
```

---

## 4. Ordre de démarrage

1. **Zipkin (Docker)** — peut être lancé en premier ou à tout moment :
   ```powershell
   docker compose up -d
   ```
2. **Service Registry (Eureka - 8761)** :
   ```powershell
   cd service-registry
   mvn spring-boot:run
   ```
   Attendre que `http://localhost:8761` soit accessible.
3. **Config Server (8888)** *(impérativement depuis le dossier `config-server/` pour résoudre `../config-repo`, ou définir `CONFIG_REPO_PATH`)* :
   ```powershell
   cd config-server
   mvn spring-boot:run
   ```
   Vérifier `http://localhost:8888/actuator/health` et `http://localhost:8888/vehicule-service/default`.
4. **Microservices métier (8081, 8082, 8083)** — chacun dans un terminal séparé :
   ```powershell
   cd vehicule-service
   mvn spring-boot:run
   ```
   ```powershell
   cd client-service
   mvn spring-boot:run
   ```
   ```powershell
   cd location-service
   mvn spring-boot:run
   ```
   *(Optionnel : ajouter `-Dspring-boot.run.profiles=dev` pour activer le profil `dev` défini dans `config-repo/application-dev.yml`.)*
5. **API Gateway (8080)** :
   ```powershell
   cd api-gateway
   mvn spring-boot:run
   ```
6. Vérifier sur `http://localhost:8761` que les 5 instances (`CONFIG-SERVER`, `VEHICULE-SERVICE`, `CLIENT-SERVICE`, `LOCATION-SERVICE`, `API-GATEWAY`) sont enregistrées (`UP`).

---

## 5. Jeux de données chargés au démarrage

### `vehicule-service` (6 véhicules)
| ID | Immatriculation | Modèle | Catégorie | Prix/jour | Statut initial |
|---|---|---|---|---|---|
| 1 | `221-TUN-4510` | Renault Clio 5 | `CITADINE` | `95.00` | `DISPONIBLE` |
| 2 | `234-TUN-8821` | Peugeot 3008 | `SUV` | `180.00` | `DISPONIBLE` |
| 3 | `219-TUN-1093` | Dacia Duster | `SUV` | `135.00` | `LOUE` |
| 4 | `240-TUN-9004` | Tesla Model 3 | `BERLINE` | `260.00` | `DISPONIBLE` |
| 5 | `238-TUN-7745` | Mercedes Classe C | `LUXE` | `350.00` | `DISPONIBLE` |
| 6 | `215-TUN-3302` | Renault Kangoo | `UTILITAIRE` | `110.00` | `MAINTENANCE` |

### `client-service` (5 clients)
| ID | Nom | CIN | Catégorie | Éligibilité |
|---|---|---|---|---|
| 1 | Ahmed Ben Ali | `08451234` | `STANDARD` | Éligible |
| 2 | Sarra Trabelsi | `09123456` | `FIDELE` (remise 5 %) | Éligible |
| 3 | Youssef Mansouri | `07654321` | `VIP` (remise 10 %) | Éligible |
| 4 | Amine Khelifi | `11223344` | `STANDARD` | Non éligible (< 21 ans) |
| 5 | Nour Gharbi | `09887766` | `STANDARD` | Non éligible (permis expiré) |

### `location-service` (3 locations)
| ID | Client ID | Véhicule ID | Statut initial | Remarque |
|---|---|---|---|---|
| 1 | `2` | `1` | `TERMINEE` | Location passée terminée |
| 2 | `3` | `3` | `EN_COURS` | Véhicule 3 actuellement `LOUE` |
| 3 | `1` | `2` | `RESERVEE` | Réservation future sur véhicule 2 |

---

## 6. URLs de test (via API Gateway `http://localhost:8080`)

### Véhicules
- `GET http://localhost:8080/api/vehicules`
- `GET http://localhost:8080/api/vehicules?categorie=SUV&statut=DISPONIBLE`
- `GET http://localhost:8080/api/vehicules/disponibles?dateDebut=2026-12-01&dateFin=2026-12-05`
- `GET http://localhost:8080/api/vehicules/1`
- `POST http://localhost:8080/api/vehicules`
- `PUT http://localhost:8080/api/vehicules/1`
- `DELETE http://localhost:8080/api/vehicules/6`

### Clients
- `GET http://localhost:8080/api/clients`
- `GET http://localhost:8080/api/clients?nom=Ben`
- `GET http://localhost:8080/api/clients/1/eligibilite` (éligible = `true`)
- `GET http://localhost:8080/api/clients/4/eligibilite` (éligible = `false`, < 21 ans)
- `POST http://localhost:8080/api/clients`

### Locations (orchestration + traces Zipkin)
- `GET http://localhost:8080/api/locations?page=0&size=10`
- `GET http://localhost:8080/api/locations/2` *(agrège client + véhicule)*
- `POST http://localhost:8080/api/locations/simulation`
- `POST http://localhost:8080/api/locations`
- `PATCH http://localhost:8080/api/locations/{id}/depart`
- `PATCH http://localhost:8080/api/locations/{id}/retour`
- `PATCH http://localhost:8080/api/locations/{id}/annulation`
- `GET http://localhost:8080/api/locations/statistiques`

### Monitoring
- Eureka Dashboard : `http://localhost:8761`
- Zipkin UI : `http://localhost:9411`
- Actuator Health (ex. Gateway) : `http://localhost:8080/actuator/health`
