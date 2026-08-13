require('dotenv').config();
const express = require('express');
const cors    = require('cors');
const morgan  = require('morgan');
const path    = require('path');
const fs      = require('fs');
const multer  = require('multer');

const app  = express();
const PORT = process.env.PORT || 3000;

// ─── Dossier musiques ────────────────────────────────────────────────────────
const MUSIC_DIR = path.resolve(process.env.MUSIC_DIR || './music');
if (!fs.existsSync(MUSIC_DIR)) {
  fs.mkdirSync(MUSIC_DIR, { recursive: true });
  console.log(`[AudioServer] Dossier musique créé : ${MUSIC_DIR}`);
}

// ─── Middleware ───────────────────────────────────────────────────────────────
app.use(cors());
app.use(morgan('dev'));
app.use(express.json());

// ─── Upload multer ─────────────────────────────────────────────────────────────
const ALLOWED_TYPES = ['.mp3', '.ogg', '.wav', '.flac', '.aac'];
const MAX_SIZE_MB   = parseInt(process.env.MAX_SIZE_MB || '50');

const storage = multer.diskStorage({
  destination: (req, file, cb) => cb(null, MUSIC_DIR),
  filename: (req, file, cb) => {
    // Sanitize le nom de fichier
    const safe = file.originalname
      .replace(/[^a-zA-Z0-9.\-_àáâäéèêëîïôùûüç ]/g, '_')
      .replace(/\s+/g, '_');
    cb(null, safe);
  }
});

const upload = multer({
  storage,
  limits: { fileSize: MAX_SIZE_MB * 1024 * 1024 },
  fileFilter: (req, file, cb) => {
    const ext = path.extname(file.originalname).toLowerCase();
    if (ALLOWED_TYPES.includes(ext)) {
      cb(null, true);
    } else {
      cb(new Error(`Format non supporté : ${ext}. Formats acceptés : ${ALLOWED_TYPES.join(', ')}`));
    }
  }
});

// ─── Routes ───────────────────────────────────────────────────────────────────

/**
 * GET /tracks
 * Retourne la liste des pistes disponibles (JSON)
 */
