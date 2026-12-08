const sequelize = require('../config/database');
const Katalog = require('./Katalog.model');
const User = require('./User.model');

const db = {};
db.sequelize = sequelize;
db.User = User;
db.Katalog = Katalog;

const connectDB = async () => {
  try {
    await sequelize.authenticate();
    console.log('Database Connected...');
    
    await sequelize.sync();
    console.log('Database Syncronized!');
  } catch (error) {
    console.error('Connection Error:', error);
  }
};

module.exports = { db, connectDB };