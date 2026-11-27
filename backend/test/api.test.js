const assert = require('node:assert/strict');
const { once } = require('node:events');
const { randomBytes } = require('node:crypto');
const { test } = require('node:test');
const bcrypt = require('bcryptjs');
const mongoose = require('mongoose');
const { MongoMemoryReplSet } = require('mongodb-memory-server');
const { createApp } = require('../server');
const { connectDatabase } = require('../config/database');
const { User, Complaint, Notification, ensureIndexes } = require('../models');

const basePath = '/api/student/complaints';
const adminPath = '/api/admin/complaints';
const secret = randomBytes(32).toString('hex');

async function listen(t) {
  const server = createApp(secret).listen(0, '127.0.0.1');
  await once(server, 'listening');
  t.after(() => new Promise((resolve, reject) => {
    server.close(error => error ? reject(error) : resolve());
  }));
  return async function request(path, { method = 'GET', token, body } = {}) {
    const response = await fetch(`http://127.0.0.1:${server.address().port}${path}`, {
      method,
      headers: {
        ...(token && { Authorization: `Bearer ${token}` }),
        ...(body !== undefined && { 'Content-Type': 'application/json' }),
      },
      body: body === undefined ? undefined : JSON.stringify(body),
    });
    const type = response.headers.get('content-type');
    const data = type?.includes('application/json') ? await response.json() :
      Buffer.from(await response.arrayBuffer());
    return { status: response.status, data, type };
  };
}

test('health signals missing database and protected routes require a valid token', async t => {
  const request = await listen(t);
  assert.deepEqual((await request('/health')).data, { status: 'unavailable', database: 'disconnected' });
  assert.equal((await request('/health')).status, 503);
  assert.equal((await request(adminPath)).status, 401);
  assert.equal((await request(basePath, { token: 'invalid-token' })).status, 401);
  assert.equal((await request('/api/notifications')).status, 401);
});

