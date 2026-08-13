# 🎵 Festival Music Mod — Minecraft Fabric 1.21.4

Un mod Fabric complet pour transformer votre serveur Minecraft en festival de musique.

## Architecture globale

```
┌─────────────────┐    HTTP stream     ┌─────────────────────┐
│  Clients        │◄──────────────────►│  Serveur Audio      │
│  Minecraft      │   GET /stream      │  Node.js :3000      │
│  (mod Fabric)   │                    │  /music/*.mp3       │
└────────┬────────┘                    └──────────┬──────────┘
         │  paquets réseau                         │ POST /upload
         │  Fabric Networking                      │
┌────────▼────────┐                    ┌───────────▼─────────┐
│  Serveur        │                    │  Site Web           │
│  Minecraft      │                    │  Drag & Drop        │
│  (mod Fabric)   │                    │  index.html         │
└─────────────────┘                    └─────────────────────┘
```

## Fonctionnalités

- 🔊 **Enceinte Festival** — bloc qui joue la musique, portée 15 blocs, volume réglable
- 🎛️ **Platine DJ** — interface pour choisir la piste, gérer la playlist, volume global
- 🏗️ **Scène pré-construite** — SHIFT+clic droit pour générer une scène complète (8×6 blocs, arche, spots, 2 enceintes, 1 platine)
- 🎵 **Serveur audio HTTP** — streaming MP3/OGG/WAV/FLAC depuis un dossier `/music`
- 🌐 **Site web upload** — drag & drop pour ajouter des musiques sans accès SSH
- 📉 **Falloff de distance** — le volume diminue linéairement de 0 à 15 blocs

---

## 1. Mod Fabric — Compilation

### Prérequis
- Java 21
- Gradle 8+

```bash
cd mod/
./gradlew build
# → build/libs/festival-music-mod-1.0.0.jar
```

Copiez le `.jar` dans le dossier `mods/` de votre client **et** de votre serveur Minecraft.

### Dépendances requises
- [Fabric API](https://modrinth.com/mod/fabric-api) pour Fabric 1.21.4

---

## 2. Serveur Audio Node.js

### Installation

```bash
cd audio-server/
npm install
cp .env.example .env
# Éditez .env selon vos besoins
```

### Configuration `.env`

```env
PORT=3000
MUSIC_DIR=./music       # dossier où stocker les MP3
MAX_SIZE_MB=50
AUTH_TOKEN=votre_token  # pour les suppressions
```

### Démarrage

```bash
npm start
# ou en dev :
npm run dev
```

### Endpoints

| Méthode | Route               | Description                          |
|---------|---------------------|--------------------------------------|
| GET     | `/health`           | Statut du serveur                    |
| GET     | `/tracks`           | Liste JSON des pistes disponibles    |
| GET     | `/stream?track=xxx` | Stream audio (MP3/OGG/WAV...)        |
| POST    | `/upload`           | Upload multipart (site web)          |
| DELETE  | `/tracks/:name`     | Supprime une piste (token requis)    |

### Ajouter des musiques manuellement

Copiez simplement vos fichiers `.mp3`, `.ogg`, `.wav`, `.flac` ou `.aac` dans le dossier configuré (`MUSIC_DIR`).

---

## 3. Site Web Upload

Le site est un seul fichier HTML, **sans dépendances** — hébergez-le n'importe où :

### Option A — Hébergeur web classique (recommandé)
Uploadez `web-uploader/index.html` sur votre hébergeur (OVH, Cloudflare Pages, Nginx...).

### Option B — Serveur audio lui-même (simple)
```bash
# Dans audio-server/server.js, ajoutez avant app.listen() :
app.use(express.static(path.join(__dirname, '../web-uploader')));
```
Le site sera alors disponible sur `http://votre-serveur:3000`.

### Option C — Local
Ouvrez simplement `index.html` dans votre navigateur.

**Note :** Si le serveur audio est sur une autre machine, configurez l'URL dans le champ en haut du site.

---

## 4. En jeu — Utilisation

### Craft (à ajouter dans les recettes data/)
Les blocs sont disponibles en mode créatif dans **Éléments fonctionnels**.

### Enceinte Festival
1. Posez une **Enceinte Festival**
2. Clic droit → voir la piste en cours + régler le volume local
3. Le volume se réduit automatiquement au-delà de 15 blocs

### Platine DJ
1. Posez une **Platine DJ** (idéalement sur scène)
2. Clic droit → choisir une piste dans la liste, gérer volume global
3. Les boutons ◀ / ▶ permettent de naviguer dans la playlist

### Scène automatique
1. Posez un bloc **Scène Festival**
2. **SHIFT + Clic droit** → la scène (8×6) se construit automatiquement
   - 2 enceintes latérales
   - 1 platine DJ au centre
   - Arche en bois, toiture, escalier, spots Shroomlight

---

## 5. Configuration réseau

Par défaut, le mod cherche le serveur audio sur `http://localhost:3000`.

Pour le changer (si le serveur audio est distant), modifiez :
```java
// FestivalClient.java
public static final String AUDIO_SERVER_URL = "http://votre-ip:3000";
```

---

## 6. Production / Serveur dédié

```bash
# Avec PM2 (recommandé)
npm install -g pm2
cd audio-server/
pm2 start server.js --name festival-audio
pm2 save

# Avec systemd
# → créer /etc/systemd/system/festival-audio.service
```

### Reverse proxy Nginx (optionnel)
```nginx
location /festival-audio/ {
    proxy_pass http://localhost:3000/;
    client_max_body_size 100M;
}
```

---

## Structure du projet

```
festival-mod/
├── mod/                          # Mod Fabric 1.21.4
│   ├── build.gradle
│   ├── gradle.properties
│   └── src/main/
│       ├── java/com/festival/
│       │   ├── FestivalMod.java         # Entrypoint principal
│       │   ├── block/
│       │   │   ├── FestivalBlocks.java  # Enregistrement
│       │   │   ├── SpeakerBlock.java    # Enceinte
│       │   │   ├── DJDeckBlock.java     # Platine
│       │   │   └── StageBlock.java      # Scène auto-build
│       │   ├── entity/
│       │   │   ├── SpeakerBlockEntity.java
│       │   │   └── DJDeckBlockEntity.java
│       │   ├── network/
│       │   │   └── FestivalNetwork.java # Paquets S2C / C2S
│       │   ├── client/
│       │   │   ├── FestivalClient.java  # Init client + récepteurs
│       │   │   ├── AudioManager.java    # Streaming + distance falloff
│       │   │   ├── DJDeckScreen.java    # GUI platine
│       │   │   └── SpeakerScreen.java  # GUI enceinte
│       │   └── item/
│       │       └── FestivalItems.java
│       └── resources/
│           ├── fabric.mod.json
│           └── assets/festival/
│               ├── blockstates/
│               ├── models/
│               └── lang/
│
├── audio-server/                 # Serveur Node.js
│   ├── server.js                 # Express + streaming + upload
│   ├── package.json
│   ├── .env.example
│   └── music/                   # ← vos MP3 ici
│
└── web-uploader/
    └── index.html               # Site drag & drop (zero dépendances)
```

---

## Textures

Les textures sont à créer dans `assets/festival/textures/block/` :
- `speaker_front.png` — face avant de l'enceinte (membrane)
- `speaker_side.png`  — côtés
- `speaker_top.png`   — dessus
- `dj_deck_front.png` — face de la platine (platines, LEDs)
- `dj_deck_side.png`
- `dj_deck_top.png`
- `stage.png`         — texture du bloc scène

Format : PNG 16×16 pixels.

---

## Licence

MIT — PepitoBailao
