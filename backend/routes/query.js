const { isObjectIdOrHexString } = require('mongoose');
const { STATUSES } = require('../models');

class HttpError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

function idParam(_req, _res, next, value) {
  if (!isObjectIdOrHexString(value)) throw new HttpError(400, 'Invalid ID.');
  next();
}

function positiveInteger(raw, fallback, max) {
  if (raw === undefined) return fallback;
  if (typeof raw !== 'string' || !/^[1-9]\d*$/.test(raw) || Number(raw) > max) {
    throw new HttpError(400, 'Invalid pagination parameter.');
  }
  return Number(raw);
}

function optionalText(raw, max) {
  if (raw === undefined) return '';
  if (typeof raw !== 'string' || raw.length > max) throw new HttpError(400, 'Invalid filter.');
  return raw.trim();
}

function complaintFilter(query) {
  const status = optionalText(query.status, 30);
  const category = optionalText(query.category, 100);
  const search = optionalText(query.q, 100);
  if (status && !STATUSES.includes(status)) throw new HttpError(400, 'Invalid complaint status.');
  const filter = {};
  if (status) filter.status = status;
  if (category) filter.category = category;
  if (search) {
    const literal = search.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
    filter.$or = ['title', 'description', 'category', 'location']
      .map(field => ({ [field]: { $regex: literal, $options: 'i' } }));
    if (isObjectIdOrHexString(search)) filter.$or.push({ _id: search });
  }
  return filter;
}

async function paged(find, query, sort, serialize) {
  const page = positiveInteger(query.page, 1, 10000);
  const limit = positiveInteger(query.limit, 20, 100);
  const documents = await find.sort(sort).skip((page - 1) * limit).limit(limit + 1).lean();
  return { items: documents.slice(0, limit).map(serialize), page, hasNext: documents.length > limit };
}

module.exports = { HttpError, idParam, complaintFilter, paged };