test('Campus Fix workflows against an isolated MongoDB replica set', { timeout: 240000 }, async t => {
  // A new local process and temporary data directory are used every run. Atlas is never read or mutated.
  const replica = await MongoMemoryReplSet.create({
    replSet: { count: 1, name: 'campusfix-test', storageEngine: 'wiredTiger' },
  });
  t.after(async () => {
    await mongoose.disconnect();
    await replica.stop();
  });
  await connectDatabase(replica.getUri());
  await ensureIndexes();
  const request = await listen(t);

  let student;
  let other;
  let admin;
  let complaint;
  let second;
  let notification;

  const password = 'integration-test-password';
  const register = (name, email, studentNumber) => request('/api/auth/register', {
    method: 'POST', body: { name, email, studentNumber, password, role: 'admin' },
  });
  const submit = (token, title, category, imageBase64) => request(basePath, {
    method: 'POST', token, body: {
      title, category, location: 'Central Library', description: 'Repair needed in the reading room.',
      status: 'Resolved', imageBase64,
    },
  });
  const changeStatus = (token, id, status) => request(`${adminPath}/${id}/status`, {
    method: 'PATCH', token, body: { status },
  });

  await t.test('database ping and intended collections', async () => {
    const result = await request('/health');
    assert.equal(result.status, 200);
    assert.deepEqual(result.data, { status: 'ok', database: 'connected' });
    assert.equal(mongoose.connection.db.databaseName, 'CampusFixDB');
    const names = (await mongoose.connection.db.listCollections().toArray()).map(item => item.name).sort();
    assert.deepEqual(names, ['complaints', 'notifications', 'users']);
  });

  await t.test('student registration, password verification and admin login', async () => {
    const registered = await register('Student One', 'one@nmamit.in', 'NNM23CB001');
    assert.equal(registered.status, 201);
    student = registered.data;
    assert.equal(student.user.role, 'student');
    assert.equal(student.user.passwordHash, undefined);
    const duplicate = await register('Duplicate', 'one@nmamit.in', 'NNM23CB099');
    assert.equal(duplicate.status, 409);
    other = (await register('Student Two', 'two@nmamit.in', 'NNM23CB002')).data;
    const adminDoc = await User.create({
      name: 'Campus Admin', email: 'admin@example.test',
      role: 'admin', passwordHash: await bcrypt.hash(password, 12),
    });
    const invalid = await request('/api/auth/login', {
      method: 'POST', body: { email: adminDoc.email, password: 'incorrect-password' },
    });
    assert.equal(invalid.status, 401);
    const login = await request('/api/auth/login', {
      method: 'POST', body: { email: 'ADMIN@example.test', password },
    });
    assert.equal(login.status, 200);
    admin = login.data;
    assert.equal(admin.user.role, 'admin');
  });

  await t.test('submission, admin retrieval, dashboards and photo access', async () => {
    const emptyDashboard = await request(`${adminPath}/dashboard`, { token: admin.token });
    assert.deepEqual(emptyDashboard.data, { total: 0, pending: 0, inProgress: 0, resolved: 0, recent: [] });
    const photo = Buffer.from(
      'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jUuoAAAAASUVORK5CYII=',
      'base64',
    );
    const created = await submit(student.token, 'Reading lamp [east]', 'Electrical Problem', photo.toString('base64'));
    assert.equal(created.status, 201);
    complaint = created.data;
    assert.equal(complaint.status, 'Pending');
    assert.equal(complaint.statusHistory[0].status, 'Pending');
    assert.equal(typeof complaint.createdAt, 'number');
    const createdSecond = await submit(other.token, 'Water tap', 'Water Leakage');
    assert.equal(createdSecond.status, 201);
    second = createdSecond.data;

    const list = await request(`${adminPath}?limit=1`, { token: admin.token });
    assert.equal(list.status, 200);
    assert.equal(list.data.items.length, 1);
    assert.equal(list.data.hasNext, true);
    assert.equal(list.data.items[0].complaintId, second.complaintId);
    const detail = await request(`${adminPath}/${complaint.complaintId}`, { token: admin.token });
    assert.equal(detail.status, 200);
    assert.equal(detail.data.title, complaint.title);
    assert.equal(detail.data.studentId, undefined);
    assert.equal(detail.data.statusHistory[0].changedBy, undefined);
    const dashboard = await request(`${adminPath}/dashboard`, { token: admin.token });
    assert.equal(dashboard.data.total, 2);
    assert.equal(dashboard.data.pending, 2);
    assert.equal(dashboard.data.recent.length, 2);

    for (const [path, token] of [[complaint.imageUrl, student.token],
      [`${adminPath}/${complaint.complaintId}/image`, admin.token]]) {
      const image = await request(path, { token });
      assert.equal(image.status, 200);
      assert.equal(image.type, 'image/png');
      assert.deepEqual(image.data, photo);
    }
    assert.equal((await request(complaint.imageUrl, { token: other.token })).status, 404);
  });

  await t.test('status, category, literal search and pagination filters', async () => {
    const result = await request(
      `${adminPath}?status=Pending&category=Electrical%20Problem&q=%5Beast%5D`, { token: admin.token },
    );
    assert.equal(result.status, 200);
    assert.deepEqual(result.data.items.map(item => item.complaintId), [complaint.complaintId]);
    const byId = await request(`${adminPath}?q=${complaint.complaintId}`, { token: admin.token });
    assert.deepEqual(byId.data.items.map(item => item.complaintId), [complaint.complaintId]);
    const none = await request(`${adminPath}?q=.*`, { token: admin.token });
    assert.deepEqual(none.data.items, []);
    const page = await request(`${adminPath}?page=2&limit=1`, { token: admin.token });
    assert.equal(page.data.items[0].complaintId, complaint.complaintId);
    assert.equal(page.data.hasNext, false);
    assert.equal((await request(`${adminPath}?limit=500`, { token: admin.token })).status, 400);
  });

  await t.test('student ownership and admin-only authorization', async () => {
    const own = await request(basePath, { token: student.token });
    assert.deepEqual(own.data.items.map(item => item.complaintId), [complaint.complaintId]);
    assert.equal((await request(`${basePath}/dashboard`, { token: student.token })).data.total, 1);
    assert.equal((await request(`${basePath}/${second.complaintId}`, { token: student.token })).status, 404);
    assert.equal((await request(adminPath, { token: student.token })).status, 403);
    assert.equal((await changeStatus(student.token, complaint.complaintId, 'In Progress')).status, 403);
    await User.updateOne({ _id: admin.user.uid }, { role: 'student' });
    assert.equal((await request(adminPath, { token: admin.token })).status, 403);
    await User.updateOne({ _id: admin.user.uid }, { role: 'admin' });
  });

  await t.test('invalid IDs, unknown IDs and invalid status transitions', async () => {
    assert.equal((await request(`${adminPath}/invalid`, { token: admin.token })).status, 400);
    assert.equal((await request(`${basePath}/invalid`, { token: student.token })).status, 400);
    assert.equal((await changeStatus(admin.token, 'invalid', 'In Progress')).status, 400);
    assert.equal((await request(`${adminPath}/${new mongoose.Types.ObjectId()}`, { token: admin.token })).status, 404);
    assert.equal((await changeStatus(admin.token, complaint.complaintId, 'Done')).status, 400);
    assert.equal((await changeStatus(admin.token, complaint.complaintId, 'Resolved')).status, 409);
    assert.equal(await Notification.countDocuments(), 0);
  });

  await t.test('concurrent repeated updates create one event and one notification', async () => {
    const changes = await Promise.all([
      changeStatus(admin.token, complaint.complaintId, 'In Progress'),
      changeStatus(admin.token, complaint.complaintId, 'In Progress'),
    ]);
    for (const change of changes) {
      assert.equal(change.status, 200);
      assert.deepEqual(change.data.statusHistory.map(item => item.status), ['Pending', 'In Progress']);
    }
    const saved = await Complaint.findById(complaint.complaintId).lean();
    assert.equal(String(saved.statusHistory[1].changedBy), admin.user.uid);
    assert.ok(saved.statusHistory[1].changedAt instanceof Date);
    const inbox = await request('/api/notifications', { token: student.token });
    assert.equal(inbox.status, 200);
    assert.equal(inbox.data.items.length, 1);
    assert.equal(inbox.data.unreadCount, 1);
    notification = inbox.data.items[0];
    assert.equal(notification.complaintId, complaint.complaintId);
    assert.equal(notification.isRead, false);
    assert.equal(typeof notification.timestamp, 'number');
    assert.equal((await request('/api/notifications', { token: other.token })).data.unreadCount, 0);
    const resolved = await changeStatus(admin.token, complaint.complaintId, 'Resolved');
    assert.equal(resolved.status, 200);
    const tracking = await request(`${basePath}/${complaint.complaintId}`, { token: student.token });
    assert.equal(tracking.data.status, 'Resolved');
    assert.equal(tracking.data.createdAt, complaint.createdAt);
    assert.ok(tracking.data.updatedAt >= tracking.data.createdAt);
    assert.deepEqual(tracking.data.statusHistory.map(item => item.status), ['Pending', 'In Progress', 'Resolved']);
    assert.equal((await request(`${adminPath}/dashboard`, { token: admin.token })).data.resolved, 1);
    assert.equal(await Notification.countDocuments(), 2);
  });

  await t.test('notification write failure rolls back the complaint and history', async () => {
    const db = mongoose.connection.db;
    await db.command({
      collMod: 'notifications', validator: { message: 'Test-only validator rejects new notifications' },
    });
    try {
      const change = await changeStatus(admin.token, second.complaintId, 'In Progress');
      assert.equal(change.status, 500);
      const saved = await Complaint.findById(second.complaintId).lean();
      assert.equal(saved.status, 'Pending');
      assert.deepEqual(saved.statusHistory.map(event => event.status), ['Pending']);
      assert.equal(await Notification.countDocuments({ complaintId: second.complaintId }), 0);
    } finally {
      await db.command({ collMod: 'notifications', validator: {} });
    }
  });

  await t.test('notification read is owner-scoped and idempotent', async () => {
    const mark = (id, token) => request(`/api/notifications/${id}/read`, { method: 'PATCH', token });
    assert.equal((await mark('invalid', student.token)).status, 400);
    assert.equal((await mark(notification.id, other.token)).status, 404);
    for (let attempt = 0; attempt < 2; attempt++) {
      const result = await mark(notification.id, student.token);
      assert.equal(result.status, 200);
      assert.equal(result.data.isRead, true);
    }
    const inbox = await request('/api/notifications', { token: student.token });
    assert.equal(inbox.data.unreadCount, 1);
  });
});
