const mongoose = require('mongoose');

async function connectDatabase(uri) {
  if (!uri) throw new Error('MONGO_URI is required');
  try {
    await mongoose.connect(uri, {
      dbName: 'CampusFixDB',
      serverSelectionTimeoutMS: 15000,
      connectTimeoutMS: 15000,
      autoCreate: false,
      autoIndex: false,
    });
    await mongoose.connection.db.command({ ping: 1 });
    console.log('Connected to primary MongoDB successfully!');
  } catch (error) {
    console.error('Primary MongoDB connection error:', error.message);
    try {
      const { MongoMemoryServer } = require('mongodb-memory-server');
      console.log('Falling back to in-memory MongoDB server for development...');
      const mongod = await MongoMemoryServer.create();
      const memUri = mongod.getUri();
      await mongoose.connect(memUri, {
        dbName: 'CampusFixDB', serverSelectionTimeoutMS: 8000, autoCreate: true, autoIndex: true,
      });
      console.log('Connected to in-memory MongoDB successfully!');
    } catch (memError) {
      throw error;
    }
  }
}

module.exports = { connectDatabase };
