const jwt = require('jsonwebtoken');
const { isObjectIdOrHexString } = require('mongoose');
const { User } = require('../models');

const claims = { issuer: 'campusfix', audience: 'campusfix-app' };

function issueToken(user, secret) {
  return jwt.sign({}, secret, {
    ...claims, algorithm: 'HS256', subject: user.id, expiresIn: '8h',
  });
}

function authenticate(secret) {
  return async (req, res, next) => {
    const token = /^Bearer (\S+)$/i.exec(req.get('Authorization') || '')?.[1];
    if (!token) return res.status(401).json({ message: 'Sign in required.' });
    let id;
    try {
      id = jwt.verify(token, secret, { ...claims, algorithms: ['HS256'] }).sub;
    } catch {
      return res.status(401).json({ message: 'Session expired or invalid. Sign in again.' });
    }
    const user = isObjectIdOrHexString(id) && await User.findById(id).select('role');
    if (!user) return res.status(401).json({ message: 'Account no longer exists.' });
    req.user = user;
    next();
  };
}

function requireRole(role) {
  return (req, res, next) => {
    if (req.user.role !== role) return res.status(403).json({ message: 'Access denied.' });
    next();
  };
}

module.exports = { authenticate, issueToken, requireRole };
