# Protocole de mesure : avant / après (cours 2 « Observer » et cours 3 « Éprouver »)

Le cours 2 dit « mesurer avant de décider », le cours 3 « confronter mes hypothèses au réel ». Ce protocole compare l'**ancienne version** (sauvegardée dans `_sauvegarde-avant-eco-conception/td`) et la **nouvelle** (`td`), avec les mêmes données et sur les mêmes écrans. Les résultats vont dans le tableau en bas, puis dans la fiche d'oral.

Démarche du cours 2 : **mesurer → comprendre → décider → modifier**, puis on recommence.

## 0. Déjà mesuré

| Indicateur | Avant | Après | Outil |
|---|---|---|---|
| Bundle JS initial du front (brut) | 328 Ko | 274 Ko (−17 %) | `ng build` |
| Bundle JS initial (transféré, compressé) | 86 Ko | 75 Ko (−13 %) | `ng build` |

Ce gain vient du chargement à la demande des écrans (lazy loading). Mesuré le 1er décembre en compilant le front avec l'ancien puis le nouveau `app.routes.ts`.

## 1. Préparer les deux versions

Une seule version à la fois tourne sur le port 8080.

**Nouvelle version** (dans `td/back`, PowerShell) :

```powershell
$env:DB_PASSWORD="ton_mot_de_passe"
$env:SPRING_PROFILES_ACTIVE="mesure"
./gradlew bootRun
```

Le profil `mesure` (fichier `application-mesure.yaml`) :
- charge `volume.sql` en plus de `data.sql` : **10 000 films, 2 000 acteurs, 50 000 liens** (cours 3, « volume de données ») ;
- active les statistiques Hibernate : la console affiche, après chaque appel, une ligne du type `N JDBC statements executed` ;
- ouvre les métriques Actuator sur `http://localhost:8080/actuator/metrics`.

**Ancienne version** (dans `_sauvegarde-avant-eco-conception/td/back`), avec le même volume de données et le comptage des requêtes, sans rien modifier dans ses fichiers :

```powershell
./gradlew bootRun --args="--spring.sql.init.data-locations=classpath:data.sql,file:../../../td/back/src/main/resources/volume.sql --spring.jpa.properties.hibernate.generate_statistics=true --logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=info"
```

Attention : sur l'ancienne version, `GET /films` renvoie les 10 000 films et fait 10 001 requêtes SQL (N+1). C'est normal et c'est justement ce qu'on veut montrer. L'appel peut être long.

Le front : `npm start` dans `td/front/films-app` (ancien front : même chose dans la sauvegarde).

## 2. Indicateurs back et base de données (cours 2)

Pour chaque route, appeler une fois la route (fichiers `http/*.http` ou navigateur), puis lire :

| Indicateur du cours | Où le lire |
|---|---|
| Requêtes SQL | console : `N JDBC statements executed` |
| Temps de réponse API | `GET /actuator/metrics/http.server.requests?tag=uri:/films` (champs `COUNT`, `TOTAL_TIME`, `MAX`) |
| RAM | `GET /actuator/metrics/jvm.memory.used` |
| CPU | `GET /actuator/metrics/process.cpu.usage` |
| Connexions BDD | `GET /actuator/metrics/hikaricp.connections.active` |
| Erreurs | `http.server.requests?tag=status:500` |

L'ancienne version n'a pas Actuator : pour elle, on lit le temps de réponse dans l'onglet Réseau du navigateur (colonne « Temps ») et les requêtes SQL dans la console.

## 3. Indicateurs front (cours 2)

Navigateur Chrome, outils de développement (F12), onglet **Réseau**, case « Désactiver le cache » cochée. Pour chaque écran (liste des films, fiche film, fiche acteur, formulaire), noter :
- le **nombre de requêtes** HTTP ;
- les **Ko transférés** (bas de l'onglet) ;
- le **temps de chargement** (« Finish » / « Load »).

Puis l'extension **GreenIT-Analysis** (ou EcoIndex) sur la liste des films : la note **EcoIndex** (objectif du cours : au moins B), le nombre d'éléments DOM, le poids de la page.

## 4. Mettre l'appli à l'épreuve (cours 3)

1. **Volume** : déjà en place avec `volume.sql`. Comparer `GET /films` avant/après (requêtes SQL, Ko, temps).
2. **Réseau dégradé** : onglet Réseau, menu « Pas de limitation » → **« 3G lente »**. Recharger la liste des films et la fiche acteur, noter le temps de chargement avant/après. La pagination et le gzip doivent se voir ici.
3. **Charge** : installer k6 (`winget install k6`), puis dans `td/back/mesure` :
   ```powershell
   k6 run charge-k6.js
   ```
   Il monte à 10, 50 puis 100 utilisateurs sur `GET /films`. Noter `http_req_duration` (moyenne et p(95)), `http_req_failed` et `http_reqs`. Pendant le test, regarder `process.cpu.usage` et `jvm.memory.used`.
4. **Combiner** (cours 3, 2e partie) : volume + charge, puis volume + 3G lente.

## 5. Tableau à remplir

| Indicateur | Écran ou route | Avant | Après |
|---|---|---|---|
| Requêtes SQL | `GET /films` | | |
| Requêtes SQL | fiche acteur | | |
| Temps de réponse | `GET /films` | | |
| Ko transférés | liste des films | | |
| Requêtes HTTP | fiche acteur | | |
| Requêtes HTTP | formulaire nouveau film | | |
| Temps de chargement en 3G lente | liste des films | | |
| Score EcoIndex | liste des films | | |
| p(95) sous 100 utilisateurs | `GET /films` (k6) | | |
| Erreurs sous 100 utilisateurs | `GET /films` (k6) | | |
| Bundle JS initial | build de prod | 86 Ko | 75 Ko |

## 6. Ce qu'on dit à l'oral

Pour chaque ligne : **hypothèse** (ex. « la liste des films est lente parce qu'elle charge tous les acteurs ») → **mesure** → **décision** (le changement fait) → **nouvelle mesure**. Le cours 3 insiste : on ne cherche pas à tout optimiser, on cherche le meilleur rapport impact / effort.
