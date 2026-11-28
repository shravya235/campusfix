const express = require('express');
const bcrypt = require('bcryptjs');
const { User } = require('../models');
const { issueToken } = require('../middleware/auth');

const BCRYPT_COST = 12;
const EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
let dummyHash;
const field = (body, key) => typeof body?.[key] === 'string' ? body[key] : '';

function validEmail(email) {
  return email.length <= 254 && EMAIL.test(email);
}

function validPassword(password, minimum = 8) {
  return password.length >= minimum && Buffer.byteLength(password, 'utf8') <= 72;
}

function authResponse(user, secret) {
  return {
    token: issueToken(user, secret),
    user: {
      uid: user.id, name: user.name, email: user.email, role: user.role,
      studentNumber: user.studentNumber, createdAt: user.createdAt?.getTime(),
    },
  };
}

function authRateLimit() {
  const clients = new Map();
  const windowMs = 15 * 60 * 1000;
  let resetAt = Date.now() + windowMs;
  return (req, res, next) => {
    const now = Date.now();
    if (now >= resetAt) {
      clients.clear();
      resetAt = now + windowMs;
    }
    const count = clients.get(req.ip) ?? 0;
    if (count >= 30 || (!clients.has(req.ip) && clients.size >= 10000)) {
      res.set('Retry-After', String(Math.ceil((resetAt - now) / 1000)));
      return res.status(429).json({ message: 'Too many sign-in attempts. Try again later.' });
    }
    clients.set(req.ip, count + 1);
    next();
  };
}

function authRoutes(secret) {
  const router = express.Router();
  router.use(authRateLimit());

  router.post('/register', async (req, res) => {
    const name = field(req.body, 'name').trim();
    const email = field(req.body, 'email').trim().toLowerCase();
    const password = field(req.body, 'password');
    const studentNumber = field(req.body, 'studentNumber').trim().toUpperCase();
    if (!name || name.length > 100 || !validEmail(email) || !email.endsWith('@nmamit.in') ||
        !/^NNM[A-Z0-9]{7}$/.test(studentNumber) || !validPassword(password)) {
      return res.status(400).json({ message: 'Enter a valid name, campus email and student ID. Use a password of at least 8 characters and at most 72 bytes.' });
    }
    const passwordHash = await bcrypt.hash(password, BCRYPT_COST);
    const user = await User.create({ name, email, studentNumber, passwordHash, role: 'student' });
    res.status(201).json(authResponse(user, secret));
  });

  router.post('/login', async (req, res) => {
    const email = field(req.body, 'email').trim().toLowerCase();
    const password = field(req.body, 'password');
    if (!validEmail(email) || !validPassword(password, 1)) {
      return res.status(400).json({ message: 'Enter a valid email address and password.' });
    }

    const envAdminEmail = (process.env.ADMIN_EMAIL || process.env.admin_email || '').trim().toLowerCase();
    const envAdminPass = process.env.ADMIN_PASS || process.env.admin_pass || '';

    if (envAdminEmail && email === envAdminEmail && envAdminPass && password === envAdminPass) {
      let admin = await User.findOne({ email }).select('+passwordHash');
      if (!admin) {
        const passwordHash = await bcrypt.hash(password, BCRYPT_COST);
        admin = await User.create({
          email,
          name: 'Campus Administrator',
          role: 'admin',
          passwordHash,
        });
      } else {
        let changed = false;
        if (admin.role !== 'admin') {
          admin.role = 'admin';
          changed = true;
        }
        const matches = await bcrypt.compare(password, admin.passwordHash || '');
        if (!matches) {
          admin.passwordHash = await bcrypt.hash(password, BCRYPT_COST);
          changed = true;
        }
        if (changed) {
          await admin.save();
        }
      }
      return res.json(authResponse(admin, secret));
    }

    const user = await User.findOne({ email }).select('+passwordHash');
    const hash = user?.passwordHash ?? await (dummyHash ??= bcrypt.hash('unused-campusfix-login', BCRYPT_COST));
    if (!(await bcrypt.compare(password, hash)) || !user) {
      return res.status(401).json({ message: 'Invalid email or password.' });
    }
    res.json(authResponse(user, secret));
  });
  return router;
}

module.exports = { authRoutes, BCRYPT_COST, validEmail, validPassword };
