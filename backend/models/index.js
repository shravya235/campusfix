const { Schema, model } = require('mongoose');

const STATUSES = ['Pending', 'In Progress', 'Resolved'];
const CATEGORIES = [
  'Broken Classroom Furniture', 'Faulty Projector', 'Electrical Problem',
  'Water Leakage', 'Washroom Maintenance', 'Other',
];
const userSchema = new Schema({
  name: { type: String, required: true, trim: true, maxlength: 100 },
  email: { type: String, required: true, trim: true, lowercase: true, maxlength: 254 },
  passwordHash: { type: String, required: true, select: false },
  role: { type: String, enum: ['student', 'admin'], required: true, default: 'student' },
  studentNumber: { type: String, uppercase: true, match: /^NNM[A-Z0-9]{7}$/ },
}, { timestamps: true, collection: 'users' });
userSchema.index({ email: 1 }, { unique: true });
userSchema.index({ studentNumber: 1 }, {
  unique: true, partialFilterExpression: { studentNumber: { $type: 'string' } },
});

const historySchema = new Schema({
  status: { type: String, enum: STATUSES, required: true },
  changedBy: { type: Schema.Types.ObjectId, ref: 'User', required: true },
  changedAt: { type: Date, required: true },
}, { _id: false });
const complaintSchema = new Schema({
  studentId: { type: Schema.Types.ObjectId, ref: 'User', required: true },
  title: { type: String, trim: true, required: true, maxlength: 160 },
  description: { type: String, trim: true, required: true, maxlength: 4000 },
  category: { type: String, trim: true, required: true, maxlength: 100 },
  location: { type: String, trim: true, required: true, maxlength: 240 },
  imageUrl: { type: String, maxlength: 2048 },
  imageData: { type: Buffer, select: false },
  imageType: { type: String, enum: ['image/jpeg', 'image/png'], select: false },
  status: { type: String, enum: STATUSES, required: true, default: STATUSES[0] },
  statusHistory: { type: [historySchema], default: [] },
}, { timestamps: true, collection: 'complaints' });
const recent = { createdAt: -1, _id: -1 };
complaintSchema.index(recent);
complaintSchema.index({ studentId: 1, ...recent });
complaintSchema.index({ status: 1, ...recent });
complaintSchema.index({ category: 1, ...recent });
complaintSchema.index({ status: 1, category: 1, ...recent });

const notificationSchema = new Schema({
  userId: { type: Schema.Types.ObjectId, ref: 'User', required: true },
  complaintId: { type: Schema.Types.ObjectId, ref: 'Complaint', required: true },
  message: { type: String, required: true, maxlength: 300 },
  isRead: { type: Boolean, required: true, default: false },
}, { timestamps: true, collection: 'notifications' });
notificationSchema.index({ userId: 1, ...recent });
notificationSchema.index({ userId: 1, isRead: 1 });

const User = model('User', userSchema);
const Complaint = model('Complaint', complaintSchema);
const Notification = model('Notification', notificationSchema);

async function ensureIndexes() {
  await Promise.all([User.createIndexes(), Complaint.createIndexes(), Notification.createIndexes()]);
}

module.exports = { User, Complaint, Notification, ensureIndexes, STATUSES, CATEGORIES, recent };
