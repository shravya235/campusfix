const express = require('express');
const { Notification, recent } = require('../models');
const { HttpError, idParam, paged } = require('./query');

function notificationResponse(doc) {
  return {
    id: String(doc._id), complaintId: String(doc.complaintId), message: doc.message,
    isRead: doc.isRead, timestamp: doc.createdAt.getTime(),
  };
}

const router = express.Router();
router.param('id', idParam);

router.get('/', async (req, res) => {
  const userId = req.user._id;
  const [page, unreadCount] = await Promise.all([
    paged(Notification.find({ userId }), req.query, recent, notificationResponse),
    Notification.countDocuments({ userId, isRead: false }),
  ]);
  res.json({ ...page, unreadCount });
});

router.patch('/:id/read', async (req, res) => {
  const filter = { _id: req.params.id, userId: req.user._id };
  const notification = await Notification.findOneAndUpdate(
    { ...filter, isRead: false }, { $set: { isRead: true } }, { returnDocument: 'after' },
  ) ?? await Notification.findOne(filter);
  if (!notification) throw new HttpError(404, 'Notification not found.');
  res.json(notificationResponse(notification));
});

module.exports = router;
