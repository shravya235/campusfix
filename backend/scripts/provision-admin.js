const path = require('node:path');
require('dotenv').config({ path: path.join(__dirname, '..', '.env'), quiet: true });

const bcrypt = require('bcryptjs');
const mongoose = require('mongoose');
const { connectDatabase } = require('../config/database');
const { User } = require('../models');
const { BCRYPT_COST, validEmail, validPassword } = require('../routes/auth');

async function main() {
  const [emailInput, nameInput] = process.argv.slice(2);
  const email = emailInput?.trim().toLowerCase() ?? '';
  const name = nameInput?.trim() ?? '';
  const password = process.env.CAMPUSFIX_ADMIN_PASSWORD ?? '';
  if (!validEmail(email) || !name || name.length > 100 || !validPassword(password, 12)) {
    throw new Error('Pass an email and name. Set CAMPUSFIX_ADMIN_PASSWORD to at least 12 characters and at most 72 bytes.');
  }
  await connectDatabase(process.env.MONGO_URI);
  await User.createIndexes();
  if (await User.exists({ email })) throw new Error('This email already has an account.');
  await User.create({
    email, name, role: 'admin', passwordHash: await bcrypt.hash(password, BCRYPT_COST),
  });
  console.log('Admin account created.');
}

main().catch(error => {
  console.error('Could not provision admin:', error.code === 11000 ? 'email already exists' :
    error.constructor === Error ? error.message : error.name);
  process.exitCode = 1;
}).finally(() => mongoose.disconnect());
