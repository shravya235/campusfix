const path = require('node:path');
require('dotenv').config({ path: path.join(__dirname, '.env'), quiet: true });

const express = require('express');
const cors = require('cors');
const mongoose = require('mongoose');
const { connectDatabase } = require('./config/database');
const { ensureIndexes } = require('./models');
const { authenticate, requireRole } = require('./middleware/auth');
const { authRoutes } = require('./routes/auth');
const complaintRoutes = require('./routes/complaints');
const notificationRoutes = require('./routes/notifications');
const { HttpError } = require('./routes/query');

function createApp(secret) {
  if (typeof secret !== 'string' || Buffer.byteLength(secret) < 32) {
    throw new Error('JWT_SECRET must contain at least 32 bytes');
  }
  const app = express();
  app.use(cors());
  app.disable('x-powered-by');
  app.use((_req, res, next) => {
    res.set({ 'Cache-Control': 'no-store', 'X-Content-Type-Options': 'nosniff' });
    next();
  });
  app.get('/health', async (_req, res) => {
    try {
      if (mongoose.connection.readyState !== 1) throw new Error('Disconnected');
      await mongoose.connection.db.command({ ping: 1 }, { timeoutMS: 2000 });
      res.json({ status: 'ok', database: 'connected' });
    } catch {
      res.status(503).json({ status: 'unavailable', database: 'disconnected' });
    }
  });

  app.use('/api/auth', express.json({ limit: '16kb' }), authRoutes(secret));
  const signedIn = authenticate(secret);
  app.use('/api/admin/complaints', signedIn, requireRole('admin'),
    express.json({ limit: '16kb' }), complaintRoutes(true));
  app.use(['/api/student/complaints', '/api/complaints'], signedIn, requireRole('student'),
    express.json({ limit: '3mb' }), complaintRoutes(false));
  app.use('/api/notifications', signedIn, requireRole('student'), notificationRoutes);
  app.use((_req, res) => res.status(404).json({ message: 'Endpoint not found.' }));
  app.use((error, _req, res, next) => {
    if (res.headersSent) return next(error);
    if (error instanceof HttpError) return res.status(error.status).json({ message: error.message });
    if (error.code === 11000) return res.status(409).json({ message: 'Email or student ID is already registered.' });
    if (error.type === 'entity.too.large') return res.status(413).json({ message: 'The request or photo is too large.' });
    if (error.type === 'entity.parse.failed' || error.name === 'ValidationError') {
      return res.status(400).json({ message: 'Invalid request data.' });
    }
    console.error('API request failed:', error.name, error.code ?? '');
    res.status(500).json({ message: 'The server could not complete your request.' });
  });
  return app;
}

async function ensureAdminFromEnv() {
  const adminEmail = (process.env.ADMIN_EMAIL || process.env.admin_email || '').trim().toLowerCase();
  const adminPass = process.env.ADMIN_PASS || process.env.admin_pass || '';
  if (!adminEmail || !adminPass) return;

  const bcrypt = require('bcryptjs');
  const { User } = require('./models');
  const { BCRYPT_COST } = require('./routes/auth');

  let admin = await User.findOne({ email: adminEmail }).select('+passwordHash');
  if (!admin) {
    const passwordHash = await bcrypt.hash(adminPass, BCRYPT_COST);
    await User.create({
      email: adminEmail,
      name: 'Campus Administrator',
      role: 'admin',
      passwordHash,
    });
    console.log(`Admin account (${adminEmail}) created from .env.`);
  } else {
    let changed = false;
    if (admin.role !== 'admin') {
      admin.role = 'admin';
      changed = true;
    }
    const matches = await bcrypt.compare(adminPass, admin.passwordHash || '');
    if (!matches) {
      admin.passwordHash = await bcrypt.hash(adminPass, BCRYPT_COST);
      changed = true;
    }
    if (changed) {
      await admin.save();
      console.log(`Admin account (${adminEmail}) synced with .env credentials.`);
    }
  }
}

async function start() {
  const app = createApp(process.env.JWT_SECRET);
  const port = Number(process.env.PORT || 5000);
  if (!Number.isInteger(port) || port < 1 || port > 65535) throw new Error('Invalid PORT');
  await connectDatabase(process.env.MONGO_URI);
  await ensureIndexes();
  await ensureAdminFromEnv();
  const host = process.env.HOST || '127.0.0.1';
  const server = app.listen(port, host, () => console.log(`Campus Fix API listening on ${host}:${port}`));
  server.on('error', async error => {
    console.error('Could not start listening:', error.code ?? error.name);
    process.exitCode = 1;
    await mongoose.disconnect();
  });
  for (const signal of ['SIGINT', 'SIGTERM']) {
    process.once(signal, () => server.close(() => mongoose.disconnect()));
  }
}

if (require.main === module) {
  start().catch(async error => {
    console.error('Startup failed:', error.name, error.code ?? '',
      'Check backend configuration, Atlas network access, database permissions and indexes.');
    await mongoose.disconnect();
    process.exitCode = 1;
  });
}

module.exports = { createApp };