app.get('/tracks', (req, res) => {
  try {
    const files = fs.readdirSync(MUSIC_DIR)
      .filter(f => ALLOWED_TYPES.includes(path.extname(f).toLowerCase()))
      .map(f => {
        const stat = fs.statSync(path.join(MUSIC_DIR, f));
        return {
          name: f,
          size: stat.size,
          sizeHuman: formatBytes(stat.size),
          uploadedAt: stat.mtime.toISOString()
        };
      })
      .sort((a, b) => a.name.localeCompare(b.name));

    res.json({ count: files.length, tracks: files });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

/**
 * GET /stream?track=<nom_fichier>
 * Stream la piste audio au client Minecraft (HTTP range requests supportées)
 * Le mod Java reçoit ce flux et le joue via javax.sound.
 */
app.get('/stream', (req, res) => {
  const trackName = req.query.track;
  if (!trackName) return res.status(400).json({ error: 'Paramètre "track" manquant' });

  // Sécurité : path traversal
  const safeName = path.basename(trackName);
  const filePath = path.join(MUSIC_DIR, safeName);

  if (!fs.existsSync(filePath)) {
    return res.status(404).json({ error: `Piste introuvable : ${safeName}` });
  }

  const stat = fs.statSync(filePath);
  const fileSize = stat.size;
  const ext = path.extname(safeName).toLowerCase();
  const mimeTypes = {
    '.mp3':  'audio/mpeg',
    '.ogg':  'audio/ogg',
    '.wav':  'audio/wav',
    '.flac': 'audio/flac',
    '.aac':  'audio/aac'
  };
  const contentType = mimeTypes[ext] || 'audio/mpeg';

  // Support HTTP Range (seek / partiel)
  const range = req.headers.range;
  if (range) {
    const parts = range.replace(/bytes=/, '').split('-');
    const start = parseInt(parts[0], 10);
    const end   = parts[1] ? parseInt(parts[1], 10) : fileSize - 1;
    const chunkSize = end - start + 1;

    res.writeHead(206, {
      'Content-Range':  `bytes ${start}-${end}/${fileSize}`,
      'Accept-Ranges':  'bytes',
      'Content-Length': chunkSize,
      'Content-Type':   contentType
    });

    fs.createReadStream(filePath, { start, end }).pipe(res);
    console.log(`[AudioServer] Stream partiel : ${safeName} [${start}-${end}]`);
  } else {
    res.writeHead(200, {
      'Content-Length': fileSize,
      'Content-Type':   contentType,
      'Accept-Ranges':  'bytes'
    });
    fs.createReadStream(filePath).pipe(res);
    console.log(`[AudioServer] Stream complet : ${safeName}`);
  }
});

/**
 * POST /upload
 * Upload un ou plusieurs fichiers audio (multipart/form-data)
 * Utilisé par le site web drag & drop.
 */
app.post('/upload', upload.array('tracks', 20), (req, res) => {
  if (!req.files || req.files.length === 0) {
    return res.status(400).json({ error: 'Aucun fichier reçu' });
  }

  const uploaded = req.files.map(f => ({
    name:      f.filename,
    size:      f.size,
    sizeHuman: formatBytes(f.size)
  }));

  console.log(`[AudioServer] ${uploaded.length} fichier(s) uploadé(s) :`, uploaded.map(f => f.name));
  res.json({ success: true, uploaded });
});

/**
 * DELETE /tracks/:name
 * Supprime une piste (admin uniquement si AUTH_TOKEN configuré)
 */
app.delete('/tracks/:name', (req, res) => {
  const token = process.env.AUTH_TOKEN;
  if (token && req.headers['x-auth-token'] !== token) {
    return res.status(403).json({ error: 'Accès refusé — token invalide' });
  }

  const safeName = path.basename(req.params.name);
  const filePath = path.join(MUSIC_DIR, safeName);

  if (!fs.existsSync(filePath)) {
    return res.status(404).json({ error: 'Fichier introuvable' });
  }

  fs.unlinkSync(filePath);
  console.log(`[AudioServer] Piste supprimée : ${safeName}`);
  res.json({ success: true, deleted: safeName });
});

/**
 * GET /health
 * Health check — pour vérifier que le serveur tourne
 */
app.get('/health', (req, res) => {
  const files = fs.readdirSync(MUSIC_DIR).filter(f =>
    ALLOWED_TYPES.includes(path.extname(f).toLowerCase())
  );
  res.json({
    status: 'ok',
    musicDir: MUSIC_DIR,
    trackCount: files.length,
    maxFileSizeMB: MAX_SIZE_MB,
    allowedFormats: ALLOWED_TYPES
  });
});

// ─── Gestion d'erreurs multer ─────────────────────────────────────────────────
app.use((err, req, res, next) => {
  if (err instanceof multer.MulterError) {
    if (err.code === 'LIMIT_FILE_SIZE') {
      return res.status(413).json({ error: `Fichier trop lourd (max ${MAX_SIZE_MB} MB)` });
    }
  }
  console.error('[AudioServer] Erreur :', err.message);
  res.status(500).json({ error: err.message });
});

// ─── Démarrage ─────────────────────────────────────────────────────────────────
app.listen(PORT, '0.0.0.0', () => {
  console.log(`
╔══════════════════════════════════════════════════╗
║  🎵  FESTIVAL AUDIO SERVER                       ║
║  Port    : ${String(PORT).padEnd(38)}║
║  Musiques: ${MUSIC_DIR.substring(0, 38).padEnd(38)}║
║  Formats : ${ALLOWED_TYPES.join(', ').padEnd(38)}║
╚══════════════════════════════════════════════════╝
  `);
  console.log(`[AudioServer] Routes disponibles :`);
  console.log(`  GET  /health         → statut serveur`);
  console.log(`  GET  /tracks         → liste des pistes`);
  console.log(`  GET  /stream?track=  → streaming audio`);
  console.log(`  POST /upload         → upload de fichiers`);
  console.log(`  DEL  /tracks/:name   → supprimer une piste`);
});

// ─── Utilitaire ───────────────────────────────────────────────────────────────
function formatBytes(bytes) {
  if (bytes < 1024) return bytes + ' B';
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
}

module.exports = app;
