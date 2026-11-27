const mongoose = require('mongoose');

async function connectDatabase(uri) {
  if (!uri) throw new Error('MONGO_URI is required');
  await mongoose.connect(uri, {
    dbName: 'CampusFixDB', serverSelectionTimeoutMS: 8000, autoCreate: false, autoIndex: false,
  });
  await mongoose.connection.db.command({ ping: 1 });
}

module.exports = { connectDatabase };
