const express = require('express');
const mongoose = require('mongoose');
const { Complaint, Notification, STATUSES, CATEGORIES, recent } = require('../models');
const { HttpError, idParam, complaintFilter, paged } = require('./query');

const summary = {
  title: 1, description: 1, category: 1, location: 1, imageUrl: 1, status: 1,
  createdAt: 1, updatedAt: 1,
};

function complaintResponse(doc, detailed = false) {
  const result = {
    complaintId: String(doc._id), title: doc.title, description: doc.description,
    category: doc.category, location: doc.location, imageUrl: doc.imageUrl ?? '',
    status: doc.status, createdAt: doc.createdAt.getTime(),
    updatedAt: (doc.updatedAt ?? doc.createdAt).getTime(),
  };
  if (detailed) {
    result.statusHistory = (doc.statusHistory ?? []).map(event => ({
      status: event.status, changedAt: event.changedAt.getTime(),
    }));
  }
  return result;
}

function requiredText(body, key, max) {
  const value = typeof body?.[key] === 'string' ? body[key].trim() : '';
  if (!value || value.length > max) {
    throw new HttpError(400, `Enter a valid ${key} (up to ${max} characters).`);
  }
  return value;
}

function parseImage(body) {
  if (body?.imageBase64 == null) return {};
  const encoded = body.imageBase64;
  const invalid = new HttpError(400, 'Select a JPEG or PNG photo up to 2 MB.');
  if (typeof encoded !== 'string' || encoded.length > 2796204 ||
      encoded.length % 4 || !/^[A-Za-z0-9+/]+={0,2}$/.test(encoded)) throw invalid;
  const imageData = Buffer.from(encoded, 'base64');
  const png = imageData.subarray(0, 8).equals(Buffer.from('89504e470d0a1a0a', 'hex'));
  const jpeg = imageData.subarray(0, 3).equals(Buffer.from('ffd8ff', 'hex')) &&
    imageData.subarray(-2).equals(Buffer.from('ffd9', 'hex'));
  if (imageData.length > 2 * 1024 * 1024 || (!jpeg && !png)) throw invalid;
  return { imageData, imageType: png ? 'image/png' : 'image/jpeg' };
}

async function dashboard(filter, limit, res) {
  const [result] = await Complaint.aggregate([
    { $match: filter },
    { $sort: recent },
    { $project: summary },
    { $facet: {
      statuses: [{ $group: { _id: '$status', count: { $sum: 1 } } }],
      recent: [{ $limit: limit }],
    } },
  ]);
  const counts = Object.fromEntries(result.statuses.map(({ _id, count }) => [_id, count]));
  res.json({
    total: result.statuses.reduce((sum, row) => sum + row.count, 0),
    pending: counts.Pending ?? 0,
    inProgress: counts['In Progress'] ?? 0,
    resolved: counts.Resolved ?? 0,
    recent: result.recent.map(doc => complaintResponse(doc)),
  });
}

function complaintRoutes(admin) {
  const router = express.Router();
  router.param('id', idParam);
  const owner = req => admin ? {} : { studentId: req.user._id };

  router.get('/dashboard', (req, res) => dashboard(owner(req), admin ? 5 : 3, res));

  if (admin) {
    router.get('/categories', async (_req, res) => {
      const categories = await Complaint.distinct('category');
      res.json([...new Set([...CATEGORIES, ...categories.filter(value => typeof value === 'string')])].sort());
    });

    router.patch('/:id/status', async (req, res) => {
      const { status } = req.body ?? {};
      if (!STATUSES.includes(status)) throw new HttpError(400, 'Invalid complaint status.');
      const updated = await mongoose.connection.transaction(async session => {
        const complaint = await Complaint.findById(req.params.id).session(session);
        if (!complaint) throw new HttpError(404, 'Complaint not found.');
        if (complaint.status === status) return complaint;
        if (STATUSES[STATUSES.indexOf(complaint.status) + 1] !== status) {
          throw new HttpError(409, 'Status must advance from Pending to In Progress to Resolved.');
        }
        const now = new Date();
        complaint.status = status;
        complaint.statusHistory.push({ status, changedBy: req.user._id, changedAt: now });
        await complaint.save({ session });
        await new Notification({
          userId: complaint.studentId, complaintId: complaint._id,
          message: `“${complaint.title}” is now ${status}.`, createdAt: now,
        }).save({ session });
        return complaint;
      }, { readPreference: 'primary', writeConcern: { w: 'majority' } });
      res.json(complaintResponse(updated, true));
    });
  } else {
    router.post('/', async (req, res) => {
      const body = req.body;
      const complaint = new Complaint({
        studentId: req.user._id,
        title: requiredText(body, 'title', 160),
        description: requiredText(body, 'description', 4000),
        category: requiredText(body, 'category', 100),
        location: requiredText(body, 'location', 240),
        statusHistory: [{ status: STATUSES[0], changedBy: req.user._id, changedAt: new Date() }],
        ...parseImage(body),
      });
      if (!CATEGORIES.includes(complaint.category)) throw new HttpError(400, 'Select a complaint category.');
      if (complaint.imageData) complaint.imageUrl = `/api/student/complaints/${complaint.id}/image`;
      await complaint.save();
      res.status(201).json(complaintResponse(complaint, true));
    });
  }

  router.get('/', async (req, res) => {
    const filter = { ...complaintFilter(req.query), ...owner(req) };
    res.json(await paged(Complaint.find(filter).select(summary), req.query, recent,
      doc => complaintResponse(doc)));
  });

  router.get('/:id', async (req, res) => {
    const doc = await Complaint.findOne({ _id: req.params.id, ...owner(req) });
    if (!doc) throw new HttpError(404, 'Complaint not found.');
    res.json(complaintResponse(doc, true));
  });

  router.get('/:id/image', async (req, res) => {
    const doc = await Complaint.findOne({ _id: req.params.id, ...owner(req) })
      .select('+imageData +imageType');
    if (!doc?.imageData) throw new HttpError(404, 'Complaint photo not found.');
    res.type(doc.imageType).send(doc.imageData);
  });

  return router;
}

module.exports = complaintRoutes;
